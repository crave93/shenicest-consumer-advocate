# SheNicest 消费者权益助手

`#shenicest-fission`

SheNicest 是面向消费者的 Android 客服协助 Agent：读取真实客服对话，规划消费者侧下一步动作，执行角色安全校验，再由 Android 无障碍执行器完成操作并验证结果。

## 发布状态

本仓库包含 1 个真实美团 Proof Case，已达到真实业务结果 `RESOLVED_IN_PLATFORM`：美团确认 5 元余额补偿已发放。完整 Case 证据见 [REAL_MEITUAN_RESOLVED_CASE_REPORT.md](REAL_MEITUAN_RESOLVED_CASE_REPORT.md)。

这不代表完整 Consumer App 黄金路径已经全部工程化；当前仍是黑客松开发/演示版本，生产级后台运行、全平台支持和生产部署尚未完成验证。

本目录仅用于 GitHub 发布整理，不包含 API Key、用户私人照片、原始页面 XML、未经审核截图或未脱敏 Proxy payload/log。

## 目录结构

- `app/` — Android 执行壳和无障碍服务。
- `tools/` — Windows 开发 Proxy 与回归检查。
- `sandbox/` — 冻结的 Phase 1/Phase 2 多场景与长链压力测试。
- `evidence/` — 仅包含已审核的脱敏摘要。
- `docs/` — 安全边界和 Case ontology 说明。

## 开发/演示基础设施边界

本次演示使用 **Windows Proxy + `adb reverse` + 真实 Android 手机**。它只是黑客松开发/演示基础设施，不是正式产品架构。ADB 仅用于开发部署、状态检查和证据采集；真实动作由 APK 无障碍执行器完成。本仓库不声称已实现后台运行、云部署或生产级服务接入。

## 已验证 / 未验证能力

当前证据已验证：APK 自有手势执行、APK 截图、真实美团 WebView Observation fallback、消费者侧 Planner contract、RoleSafety 回归、中文输入、真实消息发送与 Verify、Need User 证据/决策边界，以及 1 个真实美团 Case 走到 `RESOLVED_IN_PLATFORM`。

尚未验证：生产后端部署、无人值守后台等待/恢复、全平台支持、通用附件系统、云手机/AVD/Web automation、广泛 OCR/Vision 泛化，以及生产级速度。Sandbox PASS 不等于真实平台验收；完整 Consumer App 黄金路径也尚未全部工程化。

## 安全

Agent 不得冒充美团、商家或客服，不得声称未执行的平台动作，不得编造证据或损失，也不得在没有用户明确授权时作出财务、法律或身份相关决定。详见 `docs/OUTCOME_ONTOLOGY_LOCK.md` 和 `evidence/role_inversion_regression.json`。

## Sandbox 说明

Sandbox 是用于状态记忆、对抗场景、Need User 恢复和升级纪律的合成开发工具，覆盖多场景和长链压力测试，不冒充真实美团。详见 `sandbox/SANDBOX_EVIDENCE_SUMMARY.md`；其中 trajectory 不是真实平台证据。
