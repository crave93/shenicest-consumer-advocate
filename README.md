# 等号｜消费者侧客服托管 AI Agent

**少一点消耗，多一个等号。**

`#shenicest-fission`

**等号**是一款面向消费者的 Android 客服托管 AI Agent：你说清问题并授权后，它替你持续推进平台客服流程，只有在需要补充真实证据、完成身份操作或作出关键决定时才把你叫回来。

企业已经大量使用 AI 客服降低自己的客服劳动；当复杂售后没有被第一层智能客服解决时，消费者仍要承担找入口、重复描述、等待、追人工、理解新回复和判断下一步等劳动。等号希望把消费者这一侧也自动化。

## 产品不是聊天机器人

等号以 **Case** 而不是一次聊天作为工作单位。一个 Case 持续保存用户目标、已确认事实、证据、平台回复、已尝试路径、授权边界与当前状态。对面从 AI 变成人工客服后 Case 继续；需要用户时短暂停止，用户完成必要输入后继续推进。

业务成功交付只有两类：

- **原平台已解决（`RESOLVED_IN_PLATFORM`）**：用户目标在原平台得到实质结果。
- **升级包已就绪（`ESCALATION_READY`）**：平台内合理路径已经穷尽，系统整理事实、证据、已尝试路径与未解决原因，并给出可行动的维权渠道与指南。

转人工、排队、Need User、平台路径穷尽、网络错误或执行器错误都不是产品成功终态。正式替用户向 12315 等外部渠道自动提交属于后续 P1。

## 已验证：1 个真实美团业务结果 Case

本仓库包含 **1 个真实美团 Proof Case**，已达到 `RESOLVED_IN_PLATFORM`：平台确认 **5 元余额补偿已发放**。完整证据见 [REAL_MEITUAN_RESOLVED_CASE_REPORT.md](REAL_MEITUAN_RESOLVED_CASE_REPORT.md)。

该 Case 实际覆盖了：

- 真实客服新回复读取；
- 基于最新回复继续决策；
- 客服要求真实照片时进入 Need User；
- 用户补充证据后 Resume；
- 补偿方案由用户本人决定；
- 消费者侧回复经 RoleSafety 校验；
- APK 真实发送并 Verify；
- 平台确认补偿发放后识别终态并停止不必要发送。

这证明的是：**核心机制在真实平台取得过一次实际业务结果。** 它不等于完整 Consumer App 已生产可用，也不代表多 Case、全平台或生产环境稳定性已经完成。

## 当前技术架构

`Android Accessibility Executor → UI Tree / Screenshot Observation → Windows DEV Proxy → Planner → Safety Validator → APK Action → Verify`

- Native 页面优先使用 UI Tree / 规则化感知。
- 客服 WebView 无法暴露内部节点时，使用 Screenshot / Observation fallback。
- Planner 输出受约束 Action；执行前后进行安全校验与 Verify。
- 模型供应商 API Key 不进入 APK，也不提交 GitHub。

本次黑客松开发/演示仍使用 **Windows DEV Proxy + `adb reverse` + 真实 Android 手机**。这只是开发基础设施，不是正式生产架构；普通用户的目标体验不要求连接电脑、USB 或自行配置模型 Key。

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
- 1 个真实美团 Case 达到 `RESOLVED_IN_PLATFORM`。

### 尚未验证，不作完成声明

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

## Sandbox / Composite Adversarial Arena

`sandbox/` 是独立的对抗与可靠性测试环境，用公开可观察客服行为重构循环回复、重复索资、身份不清、长等待、安抚无行动、证据请求、前后口径冲突与快速正常解决等条件，用于测试：

- Case Memory；
- 策略切换；
- Need User → Resume；
- Role / Tone Safety；
- 长链与终态纪律；
- deterministic replay。

**Sandbox / Arena 不是真实美团，也不代表真实平台内部机制，更不能替代 real-platform multi-case stability。**

## Demo 叙事原则

最终 Demo 是 **Product-first**：

1. 等号的高保真产品体验负责讲清用户如何发起、授权、查看关键进展、Need User、接收结果与还权；
2. 真实美团 Case 以短暂 proof overlay / 结果卡证明核心机制在真实平台取得过业务结果；
3. Arena / Sandbox 只作为策略、安全与长链可靠性的压力测试证据。

Figma 灰模 / 高保真仍在最终收口，因此仓库不会把尚未验收的视觉稿或 Target UX 冒充当前工程能力。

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
