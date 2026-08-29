package com.example.consumeradvocatespike

import android.graphics.Bitmap
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import org.json.JSONArray
import org.json.JSONObject

object ObservationBuilder {
    fun build(bitmap: Bitmap, root: AccessibilityNodeInfo?, foreground: String, caseGoal: String): JSONObject {
        val elements = JSONArray()
        collect(root, elements, intArrayOf(0))
        return JSONObject().apply {
            put("foreground_package", foreground)
            put("screen_size", JSONObject().put("width", bitmap.width).put("height", bitmap.height))
            put("case_goal", caseGoal)
            put("elements", elements)
        }
    }

    private fun collect(node: AccessibilityNodeInfo?, elements: JSONArray, order: IntArray) {
        if (node == null) return
        val text = node.text?.toString()?.trim().orEmpty()
        val description = node.contentDescription?.toString()?.trim().orEmpty()
        val value = sanitize(if (text.isNotEmpty()) text else description)
        val bounds = Rect()
        node.getBoundsInScreen(bounds)
            if (value.isNotEmpty() || node.isEditable || node.className?.toString()?.contains("EditText") == true) {
            elements.put(JSONObject().apply {
                put("text", value)
                put("class_name", node.className?.toString().orEmpty())
                put("editable", node.isEditable)
                put("focused", node.isFocused)
                put("bounds", JSONArray().put(bounds.left).put(bounds.top).put(bounds.right).put(bounds.bottom))
                if (value.length > 20 && bounds.top > 300) {
                    val speaker = classifySpeaker(value, bounds)
                    put("speaker", speaker)
                    put("confidence", speakerConfidence(bounds))
                    put("order", order[0]++)
                }
            })
        }
        for (i in 0 until node.childCount) collect(node.getChild(i), elements, order)
    }

    private fun sanitize(raw: String): String {
        if (raw.isBlank()) return ""
        var value = raw.take(120)
        value = value.replace(Regex("(?<!\\d)1[3-9]\\d{9}(?!\\d)"), "<redacted_phone>")
        value = value.replace(Regex("(?<!\\d)\\d{12,}(?!\\d)"), "<redacted_number>")
        return value
    }

    fun classifySpeaker(text: String, bounds: Rect): String {
        // Speaker attribution is layout-only. Text/wording is untrusted and
        // must never be used to infer the actor.
        return when {
            bounds.left in 152..154 -> "platform_support"
            bounds.left in 149..151 -> "consumer"
            else -> "unknown"
        }
    }

    fun speakerConfidence(bounds: Rect): Double = when {
        bounds.left in 152..154 -> 0.86
        bounds.left in 149..151 -> 0.82
        else -> 0.0
    }

    fun latestSupportReply(observation: JSONObject): JSONObject? {
        val elements = observation.optJSONArray("elements") ?: return null
        val messages = mutableListOf<JSONObject>()
        var latestConsumerTop = Int.MIN_VALUE
        for (i in 0 until elements.length()) {
            val element = elements.optJSONObject(i) ?: continue
            val speaker = element.optString("speaker")
            val bounds = element.optJSONArray("bounds") ?: continue
            if (bounds.length() != 4 || element.optString("text").length <= 20) continue
            val top = bounds.optInt(1, -1)
            if (top <= 300) continue
            if (speaker == "consumer") latestConsumerTop = maxOf(latestConsumerTop, top)
            if (speaker == "platform_support") messages.add(element)
        }
        return messages.filter { (it.optJSONArray("bounds")?.optInt(1, -1) ?: -1) > latestConsumerTop }
            .maxByOrNull { it.optJSONArray("bounds")?.optInt(1, -1) ?: -1 }
    }
}
