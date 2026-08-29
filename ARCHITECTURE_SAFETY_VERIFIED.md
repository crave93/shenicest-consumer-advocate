# Architecture, Safety, and Verification Boundary

## Architecture

`Android APK Accessibility Executor → screenshot/ObservationBuilder → Windows DEV Proxy → structured Planner result → RoleSafetyValidator → APK action → Verify`

The Windows Proxy is a local development relay. `adb reverse tcp:8765 tcp:8765` is a development transport convenience and is not a production architecture or security claim.

## Safety invariants

- Every observed message carries an explicit speaker classification; uncertain attribution is `unknown` and blocks sending.
- Planner contract requires `actor=consumer_agent`, `counterparty=platform_support`, and a consumer-side `reply_text`.
- RoleSafety independently rejects platform/merchant voice, unperformed commitments, fabricated evidence, and unsupported internal promises.
- Financial, legal, complaint, identity, and other irreversible actions require explicit user confirmation.
- Case terminals are limited to `RESOLVED_IN_PLATFORM`, `ESCALATION_READY`, and `USER_CANCELLED`; Need User, human states, waiting, and path exhaustion are not business terminals.

## Verified

The evidence package proves the listed Android Executor primitives and one real Meituan Case ending in `RESOLVED_IN_PLATFORM`, with real send/Verify and platform confirmation of CNY 5 compensation issuance.

## Unverified / not claimed

Production deployment, background waiting/resume, general-purpose OCR/Vision, arbitrary apps/platforms, cloud phones, AVD, Web automation, and unattended high-risk decisions remain unverified and are outside this release staging package.

