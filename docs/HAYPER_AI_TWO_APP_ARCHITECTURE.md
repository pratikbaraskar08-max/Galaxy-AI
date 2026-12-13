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

## Current implementation status

This document records the approved product architecture. It does **not** mean that a second APK, shared production database, admin login, or live analytics backend already exists. Those require implementation, configuration, security review, and successful CI builds.