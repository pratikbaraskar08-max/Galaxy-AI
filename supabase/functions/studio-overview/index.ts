import { createClient } from "npm:@supabase/supabase-js@2.57.0";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, apikey, content-type",
  "Access-Control-Allow-Methods": "GET, OPTIONS",
};

function json(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json; charset=utf-8" },
  });
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "GET") return json({ error: "method_not_allowed" }, 405);

  const authorization = req.headers.get("Authorization");
  if (!authorization?.startsWith("Bearer ")) return json({ error: "unauthorized" }, 401);

  const url = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!url || !anonKey || !serviceKey) return json({ error: "server_configuration_error" }, 500);

  const token = authorization.slice("Bearer ".length);
  const userClient = createClient(url, anonKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });
  const { data: authData, error: authError } = await userClient.auth.getUser(token);
  if (authError || !authData.user) return json({ error: "unauthorized" }, 401);

  const adminClient = createClient(url, serviceKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });
  const { data: role, error: roleError } = await adminClient
    .from("app_roles")
    .select("role")
    .eq("user_id", authData.user.id)
    .maybeSingle();

  if (roleError) return json({ error: "role_check_failed" }, 500);
  if (!role || !["owner", "admin"].includes(role.role)) {
    return json({ error: "forbidden" }, 403);
  }

  const since = new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString();
  const [users, subscriptions, usage, failures, audit] = await Promise.all([
    adminClient.from("profiles").select("id", { count: "exact", head: true }),
    adminClient.from("subscriptions").select("id", { count: "exact", head: true }),
    adminClient.from("usage_events").select("id", { count: "exact", head: true }).gte("created_at", since),
    adminClient.from("usage_events").select("id", { count: "exact", head: true })
      .gte("created_at", since).eq("status", "failed"),
    adminClient.from("audit_events")
      .select("action, outcome, created_at")
      .order("created_at", { ascending: false })
      .limit(10),
  ]);

  if (users.error || subscriptions.error || usage.error || failures.error || audit.error) {
    return json({ error: "overview_query_failed" }, 500);
  }

  return json({
    viewer: { user_id: authData.user.id, role: role.role },
    overview: {
      total_users: users.count ?? 0,
      total_subscriptions: subscriptions.count ?? 0,
      usage_events_last_24h: usage.count ?? 0,
      unsuccessful_usage_events_last_24h: failures.count ?? 0,
    },
    recent_audit_events: audit.data ?? [],
    privacy: "Aggregate metrics and audit metadata only; no private chat prompts or media are returned.",
  });
});