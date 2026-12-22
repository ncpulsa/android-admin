package id.ncpulsa.admin.data.audit

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AdminAuditRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))
    suspend fun load(limit: Int = 100): List<AdminAuditEntry> = withContext(Dispatchers.IO) {
        val json = api.auditLogs(limit)
        json.optJSONArray("items")?.let { rows -> (0 until rows.length()).mapNotNull { i ->
            val r = rows.optJSONObject(i) ?: return@mapNotNull null
            val adminName = sequenceOf("admin", "username", "admin_username", "display_name")
                .mapNotNull { key ->
                    r.optString(key).trim().takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
                }
                .firstOrNull()
                .orEmpty()
            AdminAuditEntry(
                r.optString("id"),
                r.optString("action"),
                r.optString("entity"),
                r.optString("entity_id"),
                adminName,
                r.optString("created_at")
            )
        } }.orEmpty()
    }
}
