package id.ncpulsa.admin.data.dashboard

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import id.ncpulsa.admin.data.network.AdminIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Loads dashboard data without allowing UI components to access HTTP directly. */
internal class AdminDashboardRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun load(currentAdmin: AdminIdentity): AdminDashboardData = withContext(Dispatchers.IO) {
        val payload = api.dashboard()
        AdminDashboardData(
            totalUsers = payload.optLong("users"),
            activeUsers = payload.optLong("active_users"),
            agents = payload.optLong("agents"),
            resellers = payload.optLong("resellers"),
            products = payload.optLong("products"),
            transactionsToday = payload.optLong("transactions_today"),
            successfulToday = payload.optLong("success_today"),
            pendingToday = payload.optLong("pending_today"),
            failedToday = payload.optLong("failed_today"),
            depositsPending = payload.optLong("deposits_pending"),
            totalWalletBalance = payload.optLong("total_wallet_balance"),
            totalDeposits = payload.optLong("total_deposits"),
            totalCommissions = payload.optLong("total_commissions"),
            revenueToday = payload.optLong("revenue_today"),
            profitToday = payload.optLong("profit_today"),
            recentActivity = payload.optJSONArray("recent_activity")?.let { rows ->
                (0 until rows.length()).mapNotNull { index ->
                    rows.optJSONObject(index)?.let { parseActivity(it, currentAdmin) }
                }
            }.orEmpty()
        )
    }

    private fun parseActivity(row: JSONObject, currentAdmin: AdminIdentity): AdminDashboardActivity {
        val adminId = row.optString("admin_id").trim()
        val actorName = sequenceOf("admin_username", "username", "admin", "display_name")
            .mapNotNull { key ->
                row.optString(key).trim().takeIf {
                    it.isNotEmpty() && !it.equals("null", ignoreCase = true)
                }
            }
            .firstOrNull()
            // Older dashboard payloads only contain admin_id. Resolve the active
            // admin locally when the ID matches the authenticated identity.
            ?: currentAdmin.username.takeIf { adminId.isNotBlank() && adminId == currentAdmin.id }
            ?: adminId

        return AdminDashboardActivity(
            id = row.optString("id"),
            action = row.optString("action"),
            adminName = actorName,
            createdAt = row.optString("created_at")
        )
    }
}
