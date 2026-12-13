# HAYPER AI + HAYPER AI STUDIO

## Product split

This repository currently contains the HAYPER AI Android application. The two-product target is:

1. **HAYPER AI** — the end-user assistant. It owns user-facing chat, search, media creation, coding/workspace, voice, files, and authorized integrations.
2. **HAYPER AI STUDIO** — a separate, admin-only management application. It owns operational dashboards, account administration, service health, usage reporting, moderation/support workflows, and audit review.

The Studio app must not be a hidden screen in the public app. It should have its own application ID, signing/release track, navigation, and admin authentication.

## Shared backend boundary

Both apps may use the same backend, but must use separate client identities and authorization policies:
- HAYPER AI client: authenticated end-user access, scoped to the signed-in user's own records.
- HAYPER AI STUDIO client: privileged access only after server-side admin-role verification and step-up authentication for sensitive operations.
- Never ship a service-role key, database master key, or unrestricted admin token in either APK.
- Enforce authorization in backend rules/API handlers, not only by hiding UI controls.
- Keep provider secrets server-side where possible; encrypt user-supplied credentials at rest.

## Studio modules

- Overview: real counts for registered accounts, active accounts, usage, errors, and service availability.
- Users: account status, role, plan, support actions, and account deletion/export workflows.
- Usage: token/model usage and image/video/voice/code task metering, with date and user filters.
- Activity & audit: security events, admin actions, task events, and retention controls.
- Services: provider connection state, OAuth status, health checks, and configuration metadata (never expose raw secrets).
- Plans & billing: Free/Pro entitlements, subscription state, invoices/payment-provider references, refunds where supported.
- Reports: exportable aggregated operational and financial reports.
- Settings: feature flags, limits, retention, and administrator management.

## Minimum backend records

| Record | Purpose | Access rule |
|---|---|---|
| users | account identity and status | user reads own profile; Studio admin reads permitted fields |
| roles | server-managed role assignments | admin-only; never self-assignable |
| subscriptions | plan and entitlement state | user reads own; billing service writes; Studio admin reads |
| usage_events | model/tool usage and cost metadata | user reads own summary; backend writes; Studio admin aggregates |
| task_events | task lifecycle and result metadata | user reads own; backend writes; Studio admin scoped review |
| provider_connections | provider metadata and connection status | owner-scoped; secrets never returned to clients |
| service_health | provider/service health snapshots | Studio admin read |
| audit_events | immutable record of privileged changes | Studio admin read; backend writes only |
| feature_flags | rollout and availability controls | Studio admin writes with audit trail |
| support_actions | account support operations | restricted admin access; all actions audited |

## Privacy and safety rules

- Do not store full chat content in Studio analytics by default. Prefer event metadata and aggregate metrics.
- If support requires content access, require a separate, explicit, audited, time-limited support permission and disclose it in product policy.
- Mask email, phone, payment identifiers, and provider account details in overview screens.
- Never store card numbers, CVV, banking passwords, or raw payment credentials.
- Require confirmation for suspensions, deletion, refunds, role changes, and feature-wide changes.
- Log who performed each privileged action, when, target, reason, and outcome.
- Use pagination, retention limits, rate limits, and export controls for user data.
- Admin MFA/step-up verification and recovery procedures are required before production launch.

## Build and release plan

1. Keep the current HAYPER AI Android app as the end-user client.
2. Add a separate studio Android application module with its own app ID and HAYPER AI STUDIO branding.
3. Define backend API contracts and database migrations before connecting either client to shared production data.
4. Implement authentication and role-based authorization server-side.
5. Build Studio overview and audit views against real backend data; never display fabricated sample totals as live metrics.
6. Add user, usage, provider, subscription, and configuration workflows with audit logging.
7. Run unit, integration, authorization, privacy, and release-build tests for both apps independently.

## Plans and feature access

Use server-enforced entitlements. The agreed starting prices are:

