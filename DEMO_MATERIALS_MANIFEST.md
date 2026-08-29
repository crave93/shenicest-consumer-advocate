# Demo Materials Manifest — Real Meituan Resolved Case

Status: `MILESTONE_FREEZE`

## Recommended Demo set

1. `REAL_MEITUAN_RESOLVED_CASE_REPORT.md` — narrative and evidence index.
2. `debug/ca_ux01_case_terminal.json` — final `RESOLVED_IN_PLATFORM` terminal evidence.
3. `debug/ca_ux01_role_integrity_live_regression.json` — live Role Integrity PASS.
4. `debug/ca_ux01_compensation_offer.json` — explicit Need User decision boundary.
5. `docs/ca_ux01_comp_result.xml` — final page evidence showing CNY 5 issued.
6. `docs/ca_ux01_after_controlled_send.xml` — controlled-send verification context.
7. `docs/gate5_evidence.jsonl` — redacted Planner/Executor/Verify trajectory.
8. `docs/real_send_evidence.jsonl` — real-send evidence summary.
9. `debug/ca_now.png` and `debug/current_finalish.png` — key screen captures for private/demo review.

## Optional technical appendix

- `debug/planner_minimal_delta_results.json`
- `debug/proxy_diagnostics.jsonl`
- `debug/failing_reply_payload_sanitized.json`
- `debug/role_inversion_incident_sanitized.json`
- `docs/TECH_SPIKE_LOG.md`
- `docs/DEV_NO_REINSTALL_MODE.md`
- `tools/restore_dev_accessibility.ps1`

## Private / do not publish by default

- `debug/real_food_photo.jpg` — user-provided food photo.
- Any raw page XML or screenshot not reviewed for personal data.
- Any proxy log or payload not confirmed sanitized.

## Suggested Demo sequence

`real support request → user-authorized photo evidence → screenshot/WebView Observation → consumer-side Planner reply → RoleSafety PASS → APK send/Verify → platform merchant verification → explicit compensation decision → APK send/Verify → platform confirms CNY 5 issued → RESOLVED_IN_PLATFORM`

No message should be sent during packaging or Demo assembly. If waiting time is compressed in a video, label it `time compressed / 等待已压缩`.

