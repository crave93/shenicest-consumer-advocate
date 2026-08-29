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

当前已经实测的是：**手机 APK 自身可以完成跨 App 操作**；但完整 AI Planner 闭环仍通过 **Windows DEV Proxy + `adb reverse`** 调用模型。因此，截至当前提交前状态，**拔掉数据线后仅靠手机移动网络完成完整 AI 决策闭环仍未验证**。目标产品架构是 `Android App → 公网 Backend/Model Gateway → 模型供应商`，届时手机可直接走移动网络/普通互联网，不依赖电脑、USB、ADB 或用户自行配置模型 Key；只有迁移并实测成功后才会把该能力标为已实现。

新增已验证的共享脑基础：`SHARED_BRAIN_MVP = PASS`。共享 Policy Contract、最小 Case Memory、Android/Sandbox Adapter、Android 真实工程 Build 与 Android Adapter runtime smoke 均已通过，同时 Planner 参数化、Case Memory 三轮更新与 RoleSafety/CaseOutcome 回归 PASS，真实消息发送为 0。**这个 PASS 只证明共享合同、最小记忆和适配层已真实构建与运行验证，不代表完整复杂多轮共享 Agent 已验证。**

**代码同步状态：**上述 Shared Brain Delta 当前是在本机真实 Android 工程中完成并验证；截至本 README 更新时，公开 `master` 尚未包含全部对应实现，因此 `PUBLIC_REPO_SHARED_BRAIN_SYNC = PENDING`。提交前会以最终合并/push后的公开代码再次核验；在此之前，不把“公开仓库已包含共享脑实现”作为完成声明。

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
- 本机真实 Android 工程中的共享 Policy Contract + 最小 Case Memory + Android/Sandbox Adapter Build / runtime smoke。

### 尚未验证，不作完成声明

- 完整复杂多轮共享 Consumer Agent / realistic Duel；
- 公开 `master` 已完整同步本轮 Shared Brain Delta；
- 拔掉数据线后仅靠手机网络完成完整 AI Planner 决策闭环；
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

## Sandbox / 对抗测试的当前证据边界

公开仓库中的 `sandbox/` 当前应理解为 **regression / stress harness**，而不是“真实美团模拟器”或已经验收通过的双 Agent 缠斗产品。

当前可严谨声称的 Phase 1/2 结果包括：

- 受控状态机与长链运行；
- trajectory / deterministic replay；
- Need User → Resume；
- 路径穷尽 → 升级包；
- 合法终态纪律；
- 部分 Role / Safety 回归不变量。

这些结果证明的是**受控工程回归能力**，不能直接证明真实 Android Planner 已经能够处理所有复杂难缠客服。后续本地曾尝试构建更拟真的 Composite / Realistic Duel Arena，但人眼验收发现早期版本仍存在模板循环、双方逐轮因果耦合不足、Consumer 口吻过于 AI 化等问题，因此这些版本不作为最终已验证成果。

当前已经补齐的是“同一个脑子的共享基础”：Sandbox 与真实 Android 已通过同一 Policy Contract、最小 Case Memory 语义和 Adapter 接口对齐，并在本机真实 Android 工程中完成 Build + Adapter runtime smoke。这解决了此前“两套完全不同 Consumer 脑子”的架构分叉风险，但**尚未证明完整复杂多轮策略本身已经共享并通过真实因果对抗**。

更强的 Sandbox 证据只有在同时满足以下条件后才成立：

1. 对面是有状态、多层、可 handoff 的 Support Simulator，而不是固定关卡或关键词模板；
2. 等号每轮确实根据上一轮具体客服回复选择下一策略与真实消费者口吻的话术；
3. 最终 Duel **实际调用当前已经 VERIFIED 的共享 Policy Contract + 最小 Case Memory / Adapter 基础**，而不是另造 Sandbox 专用 Consumer 实现；
4. 通过自动测试后还要通过参赛者的人眼因果审查。

**Sandbox / Arena 不是真实美团，也不代表真实平台内部机制，更不能替代 real-platform multi-case stability。**

## Demo 叙事原则

最终 Demo 是 **Product-first**：

1. 等号的高保真产品体验负责讲清用户如何发起、授权、查看关键进展、Need User、接收结果与还权；
2. 真实美团 Case 以短暂 proof overlay / 结果卡证明核心机制在真实平台取得过业务结果；
3. Sandbox 只有在更拟真的 Duel 版本通过“多层客服模拟 + 实际调用共享脑基础 + 逐轮因果耦合 + 人眼验收”后，才作为策略可靠性证据进入主 Demo；若未通过，则只用作工程回归/压力测试附录，不包装成复杂客服对抗已完成。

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
