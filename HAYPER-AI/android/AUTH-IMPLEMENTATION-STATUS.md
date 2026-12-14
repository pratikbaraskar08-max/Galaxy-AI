# HAYPER AI Android Authentication — Implementation Status

## Implemented in the Android app

- Supabase Kotlin SDK stable v3.1.0 with PKCE authentication.
- Email/password sign-in and sign-up.
- Password reset email request and an in-app new-password recovery screen.
- Session and PKCE verifier persistence encrypted with Android Keystore AES-GCM.
- Android deep-link intent filter for `hayper://auth`.
- Recovery state survives app restarts and blocks normal dashboard navigation until the password is updated.
- Generic authentication errors; cancellation exceptions are not swallowed.
- Unit tests cover email/password input validation and confirmation matching.

## Supabase project-side checks

The HAYPER AI Supabase project is active. The profile creation trigger runs as a tightly scoped SECURITY DEFINER function with an empty search_path. Public client table grants have been restricted by migration `20261214130941_lock_down_client_table_privileges`: anonymous table access is revoked, authenticated users receive SELECT only on the four own-row RLS-protected tables, and app_roles/audit_events remain unavailable to client roles.

## Owner configuration still required

In Supabase Dashboard → Authentication → URL Configuration, add both exact Additional Redirect URLs:

- `hayper://auth`
- `hayper://auth?mode=recovery`

In Authentication → Sign In / Providers, verify Email is enabled and email confirmation is enabled. Supabase-hosted projects enable email/password by default and require email confirmation by default, but the live project setting must be checked.

Google OAuth is intentionally not enabled in the app yet. Configure the Google provider in Supabase only after the owner creates OAuth credentials in Google Cloud Console. Use the exact callback URI shown by the Supabase Google provider screen. Never share a Google account password or place OAuth client secrets in the Android app.

## Remaining validation before Task 3 can be marked complete

- Verify live Supabase Email provider and redirect URL settings.
- Configure Google OAuth credentials and test the official browser consent flow.
- Install the generated debug APK on a physical Android device and test sign-up, email confirmation deep link, sign-in, session persistence, sign-out, reset email, and password recovery.
- Re-run the build and tests after any fixes.

## Security Advisor note

Supabase currently reports leaked-password protection as disabled. Supabase documents this feature as available on Pro plans and above, so this warning is expected if the project remains on the Free plan; do not claim it is enabled.
