package id.ncpulsa.admin.notifications

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** Receives operational FCM messages without exposing remote payload text in notifications. */
internal class NcPulsaMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        FcmTokenStore.save(this, token)
        // Registration is performed after an authenticated session is available.
        // A token refresh while logged out is retained locally and never logged.
        com.google.firebase.messaging.FirebaseMessaging.getInstance().token
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val event = message.data["event"] ?: message.data["type"]
        val channelId = AdminNotificationChannels.channelFor(event)
        val safeBody = when (channelId) {
            "ncpulsa_deposits" -> "Ada pembaruan deposit. Buka aplikasi untuk melihat detail."
            "ncpulsa_transactions" -> "Ada pembaruan transaksi. Buka aplikasi untuk melihat detail."
            "ncpulsa_chats" -> "Ada pesan baru. Buka aplikasi untuk membacanya."
            "ncpulsa_verifications" -> "Ada pembaruan verifikasi identitas. Buka aplikasi untuk melihat detail."
            "ncpulsa_security" -> "Ada pemberitahuan keamanan. Buka aplikasi untuk memeriksanya."
            else -> "Ada pemberitahuan baru. Buka aplikasi NcPulsa Admin."
        }

        AdminNotificationChannels.createAll(this)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("NcPulsa Admin")
            .setContentText(safeBody)
            .setStyle(Notification.BigTextStyle().bigText(safeBody))
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .build()
        val notificationId = message.messageId?.hashCode() ?: System.currentTimeMillis().toInt()
        manager.notify(notificationId, notification)
    }
}
