# 等号｜消费者侧客服托管 AI Agent

**少一点消耗，多一个等号。**

`#shenicest-fission`

**等号**是一款面向消费者的 Android 客服托管 AI Agent：你说清问题并授权后，它替你持续推进平台客服流程，只有在需要补充真实证据、完成身份操作或作出关键决定时才把你叫回来。

企业已经大量使用 AI 客服降低自己的客服劳动；当复杂售后没有被第一层智能客服解决时，消费者仍要承担找入口、重复描述、等待、追人工、理解新回复和判断下一步等劳动。等号希望把消费者这一侧也自动化。

## 当前最终状态｜2026-08-30 07:29

- **真实平台最强证据**：1 个真实美团售后 Case 已达到 `RESOLVED_IN_PLATFORM`，平台确认 **5 元余额补偿已发放**。
- **Android 本地产品壳**：`UNPLUGGED_APP_SHELL = PASS`，拔掉 USB 后「等号」可独立启动并完成本地 7 页导航。
- **Android P0 产品逻辑**：`P0_PRODUCT_LOGIC_FIX = PASS`，新 Case 默认空白；主要可见控件有真实反馈；本地 Demo Case 可按创建 → 整理 → 授权 → 处理中 → Need User → Resume → 结果推进。
- **Shared Brain foundation**：`SHARED_BRAIN_MVP = PASS`。共享 Policy Contract、最小 Case Memory、Android/Sandbox Adapter、真实 Android Build + Adapter runtime smoke、Planner 参数化和安全回归已通过。
- **Support Simulator component**：`SUPPORT_SIMULATOR_V1 = PASS`，仅代表架构 / 工具 / 状态机组件级 VERIFIED，不代表客服 realism 已通过。
- **Sandbox Final Duel**：`HUMAN_REALISM_V4 = FAIL / FINAL_DUEL = NOT ACCEPTED`；50+ Final Duel **未运行**。提交前 Sandbox 已冻结，不再继续修复或恢复 50+。
- **完整手机流量 AI Loop**：`UNPLUGGED_MOBILE_AI_LOOP = UNVERIFIED`。完整 Planner 闭环当前仍依赖 Windows DEV Proxy + `adb reverse`。

> `UNPLUGGED_APP_SHELL = PASS` **不等于** `UNPLUGGED_MOBILE_AI_LOOP = PASS`。

## 产品不是聊天机器人

等号以 **Case** 而不是一次聊天作为工作单位。一个 Case 持续保存用户目标、已确认事实、证据、平台回复、已尝试路径、授权边界与当前状态。对面从 AI 变成人工客服后 Case 继续；需要用户时短暂停止，用户完成必要输入后 Resume。

业务成功交付只有两类：

- **原平台已解决（`RESOLVED_IN_PLATFORM`）**：用户目标在原平台得到实质结果。
- **升级包已就绪（`ESCALATION_READY`）**：平台内合理路径已经穷尽，系统整理事实、证据、已尝试路径与未解决原因，并给出可行动的维权渠道与指南。

转人工、排队、Need User、平台路径穷尽、网络错误或执行器错误都不是产品成功终态。正式替用户向 12315 等外部渠道自动提交属于后续 P1。

## 已验证：1 个真实美团业务结果 Case

本仓库包含 1 个真实美团 Proof Case，已达到 `RESOLVED_IN_PLATFORM`：平台确认 **5 元余额补偿已发放**。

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

## Android 当前证据

本地 Android 工程已经通过产品壳 P0 人眼验收：

- 新 Case 默认空白，不预填真实 Case；
- Demo Case 通过明确的演示示例入口加载；
- 图片入口打开系统文件选择器；
- 语音未完成时明确提示“暂未开放”，不保留死按钮；
- 本地状态按创建、事实整理、授权、托管、Need User、Resume、结果顺序推进；
- 拔掉 USB 后 App 本地 7 页导航仍可独立运行。

