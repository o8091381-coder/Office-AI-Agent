package com.myoffice.myphone

import android.content.Context
import android.content.Intent
import org.json.JSONObject

object AICommandExecutor {
    fun handleCommand(context: Context, commandText: String, replyCallback: (JSONObject) -> Unit) {
        Thread {
            val cmd = commandText.trim()
            val lower = cmd.lowercase()

            // 1. Direct App Launch Commands
            val appMap = listOf(
                Triple("whatsapp", "com.whatsapp", "WhatsApp"),
                Triple("business", "com.whatsapp.w4b", "WhatsApp Business"),
                Triple("phonepe", "com.phonepe.app", "PhonePe"),
                Triple("gpay", "com.google.android.apps.nbu.paisa.user", "GPay"),
                Triple("google pay", "com.google.android.apps.nbu.paisa.user", "GPay"),
                Triple("paytm", "net.one97.paytm", "Paytm"),
                Triple("chrome", "com.android.chrome", "Chrome"),
                Triple("youtube", "com.google.android.youtube", "YouTube"),
                Triple("setting", "com.android.settings", "Settings")
            )

            if (lower.contains("open") || lower.contains("khol") || lower.contains("chalu")) {
                for ((key, pkg, label) in appMap) {
                    if (lower.contains(key)) {
                        val launch = context.packageManager.getLaunchIntentForPackage(pkg)
                        if (launch != null) {
                            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(launch)
                            replyCallback(JSONObject().put("type", "ai_reply").put("text", "✅ Maine office phone par $label open kar diya hai."))
                            return@Thread
                        }
                    }
                }
            }

            // 2. Read Current Screen + Recent Logs for Gemini AI
            val screenText = RemoteTouchService.instance?.readScreenText() ?: "Accessibility off hai"
            val logsSnapshot = synchronized(AgentNotificationService.recentLogs) {
                if (AgentNotificationService.recentLogs.isEmpty()) "Abhi tak koi naya notification ya call record nahi hai."
                else AgentNotificationService.recentLogs.joinToString("\n")
            }

            val prompt = """
                Tum 'Office AI Agent' ho aur apne Boss (America) ke India office phone ke assistant ho.
                Abhi office phone ki screen par yeh likha hai:
                ---
                $screenText
                ---
                Office phone ke latest WhatsApp messages, calls aur bank/UPI alerts:
                ---
                $logsSnapshot
                ---
                Boss ka command/sawal: "$cmd"
                
                Hinglish mein chhota, clear aur exact jawab do.
            """.trimIndent()

            val aiAnswer = GeminiBrain.ask(prompt)
            replyCallback(JSONObject().put("type", "ai_reply").put("text", aiAnswer))
        }.start()
    }
}
