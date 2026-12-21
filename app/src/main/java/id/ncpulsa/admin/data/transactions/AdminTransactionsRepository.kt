package id.ncpulsa.admin.data.transactions

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Read-only access to transaction records. No recheck or decision endpoint is called here. */
internal class AdminTransactionsRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun loadPage(
        limit: Int = 50,
        offset: Int = 0,
        status: String = ""
    ): AdminTransactionsPage = withContext(Dispatchers.IO) {
        require(limit in 1..100 && offset >= 0)
        require(status.isBlank() || status in setOf("pending", "success", "failed"))
        val payload = api.transactions(limit, offset, status)
        val items = payload.optJSONArray("items")?.let { rows ->
            (0 until rows.length()).mapNotNull { index ->
                val row = rows.optJSONObject(index) ?: return@mapNotNull null
                AdminTransactionData(
                    id = row.optString("id"),
                    providerRef = row.optString("provider_ref"),
                    costPrice = row.optLong("cost_price"),
                    username = row.optString("username"),
                    productName = row.optString("product_name"),
                    destination = row.optString("destination"),
                    sellingPrice = row.optLong("selling_price"),
                    profit = row.optLong("profit"),
                    status = row.optString("status"),
                    serialNumber = row.optString("serial_number"),
                    providerMessage = row.optString("provider_message"),
                    createdAt = row.optString("created_at"),
                    updatedAt = row.optString("updated_at")
                )
            }
        }.orEmpty()
        AdminTransactionsPage(
            items = items,
            total = payload.optInt("total"),
            limit = payload.optInt("limit", limit),
            offset = payload.optInt("offset", offset)
        )
    }
}
