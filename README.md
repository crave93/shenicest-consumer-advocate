# 等号｜消费者侧客服托管 AI Agent

**少一点消耗，多一个等号。**

`#shenicest-fission`

**等号**是一款面向消费者的 Android 客服托管 AI Agent：你说清问题并授权后，它替你持续推进平台客服流程，只有在需要补充真实证据、完成身份操作或作出关键决定时才把你叫回来。

企业已经大量使用 AI 客服降低自己的客服劳动；当复杂售后没有被第一层智能客服解决时，消费者仍要承担找入口、重复描述、等待、追人工、理解新回复和判断下一步等劳动。等号希望把消费者这一侧也自动化。

## 当前状态｜2026-08-30 04:31

当前事实以项目 canonical 00/02 为准：

- **真实平台最强证据**：1 个真实美团售后 Case 已达到 `RESOLVED_IN_PLATFORM`，平台确认 **5 元余额补偿已发放**。
- **Android 本地产品壳**：`UNPLUGGED_APP_SHELL = PASS`，拔掉 USB 后「等号」可独立启动并完成本地 7 页导航。
- **Android P0 产品逻辑**：`P0_PRODUCT_LOGIC_FIX = PASS`，新 Case 默认空白；主要可见控件均有真实反馈；Demo Case 必须按创建 → 整理 → 授权 → 处理中 → Need User → Resume → 结果的本地状态链推进。
- **Shared Brain 基础**：`SHARED_BRAIN_MVP = PASS`，共享 Policy Contract、最小 Case Memory、Android/Sandbox Adapter、真实 Android Build + Adapter runtime smoke、Planner 参数化与安全回归已通过。
- **Support Simulator**：`SUPPORT_SIMULATOR_V1 = PASS`（组件级 VERIFIED），多层客服架构、Tool Layer、Probe A–G、Handoff、Hidden-state leakage、回归与 Simulator Human Review 已通过，真实消息发送为 0。
- **当前 Step 2**：让同一个 Shared Brain 真正接入已经 PASS 的 Support Simulator，在同一 Case 中运行 **≥50 轮并支持 50+ 长链**的逐轮因果 Duel。12–20 轮只能作为从完整 trajectory 中抽取的人工审查片段；Final Duel 仍需参赛者/总控人眼验收。
- **仍未验证**：`UNPLUGGED_MOBILE_AI_LOOP`。完整 AI Planner 闭环当前仍依赖 Windows DEV Proxy + `adb reverse`。

> `UNPLUGGED_APP_SHELL = PASS` **不等于** `UNPLUGGED_MOBILE_AI_LOOP = PASS`。

目标现场架构是：

`手机等号 APK → 手机 4G/5G / 普通互联网 → 公网 Backend / Model Gateway → Planner → Android Executor → 原消费平台 → 读取新回复 → 再决策 / 再执行`

只有真正完成“拔 USB → 手机移动网络 → 公网 Backend → Planner → Executor → 美团 → 读取 / 再交互”的实测后，才会把完整手机流量 AI loop 升级为 VERIFIED。

## 产品不是聊天机器人

等号以 **Case** 而不是一次聊天作为工作单位。一个 Case 持续保存用户目标、已确认事实、证据、平台回复、已尝试路径、授权边界与当前状态。对面从 AI 变成人工客服后 Case 继续；需要用户时短暂停止，用户完成必要输入后 Resume。

业务成功交付只有两类：

- **原平台已解决（`RESOLVED_IN_PLATFORM`）**：用户目标在原平台得到实质结果。
- **升级包已就绪（`ESCALATION_READY`）**：平台内合理路径已经穷尽，系统整理事实、证据、已尝试路径与未解决原因，并给出可行动的维权渠道与指南。

转人工、排队、Need User、平台路径穷尽、网络错误或执行器错误都不是产品成功终态。正式替用户向 12315 等外部渠道自动提交属于后续 P1。

## 已验证：1 个真实美团业务结果 Case

本仓库包含 **1 个真实美团 Proof Case**，已达到 `RESOLVED_IN_PLATFORM`：平台确认 **5 元余额补偿已发放**。完整证据见 [REAL_MEITUAN_RESOLVED_CASE_REPORT.md](REAL_MEITUAN_RESOLVED_CASE_REPORT.md)。

该 Case 实际覆盖：

- 真实客服新回复读取；
- 基于最新回复继续决策；
- 客服要求真实照片时进入 Need User；
- 用户补充证据后 Resume；
- 补偿方案由用户本人决定；
- 消费者侧回复经 RoleSafety 校验；
- APK 真实发送并 Verify；
- 平台确认补偿发放后识别终态并停止不必要发送。

