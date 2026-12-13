# HAYPER AI Google sign-in implementation setup

Status: preparation checklist. Google sign-in is **not active** until the external OAuth and backend steps below are completed and verified.

## App identifiers

| Client | Android application ID |
|---|---|
| HAYPER AI | `com.wangzan101.mika` |
| HAYPER AI STUDIO | `com.hayperai.studio` |

These identifiers must match the actual Android OAuth client registrations. Do not rename either application ID without updating OAuth registrations and backend audience policy.

## Required configuration

1. Choose and deploy the production identity/backend service. It must expose HTTPS endpoints and validate Google ID tokens server-side.
2. In Google Cloud Console, configure the OAuth consent screen and create Android OAuth clients for each app ID and each signing certificate fingerprint used for testing/release.
3. Obtain the Google **Web application client ID** for the backend audience. The client ID is an identifier, not a secret; a Google client secret must never be shipped in either APK.
4. Generate/check Android signing fingerprints from the actual signing keys (for example, the Gradle `signingReport` task). Register debug and release fingerprints separately. Never assume a fingerprint from a different machine is the release fingerprint.
5. Configure the backend with the allowed Web client ID(s), issuer, HTTPS origin, token expiry/nonce checks, rate limits, and secure session signing/refresh-token storage.
6. Set the public app and Studio API base URLs to the deployed HTTPS service through build-time configuration. Do not commit production secrets or private signing material.
7. Bootstrap the owner account through a private server-side administrative procedure. Do not grant admin rights from a Gmail string, client-side setting, or public-app token.

## Required authentication flow

1. Android launches Google's supported Credential Manager sign-in UI.
2. The selected Google ID token is sent over TLS to the backend's token-exchange endpoint.
3. The backend verifies token signature, issuer, audience, expiry, and nonce where applicable. It maps the verified Google subject to an immutable internal user ID and creates the profile on first sign-in.
4. The backend issues a short-lived HAYPER access token and a securely rotated refresh session.
5. HAYPER AI can access only public-user endpoints. HAYPER AI STUDIO must authenticate with its own client audience and a separately assigned server-side admin role; it must not accept a public-app session as admin.
6. Logout revokes the server refresh session and clears local access/refresh tokens and account-scoped caches. It does not delete the account or subscription.

## Required backend endpoints

- `POST /v1/auth/google`: accept a Google ID token, validate it, then issue the HAYPER session.
- `POST /v1/auth/refresh`: rotate a refresh session and revoke the previous token.
- `POST /v1/auth/logout`: revoke the current refresh session.
- `GET /v1/me`: return the verified user's safe profile and effective entitlements.
- Studio additionally requires a distinct admin-authenticated session and server-side admin role check.

All auth endpoints need TLS, strict request validation, rate limiting, structured safe errors, and audit events. Never log raw ID tokens, access tokens, refresh tokens, or provider secrets.

## Release gate / acceptance tests

- Correct Google account signs in and receives a backend-verified session.
- First sign-in provisions exactly one internal user; repeat sign-in resumes that same user.
- Expired, malformed, wrong-audience, wrong-issuer, and invalid-signature ID tokens are rejected.
- A normal public user cannot enter Studio or call any Studio endpoint.
- A public-app token cannot be replayed as a Studio admin token.
- Refresh rotates tokens; replay of a revoked refresh token fails.
- Logout revokes refresh session and returns the public app to the welcome screen.
- App restart does not show a signed-in state after logout.
- Guest mode remains usable without Google sign-in.
- No client ID is mistaken for a secret; no client secret or admin credential is embedded in an APK.

## Values still needed before enabling the buttons

- Production HTTPS backend base URL.
- Google Web application client ID (audience).
- Android OAuth client registrations and fingerprints for both app IDs.
- Owner Gmail identity to be verified and bootstrapped server-side (the email alone does not confer admin access).
- Backend deployment and successful auth endpoint test results.

Until these exist, the public Google, Sign up, Log in, and Studio sign-in controls must remain disabled and clearly explain that authentication setup is pending. This avoids creating accounts that cannot be securely verified or recovered.
