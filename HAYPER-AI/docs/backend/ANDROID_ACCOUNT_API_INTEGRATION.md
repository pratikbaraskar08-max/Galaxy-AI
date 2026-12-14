# Android account API integration

The Android app now contains `HayperAccountApiClient` at:

`app/src/main/java/com/wangzan101/mika/account/HayperAccountApiClient.kt`

It calls the deployed Supabase Edge Function:

`GET https://hfosnbooorolxcufmxxm.supabase.co/functions/v1/account-me`

The app sends the signed-in user's Supabase access token in the Authorization Bearer header. The client parses the authenticated identity and that user's own profile. HTTP errors are returned as exceptions without including the access token in error messages.

The public Supabase project URL is configured in `HayperAuthDefaults`. It is not a secret. Google OAuth is still not configured, so the app's Google sign-in controls remain disabled. No service-role key, Google Client Secret, or provider secret is stored in the Android app.

Unit tests cover successful response parsing, Bearer token forwarding, and unauthorized responses. They have been committed but have not yet been executed in a verified Android build.
