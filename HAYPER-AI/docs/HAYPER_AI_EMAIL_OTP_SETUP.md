# HAYPER AI email OTP sign-in

HAYPER AI uses Supabase Auth passwordless email OTP. The Android client calls the public Auth endpoints with the project's publishable key; no service-role key, SMTP password, or provider secret is shipped in the app.

## Supabase Auth configuration

1. Open the HAYPER AI project in Supabase.
2. Go to **Authentication → Providers → Email** and ensure Email provider is enabled.
3. Go to **Authentication → Email Templates → Magic Link**.
4. Change the template body to include the numeric token, for example:

   ```html
   <h2>HAYPER AI sign-in code</h2>
   <p>Enter this one-time code in HAYPER AI:</p>
   <h1>{{ .Token }}</h1>
   <p>This code expires soon. If you did not request it, ignore this email.</p>
   ```

   Supabase's email OTP and magic-link flows share this template. The `{{ .Token }}` variable is required for a six-digit code rather than a clickable magic link.

5. Configure a production SMTP provider before public launch. Supabase's default email service is intended for testing and has restrictive sending limits.

## Client flow

- Request: `POST /auth/v1/otp` with `email` and `create_user: true`.
- Verify: `POST /auth/v1/verify` with `email`, six-digit `token`, and `type: email`.
- A successful verification returns a Supabase access token and refresh token. Store those tokens only in encrypted device storage and use the access token for authenticated account APIs.
- Do not grant Studio/admin access based on the email address supplied by the client. Owner/admin authorization remains server-side.

## Current status

The Android OTP network client and public login UI are connected. The UI now gives specific guidance for rate-limit responses and common invalid/expired-code failures. Supabase email-template configuration and end-to-end device verification are still required before email sign-in can be described as production-ready.
