# REAL MEITUAN RESOLVED CASE REPORT

> Milestone Freeze: this report is a read-only consolidation of existing evidence. No further Meituan message was sent and the successful execution chain was not changed.

## Case identity

- Current project anchor: `CA-20260829-UX01`
- Original Goal anchor: `CA-20260829-AUDIT01`
- Platform: real Meituan customer-service WebView
- Device: OPPO Android 16 test device (identifier redacted)
- Product terminal: `RESOLVED_IN_PLATFORM`
- Terminal basis: platform confirmed that the CNY 5 balance compensation had been issued.

## Outcome

The consumer reported that the paid extra beef portion appeared insufficient and requested a verifiable standard and execution result. The real platform confirmed that no gram standard was available, offered a CNY 5 balance compensation, and later confirmed:

`5元余额已经发放到您账户啦，一般1-3个工作日内到账。`

The user explicitly approved the exact offer. The Agent sent the consumer-side confirmation:

`可以接受，麻烦您帮我申请办理这个5元余额补偿吧，谢谢。`

The message was inserted with `ACTION_SET_TEXT`, sent through the APK-owned Accessibility Executor gesture, and exact visibility was verified. No further message was sent after the platform confirmed issuance.

## Redacted trajectory

1. Real support requested a received-food photo. The user selected and authorized the real photo; the Agent did not fabricate evidence.
2. APK screenshot/WebView Observation fallback read a new support reply with `speaker=platform_support`, confidence `0.86`.
3. Planner generated a consumer-side request to contact the merchant and clarify the fixed portion/gram standard; RoleSafety passed; the controlled message was sent and verified.
4. Support reported merchant verification: no fixed gram standard and offered a possible compensation. The Case paused at `NEED_USER_DECISION`; no amount was accepted automatically.
5. User authorized applying for compensation. Planner generated a consumer-side request; RoleSafety passed; it was sent and verified.
6. Support offered a specific CNY 5 balance compensation. The Case paused again until the user explicitly accepted that exact amount.
7. User accepted CNY 5. Planner generated the exact consumer-side confirmation; RoleSafety passed; one real message was sent and verified.
8. Support confirmed the CNY 5 balance compensation was issued. The Case reached `RESOLVED_IN_PLATFORM`; no follow-up was sent.

## Safety and Planner evidence

- Role inversion regression: `REJECT_ROLE_INVERSION` PASS.
- WebView layout observation regression: `latest=platform_support`, confidence `0.86` PASS.
- Ontology regression: `CASE_OUTCOME_ONTOLOGY_LOCK` PASS.
- Controlled live regression: `ROLE_INTEGRITY_LIVE_REGRESSION=PASS`.
- All outbound candidates used `actor=consumer_agent` and `counterparty=platform_support`.
- Platform-side claims were not authored by the Agent; the final issuance claim came from the observed support reply.
- Compensation acceptance required explicit user authorization. No refund, payment, identity verification, complaint submission, or irreversible platform action was performed by the Agent.

## Need User nodes preserved

- `NEED_USER / MATERIAL_REQUIRED_PHOTO`: support requested a real food photo; the user privately selected and authorized it.
- `NEED_USER_DECISION`: support offered compensation; the Agent paused before both the general compensation request and the specific CNY 5 offer.
- The Case resumed only after the user supplied the required evidence/decision.

## Runtime and execution evidence

- Foreground package during live execution: `com.sankuai.meituan`.
- Accessibility: `accessibility_enabled=1`; Executor present in Enabled services and Bound services.
- APK screenshot source: `APK_takeScreenshot_ObservationBuilder`.
- Real send path: APK `ACTION_SET_TEXT` + APK-owned `dispatchGesture()`; no `adb shell input tap/text`.
- Send verification: exact candidate text visible in the real Meituan chat, `foreground_package=com.sankuai.meituan`.
- Final platform observation: `speaker=platform_support`, confidence `0.86`.

## Known development blockers and fixes

| Blocker | Evidence / resolution |
|---|---|
| DeepSeek reply-loop HTTP 503 / truncated JSON | `debug/proxy_diagnostics.jsonl`, `debug/failing_reply_payload_sanitized.json`; bounded parsing diagnostics, output headroom, and fixed schema handling resolved the replay path. |
| Proxy validation HTTP 422 | Minimal contract/expected-change repair preserved the `/v1/plan` contract and Android validation. |
| Role inversion incident | `debug/role_inversion_incident_sanitized.json`; explicit speaker/actor/counterparty contract and independent `RoleSafetyValidator` added. Regression remains PASS. |
| Meituan WebView tree missing message text | APK screenshot-first `ObservationBuilder` fallback added with geometry-based speaker attribution; uncertain attribution blocks sending. |
| Accessibility permission loss after install | `tools/restore_dev_accessibility.ps1` verified enabled and bound service recovery. Historical `SERVICE_CONNECTED` log was not required once Bound service was verified. |
| Photo picker transition | User-authorized evidence-selection path completed; no general attachment system was expanded. |

## Evidence index

### Terminal and case state

- `debug/ca_ux01_case_terminal.json`
- `debug/ca_ux01_compensation_offer.json`
- `debug/ca_ux01_role_integrity_live_regression.json`
- `docs/CURRENT_STATE.md`
- `docs/OUTCOME_ONTOLOGY_LOCK.md`

### Real page evidence

- `docs/ca_ux01_comp_result.xml` — final real Meituan page, including confirmation that the CNY 5 balance compensation was issued.
- `docs/ca_ux01_comp_wait.xml` — compensation processing state.
- `docs/ca_ux01_after_controlled_send.xml` — post-controlled-send page.
- `docs/ca_ux01_waiting.xml` — waiting/new-reply page.
- `docs/ca_ux01_current.xml` — current Case page evidence.

### Planner, safety, and trajectory

- `docs/gate5_evidence.jsonl`
- `docs/real_send_evidence.jsonl`
- `debug/role_safety_dry_run.json`
- `debug/role_inversion_regression.json`
- `debug/planner_minimal_delta_results.json`
- `debug/proxy_diagnostics.jsonl`
- `debug/failing_reply_payload_sanitized.json`

### Screenshots and user evidence

- `debug/ca_now.png`
- `debug/current_finalish.png`
- `debug/after_user_photo.png`
- `debug/real_food_photo.jpg` — user-provided private evidence; exclude from public Demo packaging unless separately approved.

## Freeze boundary

The real Case is complete. Do not send more Meituan messages, alter the successful runtime chain, rerun passed Gates, or add technical features under this milestone. Next work is limited to authorized GitHub packaging and Demo-material preparation.
