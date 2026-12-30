package com.myoffice.myphone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import org.json.JSONObject

class AgentCallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
            val number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: "Unknown Number"
            val statusText = when (state) {
                TelephonyManager.EXTRA_STATE_RINGING -> "Incoming Call from $number"
                TelephonyManager.EXTRA_STATE_OFFHOOK -> "Call Connected ($number)"
                TelephonyManager.EXTRA_STATE_IDLE -> "Call Ended / Missed ($number)"
                else -> return
            }
            synchronized(AgentNotificationService.recentLogs) {
                AgentNotificationService.recentLogs.add(0, "[Call] $statusText")
                if (AgentNotificationService.recentLogs.size > 50) {
                    AgentNotificationService.recentLogs.removeAt(AgentNotificationService.recentLogs.lastIndex)
                }
            }
            val callJson = JSONObject().apply {
                put("type", "ai_alert")
                put("category", "call")
                put("app", "Phone Call")
                put("sender", number)
                put("message", statusText)
                put("time", System.currentTimeMillis())
            }
            AgentNotificationService.onAlertCaptured?.invoke(callJson)
        }
    }
}
