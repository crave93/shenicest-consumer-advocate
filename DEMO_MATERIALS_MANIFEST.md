# 等号｜Demo Materials Manifest

Status: `FINAL_NARRATIVE_LOCK`

最终 Demo 采用 **Product-first** 结构：主角是「等号」这款消费者侧客服托管 AI Agent，而不是研发证据拼盘，也不是 Sandbox / Arena。

## 1｜产品体验素材｜主叙事

待 Figma gray wireframe / 高保真最终验收后补入。

这些素材负责讲清：

`用户发起 → Case 级授权 → Agent 持续推进 → 关键节点 / Need User → Resume → 结果 → 还权`

Figma / 原型只承担产品体验表达，不冒充已工程实现能力。最终视觉未 Freeze 前，不在本 manifest 中锁具体画面、色彩或角色。

## 2｜真实平台 Proof｜2–5 秒证据层

推荐使用以下已经核验的真实美团证据，证明“同一核心机制不是纯模拟”：

1. `REAL_MEITUAN_RESOLVED_CASE_REPORT.md` — narrative and evidence index.
2. `debug/ca_ux01_case_terminal.json` — final `RESOLVED_IN_PLATFORM` terminal evidence.
3. `debug/ca_ux01_role_integrity_live_regression.json` — live Role Integrity PASS.
4. `debug/ca_ux01_compensation_offer.json` — explicit Need User decision boundary.
5. `docs/ca_ux01_comp_result.xml` — final page evidence showing CNY 5 issued.
6. `docs/ca_ux01_after_controlled_send.xml` — controlled-send verification context.
7. `docs/gate5_evidence.jsonl` — redacted Planner / Executor / Verify trajectory.
8. `docs/real_send_evidence.jsonl` — real-send evidence summary.
9. `debug/ca_now.png` and `debug/current_finalish.png` — key screen captures for private/demo review.

真实 Case 的职责只有一个：**证明核心 Agent 机制确实在真实美团取得过一次业务结果。**

不得把跨越长时间开发调试、权限恢复和修复的完整过程剪成仿佛一次短时无人干预稳定运行。

## 3｜Arena / Sandbox｜可靠性证据层

Composite Adversarial Arena / Sandbox 只用于展示与证明：

- Case Memory；
- 对循环、重复索资、安抚无行动、身份不清、等待、前后矛盾等可观察行为的识别；
- 有理由的策略切换；
- Need User → Resume；
- RoleSafety / ToneSafety；
- 长链与合法终态纪律；
- deterministic replay。

任何 Arena 画面必须醒目标注：

**对抗压力测试｜基于公开可观察客服行为重构｜不代表真实平台内部机制**

Sandbox / Arena 不能冒充美团，也不能替代真实平台 multi-case stability。

## 4｜建议视频结构

1. **开头：等号产品问题与交付承诺**
   - 企业已有 AI 客服；消费者仍投入真人时间与情绪。
   - 等号：少一点消耗，多一个等号。

2. **产品主链：高保真体验**
   - 用户说清问题并授权。
   - Case 开始托管。
   - 关键状态变化 / Agent 换策略。
   - Need User 仅在真实证据、身份或关键决定出现。
   - 用户完成后 Resume。

3. **技术策略瞬间：Arena / 可运行系统**
   - 对面出现无实质进展。
   - Agent 识别并换策略。
   - 目标、事实、角色、授权不漂移。
   - 只保留 3–5 个代表性行为与 2–4 次策略切换。

4. **真实 Proof overlay**
   - 经过脱敏的真实美团片段 / 结果卡。
   - 明确文字：`同一核心机制已有 1 个真实美团 Case 获得实际业务结果。`

5. **结尾：合法产品结果**
   - 原平台已解决，或升级包已就绪。
   - 回到等号交付结果与还权。

## 5｜可选技术附录

- `debug/planner_minimal_delta_results.json`
- `debug/proxy_diagnostics.jsonl`
- `debug/failing_reply_payload_sanitized.json`
- `debug/role_inversion_incident_sanitized.json`
- `docs/TECH_SPIKE_LOG.md`
- `docs/DEV_NO_REINSTALL_MODE.md`
- `tools/restore_dev_accessibility.ps1`

## 6｜Private / do not publish by default

- `debug/real_food_photo.jpg` — user-provided food photo.
- Any raw page XML or screenshot not reviewed for personal data.
- Any proxy log or payload not confirmed sanitized.

## 7｜真实性纪律

- Packaging / Demo assembly 阶段不得再向真实美团发送新消息。
- 真实动作与真实回复不得被剪辑篡改。
- 等待时间可以压缩，但必须标注 `等待已压缩`。
- Figma 负责体验表达，不能承担技术证明。
- Arena 核心片段必须来自实际可运行系统，不用预写固定对白冒充运行。
- 当前只严谨声称：**1 个真实美团 Case 到业务结果。**
- Background Waiting / Resume、多 Case 稳定性、完整 Consumer App 黄金路径、跨平台与生产级部署仍不得说成已完成。
