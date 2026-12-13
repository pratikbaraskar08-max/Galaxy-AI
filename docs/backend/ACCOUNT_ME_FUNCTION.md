# HAYPER AI account-me Edge Function

- Endpoint: `GET https://hfosnbooorolxcufmxxm.supabase.co/functions/v1/account-me`
- Authentication: required; deploy with `verify_jwt = true` and send the signed-in user's Supabase access token as `Authorization: Bearer <access_token>`.
- Returns only the caller's verified Auth identity and own profile fields.
- Profile lookup runs with the caller's JWT so database RLS remains in force.
- Does not return app roles, audit events, other users' data, or private chat/media.
- Uses only the project URL and public anon key supplied by the Edge runtime; no service-role key or third-party secret is embedded.
- Methods: GET; OPTIONS is supported for CORS preflight.

A successful deployment does not mean Google OAuth is enabled. Configure Google under Supabase Dashboard > Authentication > Sign In / Providers > Google after creating the OAuth credentials in Google Cloud. Enter the Client ID and Client Secret directly in the Supabase dashboard; never commit or paste the Client Secret into GitHub or chat.
