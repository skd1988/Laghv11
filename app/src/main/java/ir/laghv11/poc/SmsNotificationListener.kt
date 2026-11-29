package ir.laghv11.poc

import android.app.Notification
import android.provider.Telephony
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

object ProtectionState {
    @Volatile var connected = false
}

class SmsNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() { super.onListenerConnected(); ProtectionState.connected = true }
    override fun onListenerDisconnected() { ProtectionState.connected = false; super.onListenerDisconnected() }
    override fun onDestroy() { ProtectionState.connected = false; super.onDestroy() }

    private fun envelope(sbn: StatusBarNotification, defaultSms: String?): NotificationGate.Envelope? {
        if (sbn.packageName !in NotificationGate.supportedPackages || sbn.packageName != defaultSms) return null
        val n = sbn.notification
        if (n.category != Notification.CATEGORY_MESSAGE || !sbn.isClearable || n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return null
        val extras = n.extras ?: return null
        // Only a single unambiguous MessagingStyle entry. Unknown layouts, aggregates and plain previews pass through.
        if (extras.getString(Notification.EXTRA_TEMPLATE) != Notification.MessagingStyle::class.java.name) return null
        if (extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false)) return null
        @Suppress("DEPRECATION")
        val raw = extras.getParcelableArray(Notification.EXTRA_MESSAGES) ?: return null
        if (raw.size != 1) return null
        val messages = Notification.MessagingStyle.Message.getMessagesFromBundleArray(raw)
        val msg = messages.singleOrNull() ?: return null
        if (msg.dataMimeType != null || msg.dataUri != null) return null
        val sender = msg.senderPerson?.name?.toString() ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return null
        if (DetectionCore.normalize(title) != DetectionCore.normalize(sender)) return null
        val text = msg.text?.toString() ?: return null
        return NotificationGate.Envelope(sbn.packageName, defaultSms, true, true, false, false, 1, sender, text)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!ProtectionState.connected || !getSharedPreferences("protection", MODE_PRIVATE).getBoolean("enabled", false)) return
        // Never inspect unrelated notifications. All exceptions are fail-open; no message data logged.
        try {
            val defaultSms = Telephony.Sms.getDefaultSmsPackage(this)
            val original = envelope(sbn, defaultSms) ?: return
            if (!NotificationGate.eligible(original)) return
            val current = getActiveNotifications(arrayOf(sbn.key))?.singleOrNull() ?: return
            val fresh = envelope(current, Telephony.Sms.getDefaultSmsPackage(this)) ?: return
            if (current.postTime != sbn.postTime || fresh != original || !NotificationGate.eligible(fresh)) return
            if (!getSharedPreferences("protection", MODE_PRIVATE).getBoolean("enabled", false)) return
            // Android does not offer an atomic compare-and-cancel. A residual race must be assessed on-device.
            cancelNotification(current.key)
            val prefs = getSharedPreferences("protection", MODE_PRIVATE)
            prefs.edit().putLong("dismiss_requests", prefs.getLong("dismiss_requests", 0L) + 1L).apply()
        } catch (_: Exception) { /* Fail open; never log content or identifiers. */ }
    }
}
