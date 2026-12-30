package com.myoffice.myphone

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject

class AgentNotificationService : NotificationListenerService() {
    companion object {
        var onAlertCaptured: ((JSONObject) -> Unit)? = null
        val recentLogs = mutableListOf<String>()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val pkg = sbn?.packageName ?: return
        if (pkg == packageName || pkg == "android" || pkg == "com.android.systemui") return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString()?.trim() ?: ""
        val text = extras.getCharSequence("android.bigText")?.toString()?.trim()
            ?: extras.getCharSequence("android.text")?.toString()?.trim() ?: ""

        if (title.isEmpty() && text.isEmpty()) return

        val appLabel = when {
            pkg.contains("whatsapp") -> "WhatsApp"
            pkg.contains("phonepe") -> "PhonePe"
            pkg.contains("paisa") || pkg.contains("gpay") -> "GPay"
            pkg.contains("paytm") -> "Paytm"
            pkg.contains("messaging") || pkg.contains("mms") -> "SMS"
            else -> pkg.substringAfterLast(".")
        }

        val summary = "[$appLabel] $title: $text"
        synchronized(recentLogs) {
            recentLogs.add(0, summary)
            if (recentLogs.size > 50) recentLogs.removeAt(recentLogs.lastIndex)
        }

        val alertJson = JSONObject().apply {
            put("type", "ai_alert")
            put("category", if (text.contains("₹") || text.contains("Rs", true) || text.contains("credited", true) || text.contains("debited", true)) "payment" else "message")
            put("app", appLabel)
            put("sender", title)
            put("message", text)
            put("time", System.currentTimeMillis())
        }
        onAlertCaptured?.invoke(alertJson)
    }
}
