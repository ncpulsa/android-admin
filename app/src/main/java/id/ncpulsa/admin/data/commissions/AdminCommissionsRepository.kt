package id.ncpulsa.admin.data.commissions

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AdminCommissionsRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))
    suspend fun saveSettings(user:Long,agen:Long,reseller:Long) = withContext(Dispatchers.IO) {
        api.updateCommissionSettings(user,agen,reseller)
    }

    suspend fun load(): AdminCommissionsData = withContext(Dispatchers.IO) {
        val json = api.commissions()
        fun array(name: String) = json.optJSONArray(name)
        val items = array("items")?.let { rows -> (0 until rows.length()).mapNotNull { i ->
            val r = rows.optJSONObject(i) ?: return@mapNotNull null
            AdminCommissionItem(r.optString("id"), r.optString("user_id"), r.optString("username"),
                r.optString("user_name"), r.optString("user_level"), r.optString("transaction_id"),
                r.optString("provider_ref"), r.optString("destination"), r.optString("product_name"),
                r.optLong("amount"), r.optString("status"), r.optString("created_at"))
        } }.orEmpty()
        val exchanges = array("exchanges")?.let { rows -> (0 until rows.length()).mapNotNull { i ->
            val r = rows.optJSONObject(i) ?: return@mapNotNull null
            AdminCommissionExchange(r.optString("id"), r.optString("user_id"), r.optString("username"),
                r.optString("user_name"), r.optString("phone"), r.optLong("amount"),
                r.optString("status"), r.optString("created_at"))
        } }.orEmpty()
        val resellers = array("resellers")?.let { rows -> (0 until rows.length()).mapNotNull { i ->
            val r = rows.optJSONObject(i) ?: return@mapNotNull null
            AdminCommissionReseller(r.optString("id"), r.optString("username"), r.optString("name"),
                r.optString("phone"), r.optString("level"), r.optString("status"), r.optString("upline_id"),
                r.optInt("downline_count"), r.optLong("commission_total"))
        } }.orEmpty()
        val summary = json.optJSONObject("summary")
        val settings = json.optJSONObject("commission_settings")
        AdminCommissionsData(
            items, exchanges, resellers,
            AdminCommissionSettings(settings?.optLong("user") ?: 0, settings?.optLong("agen") ?: 0,
                settings?.optLong("reseller") ?: 0),
            AdminCommissionSummary(summary?.optInt("commission_count") ?: 0,
                summary?.optLong("approved_amount") ?: 0, summary?.optLong("pending_amount") ?: 0,
                summary?.optInt("reseller_count") ?: 0),
            json.optLong("minimum_purchase", 5000), json.optLong("minimum_exchange", 500)
        )
    }
}