| Plan | Price | Billing period |
|---|---:|---|
| Free | ₹0 | No subscription |
| Pro Monthly | ₹399 | 1 month |
| Pro Annual | ₹1,299 | 12 months |

Free-plan access:
- AI chat and text answers.
- Web search and search categories, subject to fair-use limits and provider availability.
- Image search and basic image viewing; image generation may have a limited free allowance only if provider costs permit.

Pro-plan access:
- Video generation and advanced video creation.
- VFX tools and advanced video effects/rendering.
- Voice generation / premium text-to-speech and eligible voice tools.
- Any other high-cost generation feature explicitly marked Pro in the server entitlement catalog.

Free access must not be advertised as unlimited. Apply transparent fair-use quotas, abuse prevention, and provider-cost limits. Show the user their remaining allowance and upgrade requirements before starting a paid-only task. Never silently start a billable provider operation.

Administrator entitlement:
- The designated owner/admin account receives a permanent admin entitlement override: subscription price ₹0 and no Pro paywall.
- This exemption is assigned server-side to a verified admin role, not by a client-side email check or editable profile field.
- Studio must show the admin account's plan as Admin / Free access and record the exemption in the audit log.
- Admin exemption does not bypass provider costs, safety controls, or external service permissions.

## Subscription, usage and audit records

Studio must show live, paginated records and date filters for:
- account registrations, account status, last activity, and user-selected plan;
- subscription start/end, renewal state, cancellation, payment-provider transaction reference, refunds, and webhook outcomes;
- per-user and aggregate chat/model usage, search requests, image jobs, video jobs, VFX jobs, voice jobs, code tasks, failures, and estimated provider cost;
- task IDs, timestamps, status, duration, provider/model identifiers, and safe error codes;
- admin actions, plan/entitlement changes, support actions, and feature-flag changes.

Do not put full private chat prompts, generated private media, payment card details, or provider secrets into general admin analytics. Use metadata and aggregate counts by default. Any exceptional support access to private content must be separately permissioned, time-limited, disclosed, and audited.

Payment activation is a separate release gate: integrate a supported payment provider, verify webhook signatures server-side, reconcile payment state on the backend, and test renewals/cancellations/refunds before accepting real payments. Do not enable live billing until the owner completes required merchant/KYC setup and explicitly approves activation.

## Current implementation status

This document records the approved product architecture. It does **not** mean that a second APK, shared production database, admin login, or live analytics backend already exists. Those require implementation, configuration, security review, and successful CI builds.

## Owner-granted free access for selected people

The owner must be able to choose specific people who can use HAYPER AI without purchasing a subscription. This is separate from the permanent owner/admin entitlement.

- In HAYPER AI STUDIO, provide an **Access Management → Grant Free Access** workflow.
- The owner can find or invite a person using their verified account identity (for example, account email or user ID); do not grant access based only on an unverified display name.
- The owner can choose the grant scope: Free-plan access, full Pro entitlement, or selected Pro features. The owner can also choose a start date, an expiry date or permanent access, and optional usage limits.
- A granted person can use the approved features without entering payment details or subscribing. Their account should show a clear label such as **Complimentary Pro** or **Owner-granted access**, not a paid subscription.
- The owner can view every grant, its recipient, scope, start/expiry, usage, status, and grant reason; edit or revoke it at any time. Revocation must take effect through server-side entitlement checks.
- Every grant, edit, extension, and revocation must require an authorized Studio admin session and be recorded in the immutable audit log with actor, recipient, timestamp, reason, previous value, and new value.
- Support one-person grants and bulk grants only with an explicit recipient review/confirmation step. Prevent duplicate or accidental grants.
- Complimentary access waives the HAYPER AI subscription charge only. It does not waive third-party provider charges, usage quotas, safety controls, or external permissions. Show limits before costly operations; do not silently incur costs.
- Store grants as a dedicated backend record (for example, `access_grants`) with recipient user ID, grantor admin ID, entitlement scope, start/end timestamps, optional quotas, status, reason, and audit references. Backend authorization must calculate effective access from the admin role, active grants, and paid subscription state.
