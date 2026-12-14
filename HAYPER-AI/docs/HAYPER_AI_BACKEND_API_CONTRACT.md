# HAYPER AI Shared Backend API Contract (Draft)

Status: implementation contract only. No production backend is connected by this document.

## Security baseline

- All endpoints require TLS.
- Public app requests use a short-lived user access token. The backend derives the user ID from the verified token; clients cannot submit another user's ID as authority.
- Studio endpoints additionally require a server-verified `admin` role and recent step-up authentication for sensitive mutations.
- Never trust role, plan, price, entitlement, usage, or payment status supplied by a client.
- Keep provider API keys, payment secrets, signing keys, and database service credentials on the server.
- Return only the minimum personal data needed for each screen. Never expose raw provider secrets or payment card data.
- Apply pagination, rate limits, request IDs, audit logging, and idempotency keys to mutations.

## Identity and session

The identity provider is intentionally not selected yet. Once selected, map its verified subject to an internal immutable `user_id`.

Studio must use a separate app client and login audience. A public-app token must not authorize Studio routes. Admin role assignment is performed out-of-band or by an already-authorized administrator; users cannot self-promote.

## Authentication routes

| Method | Route | Purpose |
|---|---|---|
| POST | `/v1/auth/google` | Verify a Google ID token and issue a HAYPER session |
| POST | `/v1/auth/refresh` | Rotate a refresh session and revoke the previous token |
| POST | `/v1/auth/logout` | Revoke the current refresh session |

Google token validation must happen on the server (signature, issuer, audience, expiry, and nonce where applicable). The backend must never trust an email string supplied by the client as proof of identity or admin status. Keep access tokens short-lived and refresh tokens revocable/rotated; never log raw tokens.

## Public HAYPER AI routes

| Method | Route | Purpose |
|---|---|---|
| GET | `/v1/me` | Current user's safe profile and effective entitlements |
| GET | `/v1/me/usage` | Current user's quota summary and reset times |
| GET | `/v1/me/subscription` | Current plan and subscription state |
| GET | `/v1/catalog/features` | Feature catalog, plan gates, and availability |
| POST | `/v1/tasks` | Create an allowed task after server-side entitlement and quota checks |
| GET | `/v1/tasks/{task_id}` | Read own task status/result metadata |
| POST | `/v1/billing/checkout` | Create a checkout session; never mark a subscription paid from client callback |
| POST | `/v1/account/export` | Request an authenticated data export |
| DELETE | `/v1/me` | Request account deletion under the published retention policy |

For `POST /v1/tasks`, the server must validate feature availability, plan/grant entitlement, remaining quota, safety policy, and provider readiness before dispatch. Expensive jobs require a clear user confirmation and a server-generated cost/credit estimate where supported. A rejected task must not incur provider charges.

## Studio routes (admin role required)

| Method | Route | Purpose |
|---|---|---|
| GET | `/v1/studio/overview` | Aggregated account, usage, failure, and service-health metrics |
| GET | `/v1/studio/users` | Search/paginate users with masked personal fields |
| GET | `/v1/studio/users/{user_id}` | Safe account detail and entitlement summary |
| POST | `/v1/studio/users/{user_id}/suspend` | Suspend account with reason and confirmation |
| POST | `/v1/studio/users/{user_id}/restore` | Restore account with reason |
| GET | `/v1/studio/grants` | List complimentary access grants |
| POST | `/v1/studio/grants` | Create a verified-recipient access grant |
| PATCH | `/v1/studio/grants/{grant_id}` | Change scope, quota, reason, or expiry |
| POST | `/v1/studio/grants/{grant_id}/revoke` | Revoke a grant immediately |
| GET | `/v1/studio/subscriptions` | Search subscription and payment-reference records |
| GET | `/v1/studio/usage` | Filtered usage aggregates and event metadata |
| GET | `/v1/studio/tasks` | Filtered task lifecycle/error metadata |
| GET | `/v1/studio/services` | Provider connection metadata and health |
| GET | `/v1/studio/audit-events` | Immutable privileged-action audit history |
| GET | `/v1/studio/reports/{report_type}` | Authorized aggregated report export |

Every Studio mutation must include an idempotency key and reason. The server records actor, target, timestamp, request ID, action, before/after values, and outcome. Sensitive actions require step-up authentication. Bulk grants require a preview and explicit confirmation.

## Complimentary access grant

A grant is separate from a paid subscription.

Suggested request:

```json
{
  "recipient_user_id": "verified-internal-user-id",
  "scope": "pro",
  "features": [],
  "starts_at": "2026-12-14T00:00:00Z",
  "expires_at": null,
  "quotas": {},
  "reason": "Owner-approved complimentary access"
}
```

Allowed scope values: `free`, `pro`, `selected_features`. For `selected_features`, require a non-empty allowlisted feature set. A null expiry means permanent until revoked. The server must reject unverified recipients, duplicate active grants, invalid dates, unknown features, and quotas outside configured policy.

