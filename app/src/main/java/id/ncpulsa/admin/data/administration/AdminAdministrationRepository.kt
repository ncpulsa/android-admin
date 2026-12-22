package id.ncpulsa.admin.data.administration

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

internal class AdminAdministrationRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun currentAdminRole(): String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun updateDriveConfig(clientId:String,clientSecret:String):String = withContext(Dispatchers.IO) {
        api.updateGoogleDriveConfig(clientId,clientSecret).optString("message","Kredensial Google Drive berhasil disimpan.")
    }

    suspend fun startDriveOAuth(): String = withContext(Dispatchers.IO) {
        api.googleDriveOAuthStartUrl()
    }

    suspend fun disconnectDrive():String = withContext(Dispatchers.IO) {
        api.disconnectGoogleDrive().optString("message","Google Drive berhasil dilepas.")
    }

    suspend fun driveStatus(): DriveAdminStatus = withContext(Dispatchers.IO) {
        val configRequest = async { api.googleDriveConfig() }
        val statusRequest = async { api.googleDriveStatus() }
        val config = configRequest.await()
        val status = statusRequest.await()
        DriveAdminStatus(
            config.optBoolean("configured"), status.optBoolean("connected"),
            config.optString("client_id"), config.optBoolean("secret_saved"),
            status.optString("google_email", config.optString("google_email")),
            status.optString("message", "Status Google Drive belum tersedia.")
        )
    }

    suspend fun createAdmin(username: String, displayName: String, email: String, password: String, roleId: String) = withContext(Dispatchers.IO) {
        api.createManagedAdmin(username, displayName, email, password, roleId)
    }

    suspend fun updateAdmin(id: String, roleId: String, status: String) = withContext(Dispatchers.IO) {
        api.updateManagedAdmin(id, roleId, status)
    }

    suspend fun admins(): Pair<List<ManagedAdmin>, List<AdminRole>> = withContext(Dispatchers.IO) {
        val json = api.adminManagement()
        val admins = json.optJSONArray("admins")?.let { rows -> (0 until rows.length()).mapNotNull { i ->
            val r=rows.optJSONObject(i) ?: return@mapNotNull null
            ManagedAdmin(r.optString("id"),r.optString("username"),r.optString("display_name"),
                r.optString("email"),r.optString("status"),r.optString("role_id"),
                r.optString("role_name"),r.optString("last_login_at"))
        } }.orEmpty()
        val roles = json.optJSONArray("roles")?.let { rows -> (0 until rows.length()).mapNotNull { i ->
            val r=rows.optJSONObject(i) ?: return@mapNotNull null
            AdminRole(r.optString("id"),r.optString("name"),r.optString("description"))
        } }.orEmpty()
        admins to roles
    }

    suspend fun decideDeletion(id: String, decision: String, note: String) = withContext(Dispatchers.IO) { api.decideAccountDeletion(id, decision, note) }

    suspend fun completeDeletion(id: String) = withContext(Dispatchers.IO) { api.completeAccountDeletion(id) }

    suspend fun deletionRequests(status: String): List<AccountDeletionRequest> = withContext(Dispatchers.IO) {
        val rows=api.accountDeletionRequests(status).optJSONArray("items")
        rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val r=arr.optJSONObject(i) ?: return@mapNotNull null
            AccountDeletionRequest(r.optString("id"),r.optString("user_id"),r.optString("username"),
                r.optString("name"),r.optString("email"),r.optString("phone"),r.optString("reason"),
                r.optString("status"),r.optString("admin_note"),r.optString("requested_at"),
                r.optString("reviewed_at"),r.optString("completed_at"),r.optLong("wallet_balance"),
                r.optLong("commission_balance"))
        } }.orEmpty()
    }
}
