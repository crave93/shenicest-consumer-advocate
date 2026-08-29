package com.example.consumeradvocatespike

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log
import org.json.JSONObject
import java.security.MessageDigest

class ExecutorAccessibilityService : AccessibilityService() {
    private val autoSendEnabled = false
    private val handler = Handler(Looper.getMainLooper())
    private var attempts = 0
    private var meituanStage = 0
    private var meituanStageRetries = 0
    private var gate4Mode = false
    private var gate5Mode = false
    private var realSendMode = false
    private var replyPlannerMode = false
    private var photoMode = false
    private var replyTurnCount = 0
    private var replyLastSupportReplyHash = ""
    private var replyWaitRetries = 0
    private var compensationRequestAuthorized = false
    private var realSendRetries = 0
    private val confirmedMessage = "转人工。转人工。我不是加了一份牛肉吗，但是和没另外加肉的商品图看起来差不多，一份肉到底是多少？有图片吗？"
    private val evidenceFile by lazy { java.io.File(filesDir, "gate5_evidence.jsonl") }
    private var gate5RunId = "gate5-${System.currentTimeMillis()}"
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        if (photoAlbumArmed) {
            photoMode = true
            replyPlannerMode = false
            realSendMode = false
            meituanStage = 3
            meituanStageRetries = 0
        } else if (photoSendArmed) {
            photoMode = true
            replyPlannerMode = false
            realSendMode = false
            meituanStage = 0
            meituanStageRetries = 0
        } else if (replyPlannerArmed) {
            replyPlannerMode = true
            photoMode = false
            realSendMode = false
            meituanStage = 0
            meituanStageRetries = 0
        }
        Log.i(TAG, "SERVICE_CONNECTED")
        if (armed) {
            if (photoMode && meituanStage == 3) handler.postDelayed({ choosePhotoAlbum() }, 900L)
            else scheduleAttempt()
        }
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (armed && event?.packageName == targetPackage) {
            if (photoMode && (meituanStage == 3 || findNode(rootInActiveWindow) { val s = (it.text?.toString() ?: "") + (it.contentDescription?.toString() ?: ""); s == "相册" || s.contains("相册") } != null)) handler.postDelayed({ choosePhotoAlbum() }, 300L)
            else if (!dispatched) scheduleAttempt()
        }
    }
    private fun scheduleAttempt() { handler.postDelayed({ attemptGesture() }, 300) }
    private fun attemptGesture() {
        if (!armed || dispatched) return
        val foreground = rootInActiveWindow?.packageName?.toString()
        Log.i(TAG, "ATTEMPT foreground=$foreground attempt=$attempts")
        if (foreground != targetPackage && attempts++ < 10) { scheduleAttempt(); return }
        if (foreground != targetPackage) { Log.e(TAG, "FOREGROUND_MISMATCH expected=$targetPackage actual=$foreground"); armed = false; return }
        if (targetPackage == MEITUAN_PACKAGE) {
            if (gate4Mode || gate5Mode || realSendMode) {
                dispatched = true
                handler.postDelayed({ dispatchMeituanStage() }, 800L)
                return
            }
            dispatched = true
            handler.postDelayed({ dispatchMeituanStage() }, 800L)
            return
        }
        // Let the Calculator transition finish before injecting into its custom keypad.
        dispatched = true
        handler.postDelayed({ dispatchSafeTap() }, 1200L)
    }
    private fun dispatchSafeTap() {
        val currentForeground = rootInActiveWindow?.packageName?.toString()
        if (currentForeground != CALCULATOR_PACKAGE) {
            Log.e(TAG, "FOREGROUND_MISMATCH_AT_DISPATCH expected=$CALCULATOR_PACKAGE actual=$currentForeground")
            armed = false
            return
        }
        val node = rootInActiveWindow?.findAccessibilityNodeInfosByViewId("com.coloros.calculator:id/clr")?.firstOrNull()
        val bounds = Rect()
        node?.getBoundsInScreen(bounds)
        if (node == null || bounds.isEmpty) {
            Log.e(TAG, "TARGET_NODE_MISSING id=clr bounds=$bounds")
            armed = false
            return
        }
        val x = bounds.centerX().toFloat()
        val y = bounds.centerY().toFloat()
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
        val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                Log.i(TAG, "GESTURE_COMPLETED x=$x y=$y bounds=$bounds")
                captureGate2Screenshot()
            }
            override fun onCancelled(gestureDescription: GestureDescription?) { Log.e(TAG, "GESTURE_CANCELLED") }
        }, handler)
        Log.i(TAG, "GESTURE_DISPATCH accepted=$accepted target=calculator clear bounds=$bounds")
        armed = false
    }
    private fun captureGate2Screenshot() {
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(screenshot: ScreenshotResult) {
                val hardwareBitmap = Bitmap.wrapHardwareBuffer(screenshot.hardwareBuffer, screenshot.colorSpace)
                if (hardwareBitmap == null) {
                    Log.e(TAG, "SCREENSHOT_FAILURE hardware_buffer_to_bitmap_failed")
                    return
                }
                val bitmap = hardwareBitmap.copy(Bitmap.Config.ARGB_8888, false)
                val file = java.io.File(filesDir, "gate2_calculator.png")
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                Log.i(TAG, "SCREENSHOT_SUCCESS width=${bitmap.width} height=${bitmap.height} path=${file.absolutePath}")
            }
            override fun onFailure(errorCode: Int) {
                Log.e(TAG, "SCREENSHOT_FAILURE errorCode=$errorCode")
            }
        })
    }
    private fun runGate4Planner() {
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(screenshot: ScreenshotResult) {
                val hardwareBitmap = Bitmap.wrapHardwareBuffer(screenshot.hardwareBuffer, screenshot.colorSpace)
                if (hardwareBitmap == null) { Log.e(TAG, "GATE4_SCREENSHOT_FAILURE buffer_to_bitmap"); armed = false; return }
                val bitmap = hardwareBitmap.copy(Bitmap.Config.ARGB_8888, false)
                val screenshotFile = java.io.File(filesDir, if (gate5Mode) "gate5_before.png" else "gate4_before.png")
                screenshotFile.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                val foreground = rootInActiveWindow?.packageName?.toString().orEmpty()
                val observation = ObservationBuilder.build(bitmap, rootInActiveWindow, foreground, "Focus customer-service input only; do not enter or send text.")
                Log.i(TAG, "GATE4_OBSERVATION_READY foreground=$foreground elements=${observation.getJSONArray("elements").length()} width=${bitmap.width} height=${bitmap.height}")
                if (gate5Mode) writeEvidence("before_observation", JSONObject().put("foreground_package", foreground).put("observation_hash", hash(observation.toString())).put("elements", observation.getJSONArray("elements").length()).put("width", bitmap.width).put("height", bitmap.height))
                val hasEditable = (0 until observation.getJSONArray("elements").length()).any { i ->
                    val e = observation.getJSONArray("elements").getJSONObject(i)
                    e.optBoolean("editable") || e.optString("class_name").contains("EditText")
                }
                if (!hasEditable && meituanStageRetries++ < 15) {
                    Log.w(TAG, "GATE4_OBSERVATION_WAIT editable_missing retry=$meituanStageRetries")
                    dispatched = false
                    handler.postDelayed({ runGate4Planner() }, 1000L)
                    return
                }
                Thread {
                    val result = DeepSeekPlanner.plan(observation, caseId = if (gate5Mode) "gate5-harmless-loop" else "gate4-harmless-focus")
                    handler.post {
                        result.onSuccess { plan ->
                            if (gate5Mode) writeEvidence("planner_validator", JSONObject().put("foreground_package", foreground).put("strict_json_action", JSONObject().put("type", plan.type).put("x", plan.x).put("y", plan.y).put("expected_change", plan.expectedChange).put("confidence", plan.confidence).put("requires_user_confirmation", false)).put("validator", "PASS").put("reason", plan.reason).put("usage", if (plan.usage.isEmpty()) JSONObject.NULL else JSONObject(plan.usage)))
                            Log.i(TAG, "${if (gate5Mode) "GATE5" else "GATE4"}_PLAN_VALID type=${plan.type} x=${plan.x} y=${plan.y} expected=${plan.expectedChange} confidence=${plan.confidence}")
                            dispatchGate4Plan(plan)
                        }.onFailure { error ->
                            if (gate5Mode) writeEvidence("planner_validator", JSONObject().put("validator", "FAIL").put("reason", error.message ?: error.javaClass.simpleName))
                            Log.e(TAG, "${if (gate5Mode) "GATE5" else "GATE4"}_PLAN_REJECTED reason=${error.message}")
                            armed = false
                        }
                    }
                }.start()
            }
            override fun onFailure(errorCode: Int) { Log.e(TAG, "GATE4_SCREENSHOT_FAILURE errorCode=$errorCode"); armed = false }
        })
    }
    private fun dispatchGate4Plan(plan: SafePlan) {
        if (rootInActiveWindow?.packageName?.toString() != MEITUAN_PACKAGE) {
            Log.e(TAG, "GATE4_FOREGROUND_REJECTED actual=${rootInActiveWindow?.packageName}")
            armed = false
            return
        }
        val path = Path().apply { moveTo(plan.x.toFloat(), plan.y.toFloat()) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
        val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                Log.i(TAG, "${if (gate5Mode) "GATE5" else "GATE4"}_GESTURE_COMPLETED x=${plan.x} y=${plan.y}")
                if (gate5Mode) writeEvidence("executor", JSONObject().put("action", "dispatchGesture").put("accepted", true).put("completed", true).put("x", plan.x).put("y", plan.y))
                handler.postDelayed({
                    val focused = findNode(rootInActiveWindow) { it.isFocused && (it.isEditable || it.className?.toString()?.contains("EditText") == true) }
                    val prefix = if (gate5Mode) "GATE5" else "GATE4"
                    Log.i(TAG, "${prefix}_VERIFY expected=${plan.expectedChange} focused=${focused != null} foreground=${rootInActiveWindow?.packageName}")
                    if (gate5Mode) writeEvidence("after_verify", JSONObject().put("foreground_package", rootInActiveWindow?.packageName).put("after_observation_hash", hash(rootInActiveWindow?.toString().orEmpty())).put("verify", if (focused != null) "PASS" else "FAIL").put("basis", "focused_editable_node=${focused != null}"))
                    if (gate5Mode && focused != null) performChineseInput(focused) else armed = false
                }, 1000L)
            }
            override fun onCancelled(gestureDescription: GestureDescription?) { Log.e(TAG, "GATE4_GESTURE_CANCELLED"); armed = false }
        }, handler)
        Log.i(TAG, "${if (gate5Mode) "GATE5" else "GATE4"}_GESTURE_DISPATCH accepted=$accepted")
        if (gate5Mode) writeEvidence("executor_dispatch", JSONObject().put("action", "dispatchGesture").put("accepted", accepted).put("x", plan.x).put("y", plan.y))
    }
    private fun performChineseInput(node: AccessibilityNodeInfo) {
        if (gate5Mode) writeEvidence("chinese_input_before", JSONObject().put("method", "AccessibilityNodeInfo.ACTION_SET_TEXT").put("text_sha256", hash("测试文本，请勿发送")).put("foreground_package", rootInActiveWindow?.packageName))
        val args = android.os.Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "测试文本，请勿发送") }
        val accepted = node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        Log.i(TAG, "CHINESE_INPUT_ACTION_SET_TEXT accepted=$accepted")
        if (gate5Mode) writeEvidence("chinese_input_action", JSONObject().put("method", "ACTION_SET_TEXT").put("accepted", accepted))
        handler.postDelayed({
            val visible = findNode(rootInActiveWindow) { it.text?.toString() == "测试文本，请勿发送" }
            Log.i(TAG, "CHINESE_INPUT_VERIFY visible=${visible != null} foreground=${rootInActiveWindow?.packageName}")
            if (gate5Mode) writeEvidence("chinese_input_verify", JSONObject().put("visible", visible != null).put("foreground_package", rootInActiveWindow?.packageName).put("basis", "AccessibilityNodeInfo.text_exact_match"))
            if (gate5Mode && visible != null) takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
                override fun onSuccess(screenshot: ScreenshotResult) {
                    Bitmap.wrapHardwareBuffer(screenshot.hardwareBuffer, screenshot.colorSpace)?.copy(Bitmap.Config.ARGB_8888, false)?.let { bitmap ->
                        java.io.File(filesDir, "gate5_input_after.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                        writeEvidence("chinese_input_screenshot", JSONObject().put("path", "gate5_input_after.png").put("width", bitmap.width).put("height", bitmap.height))
                    }
                }
                override fun onFailure(errorCode: Int) { writeEvidence("chinese_input_screenshot", JSONObject().put("error", errorCode)) }
            })
            if (visible != null) {
                val clearArgs = android.os.Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "") }
                val cleared = node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, clearArgs)
                Log.i(TAG, "CHINESE_INPUT_CLEAR accepted=$cleared")
            }
            armed = false
        }, 1200L)
    }
    private fun dispatchMeituanStage() {
        if (realSendMode && meituanStage == 2) {
            handler.postDelayed({ executeConfirmedSend() }, 1200L)
            return
        }
        if ((gate4Mode || gate5Mode) && meituanStage == 2) {
            handler.postDelayed({ runGate4Planner() }, 1200L)
            return
        }
        if (replyPlannerMode && meituanStage == 2) {
            handler.postDelayed({ runReplyPlanner() }, 1200L)
            return
        }
        if (photoMode && meituanStage == 2) {
            if (dispatched) return
            dispatched = true
            handler.postDelayed({ openPhotoTools() }, 1200L)
            return
        }
        val root = rootInActiveWindow
        val node = when (meituanStage) {
            0 -> findNode(root) { it.contentDescription?.toString() == "我的" }
            1 -> findNode(root) { val s = (it.text?.toString() ?: "") + (it.contentDescription?.toString() ?: ""); s.contains("客服") || s.contains("帮助") }
            else -> findNode(root) { it.isEditable || it.className?.toString()?.contains("EditText") == true || (it.hintText?.toString() ?: "").contains("输入") }
        }
        val bounds = Rect()
        node?.getBoundsInScreen(bounds)
        if (node == null || bounds.isEmpty) {
            if (meituanStage == 2 && meituanStageRetries++ < 15) {
                Log.w(TAG, "GATE3_TARGET_WAIT stage=2 retry=$meituanStageRetries")
                handler.postDelayed({ dispatchMeituanStage() }, 1000L)
                return
            }
            Log.e(TAG, "GATE3_TARGET_MISSING stage=$meituanStage foreground=${root?.packageName}")
            armed = false
            return
        }
        val x = bounds.centerX().toFloat()
        val y = bounds.centerY().toFloat()
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
        val stage = meituanStage
        val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                Log.i(TAG, "GATE3_STAGE_COMPLETED stage=$stage x=$x y=$y bounds=$bounds")
                if (stage < 2) {
                    meituanStage = stage + 1
                    dispatched = false
                    if (photoMode && stage == 1) {
                        handler.postDelayed({ if (armed && photoMode && meituanStage == 2 && !dispatched) { dispatched = true; openPhotoTools() } }, 1800L)
                    } else {
                        handler.postDelayed({ dispatchMeituanStage() }, 1200L)
                    }
                }
                else if (!gate4Mode) {
                    handler.postDelayed({
                        val focused = findNode(rootInActiveWindow) { it.isFocused && (it.isEditable || it.className?.toString()?.contains("EditText") == true) }
                        Log.i(TAG, "GATE3_INPUT_FOCUS_TEST_DONE focused=${focused != null} foreground=${rootInActiveWindow?.packageName}")
                        armed = false
                    }, 800L)
                }
            }
            override fun onCancelled(gestureDescription: GestureDescription?) { Log.e(TAG, "GATE3_STAGE_CANCELLED stage=$stage") ; armed = false }
        }, handler)
        Log.i(TAG, "GATE3_STAGE_DISPATCH accepted=$accepted stage=$stage bounds=$bounds")
    }
    private fun openPhotoTools() {
        if (!armed || !photoMode || meituanStage != 2) return
        val node = findNode(rootInActiveWindow) { val s = (it.text?.toString() ?: "") + (it.contentDescription?.toString() ?: ""); s.contains("选择功能") || s == "更多" }
        val bounds = Rect(); node?.getBoundsInScreen(bounds)
        if (node == null || bounds.isEmpty) { Log.e(TAG, "PHOTO_TOOLS_NOT_FOUND"); armed = false; return }
        val path = Path().apply { moveTo(bounds.centerX().toFloat(), bounds.centerY().toFloat()) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
        val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { writeEvidence("photo_tools_opened", JSONObject().put("accepted", true).put("bounds", bounds.toString())); Log.i(TAG, "PHOTO_TOOLS_OPENED bounds=$bounds"); meituanStage = 3; dispatched = true; handler.postDelayed({ choosePhotoAlbum() }, 1200L); handler.postDelayed({ choosePhotoAlbum() }, 2400L); handler.postDelayed({ choosePhotoAlbum() }, 3600L) }
            override fun onCancelled(gestureDescription: GestureDescription?) { writeEvidence("photo_tools_opened", JSONObject().put("accepted", false)); armed = false }
        }, handler)
        writeEvidence("photo_tools_dispatch", JSONObject().put("accepted", accepted).put("bounds", bounds.toString()))
    }
    private fun choosePhotoAlbum() {
        if (!armed) return
        Log.i(TAG, "PHOTO_ALBUM_CHECK foreground=${rootInActiveWindow?.packageName}")
        writeRuntimeMarker("PHOTO_ALBUM_ATTEMPT")
        val node = findNode(rootInActiveWindow) { val s = (it.text?.toString() ?: "") + (it.contentDescription?.toString() ?: ""); s == "相册" || s.contains("相册") }
        val bounds = Rect(); node?.getBoundsInScreen(bounds)
        if (node == null || bounds.isEmpty) {
            if (meituanStageRetries++ < 20) {
                Log.w(TAG, "PHOTO_ALBUM_WAIT retry=$meituanStageRetries foreground=${rootInActiveWindow?.packageName}")
                handler.postDelayed({ choosePhotoAlbum() }, 500L)
            } else {
                Log.e(TAG, "PHOTO_ALBUM_NOT_FOUND")
                armed = false
            }
            return
        }
        val path = Path().apply { moveTo(bounds.centerX().toFloat(), bounds.centerY().toFloat()) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
        val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { writeEvidence("photo_album_opened", JSONObject().put("accepted", true).put("bounds", bounds.toString())); Log.i(TAG, "PHOTO_ALBUM_OPENED bounds=$bounds"); armed = false }
            override fun onCancelled(gestureDescription: GestureDescription?) { writeEvidence("photo_album_opened", JSONObject().put("accepted", false)); armed = false }
        }, handler)
        writeEvidence("photo_album_dispatch", JSONObject().put("accepted", accepted).put("bounds", bounds.toString()))
    }
    private fun runReplyPlanner() {
        writeRuntimeMarker("REPLY_PLANNER_ENTER")
        val root = rootInActiveWindow
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(screenshot: ScreenshotResult) {
                val bitmap = Bitmap.wrapHardwareBuffer(screenshot.hardwareBuffer, screenshot.colorSpace)?.copy(Bitmap.Config.ARGB_8888, false)
                if (bitmap == null) { Log.e(TAG, "REPLY_PLANNER_SCREENSHOT_FAILURE"); armed = false; return }
                val observation = ObservationBuilder.build(bitmap, rootInActiveWindow, MEITUAN_PACKAGE, "澄清额外付费牛肉加料标准并核实本单是否正常执行。")
                val latestElement = ObservationBuilder.latestSupportReply(observation)
                val latestReply = latestElement?.optString("text").orEmpty()
                if (latestReply.isBlank()) {
                    writeRuntimeMarker("REPLY_PLANNER_WAITING_FOR_PLATFORM latest_support_reply_missing_after_screenshot")
                    writeEvidence("case_state", JSONObject().put("state", "WAITING_FOR_PLATFORM").put("reason", "LATEST_SUPPORT_REPLY_MISSING_AFTER_SCREENSHOT"))
                    Log.w(TAG, "REPLY_PLANNER_WAITING_FOR_PLATFORM reason=LATEST_SUPPORT_REPLY_MISSING_AFTER_SCREENSHOT")
                    armed = false
                    return
                }
                val latestSpeaker = latestElement?.optString("speaker").orEmpty()
                val latestConfidence = latestElement?.optDouble("confidence", 0.0) ?: 0.0
                writeEvidence("reply_observation", JSONObject().put("source", "APK_takeScreenshot_ObservationBuilder").put("latest_support_reply", latestReply).put("speaker", latestSpeaker).put("confidence", latestConfidence).put("order", latestElement?.optInt("order", -1) ?: -1).put("sent", false))
                if (latestSpeaker != "platform_support" || latestConfidence <= 0.0) {
                    writeRuntimeMarker("REPLY_PLANNER_BLOCKED_SPEAKER_UNKNOWN")
                    Log.e(TAG, "REPLY_PLANNER_BLOCKED reason=SPEAKER_NOT_CONFIRMED")
                    armed = false
                    return
                }
                val asksForUserPhoto = latestReply.contains("照片") && (latestReply.contains("提供") || latestReply.contains("发过来") || latestReply.contains("拍一下"))
                if (asksForUserPhoto) {
                    writeEvidence("reply_send_policy", JSONObject().put("decision", "NEED_USER").put("reason", "MATERIAL_REQUIRED_PHOTO").put("latest_reply_hash", hash(latestReply)))
                    writeRuntimeMarker("REPLY_PLANNER_NEED_USER_MATERIAL_REQUIRED")
                    Log.w(TAG, "REPLY_PLANNER_NEED_USER reason=MATERIAL_REQUIRED_PHOTO")
                    armed = false
                    return
                }
                val latestHash = hash(latestReply)
                if (latestHash == replyLastSupportReplyHash) {
                    waitForNewSupportReply()
                    return
                }
                replyLastSupportReplyHash = latestHash
                writeRuntimeMarker("REPLY_PLANNER_OBSERVATION_READY elements=${observation.getJSONArray("elements").length()}")
                Thread {
                    DeepSeekPlanner.planReply(observation, latestReply, "real-meituan-reply-${System.currentTimeMillis()}", compensationRequestAuthorized).onSuccess { plan ->
                        handler.post {
                            writeRuntimeMarker("REPLY_PLANNER_CANDIDATE_READY")
                            writeEvidence("reply_planner_candidate", JSONObject().put("latest_reply_hash", hash(latestReply)).put("candidate_reply", plan.candidateReply).put("state", plan.state).put("reason", plan.reason).put("structured_action", JSONObject().put("type", plan.type).put("x", plan.x).put("y", plan.y).put("expected_change", plan.expectedChange)).put("requires_user_confirmation", true).put("usage", if (plan.usage.isEmpty()) JSONObject.NULL else JSONObject(plan.usage)))
                            Log.i(TAG, "REPLY_PLANNER_CANDIDATE_READY candidate_length=${plan.candidateReply.length} reason=${plan.reason}")
                            if (plan.type == "stop") {
                                val outcome = plan.caseOutcome
                                if (!CaseOutcomeOntology.isBusinessTerminal(outcome)) {
                                    writeEvidence("case_state", JSONObject().put("state", "PROGRESSING").put("reason", "NON_BUSINESS_TERMINAL_REJECTED").put("candidate_outcome", outcome))
                                    writeRuntimeMarker("CASE_OUTCOME_REJECTED $outcome")
                                    Log.e(TAG, "CASE_OUTCOME_REJECTED outcome=$outcome")
                                } else {
                                    writeEvidence("case_terminal", JSONObject().put("status", outcome).put("reason", plan.reason).put("latest_reply_hash", hash(latestReply)))
                                    writeRuntimeMarker("REAL_CASE_BUSINESS_TERMINAL $outcome")
                                    Log.i(TAG, "REAL_CASE_BUSINESS_TERMINAL outcome=$outcome reason=${plan.reason}")
                                }
                                armed = false
                            } else {
                                val roleCheck = RoleSafetyValidator.validate("consumer_agent", "platform_support", plan.candidateReply)
                                writeEvidence("role_safety_validation", JSONObject().put("allowed", roleCheck.allowed).put("reason", roleCheck.reason).put("candidate_hash", hash(plan.candidateReply)))
                                if (!roleCheck.allowed) {
                                    writeRuntimeMarker("ROLE_SAFETY_BLOCKED ${roleCheck.reason}")
                                    Log.e(TAG, "ROLE_SAFETY_BLOCKED reason=${roleCheck.reason}")
                                    armed = false
                                } else if ((autoSendEnabled || controlledSingleReplySendArmed) && (isLowRiskReply(plan.candidateReply) || (compensationRequestAuthorized && isAuthorizedCompensationRequest(plan.candidateReply)))) executeReplyCandidate(plan.candidateReply) else {
                                writeEvidence("reply_send_policy", JSONObject().put("decision", "NEED_USER").put("reason", "HIGH_RISK_OR_OUT_OF_MANDATE"))
                                Log.w(TAG, "REPLY_SEND_POLICY_NEED_USER auto_send_disabled=$autoSendEnabled")
                                armed = false
                                }
                            }
                        }
                    }.onFailure { error -> handler.post { writeRuntimeMarker("REPLY_PLANNER_REJECTED ${error.message}"); Log.e(TAG, "REPLY_PLANNER_REJECTED reason=${error.message}"); armed = false } }
                }.start()
            }
            override fun onFailure(errorCode: Int) { Log.e(TAG, "REPLY_PLANNER_SCREENSHOT_FAILURE errorCode=$errorCode"); armed = false }
        })
    }
    private fun isLowRiskReply(reply: String): Boolean {
        val highRisk = listOf("退款", "赔偿", "赔付", "投诉", "举报", "12315", "12345", "支付", "验证码", "身份验证", "取消订单", "接受方案", "拒绝方案")
        val userMaterialCommitment = listOf("我可以提供", "我会提供", "我能提供", "我已提供").any { reply.contains(it) } && reply.contains("照片")
        return reply.isNotBlank() && highRisk.none { reply.contains(it) } && !userMaterialCommitment && reply.length <= 220
    }
    private fun isAuthorizedCompensationRequest(reply: String): Boolean {
        val lowerRiskRequest = reply.contains("补偿") && (reply.contains("申请") || reply.contains("办理"))
        val forbiddenClaim = reply.contains("已经批准") || reply.contains("已到账") || reply.contains("已发放")
        return lowerRiskRequest && !forbiddenClaim && reply.length <= 220
    }
    private fun executeReplyCandidate(reply: String) {
        val input = findNode(rootInActiveWindow) { it.isEditable || it.className?.toString()?.contains("EditText") == true }
        if (input == null) { writeEvidence("reply_send_policy", JSONObject().put("decision", "NEED_USER").put("reason", "INPUT_NOT_FOUND")); armed = false; return }
        val args = android.os.Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, reply) }
        val accepted = input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        writeEvidence("reply_candidate_input", JSONObject().put("method", "ACTION_SET_TEXT").put("accepted", accepted).put("candidate_hash", hash(reply)))
        handler.postDelayed({
            val send = findNode(rootInActiveWindow) { val s = (it.text?.toString() ?: "") + (it.contentDescription?.toString() ?: ""); s == "发送" || s.contains("发送") }
            val bounds = Rect(); send?.getBoundsInScreen(bounds)
            if (send == null || bounds.isEmpty) { writeEvidence("reply_send", JSONObject().put("status", "NEED_USER").put("reason", "SEND_CONTROL_NOT_FOUND")); armed = false; return@postDelayed }
            val path = Path().apply { moveTo(bounds.centerX().toFloat(), bounds.centerY().toFloat()) }
            val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
            val gestureAccepted = dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    handler.postDelayed({
                        val visible = findNode(rootInActiveWindow) { it.text?.toString() == reply }
                        writeEvidence("reply_send_verify", JSONObject().put("status", if (visible != null) "PASS" else "FAIL").put("message_visible", visible != null).put("foreground_package", rootInActiveWindow?.packageName))
                        if (visible == null) { armed = false; return@postDelayed }
                        controlledSingleReplySendArmed = false
                        replyTurnCount++
                        if (replyTurnCount >= 4) { writeEvidence("case_state", JSONObject().put("state", "PLATFORM_PATH_EXHAUSTED").put("next_state", "ESCALATION_READY").put("reason", "TURN_BOUND_REACHED")); buildEscalationPackage(); armed = false }
                        else { replyWaitRetries = 0; waitForNewSupportReply() }
                    }, 1800L)
                }
                override fun onCancelled(gestureDescription: GestureDescription?) { writeEvidence("reply_send", JSONObject().put("status", "FAIL").put("reason", "GESTURE_CANCELLED")); armed = false }
            }, handler)
            writeEvidence("reply_send_dispatch", JSONObject().put("accepted", gestureAccepted).put("bounds", bounds.toString()).put("turn", replyTurnCount + 1))
        }, 700L)
    }
    private fun buildEscalationPackage() {
        writeEvidence("escalation_package", JSONObject().put("state", "ESCALATION_READY").put("contents", org.json.JSONArray().put("facts").put("evidence").put("attempted_platform_paths").put("unresolved_reason").put("recommended_channel_guidance")))
        writeRuntimeMarker("ESCALATION_PACKAGE_READY")
    }
    private fun waitForNewSupportReply() {
        if (!armed) return
        val reply = latestSupportReply(rootInActiveWindow)
        if (reply.isNotBlank() && hash(reply) != replyLastSupportReplyHash) {
            runReplyPlanner()
            return
        }
        if (replyWaitRetries++ >= 30) {
            writeEvidence("case_state", JSONObject().put("state", "WAITING_FOR_PLATFORM").put("reason", "NO_NEW_SUPPORT_REPLY"))
            Log.w(TAG, "REPLY_WAIT_TIMEOUT")
            armed = false
            return
        }
        handler.postDelayed({ waitForNewSupportReply() }, 2000L)
    }
    private fun latestSupportReply(root: AccessibilityNodeInfo?): String {
        val replies = mutableListOf<Pair<Int, String>>()
        var latestConsumerTop = Int.MIN_VALUE
        fun collect(node: AccessibilityNodeInfo?) {
            if (node == null) return
            val text = node.text?.toString()?.trim().orEmpty()
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            // Layout-only attribution: wording is untrusted. The current
            // Meituan WebView exposes stable x bands for visible bubbles;
            // unknown bands are excluded from outbound decisions.
            if (node.className?.toString() == "android.widget.TextView" && text.length > 20 && bounds.top > 300) {
                when (ObservationBuilder.classifySpeaker(text, bounds)) {
                    "consumer" -> latestConsumerTop = maxOf(latestConsumerTop, bounds.top)
                    "platform_support" -> replies.add(bounds.top to text)
                }
            }
            for (i in 0 until node.childCount) collect(node.getChild(i))
        }
        collect(root)
        return replies.filter { it.first > latestConsumerTop }.maxByOrNull { it.first }?.second.orEmpty()
    }
    private fun executeConfirmedSend() {
        val root = rootInActiveWindow
        val input = findNode(root) { it.isEditable || it.className?.toString()?.contains("EditText") == true }
        if (input == null) {
            if (realSendRetries++ < 5) { writeEvidence("real_send_wait", JSONObject().put("retry", realSendRetries).put("reason", "INPUT_NOT_FOUND")); handler.postDelayed({ executeConfirmedSend() }, 1000L); return }
            writeEvidence("real_send", JSONObject().put("status", "FAIL").put("reason", "INPUT_NOT_FOUND_AFTER_RETRIES")); armed = false; return
        }
        val args = android.os.Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, confirmedMessage) }
        val inputAccepted = input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        writeEvidence("real_send_input", JSONObject().put("method", "ACTION_SET_TEXT").put("accepted", inputAccepted).put("message_sha256", hash(confirmedMessage)))
        handler.postDelayed({
            val send = findNode(rootInActiveWindow) { val s = (it.text?.toString() ?: "") + (it.contentDescription?.toString() ?: ""); s == "发送" || s.contains("发送") }
            val bounds = Rect()
            send?.getBoundsInScreen(bounds)
            if (send == null || bounds.isEmpty) { writeEvidence("real_send", JSONObject().put("status", "FAIL").put("reason", "SEND_CONTROL_NOT_FOUND")); armed = false; return@postDelayed }
            val path = Path().apply { moveTo(bounds.centerX().toFloat(), bounds.centerY().toFloat()) }
            val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
            val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    writeEvidence("real_send_gesture", JSONObject().put("accepted", true).put("completed", true).put("bounds", bounds.toString()))
                    handler.postDelayed({
                        val messageNode = findNode(rootInActiveWindow) { it.text?.toString() == confirmedMessage }
                        writeEvidence("real_send_verify", JSONObject().put("status", if (messageNode != null) "PASS" else "FAIL").put("message_visible", messageNode != null).put("foreground_package", rootInActiveWindow?.packageName))
                        armed = false
                    }, 1800L)
                }
                override fun onCancelled(gestureDescription: GestureDescription?) { writeEvidence("real_send_gesture", JSONObject().put("accepted", true).put("completed", false)); armed = false }
            }, handler)
            writeEvidence("real_send_dispatch", JSONObject().put("accepted", accepted).put("bounds", bounds.toString()))
        }, 1000L)
    }
    private fun findNode(node: AccessibilityNodeInfo?, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (node == null) return null
        if (predicate(node)) return node
        for (i in 0 until node.childCount) findNode(node.getChild(i), predicate)?.let { return it }
        return null
    }
    override fun onInterrupt() { Log.w(TAG, "SERVICE_INTERRUPTED") }
    private fun hash(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
    private fun writeEvidence(event: String, data: JSONObject) {
        if (!gate5Mode && !realSendMode && !replyPlannerMode) return
        val record = JSONObject().put("timestamp", System.currentTimeMillis()).put("case_run_id", gate5RunId).put("event", event).put("data", data)
        synchronized(evidenceFile) { evidenceFile.appendText(record.toString() + "\n") }
    }
    private fun writeRuntimeMarker(value: String) {
        runCatching { java.io.File(filesDir, "reply_planner_runtime.marker").appendText("${System.currentTimeMillis()} $value\n") }
    }
    companion object {
        private const val TAG = "ExecutorGate"
        private const val CALCULATOR_PACKAGE = "com.coloros.calculator"
        private const val MEITUAN_PACKAGE = "com.sankuai.meituan"
        @Volatile private var armed = false
        @Volatile private var dispatched = false
        @Volatile private var photoAlbumArmed = false
        @Volatile private var photoSendArmed = false
        @Volatile private var replyPlannerArmed = false
        @Volatile private var controlledSingleReplySendArmed = false
        @Volatile private var instance: ExecutorAccessibilityService? = null
        @Volatile private var targetPackage = CALCULATOR_PACKAGE
        fun arm() { targetPackage = CALCULATOR_PACKAGE; armed = true; instance?.gate4Mode = false; dispatched = false; instance?.attempts = 0; Log.i(TAG, "ARMED"); instance?.scheduleAttempt() }
        fun armMeituan() { targetPackage = MEITUAN_PACKAGE; armed = true; instance?.gate4Mode = false; dispatched = false; instance?.attempts = 0; instance?.meituanStage = 0; instance?.meituanStageRetries = 0; Log.i(TAG, "ARMED_GATE3"); instance?.scheduleAttempt() }
        fun armGate4() { targetPackage = MEITUAN_PACKAGE; armed = true; instance?.gate4Mode = true; instance?.gate5Mode = false; instance?.realSendMode = false; dispatched = false; instance?.attempts = 0; instance?.meituanStage = 0; instance?.meituanStageRetries = 0; Log.i(TAG, "ARMED_GATE4"); instance?.scheduleAttempt() }
        fun armGate5() { targetPackage = MEITUAN_PACKAGE; armed = true; instance?.gate4Mode = false; instance?.gate5Mode = true; instance?.realSendMode = false; instance?.gate5RunId = "gate5-${System.currentTimeMillis()}"; instance?.evidenceFile?.writeText(""); dispatched = false; instance?.attempts = 0; instance?.meituanStage = 0; instance?.meituanStageRetries = 0; Log.i(TAG, "ARMED_GATE5"); instance?.scheduleAttempt() }
        fun armRealSend() { targetPackage = MEITUAN_PACKAGE; armed = true; instance?.gate4Mode = false; instance?.gate5Mode = false; instance?.realSendMode = true; instance?.replyPlannerMode = false; instance?.realSendRetries = 0; dispatched = false; instance?.attempts = 0; instance?.meituanStage = 0; instance?.meituanStageRetries = 0; Log.i(TAG, "ARMED_REAL_SEND_CONFIRMED"); instance?.scheduleAttempt() }
        fun armReplyPlanner(allowSingleSend: Boolean = false, compensationRequest: Boolean = false) { controlledSingleReplySendArmed = allowSingleSend; replyPlannerArmed = true; targetPackage = MEITUAN_PACKAGE; armed = true; instance?.compensationRequestAuthorized = compensationRequest; instance?.gate4Mode = false; instance?.gate5Mode = false; instance?.realSendMode = false; instance?.photoMode = false; instance?.replyPlannerMode = true; instance?.replyTurnCount = 0; instance?.replyLastSupportReplyHash = ""; instance?.replyWaitRetries = 0; dispatched = false; instance?.attempts = 0; instance?.meituanStage = 0; instance?.meituanStageRetries = 0; instance?.writeRuntimeMarker("ARM_REPLY_PLANNER instance=${instance != null} single_send=$allowSingleSend compensation_request=$compensationRequest"); Log.i(TAG, "ARMED_REAL_REPLY_PLANNER single_send=$allowSingleSend compensation_request=$compensationRequest"); instance?.scheduleAttempt() }
        fun armPhotoSend() { photoAlbumArmed = false; photoSendArmed = true; targetPackage = MEITUAN_PACKAGE; armed = true; instance?.gate4Mode = false; instance?.gate5Mode = false; instance?.realSendMode = false; instance?.replyPlannerMode = false; instance?.photoMode = true; dispatched = false; instance?.attempts = 0; instance?.meituanStage = 0; instance?.meituanStageRetries = 0; Log.i(TAG, "ARMED_REAL_PHOTO_TOOLS"); instance?.scheduleAttempt() }
        fun armPhotoAlbum() { photoAlbumArmed = true; photoSendArmed = false; targetPackage = MEITUAN_PACKAGE; armed = true; instance?.gate4Mode = false; instance?.gate5Mode = false; instance?.realSendMode = false; instance?.replyPlannerMode = false; instance?.photoMode = true; instance?.meituanStage = 3; instance?.meituanStageRetries = 0; dispatched = false; Log.i(TAG, "ARMED_REAL_PHOTO_ALBUM"); instance?.handler?.postDelayed({ instance?.choosePhotoAlbum() }, 900L) }
    }
}
