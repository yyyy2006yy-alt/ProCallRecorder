package com.youssef.procallrecorder

import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class VoipNotificationListener : NotificationListenerService() {

    private val voipPackages = setOf(
        "com.whatsapp",
        "com.whatsapp.w4b",
        "org.telegram.messenger",
        "com.facebook.orca"
    )

    private var activeCallKey: String? = null

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || sbn.packageName !in voipPackages) return

        val notification = sbn.notification ?: return
        val extras = notification.extras
        val title = extras.getString("android.title")?.lowercase() ?: ""
        val text = extras.getCharSequence("android.text")?.toString()?.lowercase() ?: ""

        val isOngoingCall = notification.category == "call" ||
            (sbn.isOngoing && (
                text.contains("call") ||
                text.contains("مكالمة") ||
                text.contains("جاري الاتصال") ||
                title.contains("call")
            ))

        if (isOngoingCall && activeCallKey == null) {
            activeCallKey = sbn.key
            sendRecorderAction(RecorderService.ACTION_START)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn != null && sbn.key == activeCallKey) {
            activeCallKey = null
            sendRecorderAction(RecorderService.ACTION_STOP)
        }
    }

    private fun sendRecorderAction(action: String) {
        val intent = Intent(this, RecorderService::class.java).apply {
            this.action = action
        }
        if (action == RecorderService.ACTION_START && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
}
