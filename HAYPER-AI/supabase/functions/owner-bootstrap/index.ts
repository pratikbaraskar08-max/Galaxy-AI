import { createClient } from "npm:@supabase/supabase-js@2.57.0";
const corsHeaders = { "Access-Control-Allow-Origin": "*", "Access-Control-Allow-Headers": "authorization, apikey, content-type, x-owner-bootstrap-secret", "Access-Control-Allow-Methods": "POST, OPTIONS" };
function json(body: unknown, status = 200) { return new Response(JSON.stringify(body), { status, headers: { ...corsHeaders, "Content-Type": "application/json; charset=utf-8" } }); }
function constantTimeEqual(a: string, b: string): boolean {
  const length = Math.max(a.length, b.length); let difference = a.length ^ b.length;
  for (let i = 0; i < length; i++) difference |= (a.charCodeAt(i) || 0) ^ (b.charCodeAt(i) || 0);
  return difference === 0;
}
Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return json({ error: "method_not_allowed" }, 405);
  const authorization = req.headers.get("Authorization");
  if (!authorization?.startsWith("Bearer ")) return json({ error: "unauthorized" }, 401);
  const secret = Deno.env.get("HAYPER_OWNER_BOOTSTRAP_SECRET") ?? "";
  if (secret.length < 32) return json({ error: "owner_bootstrap_not_configured" }, 503);
  if (!constantTimeEqual(req.headers.get("x-owner-bootstrap-secret") ?? "", secret)) return json({ error: "forbidden" }, 403);
  const url = Deno.env.get("SUPABASE_URL"), anonKey = Deno.env.get("SUPABASE_ANON_KEY"), serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!url || !anonKey || !serviceKey) return json({ error: "server_configuration_error" }, 500);
  const userClient = createClient(url, anonKey, { auth: { persistSession: false, autoRefreshToken: false } });
  const { data, error } = await userClient.auth.getUser(authorization.slice(7));
  if (error || !data.user) return json({ error: "unauthorized" }, 401);
  const adminClient = createClient(url, serviceKey, { auth: { persistSession: false, autoRefreshToken: false } });
  const { error: rpcError } = await adminClient.rpc("bootstrap_hayper_owner", { p_user_id: data.user.id });
  if (rpcError) {
    const used = rpcError.message.includes("owner_bootstrap_already_used");
    return json({ error: used ? "owner_bootstrap_already_used" : "owner_bootstrap_failed" }, used ? 409 : 500);
  }
  return json({ status: "owner_assigned", user_id: data.user.id });
});