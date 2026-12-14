# HAYPER AI ADMIN — Owner Console

This is a separate private application for the owner. It is not part of the public HAYPER AI user navigation.

## Security requirements

- No public registration.
- Server-side allowlist/role assignment for the owner.
- MFA or strong re-authentication for sensitive actions.
- Every admin API independently checks role and permission.
- Audit log for sign-ins, account actions, provider changes, plan changes and moderation actions.
- Secrets are write-only or masked; never reveal provider API keys after saving.
- Sensitive actions require confirmation and, where appropriate, a second approval step.

## Planned control areas

- Overview: active users, usage, errors, service health and cost.
- Users: lookup, status, support actions and data requests with audit trail.
- AI providers: connection status, model routing, quotas and safe limits.
- Google/Cloud integrations: OAuth app status and scopes; never access user content without explicit authorization.
- Creative services: image/video provider status, job queues and failures.
- Voice services: TTS provider status, consent records and clone deletion requests.
- Plans and billing: Free/Pro entitlements, ₹399 monthly plan configuration; live payments remain disabled until owner approval and compliant merchant setup.
- Security: roles, sessions, audit logs, abuse reports and rate limits.
- Operations: feature flags, maintenance mode, backups and incident logs.

## Separation

ADMIN must use a distinct app identifier, package/application ID, signing configuration, deployment target and backend authorization policy from the public app. Hiding admin buttons in the public app is not an access-control mechanism.
