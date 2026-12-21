package id.ncpulsa.admin.data.wallet

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AdminWalletRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))
    suspend fun adjust(userId: String, amount: Long, direction: String, reason: String): Long =
        withContext(Dispatchers.IO) {
            val result = api.adjustWallet(userId, amount, direction, reason)
            result.optLong("balance")
        }

    suspend fun load(limit: Int = 10, offset: Int = 0, search: String = ""): AdminWalletPage =
        withContext(Dispatchers.IO) {
            val json = api.wallets(limit, offset, search)
            val items = json.optJSONArray("items")?.let { rows ->
                (0 until rows.length()).mapNotNull { i ->
                    val row = rows.optJSONObject(i) ?: return@mapNotNull null
                    AdminWalletAccount(
                        userId = row.optString("id"), username = row.optString("username"),
                        name = row.optString("name"), email = row.optString("email"),
                        phone = row.optString("phone"), level = row.optString("level"),
                        status = row.optString("status"), balance = row.optLong("balance")
                    )
                }
            }.orEmpty()
            AdminWalletPage(items, json.optInt("limit", limit), json.optInt("offset", offset), json.optString("search"))
        }
}
