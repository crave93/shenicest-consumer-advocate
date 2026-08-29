package com.example.consumeradvocatespike

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent?.getBooleanExtra("gate4", false) == true) {
            ExecutorAccessibilityService.armGate4()
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity")))
            }, 800L)
        } else if (intent?.getBooleanExtra("gate5", false) == true) {
            ExecutorAccessibilityService.armGate5()
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity")))
            }, 800L)
        } else if (intent?.getBooleanExtra("send", false) == true) {
            ExecutorAccessibilityService.armRealSend()
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity")))
            }, 800L)
        } else if (intent?.getBooleanExtra("reply", false) == true) {
            openFileOutput("reply_planner_runtime.marker", MODE_APPEND).use { it.write("${System.currentTimeMillis()} MAIN_REPLY_INTENT\n".toByteArray()) }
            ExecutorAccessibilityService.armReplyPlanner(intent?.getBooleanExtra("controlled_reply_send", false) == true, intent?.getBooleanExtra("compensation_request", false) == true)
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity")))
            }, 800L)
        } else if (intent?.getBooleanExtra("photo", false) == true) {
            ExecutorAccessibilityService.armPhotoSend()
            Handler(Looper.getMainLooper()).postDelayed({ startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity"))) }, 800L)
        } else if (intent?.getBooleanExtra("photo_album", false) == true) {
            ExecutorAccessibilityService.armPhotoAlbum()
            Handler(Looper.getMainLooper()).postDelayed({ moveTaskToBack(true) }, 300L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = TextView(this).apply { text = "Phase B On-device Executor Gate"; textSize = 20f; gravity = Gravity.CENTER; setPadding(16, 32, 16, 16) }
        val status = TextView(this).apply { text = "1. Enable the AccessibilityService.\n2. Arm the safe calculator tap.\n3. Open Calculator."; setPadding(16, 16, 16, 16) }
        val settings = Button(this).apply { text = "Open Accessibility settings"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }
        val gate3 = intent.getBooleanExtra("gate3", false)
        val gate4 = intent.getBooleanExtra("gate4", false)
        val gate5 = intent.getBooleanExtra("gate5", false)
        val send = intent.getBooleanExtra("send", false)
        val reply = intent.getBooleanExtra("reply", false)
        val controlledReplySend = intent.getBooleanExtra("controlled_reply_send", false)
        val compensationRequest = intent.getBooleanExtra("compensation_request", false)
        val photo = intent.getBooleanExtra("photo", false)
        val photoAlbum = intent.getBooleanExtra("photo_album", false)
        val arm = Button(this).apply { text = if (gate4 || gate5) "Arm DeepSeek planner" else if (send) "Send confirmed message" else if (reply) "Prepare reply candidate" else if (photo) "Open photo tools" else if (gate3) "Arm Meituan input focus" else "Arm safe calculator tap"; setOnClickListener { if (gate4) ExecutorAccessibilityService.armGate4() else if (gate5) ExecutorAccessibilityService.armGate5() else if (send) ExecutorAccessibilityService.armRealSend() else if (reply) ExecutorAccessibilityService.armReplyPlanner() else if (photo) ExecutorAccessibilityService.armPhotoSend() else if (gate3) ExecutorAccessibilityService.armMeituan() else ExecutorAccessibilityService.arm(); status.text = "ARMED." } }
        val calculatorIntent = Intent().setComponent(ComponentName("com.coloros.calculator", "com.android.calculator2.Calculator"))
        val open = Button(this).apply { text = "Open Calculator"; setOnClickListener { startActivity(calculatorIntent) } }
        setContentView(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; addView(title); addView(status); addView(settings); addView(arm); addView(open) })
        if (gate4) {
            ExecutorAccessibilityService.armGate4()
            status.text = "AUTO-ARMED. Opening Meituan for Gate 4."
            Handler(Looper.getMainLooper()).postDelayed({ startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity"))) }, 800L)
        } else if (gate5) {
            ExecutorAccessibilityService.armGate5()
            status.text = "AUTO-ARMED. Opening Meituan for Gate 5."
            Handler(Looper.getMainLooper()).postDelayed({ startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity"))) }, 800L)
        } else if (send) {
            ExecutorAccessibilityService.armRealSend()
            status.text = "CONFIRMED. Preparing one message send."
            Handler(Looper.getMainLooper()).postDelayed({ startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity"))) }, 800L)
        } else if (reply) {
            openFileOutput("reply_planner_runtime.marker", MODE_APPEND).use { it.write("${System.currentTimeMillis()} MAIN_REPLY_CREATE\n".toByteArray()) }
            ExecutorAccessibilityService.armReplyPlanner(controlledReplySend, compensationRequest)
            status.text = "AUTO-ARMED. Preparing reply candidate; no message will be sent."
            Handler(Looper.getMainLooper()).postDelayed({ startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity"))) }, 800L)
        } else if (photo) {
            ExecutorAccessibilityService.armPhotoSend()
            status.text = "AUTO-ARMED. Opening Meituan photo tools; no send yet."
            Handler(Looper.getMainLooper()).postDelayed({ startActivity(Intent().setComponent(ComponentName("com.sankuai.meituan", "com.meituan.android.pt.homepage.activity.MainActivity"))) }, 800L)
        } else if (photoAlbum) {
            ExecutorAccessibilityService.armPhotoAlbum()
            status.text = "AUTO-ARMED. Selecting Meituan album; no send yet."
            Handler(Looper.getMainLooper()).postDelayed({ moveTaskToBack(true) }, 300L)
        } else if (gate3) {
            ExecutorAccessibilityService.armMeituan()
            status.text = "AUTO-ARMED. Opening Meituan for Gate 3."
            Handler(Looper.getMainLooper()).postDelayed({ startActivity(Intent().setPackage("com.sankuai.meituan")) }, 800L)
        } else {
            ExecutorAccessibilityService.arm()
            status.text = "AUTO-ARMED. Opening OPPO Calculator for the Gate test."
            Handler(Looper.getMainLooper()).postDelayed({ open.performClick() }, 800L)
        }
    }
}
