package id.ncpulsa.admin.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/** Owns notification channel IDs and routes backend event codes to Android channels. */
internal object AdminNotificationChannels {
    const val GENERAL = "ncpulsa_general"
    private const val DEPOSITS = "ncpulsa_deposits"
    private const val TRANSACTIONS = "ncpulsa_transactions"
    private const val CHATS = "ncpulsa_chats"
    private const val VERIFICATIONS = "ncpulsa_verifications"
    private const val SECURITY = "ncpulsa_security"

    fun channelFor(eventType: String?): String = when (eventType?.lowercase()) {
        "deposit", "deposit_new", "deposit_pending", "deposit_approved", "deposit_rejected", "deposit.created", "deposit.approved", "deposit.rejected" -> DEPOSITS
        "transaction", "transaction_success", "transaction_failed", "transaction_pending" -> TRANSACTIONS
        "chat", "chat_message", "new_chat_message", "support_new_ticket", "support_new_message" -> CHATS
        "verification", "identity_verification", "verification_request", "identity_verification_pending" -> VERIFICATIONS
        "security", "security_event", "login_alert", "admin_login_rate_limited" -> SECURITY
        else -> GENERAL
    }

    fun createAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(GENERAL, "Notifikasi umum", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(DEPOSITS, "Deposit", NotificationManager.IMPORTANCE_HIGH),
                NotificationChannel(TRANSACTIONS, "Transaksi", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(CHATS, "Pesan chat", NotificationManager.IMPORTANCE_HIGH),
                NotificationChannel(VERIFICATIONS, "Verifikasi identitas", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(SECURITY, "Keamanan akun", NotificationManager.IMPORTANCE_HIGH)
            )
        )
    }
}