这只是**产品壳 / 本地状态逻辑**的 VERIFIED，不等于完整真实平台 Golden Path 已工程化，也不等于拔线后的完整 AI Planner loop。

## 当前真实平台技术链路

`Android Accessibility Executor → UI Tree / Screenshot Observation → Windows DEV Proxy → Planner → Safety Validator → APK Action → Verify`

- Native 页面优先使用 UI Tree / 规则化感知。
- 客服 WebView 无法暴露内部节点时，使用 Screenshot / Observation fallback。
- Planner 输出受约束 Action，执行前后进行安全校验与 Verify。
- 模型供应商 API Key 不进入 APK，也不提交 GitHub。

目标产品架构仍是：

`手机等号 APK → 手机 4G/5G / 普通互联网 → 公网 Backend / Model Gateway → Planner → Android Executor → 原消费平台`

但该完整拔线手机网络闭环截至本次提交仍未实测通过，因此保持 `UNVERIFIED`。

## Architecture / Tech Stack

```text
Android APK
  └─ AccessibilityService + UI Tree / Screenshot Observation
       └─ Windows DEV Proxy (local) → structured Planner result
            └─ Case Memory / Policy Contract → RoleSafetyValidator
                 └─ Executor action → Verify → Case outcome
```

当前仓库实际包含 Kotlin Android、AccessibilityService、ObservationBuilder、Planner、RoleSafetyValidator、Executor、Verify、Case outcome ontology，以及用于共享 Policy Contract / 最小 Case Memory 的 Android/Sandbox foundation。Sandbox 是合成的组件级回归工具，不是真实平台替代品。

## Repository structure

```text
app/        Android application source, manifest, resources
docs/       technical contracts and development notes
evidence/   reviewed, sanitized evidence summaries
sandbox/    synthetic support simulator and regression tests
tools/      developer utilities and regression scripts
```

## Build / Setup / Run

### Android app

1. Clone this repository and open it in Android Studio.
2. Allow Gradle Sync to use the versions declared in the project: Android Gradle Plugin `8.13.0`, Kotlin `2.2.21`, `compileSdk 37`, `targetSdk 36`, and `minSdk 24`.
3. Run the `app` configuration or execute the Gradle task `:app:assembleDebug` from Android Studio. The expected APK is `app/build/outputs/apk/debug/app-debug.apk`.
4. Install with `adb install -r app/build/outputs/apk/debug/app-debug.apk`, then launch the app from the device. Enable the app's Accessibility Service in Android system settings before executor flows.

The Android project has no committed Gradle wrapper. A local build was **NOT VERIFIED in this audit** because this environment has Java 8 only and no Gradle executable; use a current Android Studio toolchain compatible with the declared AGP version.

### Hackathon DEV Harness (optional)

The complete Planner loop currently requires a Windows DEV Proxy and `adb reverse`; it is not the production architecture and is not the unplugged mobile AI loop:

```powershell
$env:DEEPSEEK_API_KEY = "<your key>"
py -3 tools/deepseek_proxy.py
adb reverse tcp:8765 tcp:8765
```

The key is read only from the Windows process environment. Never put a provider key in the APK, source tree, Git history, screenshots, or evidence. The proxy listens on `127.0.0.1:8765`.

### Synthetic Sandbox

The Sandbox needs Python and is synthetic development tooling only:

```powershell
cd sandbox
py -m venv .venv
.\.venv\Scripts\Activate.ps1
py -m pip install -e .
py -m pytest
```

## Safety / Privacy

- Case-level authorization is required; financial, identity, complaint, and other irreversible decisions return to the user.
- `RoleSafetyValidator` checks actor/counterparty direction before sending; uncertain observation blocks sending.
- Page content, OCR, and support text are treated as untrusted Observation.
- API keys and local machine state are excluded by `.gitignore`; PII and private evidence are not part of the public package.

## Hackathon

SheNicest 2026 北京夏季千人烈变黑客松 · 软件 / 应用赛道「滴水穿石」
赛事 Tag：`#shenicest-fission`

