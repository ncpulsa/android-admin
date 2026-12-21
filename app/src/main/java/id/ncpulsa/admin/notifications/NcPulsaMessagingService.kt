package id.ncpulsa.admin.notifications

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.google.firebase.messaging.FirebaseMessagingService
import id.ncpulsa.admin.data.auth.AdminAuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.google.firebase.messaging.RemoteMessage

/** Receives operational FCM messages and registers refreshed tokens for a signed-in admin. */
internal class NcPulsaMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        FcmTokenStore.save(this, token)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            AdminAuthRepository(this@NcPulsaMessagingService).registerCurrentDevice()
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = message.notification?.title ?: data["title"] ?: "NcPulsa Admin"
        val body = message.notification?.body
            ?: data["body"]
            ?: data["message"]
            ?: "Ada pemberitahuan baru dari NcPulsa."

        AdminNotificationChannels.createAll(this)
        val channelId = AdminNotificationChannels.channelFor(data["event"] ?: data["type"])
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .build()
        manager.notify(message.messageId?.hashCode() ?: System.currentTimeMillis().toInt(), notification)
    }
}
