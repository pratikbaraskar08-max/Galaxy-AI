# Secure first-owner bootstrap

The `owner-bootstrap` Edge Function is deployed with JWT verification enabled.

## Required one-time setup

1. In the Supabase Dashboard for project `hfosnbooorolxcufmxxm`, open Edge Functions / Secrets.
2. Add `HAYPER_OWNER_BOOTSTRAP_SECRET` as a randomly generated secret with at least 32 characters. Do not paste it into ChatGPT, GitHub, the app, or a public issue.
3. Complete Google sign-in for the owner's account after Google OAuth is configured.
4. Call `POST https://hfosnbooorolxcufmxxm.supabase.co/functions/v1/owner-bootstrap` with the signed-in user's Supabase access token as `Authorization: Bearer ...` and the secret as `x-owner-bootstrap-secret`. The request body is empty.
5. The function verifies the JWT and derives the user ID from that verified session; callers cannot submit another user's ID.
6. The database function serializes concurrent attempts and only succeeds when `app_roles` is completely empty. It writes an audit event. Subsequent attempts return a conflict.

The function is intentionally not callable until the secret is configured. Do not place the secret in either APK. After successful first-owner assignment, remove the Edge Function secret and retire/disable this bootstrap function. Owner assignment must never be based on a client-provided email address.

The migration creates a SECURITY DEFINER function with an empty search path, serializes bootstrap attempts with an advisory transaction lock, and grants execute only to `service_role`.