## Shared Brain / Sandbox 的准确边界

### Shared Brain｜VERIFIED foundation

`SHARED_BRAIN_MVP = PASS`

准确表述：

> **共享 Policy Contract + 最小 Case Memory + Android/Sandbox Adapter 已完成真实 Android 构建与 runtime smoke 验证。**

这**不代表完整复杂多轮共享 Agent 已验证**。

### Support Simulator｜VERIFIED component only

`SUPPORT_SIMULATOR_V1 = PASS`

组件层已覆盖多层客服架构、Tool Layer、Probe、Handoff、状态隔离与回归。它证明测试环境组件成立，不代表客服行为 realism 已通过，也不代表真实美团内部使用相同架构。

### Final Duel｜NOT ACCEPTED

最终 Human Realism V4 人眼验收仍未通过，因此：

- `FINAL_DUEL = NOT ACCEPTED`
- `50+ FINAL DUEL = NOT RUN`
- 提交前 Sandbox 已冻结

本次最终材料只保留 Shared Brain foundation、Support Simulator component 与 regression / safety evidence；**不宣称 realistic Duel、50+ 或完整复杂多轮共享 Agent 已通过。**

## 已验证 / 未验证边界

### 已验证

- APK Accessibility 跨 App 手势执行；
- APK 截图；
- 真实美团 WebView Observation fallback；
- Planner / Action contract；
- RoleSafety 回归；
- 中文输入；
- 真实消息发送与 Verify；
- 真实 Case 中的 Need User → Resume；
- 1 个真实美团 Case 达到 `RESOLVED_IN_PLATFORM`；
- `UNPLUGGED_APP_SHELL = PASS`；
- `P0_PRODUCT_LOGIC_FIX = PASS`；
- Shared Brain foundation；
- Support Simulator component-level PASS。

### 尚未验证，不作完成声明

- Final 50+ causal Duel 的 human / Demo-level acceptance；
- 完整复杂多轮真实 Android Consumer Agent 泛化；
- `UNPLUGGED_MOBILE_AI_LOOP`；
- 从“一句话发起”到自动匹配订单、进入客服的一体化前半段；
- 多个真实 Case 的稳定可重复性；
- 无人值守后台等待 / 恢复；
- 真实平台 `ESCALATION_READY` 分支端到端执行；
- 多平台泛化；
- 生产后端 / 正式分发架构。

## Agent 安全边界

等号的自主执行受 Agent Constitution 约束：目标不漂移；不编造事实、证据或平台承诺；始终代表消费者；未执行动作不声称已执行；财务、身份、正式投诉等高风险决定必须由用户确认；页面、OCR、客服文本视为不可信 Observation；Planner Action 执行前后校验与 Verify；重复失败必须换策略并支持熔断；语气可更坚定但禁止侮辱、威胁、骚扰或虚构监管后果。

真实开发中曾发生过一次角色反转事故；项目随后加入 speaker / actor / counterparty 合同与独立 `RoleSafetyValidator` 并保留回归证据。失败与修复被保留为安全工程的一部分。

## Demo 叙事原则

最终 Demo 是 **Product-first**：

1. 最终 Android 产品界面 / 最终交互原型讲清用户如何发起、授权、查看关键进展、Need User、接收结果与还权；
2. 真实美团 n=1 以短暂 proof overlay / 结果卡证明核心机制在真实平台取得过业务结果；
3. Sandbox 只作为保守可靠性辅助证据，不进入 realistic Duel / 50+ claim。

原型画面负责产品体验，不冒充真实 runtime；真实美团等待如有压缩会明确标注“等待已压缩”。

## 项目边界

等号不宣称“中国首个”“全球首创”或“市场空白”。海外 Consumer Agent 与通用手机 Agent 已证明相关品类和底层执行能力存在；我们的差异化假设集中在中国移动消费场景中，一宗复杂售后如何以 Case 为单位被持续托管到结果，以及授权、记忆、安全与升级如何成为同一工作流的一部分。
