package id.ncpulsa.admin.data.users

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class AdminUsersPage(val items: List<AdminUserData>, val limit: Int, val offset: Int)

/** Paginated member data and admin actions through existing permission-checked endpoints. */
internal class AdminUsersRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun currentAdminRole(): String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun permanentlyDeleteMember(userId:String):String = withContext(Dispatchers.IO) {
        api.permanentlyDeleteMember(userId).optString("message","Akun member berhasil dihapus permanen.")
    }

    suspend fun updateUser(user: AdminUserData, name: String, email: String, phone: String, level: String, status: String) =
        withContext(Dispatchers.IO) {
            api.updateUser(user.id, name, email, phone, level, status)
        }

    suspend fun resetPassword(userId: String, password: String) = withContext(Dispatchers.IO) {
        api.resetUserPassword(userId, password)
    }

    suspend fun unlockTransactionPin(userId: String) = withContext(Dispatchers.IO) {
        api.unlockUserTransactionPin(userId)
    }

    suspend fun resetTransactionPin(userId: String) = withContext(Dispatchers.IO) {
        api.resetUserTransactionPin(userId)
    }

    suspend fun loadPage(limit: Int = 10, offset: Int = 0): AdminUsersPage = withContext(Dispatchers.IO) {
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
