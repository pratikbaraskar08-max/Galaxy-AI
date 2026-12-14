# Security and test plan

## Authentication
- Verify email flows, expiry, replay protection, session refresh and logout.
- Google sign-in must use official OAuth/OIDC; validate issuer, audience, nonce, redirect URI and token signature server-side.
- Do not store provider passwords.

## Authorization and privacy
- Test user A cannot read or mutate user B's conversations, files, generated media or billing data.
- Enforce ADMIN role server-side on every admin endpoint.
- Encrypt secrets and sensitive data in transit and at rest.
- Add export and deletion paths for user data.
- Minimize OAuth scopes and support disconnect/revocation.

## AI and media safety
- Require explicit confirmation before external side effects.
- Isolate code execution in a resource-limited sandbox.
- Validate uploads, file types, size and malware scanning where supported.
- Voice cloning requires recorded/verified consent from the voice owner, clear labeling and takedown/deletion support.
- Apply provider terms, copyright checks, rate limits and abuse reporting.

## Release checklist
- Static analysis and dependency/license review.
- Unit tests for auth, entitlements, routing and permissions.
- Integration tests for every configured provider.
- Build APK/AAB and ADMIN artifact independently.
- Install on real Android hardware; test cold launch, login, navigation, background/resume, uploads, generation and logout.
- Verify crash-free startup and inspect crash logs.
- Never mark a module “working” solely because its UI or build compiles.
