package com.example.sawt_tv

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val CHANNEL = "sawt/key"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler { call, result ->
            if (call.method == "press") {
                val codeStr = call.argument<String>("code") ?: ""
                val code = when (codeStr) {
                    "UP" -> KeyEvent.KEYCODE_DPAD_UP
                    "DOWN" -> KeyEvent.KEYCODE_DPAD_DOWN
                    "LEFT" -> KeyEvent.KEYCODE_DPAD_LEFT
                    "RIGHT" -> KeyEvent.KEYCODE_DPAD_RIGHT
                    "OK" -> KeyEvent.KEYCODE_DPAD_CENTER
                    "BACK" -> KeyEvent.KEYCODE_BACK
                    "HOME" -> KeyEvent.KEYCODE_HOME
                    "VOL_UP" -> KeyEvent.KEYCODE_VOLUME_UP
                    "VOL_DOWN" -> KeyEvent.KEYCODE_VOLUME_DOWN
                    "MUTE" -> KeyEvent.KEYCODE_VOLUME_MUTE
                    else -> -1
                }
                if (code != -1) {
                    val svc = MyAccessibilityService.instance
                    if (svc != null) {
                        svc.pressKey(code)
                        result.success(true)
                    } else {
                        result.error("NO_SERVICE", "Accessibility not enabled", null)
                    }
                } else {
                    result.error("UNKNOWN", "Unknown code", null)
                }
            }
        }
    }
}

class MyAccessibilityService : AccessibilityService() {
    companion object { var instance: MyAccessibilityService? = null }
    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    fun pressKey(code: Int): Boolean {
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
        return true
    }
}