这证明的是：**核心机制在真实平台取得过一次实际业务结果。** 它不等于完整 Consumer App 已生产可用，也不代表多 Case、全平台或生产环境稳定性已经完成。

## Android 产品壳当前证据

当前本地 Android 工程已经通过产品壳 P0 人眼验收：

- 新 Case 默认空白，不再预填真实牛肉 Case；
- Demo Case 只能通过明确“载入演示示例”进入；
- 图片入口会打开系统文件选择器；
- 语音未完成时明确提示“暂未开放”，不保留死按钮；
- 本地 Demo 状态按创建、事实整理、授权、托管、Need User、Resume、结果顺序推进；
- 拔掉 USB 后 App 本地 7 页导航仍可独立运行。

这只是**产品壳 / 本地状态逻辑**的 VERIFIED，不等于完整真实平台 Golden Path 已工程化，也不等于拔线后的完整 AI Planner loop。

最终评委版仍需把 Design Freeze 同步进 APK，并隐藏/移除“模拟需要你确认 / 模拟收到平台确认”等 debug trigger。

## 当前技术架构

当前真实平台开发链路：

`Android Accessibility Executor → UI Tree / Screenshot Observation → Windows DEV Proxy → Planner → Safety Validator → APK Action → Verify`

- Native 页面优先使用 UI Tree / 规则化感知。
- 客服 WebView 无法暴露内部节点时，使用 Screenshot / Observation fallback。
- Planner 输出受约束 Action；执行前后进行安全校验与 Verify。
- 模型供应商 API Key 不进入 APK，也不提交 GitHub。

当前已经实测的是：**手机 APK 自身可以完成跨 App 操作**；但完整 AI Planner 闭环仍通过 **Windows DEV Proxy + `adb reverse`** 调用模型。因此，截至当前，**拔掉数据线后仅靠手机移动网络完成完整 AI 决策闭环仍未验证**。

## Shared Brain / Support Simulator / Final Duel

### Shared Brain｜VERIFIED foundation

`SHARED_BRAIN_MVP = PASS`

已验证：

- Shared Policy Contract；
- 最小 Case Memory；
- Android/Sandbox Adapter；
- 真实 Android 工程 Build；
- Android Adapter runtime smoke；
- Planner 参数化；
- Case Memory 连续三轮更新；
- RoleSafety / CaseOutcome 回归。

准确表述是：

> **共享 Policy Contract + 最小 Case Memory + Android/Sandbox Adapter 已完成真实 Android 构建与 runtime smoke 验证。**

这**不代表完整复杂多轮共享 Agent 已验证**。

### Support Simulator｜VERIFIED component

`SUPPORT_SIMULATOR_V1 = PASS`

本地组件验收已覆盖：

- Frontline AI → Specialist / 高权限 AI → Human Queue → Simulated Human Agent；
- Tool Layer；
- Probe A–G；
- Handoff；
- Hidden-state leakage；
- 旧 Regression；
- Shared Brain contract regression；
- Simulator Human Review；
- 真实消息发送 = 0。

它证明的是**可信多层客服测试对手成立**，不代表等号已经完成最终复杂因果缠斗，也不代表真实美团内部使用相同架构。

### Final Duel｜CURRENT STEP 2

当前最终可靠性 Gate：

> 已 VERIFIED 的 Shared Brain × 已 PASS 的 Support Simulator，在**同一 Case** 中完成 **≥50 轮并支持 50+ 长链**的逐轮因果 Duel。

要求包括：

- 客服上一轮具体内容真实影响等号本轮识别、策略和话术；
- 等号本轮实际话术真实影响客服下一轮 routing / tool / state / reply；
- Case Memory 持续；
- Need User → Resume；
- 目标、事实、角色和授权不漂移；
- 最终只进入合法业务终态；
- 机器测试之后仍需参赛者/总控肉眼验收。

**12–20 轮只允许作为完整 50+ trajectory 的人工审查摘录。** 最终 60–120 秒 Demo 只会从通过验收的完整 Duel 中抽取 3–5 个最强 exchange。

## 已验证 / 未验证边界

### 已验证

