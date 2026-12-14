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
- Google sign-in button now invokes Supabase Kotlin SDK's Google provider flow and returns through the configured Android deep link. This is code-wired, not yet live-verified.

## Supabase project-side checks

The HAYPER AI Supabase project is active. The profile creation trigger runs as a tightly scoped SECURITY DEFINER function with an empty search_path.

- Migration `20261214130941_lock_down_client_table_privileges` revokes anonymous table access and limits authenticated users to SELECT on four own-row RLS-protected tables. `app_roles` and `audit_events` remain unavailable to client roles.
- Migration `20261214131219_lock_down_postgres_default_client_privileges` removes broad default table, sequence, and function grants for future objects created by the `postgres` migration role.
- Supabase platform-owned default privileges for `supabase_admin` could not be changed with the connected database permissions; do not assume this separate platform role's defaults were altered.

## Owner configuration still required

In Supabase Dashboard → Authentication → URL Configuration, ensure both exact Additional Redirect URLs are present:

- `hayper://auth`
- `hayper://auth?mode=recovery`

Keep Site URL as the project's canonical website URL (not the mobile deep link). Verify Email provider is enabled and email confirmation policy is as intended.

Google OAuth requires owner-created credentials:

1. Create a Google OAuth client for a Web application in Google Cloud Console.
2. Add the exact Supabase callback URL shown on Supabase Authentication → Sign In / Providers → Google to the Google OAuth client's Authorized redirect URIs.
3. Enter the Web Client ID and Client Secret in Supabase's Google provider settings. Do not place the client secret in the Android app or share it in chat.
4. Enable Google provider and test the official browser consent flow on a physical Android device.

## Remaining validation before Task 3 can be marked complete

- Verify live Supabase Email provider and redirect URL settings.
- Complete Google OAuth provider setup and test the browser consent/deep-link callback.
- Install the generated debug APK on a physical Android device and test sign-up, email confirmation deep link, sign-in, Google sign-in, session persistence, sign-out, reset email, and password recovery.
- Re-run the build and tests after any fixes.

## Security Advisor note

Supabase currently reports leaked-password protection as disabled. Supabase documents this feature as available on Pro plans and above, so this warning is expected if the project remains on the Free plan; do not claim it is enabled.
