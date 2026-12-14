# HAYPER AI Authentication Setup

## Android client
- Supabase project: HAYPER AI (Mumbai region).
- Android application ID: `ai.hayper.app`.
- Stable Supabase Kotlin Auth SDK 3.1.0 with Kotlin 2.1.10 and Ktor 3.0.3.
- Email/password sign-up, sign-in and password-reset request are wired in the Android client.
- Session and PKCE verifier are encrypted with AES-GCM using an Android Keystore-managed key.
- Android auth redirect: `hayper://auth` using PKCE.
- Google sign-in remains disabled until the owner's Google OAuth provider is configured.

## Required Supabase dashboard configuration
In Authentication -> URL Configuration, add this exact redirect URL:
`hayper://auth`

In Authentication -> Providers -> Email:
- Confirm that the Email provider is enabled.
- Keep email confirmation enabled for production.
- Configure production SMTP before public launch; default shared email delivery has restrictive sending limits.

For Google sign-in, configure the Google provider using the OAuth client ID and client secret from the owner's Google Cloud project. Never put a Google password or Supabase service-role key in the Android app.

## Verification still required
- Verify Email provider and redirect URL settings in Supabase dashboard.
- Test signup, email verification callback, sign-in, password reset, session restore and logout on a physical Android device.
- Test Google OAuth after owner-controlled provider setup.
- Authentication is not release-ready until these checks pass.
