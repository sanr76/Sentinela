package pt.filtro.spam

import android.app.Notification
import android.provider.Telephony
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class SmsFilter : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val isSms = sbn.packageName == Telephony.Sms.getDefaultSmsPackage(this)
        if (!isSms && sbn.packageName !in listOf("com.whatsapp", "com.whatsapp.w4b")) return
        if (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val extras = sbn.notification.extras
        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val rules = Rules(this)
        val isNumber = sender.matches(Regex("[+\\d\\s()\\-]+"))
        if ((isNumber && rules.isBlockedNumber(sender)) ||
            rules.hasBlockedWord("$sender $text")) {
            cancelNotification(sbn.key)
        } else {
            Guard.check(this, sbn.key.hashCode(), sender, text)
        }
    }
}