Effective access is calculated server-side from: verified administrator override, active complimentary grants, and paid subscription status. The owner/admin's permanent Pro access is a server-side role entitlement, not an editable client preference. Revocation must invalidate cached entitlements promptly.

Complimentary access waives only HAYPER AI subscription charges. It does not waive external provider costs, usage quotas, safety controls, or third-party permissions.

## Plans and feature gates

- Free: ₹0; chat, text answers, web search, search categories, image search and basic image viewing, within transparent fair-use limits.
- Pro Monthly: ₹399 per month.
- Pro Annual: ₹1,299 per 12 months.
- Pro-gated: video generation, advanced VFX/video rendering, voice generation/premium TTS, and other explicitly designated high-cost operations.
- Image generation's free allowance remains a product decision/provider-cost gate; do not silently promise unlimited free generation.

The server owns the canonical price and entitlement catalog. The client only displays it. Do not accept a client-provided price when creating checkout sessions.

## Data model minimum

- `users`: immutable ID, identity-provider subject, verified contact metadata, status, created/updated timestamps.
- `roles`: user ID, role, grantor, timestamp; writes restricted to privileged server workflows.
- `subscriptions`: user ID, plan, provider reference, status, period dates, renewal/cancellation state.
- `access_grants`: recipient, grantor, scope/features, dates, quotas, status, reason, created/updated timestamps.
- `usage_events`: user, feature, model/provider, units, estimated cost, timestamp; no prompt body by default.
- `task_events`: task ID, owner, feature, provider/model, status, duration, safe error code, timestamps.
- `provider_connections`: owner, provider, status, encrypted secret reference, scopes, timestamps; secret material never returned to clients.
- `service_health`: service, status, latency/error summary, checked timestamp.
- `audit_events`: actor, target, action, reason, before/after metadata, request ID, outcome, timestamp; append-only.
- `payment_events`: provider event ID, signature-validation result, subscription reference, event type, processing state, timestamp; idempotent processing.

## Payment and webhook rules

- Do not enable live billing until merchant/KYC setup is complete and the owner explicitly approves activation.
- Verify webhook signatures server-side; process events idempotently; reconcile with the payment provider.
- Never trust a client redirect as proof of payment.
- Store provider transaction references and status, not card number, CVV, bank password, or raw payment credentials.
- Test success, failure, duplicate webhook, delayed webhook, cancellation, renewal, and refund paths before production.

## Privacy and operations

- Studio analytics uses event metadata and aggregates by default, not private chat prompts or generated private media.
- Mask email/phone/payment references in list views. Restrict exports and audit every export.
- Define retention and deletion policies before launch.
- Add automated authorization tests proving one user cannot read another user's records and a public-app token cannot call Studio routes.
- Add quota enforcement, abuse controls, service timeouts, retry policy, and provider cost ceilings.
- The Studio UI must show a clear disconnected/error state until live backend data is actually available. Never render sample figures as real metrics.


## Google / Gmail sign-in

- Both Android clients can offer **Continue with Google** using Google's supported OpenID Connect / Credential Manager sign-in flow.
- Google authentication proves identity; it does not automatically grant Studio administrator access.
- The backend validates the Google ID token (issuer, audience, signature, expiry, and nonce where used) and maps the verified subject to an internal user.
- HAYPER AI receives ordinary user access only. HAYPER AI STUDIO requires a separately assigned server-side admin role and step-up authentication.
- Never make an account an admin merely because its email matches a client-side string. The owner account must be explicitly assigned through a secure backend bootstrap process.
- Before enabling the live sign-in button, configure Google Cloud OAuth client IDs, Android package/signing SHA fingerprints, backend token validation, and the verified owner Gmail identity.
- Never place a Google client secret or backend admin credential in either APK.


## Public HAYPER AI account lifecycle

The public app's entry flow should present **Continue with Google**, **Sign up**, **Log in**, and **Continue as guest**.

- Google sign-in and sign-up use the same verified Google identity flow. On the first successful sign-in, the backend creates the internal user profile; on later sign-ins, it resumes the existing account.
- Email/password registration and login must not be enabled unless the backend provides verified email ownership, secure password hashing, rate limits, reset/recovery, and abuse protection. Prefer Google sign-in initially.
- Guest mode is optional and clearly identified. Guest data remains local until the user explicitly chooses an account migration/sync flow.
- Logout must revoke/clear the app's access and refresh tokens, clear account-scoped cached data, and return to the welcome/login screen. Do not delete the user's server account or subscription when logging out.
- Account deletion is a separate, confirmed workflow and must follow the published data-retention policy.
- A visible Account/Profile entry in the public app should show the current signed-in email and provide **Log out**. A guest session should show **Sign in** instead.
- The account UI must never claim a user is signed in until the backend has validated the identity token and issued the app session.
