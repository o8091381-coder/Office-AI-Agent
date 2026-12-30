package com.myoffice.myphone

import android.content.Context
import android.content.Intent
import org.json.JSONObject

object AICommandExecutor {
    fun handleCommand(context: Context, commandText: String, replyCallback: (JSONObject) -> Unit) {
        Thread {
            val cmd = commandText.trim()
            val lower = cmd.lowercase()

            // Direct App Launch Commands
            val targetPkg = when {
                lower.contains("whatsapp") -> "com.whatsapp"
                lower.contains("phonepe") -> "com.phonepe.app"
                lower.contains("gpay") || lower.contains("google pay") -> "com.google.android.apps.nbu.paisa.user"
                lower.contains("paytm") -> "net.one97.paytm"
                lower.contains("chrome") || lower.contains("browser") -> "com.android.chrome"
                lower.contains("setting") -> "com.android.settings"
                else -> null
            }

            if (targetPkg != null && (lower.contains("open") || lower.contains("khol") || lower.contains("chalu"))) {
                val launch = context.packageManager.getLaunchIntentForPackage(targetPkg)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launch)
                    replyCallback(JSONObject().apply {
                        put("type", "ai_reply")
                        put("text", "✅ Maine office phone par $targetPkg open kar diya hai.")
                    })
                    return@Thread
                }
            }

            // Ask Gemini AI using recent notifications, calls, and payment logs
            val logsSnapshot = synchronized(AgentNotificationService.recentLogs) {
                if (AgentNotificationService.recentLogs.isEmpty()) "Abhi tak koi naya notification ya call record nahi hai."
                else AgentNotificationService.recentLogs.joinToString("\n")
            }

            val prompt = """
                Tum 'Office AI Agent' ho aur apne Boss (jo America mein hain) ke India office mobile ke assistant ho.
                Neeche office phone ke latest notifications, WhatsApp messages, calls aur bank/UPI payment alerts ki list hai:
                ---
                $logsSnapshot
                ---
                Boss ka sawal ya command hai: "$cmd"
                
                Hinglish (English letters mein Hindi) mein chhota, clear aur exact jawab do (jaise kitna paisa aaya, kiska call/message aaya, ya balance kya dikh raha hai).
            """.trimIndent()

            val aiAnswer = GeminiBrain.ask(prompt)
            replyCallback(JSONObject().apply {
                put("type", "ai_reply")
                put("text", aiAnswer)
            })
        }.start()
    }
}
