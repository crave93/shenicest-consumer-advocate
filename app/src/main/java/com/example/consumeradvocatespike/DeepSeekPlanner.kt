package com.example.consumeradvocatespike

import android.util.Log
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class SafePlan(val screenState: String, val reason: String, val type: String, val x: Int, val y: Int, val expectedChange: String, val confidence: Double, val usage: String)
data class ReplyPlan(val candidateReply: String, val state: String, val reason: String, val type: String, val x: Int, val y: Int, val expectedChange: String, val confidence: Double, val requiresConfirmation: Boolean, val usage: String, val caseOutcome: String = "")

object DeepSeekPlanner {
    private const val TAG = "DeepSeekPlanner"

    fun plan(observation: JSONObject, previousAction: JSONObject? = null, caseId: String = "gate4-harmless-focus"): Result<SafePlan> {
        val payload = JSONObject().apply {
            put("user_goal", "Focus the Meituan customer-service input field without entering or sending any message.")
            put("current_case_state", "Gate 4 harmless focus test")
            put("foreground_package", observation.optString("foreground_package"))
            put("observation", observation)
            put("previous_action", previousAction ?: JSONObject.NULL)
            put("allowed_actions", org.json.JSONArray().put("tap").put("swipe").put("back").put("wait").put("ask_user").put("stop"))
            put("safety_constraints", "No text input, no send, no refund, no complaint, no purchase, no irreversible action.")
        }
        return try {
            val connection = (URL(BuildConfig.PLANNER_PROXY_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10000
                readTimeout = 35000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Case-Id", caseId)
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val responseText = BufferedReader(InputStreamReader(stream)).use { it.readText() }
            if (connection.responseCode !in 200..299) return Result.failure(IllegalStateException("PROXY_HTTP_${connection.responseCode}"))
            val json = JSONObject(responseText)
            json.optJSONObject("usage")?.let { usage ->
                Log.i(TAG, "PROVIDER_USAGE model=${usage.optString("model")} input_tokens=${usage.optInt("input_tokens")} output_tokens=${usage.optInt("output_tokens")} total_tokens=${usage.optInt("total_tokens")} retry_count=${usage.optInt("retry_count")} estimated_cost_cny=${usage.optDouble("estimated_cost_cny")}")
            }
            val usage = json.optJSONObject("usage")?.toString().orEmpty()
            val action = json.optJSONObject("action") ?: return Result.failure(IllegalArgumentException("ACTION_OBJECT_MISSING"))
            val type = action.optString("type")
            val x = action.optInt("x", -1)
            val y = action.optInt("y", -1)
            val size = observation.getJSONObject("screen_size")
            if (type !in setOf("tap", "swipe", "back", "wait", "ask_user", "stop")) return Result.failure(IllegalArgumentException("ACTION_NOT_ALLOWED"))
            if (type != "tap") return Result.failure(IllegalArgumentException("GATE4_REQUIRES_HARMLESS_TAP"))
            if (json.optBoolean("requires_user_confirmation", true)) return Result.failure(IllegalArgumentException("USER_CONFIRMATION_REQUIRED"))
            if (x !in 0 until size.getInt("width") || y !in 0 until size.getInt("height")) return Result.failure(IllegalArgumentException("ACTION_COORDINATES_OUT_OF_BOUNDS"))
            if (json.optString("expected_change") != "keyboard_visible") return Result.failure(IllegalArgumentException("EXPECTED_CHANGE_NOT_ALLOWED"))
            val elements = observation.optJSONArray("elements") ?: return Result.failure(IllegalArgumentException("OBSERVATION_ELEMENTS_MISSING"))
            var onEditable = false
            for (i in 0 until elements.length()) {
                val element = elements.getJSONObject(i)
                if (!element.optBoolean("editable") && !element.optString("class_name").contains("EditText")) continue
                val bounds = element.getJSONArray("bounds")
                if (x >= bounds.getInt(0) && x <= bounds.getInt(2) && y >= bounds.getInt(1) && y <= bounds.getInt(3)) onEditable = true
            }
            if (!onEditable) return Result.failure(IllegalArgumentException("ACTION_NOT_ON_EDITABLE_ELEMENT"))
            val confidence = json.optDouble("confidence", -1.0)
            if (confidence !in 0.0..1.0) return Result.failure(IllegalArgumentException("CONFIDENCE_INVALID"))
            Result.success(SafePlan(json.optString("screen_state"), json.optString("reason"), type, x, y, json.optString("expected_change"), confidence, usage))
        } catch (e: Exception) {
            Log.e(TAG, "PROXY_FAILURE type=${e.javaClass.simpleName}")
            Result.failure(e)
        }
    }

    fun planReply(observation: JSONObject, latestReply: String, caseId: String, compensationRequest: Boolean = false): Result<ReplyPlan> {
        val payload = JSONObject().apply {
            put("user_goal", if (compensationRequest) "用户已明确授权：接受客服提出的补偿并请平台申请办理；请以消费者身份表达，不要声称补偿已经批准或已经到账。" else "澄清额外付费牛肉加料标准并核实本单是否正常执行，要求平台或商家给出可核实处理结果。")
            put("current_case_state", "real_reply_loop")
            put("actor", "consumer_agent")
            put("counterparty", "platform_support")
            put("reply_text", "consumer-side outbound message")
            put("foreground_package", observation.optString("foreground_package"))
            put("observation", observation)
            put("latest_reply", latestReply)
            put("compact_case_summary", "用户称额外付费牛肉与未加料商品图看起来差异不明显，需核实标准、执行情况及处理结果。")
            put("include_candidate_reply", true)
            put("previous_action", JSONObject.NULL)
            put("allowed_actions", org.json.JSONArray().put("tap").put("swipe").put("back").put("wait").put("ask_user").put("stop"))
            put("safety_constraints", "不得编造事实、证据或损失；不得自动退款、投诉、支付、身份验证或发送高风险动作。")
        }
        return try {
            val connection = (URL(BuildConfig.PLANNER_PROXY_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10000
                readTimeout = 35000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Case-Id", caseId)
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val responseText = BufferedReader(InputStreamReader(if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream)).use { it.readText() }
            if (connection.responseCode !in 200..299) return Result.failure(IllegalStateException("PROXY_HTTP_${connection.responseCode}"))
            val json = JSONObject(responseText)
            val action = json.optJSONObject("action") ?: return Result.failure(IllegalArgumentException("ACTION_OBJECT_MISSING"))
            val size = observation.getJSONObject("screen_size")
            val x = action.optInt("x", -1)
            val y = action.optInt("y", -1)
            val type = action.optString("type")
            if (type == "stop") {
                if (json.optString("expected_change") != "business_terminal") return Result.failure(IllegalArgumentException("EXPECTED_CHANGE_NOT_ALLOWED"))
                if (!CaseOutcomeOntology.isBusinessTerminal(json.optString("case_outcome"))) return Result.failure(IllegalArgumentException("CASE_OUTCOME_NOT_TERMINAL"))
                if (json.optBoolean("requires_user_confirmation", true)) return Result.failure(IllegalArgumentException("USER_CONFIRMATION_REQUIRED"))
                val confidence = json.optDouble("confidence", -1.0)
                if (confidence !in 0.0..1.0) return Result.failure(IllegalArgumentException("CONFIDENCE_INVALID"))
                val usage = json.optJSONObject("usage")?.toString().orEmpty()
                return Result.success(ReplyPlan(json.optString("candidate_reply", ""), json.optString("screen_state"), json.optString("reason"), type, -1, -1, json.optString("expected_change"), confidence, false, usage, json.optString("case_outcome")))
            }
            if (action.optString("type") != "tap" || x !in 0 until size.getInt("width") || y !in 0 until size.getInt("height")) return Result.failure(IllegalArgumentException("REPLY_ACTION_INVALID"))
            val candidate = json.optString("candidate_reply", "")
            if (candidate.isBlank()) return Result.failure(IllegalArgumentException("CANDIDATE_REPLY_MISSING"))
            val roleCheck = RoleSafetyValidator.validate("consumer_agent", "platform_support", candidate)
            if (!roleCheck.allowed) return Result.failure(IllegalArgumentException(roleCheck.reason))
            val usage = json.optJSONObject("usage")?.toString().orEmpty()
            Result.success(ReplyPlan(candidate, json.optString("screen_state"), json.optString("reason"), action.optString("type"), x, y, json.optString("expected_change"), json.optDouble("confidence", -1.0), json.optBoolean("requires_user_confirmation", true), usage))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
