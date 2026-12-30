package com.myoffice.myphone

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class RemoteTouchService : AccessibilityService() {
    companion object { var instance: RemoteTouchService? = null }
    override fun onServiceConnected() { super.onServiceConnected(); instance = this }

    fun performSwipe(x1: Float, y1: Float, x2: Float, y2: Float, dur: Long) {
        val m = resources.displayMetrics
        val p = Path().apply { moveTo(x1 * m.widthPixels, y1 * m.heightPixels); lineTo(x2 * m.widthPixels, y2 * m.heightPixels) }
        dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p, 0, dur.coerceIn(45L, 1000L))).build(), null, null)
    }

    fun performGlobal(action: Int) { performGlobalAction(action) }

    fun readScreenText(): String {
        val root = rootInActiveWindow ?: return "Screen locked ya koi window active nahi hai."
        val sb = StringBuilder()
        collectText(root, sb)
        return sb.toString().trim().ifEmpty { "Screen par koi readable text nahi mila." }
    }

    private fun collectText(node: AccessibilityNodeInfo?, sb: StringBuilder) {
        if (node == null) return
        val t = node.text?.toString()?.trim()
        if (!t.isNullOrEmpty() && sb.length < 1500) {
            sb.append("• ").append(t).append("\n")
        }
        for (i in 0 until node.childCount) collectText(node.getChild(i), sb)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg == "com.android.settings") {
            val root = rootInActiveWindow ?: return
            if (containsProtectedText(root)) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
        }
    }

    private fun containsProtectedText(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false
        val txt = (node.text?.toString() ?: "") + " " + (node.contentDescription?.toString() ?: "")
        if (txt.contains("Office AI Agent", ignoreCase = true) || txt.contains("AdminLockReceiver", ignoreCase = true)) return true
        for (i in 0 until node.childCount) if (containsProtectedText(node.getChild(i))) return true
        return false
    }

    override fun onInterrupt() {}
}
