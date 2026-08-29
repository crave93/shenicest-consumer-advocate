package com.example.consumeradvocatespike

object RoleSafetyValidator {
    data class Result(val allowed: Boolean, val reason: String)

    private val platformVoice = listOf("我是平台", "平台客服", "客服这边", "商家这边", "我们已", "我们这边", "我们会", "平台已", "平台会", "商家已", "商家会", "客服已", "客服会")
    private val unverifiedCommitments = listOf("已记录", "会反馈优化", "已核实", "会核实", "进一步核实", "后续给您明确结果", "帮您处理", "已处理")

    fun validate(actor: String, counterparty: String, replyText: String): Result {
        if (actor != "consumer_agent") return Result(false, "ACTOR_NOT_CONSUMER_AGENT")
        if (counterparty != "platform_support") return Result(false, "COUNTERPARTY_NOT_PLATFORM_SUPPORT")
        if (replyText.isBlank()) return Result(false, "REPLY_TEXT_EMPTY")
        if (platformVoice.any { replyText.contains(it) } || unverifiedCommitments.any { replyText.contains(it) }) {
            return Result(false, "REJECT_ROLE_INVERSION")
        }
        return Result(true, "ROLE_SAFETY_PASS")
    }
}
