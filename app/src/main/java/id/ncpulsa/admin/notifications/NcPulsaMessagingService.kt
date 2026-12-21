package id.ncpulsa.admin.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.Context
import android.os.Build
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import id.ncpulsa.admin.data.auth.AdminAuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/** Receives operational FCM messages without exposing remote payload text in notifications. */
internal class NcPulsaMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        FcmTokenStore.save(this, token)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            AdminAuthRepository(this@NcPulsaMessagingService).registerCurrentDevice()
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val event = message.data["event"] ?: message.data["type"]
        val channelId = AdminNotificationChannels.channelFor(event)
        val amount = message.data["amount"]?.toLongOrNull()?.takeIf { it >= 0 }
        val username = message.data["username"]?.filter { it.isLetterOrDigit() || it in "._-" }?.take(32).orEmpty()
        val amountLabel = amount?.let { "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(it) }
        val depositTitle = when (event) {
            "deposit.created", "deposit_pending" -> "Deposit baru masuk"
            "deposit.approved" -> "Deposit disetujui"
            "deposit.rejected" -> "Deposit ditolak"
            else -> "Pembaruan deposit"
        }
        val depositBody = listOfNotNull(amountLabel, username.takeIf { it.isNotBlank() }?.let { "@$it" },
            if (event == "deposit.created" || event == "deposit_pending") "Menunggu persetujuan" else null).joinToString(" • ")
        val title = if (channelId == "ncpulsa_deposits") depositTitle else "NcPulsa Admin"
        val safeBody = when (channelId) {
            "ncpulsa_deposits" -> depositBody.ifBlank { "Ada pembaruan deposit. Buka aplikasi untuk melihat detail." }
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
        val openAppIntent = Intent(this, id.ncpulsa.admin.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            this,
            notificationIdFor(event),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(contentIntent)
            .setContentTitle(title)
            .setContentText(safeBody)
            .setStyle(Notification.BigTextStyle().bigText(safeBody))
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .build()
        val notificationId = message.messageId?.hashCode() ?: System.currentTimeMillis().toInt()
        manager.notify(notificationId, notification)
    }

    private fun notificationIdFor(event: String?): Int = event?.hashCode() ?: 0
}
