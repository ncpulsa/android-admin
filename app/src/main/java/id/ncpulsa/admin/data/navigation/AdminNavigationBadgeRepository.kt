package id.ncpulsa.admin.data.navigation

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads authoritative server totals for the three primary navigation badges.
 * Chat count intentionally means tickets in status "new", not unread messages.
 */
internal class AdminNavigationBadgeRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun depositPendingCount(): Int = withContext(Dispatchers.IO) {
        api.deposits(limit = 1, offset = 0, status = "pending")
            .optJSONObject("summary")?.optInt("pending")?.coerceAtLeast(0) ?: 0
    }

    suspend fun transactionPendingCount(): Int = withContext(Dispatchers.IO) {
        api.transactions(limit = 1, offset = 0, status = "pending")
            .optInt("total").coerceAtLeast(0)
    }

    suspend fun newChatTicketCount(): Int = withContext(Dispatchers.IO) {
        val payload = api.chatTickets(limit = 100, status = "new")
        val total = payload.optInt("total", -1)
        if (total >= 0) total else payload.optJSONArray("items")?.length() ?: 0
    }
}

internal data class AdminNavigationBadgeCounts(
    val depositPending: Int = 0,
    val transactionPending: Int = 0,
    val newChatTickets: Int = 0
)