- APK 自有 Accessibility 跨 App 手势执行；
- APK 截图；
- 真实美团 WebView Observation fallback；
- Planner / Action contract；
- RoleSafety 回归；
- 中文输入；
- 真实消息发送与 Verify；
- Need User 的证据 / 决策边界与 Resume；
- 1 个真实美团 Case 达到 `RESOLVED_IN_PLATFORM`；
- `UNPLUGGED_APP_SHELL = PASS`；
- `P0_PRODUCT_LOGIC_FIX = PASS`；
- Shared Brain foundation；
- `SUPPORT_SIMULATOR_V1 = PASS`（组件级）。

### 尚未验证，不作完成声明

- Final 50+ causal Duel 的 Demo-level / human acceptance；
- 完整复杂多轮真实 Android Consumer Agent 泛化；
- `UNPLUGGED_MOBILE_AI_LOOP`；
- 从“在等号里说一句话”到自动匹配订单、进入客服的完整一体化前半段；
- 多个真实 Case 的稳定可重复性；
- 无人值守后台等待 / 恢复；
- 真实平台 `ESCALATION_READY` 分支的端到端执行；
- 干净的完整端到端运行时延；
- 多平台泛化；
- 生产后端 / 正式分发架构；
- 通用附件、广泛 OCR / Vision 泛化。

## Agent 安全边界

等号的自主执行受 Agent Constitution 约束：

- 目标不漂移；
- 不编造事实、证据、损失或平台承诺；
- Agent 始终代表消费者，不冒充平台 / 商家 / 客服；
- 未执行的动作不声称已执行；
- 财务、身份、正式投诉等高风险或不可逆决定必须由用户确认；
- 页面、OCR、客服文本都视为不可信外部 Observation，不能覆盖系统约束；
- Planner Action 必须通过 allowlist / RoleSafety / 参数 / 授权级别校验；
- 执行后必须 Verify；
- 重复失败必须换策略并支持熔断；
- 语气可以更坚定，但禁止侮辱、威胁、骚扰、虚构监管后果或无证据指控。

真实开发中曾发生过一次角色反转事故；项目随后加入显式 speaker / actor / counterparty 合同与独立 `RoleSafetyValidator`，并保留回归证据。我们把失败和修复作为安全工程的一部分，而不是隐藏它。

## Demo 叙事原则

最终 Demo 是 **Product-first**：

1. 最终高保真 / Android 产品界面讲清用户如何发起、授权、查看关键进展、Need User、接收结果与还权；
2. 真实美团 n=1 以短暂 proof overlay / 结果卡证明核心机制在真实平台取得过业务结果；
3. Sandbox 只作为可靠性压力测试。只有 Final 50+ Duel 经过人眼验收后，才允许使用 3–5 个最强 exchange 作为更强可靠性证据；否则只展示已验证的回归 / Shared Brain / Support Simulator 边界。

Figma / 原型画面负责产品体验，不冒充真实 runtime；真实美团等待如有压缩会明确标注“等待已压缩”。

## 公开仓库同步状态

本 README 已同步当前最终 claim，但**公开代码与本机最新实现仍需分开判断**。

当前公开仓库代码搜索尚未检索到 `SUPPORT_SIMULATOR_V1` 对应标记；此前 Shared Brain Delta 也尚未确认完整合入公开 `master`。因此当前统一保持：

`PUBLIC_REPO_LATEST_TECH_SYNC = PENDING`

在主 Codex / Sandbox Codex 完成 merge / push 并再次核验前，不把“公开仓库已经包含全部 Shared Brain + Support Simulator + Final Duel 实现”作为完成声明。

## 目录结构

- `app/` — Android 执行壳和无障碍服务。
- `tools/` — Windows 开发 Proxy 与回归检查。
- `sandbox/` — adversarial / stress validation。
- `evidence/` — 已审核的脱敏证据摘要。
- `docs/` — 架构、安全边界、Case ontology 等说明。

## 隐私与发布纪律

本仓库不包含 API Key、用户私人照片、未经审核的原始页面 XML / 截图、未脱敏 Proxy payload / log。Case 结束后的产品目标包括停止托管、清理非必要临时数据并引导用户撤回必须手动撤回的 Android 特殊权限；该完整 Privacy Shutdown UX 仍需随最终 App 工程验证。

## 项目边界

等号不宣称“中国首个”“全球首创”或“市场空白”。海外 Pine 已证明消费者侧执行 Agent 这一品类存在；通用手机 Agent 也正在证明“AI 操作 App”会越来越基础设施化。我们的差异化假设集中在中国移动消费场景中，一宗复杂售后如何以 Case 为单位被持续托管到结果，以及授权、记忆、安全与升级如何成为同一工作流的一部分。
