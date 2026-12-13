# HAYPER AI STUDIO overview endpoint

- Endpoint: `GET https://hfosnbooorolxcufmxxm.supabase.co/functions/v1/studio-overview`
- Supabase Edge Function deployment: active, JWT verification required.
- Caller identity is verified using Supabase Auth.
- The function checks `public.app_roles` server-side and allows only `owner` or `admin`.
- The service-role key is read only from the Edge Function runtime environment; it is never included in the Android app or repository.
- Response includes aggregate profile/subscription counts, last-24-hour usage and unsuccessful usage counts, and the latest ten audit action/outcome/timestamp fields.
- It deliberately does not return other users' profiles, private chat prompts, or user media.
- Until an owner/admin role is assigned to a verified Auth user through a controlled server-side bootstrap, all callers receive 403 Forbidden.

Google OAuth and the Studio's Android sign-in UI are still separate pending tasks. Do not assign the owner role from a client-supplied email address or from the APK.
