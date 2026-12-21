package id.ncpulsa.admin.data.users

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class AdminUsersPage(val items: List<AdminUserData>, val limit: Int, val offset: Int)

/** Read-only, paginated access to the existing admin users endpoint. */
internal class AdminUsersRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun loadPage(limit: Int = 50, offset: Int = 0): AdminUsersPage = withContext(Dispatchers.IO) {
        require(limit in 1..100 && offset >= 0)
        val payload = api.users(limit, offset)
        val items = payload.optJSONArray("items")?.let { rows ->
            (0 until rows.length()).mapNotNull { index ->
                val row = rows.optJSONObject(index) ?: return@mapNotNull null
                AdminUserData(
                    id = row.optString("id"),
                    username = row.optString("username"),
                    name = row.optString("name").ifBlank { row.optString("username") },
                    email = row.optString("email"),
                    phone = row.optString("phone"),
                    level = row.optString("level"),
                    status = row.optString("status"),
                    balance = row.optLong("balance"),
                    isDemo = row.optInt("is_demo") == 1
                )
            }
        }.orEmpty()
        AdminUsersPage(items, payload.optInt("limit", limit), payload.optInt("offset", offset))
    }
}
