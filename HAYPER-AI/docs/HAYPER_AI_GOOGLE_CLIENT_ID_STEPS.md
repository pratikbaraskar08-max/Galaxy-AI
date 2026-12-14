# HAYPER AI — Get the Google Web Client ID

This guide is for configuring Google sign-in for the Android apps. It does not enable sign-in by itself.

## Before starting

- Use the Google account that will own the HAYPER AI Cloud project.
- Create or select one Google Cloud project for HAYPER AI.
- Do not share a Google password, OAuth client secret, service-account JSON, or private key in chat or in the Android app.

## Create the Web OAuth client

1. Open https://console.cloud.google.com/
2. Select the HAYPER AI project (or create one).
3. Open **Google Auth Platform** and complete the Branding / Audience setup requested by Google.
4. Open **Clients** and choose **Create client**.
5. Select **Web application**.
6. Give it the name **HAYPER AI Android Backend**.
7. Create the client. Copy the **Client ID** only. It normally ends in `.apps.googleusercontent.com`.
8. Keep the **Client Secret** private. It belongs only in the backend secret manager and must never be pasted into the Android app, GitHub, or this chat.

## Important: Android OAuth clients are separate

The Android app also needs an Android OAuth client registered with its exact package name and signing certificate SHA-1 fingerprint. HAYPER AI currently uses package ID `com.wangzan101.mika`; HAYPER AI STUDIO uses `com.hayperai.studio`.

Register separate Android OAuth clients for the public app and Studio, and add the SHA-1 fingerprints for every signing certificate used (debug, Play App Signing, and any release key). Do not guess fingerprints; obtain them from the actual signing configuration.

## What must exist before login can be switched on

- Web Client ID configured for the backend audience.
- Android OAuth clients and correct SHA-1 fingerprints.
- A deployed HTTPS backend implementing the documented Google token verification and session endpoints.
- Studio must use a separate audience and server-assigned admin role. A normal Google sign-in must never grant admin access.
- Backend must verify the Google ID token (signature, issuer, audience, expiry) and issue its own short-lived access token and refresh token.

## Send only this back for the next configuration step

Send the **Web Client ID** (public identifier only). Do not send the Client Secret. If the backend has not been deployed yet, say **backend not deployed**; login will remain disabled until that dependency is ready.

## Current state

The repository contains setup instructions and an API contract only. Google sign-in is not connected to a live backend yet, and the app's sign-in controls must remain disabled until end-to-end verification is complete.
