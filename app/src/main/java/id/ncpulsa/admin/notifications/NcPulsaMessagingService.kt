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
        val depositTitle = when (event) {
            "deposit.created", "deposit_pending" -> "Deposit baru masuk"
            "deposit.approved" -> "Deposit disetujui"
            "deposit.rejected" -> "Deposit ditolak"
            else -> "Pembaruan deposit"
        }
        // Never expose member identifiers, deposit amounts, balances, or remote
        // message text in local notifications, including when the app is unlocked.
        val title = when {
            channelId == "ncpulsa_deposits" -> depositTitle
            channelId == "ncpulsa_chats" -> "Pesan Live Chat baru"
            channelId == "ncpulsa_verifications" -> "Verifikasi identitas baru"
            event == "login_alert" -> "Login admin terdeteksi"
            else -> "NcPulsa Admin"
        }
        val safeBody = when (channelId) {
            "ncpulsa_deposits" -> when (event) {
                "deposit.created", "deposit_pending" -> "Ada deposit baru yang menunggu pemeriksaan."
                "deposit.approved" -> "Status deposit telah disetujui."
                "deposit.rejected" -> "Status deposit telah ditolak."
                else -> "Ada pembaruan deposit. Buka aplikasi untuk melihat detail."
            }
            "ncpulsa_transactions" -> "Ada pembaruan transaksi. Buka aplikasi untuk melihat detail."
            "ncpulsa_chats" -> "Ada pesan baru. Buka aplikasi untuk membacanya."
            "ncpulsa_verifications" -> "Ada pembaruan verifikasi identitas. Buka aplikasi untuk melihat detail."
            "ncpulsa_security" -> when (event) {
                "login_alert" -> "Ada login admin berhasil. Jika bukan Anda, segera periksa keamanan akun."
                else -> "Ada pemberitahuan keamanan. Buka aplikasi untuk memeriksanya."
            }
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
            .setSmallIcon(id.ncpulsa.admin.R.drawable.ic_stat_ncpulsa)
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
