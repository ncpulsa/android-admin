package id.ncpulsa.admin.data.deposits

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Access to existing deposit list and decision endpoints. */
internal class AdminDepositsRepository(context: Context) {
    private val context = context.applicationContext
    private val api = AdminApiClient(AdminSessionStore(this.context))
    suspend fun decide(id: String, decision: String, note: String) = withContext(Dispatchers.IO) {
        require(id.isNotBlank() && decision in setOf("approved", "rejected") && note.length <= 500)
        api.decideDeposit(id, decision, note)
    }

    suspend fun loadPage(limit: Int = 10, offset: Int = 0, status: String = "all"): AdminDepositsPage =
        withContext(Dispatchers.IO) {
            require(limit in 1..100 && offset >= 0)
            require(status in setOf("all", "pending", "approved", "rejected", "cancelled", "expired"))
            val payload = api.deposits(limit, offset, status)
            val items = payload.optJSONArray("items")?.let { rows ->
                (0 until rows.length()).mapNotNull { index ->
                    val row = rows.optJSONObject(index) ?: return@mapNotNull null
                    AdminDepositData(
                        id = row.optString("id"), userId = row.optString("user_id"),
                        username = row.optString("username"), amount = row.optLong("amount"),
                        status = row.optString("status"), expiresAt = row.optString("expires_at"),
                        createdAt = row.optString("created_at"), updatedAt = row.optString("updated_at"),
                        adminNote = row.optString("admin_note"),
                        hasProof = row.optBoolean("has_proof")
                    )
                }
            }.orEmpty()
            val summary = payload.optJSONObject("summary")
            AdminDepositsPage(
                items = items,
                summary = AdminDepositSummary(
                    total = summary?.optInt("total") ?: 0, pending = summary?.optInt("pending") ?: 0,
                    approved = summary?.optInt("approved") ?: 0, rejected = summary?.optInt("rejected") ?: 0,
                    cancelled = summary?.optInt("cancelled") ?: 0, expired = summary?.optInt("expired") ?: 0
                ),
                limit = payload.optInt("limit", limit), offset = payload.optInt("offset", offset)
            )
        }
}
