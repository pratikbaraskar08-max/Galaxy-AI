# HAYPER AI — clean project

This is a clean, separate product workspace. It does not replace or modify Galaxy AI.

## Two independent applications

- `APP/`: public HAYPER AI client for normal users.
- `ADMIN/`: private HAYPER AI administration client for the owner only.

## Product scope

1. ChatGPT-style account entry, sign-in, conversation dashboard, settings, chat history and file handling.
2. AI workspace: assistant chat, web research/search, code workspace, connected cloud/Google workflows.
3. Creative studio: image generation/editing, video generation/editing, text-to-video, image-to-video and VFX.
4. Voice studio: multilingual TTS, voice library, speech generation and consent-based voice cloning.
5. User plans: Free ₹0 and Pro ₹399/month as the currently requested price; payment activation remains disabled until merchant/KYC and explicit owner approval.
6. Separate owner admin: user/account controls, feature/provider configuration, usage, moderation/safety, plan and operational dashboards. Admin access must be server-authorized, not hidden only in the UI.

## Engineering rules

- Never ship API secrets in the Android/web client. Use server-side secrets and scoped provider adapters.
- OAuth uses official provider flows; never collect a Google password inside HAYPER AI.
- Voice cloning requires explicit voice-owner consent and abuse controls.
- Label unavailable integrations as “Connect provider” or “Coming soon”; do not fake working output.
- Use least-privilege access, server-side role checks, audit logs, rate limits and data deletion/export controls.
- Each feature needs unit/integration tests and a manual device/browser test before being marked ready.
- Keep APP and ADMIN authentication surfaces separate; ADMIN has no public signup.
- Do not change repository visibility or existing Galaxy AI files as part of this project.

## Delivery gates

A feature is complete only after implementation, provider configuration, automated tests, build success and a real end-to-end test. A successful compile alone is not a release sign-off.
