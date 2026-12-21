package id.ncpulsa.admin.data.reports

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AdminReportsRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))
    suspend fun exportCsv(from:String,to:String):String = withContext(Dispatchers.IO) { api.transactionReportCsv(from,to) }

    suspend fun load(from: String, to: String): AdminReportData = withContext(Dispatchers.IO) {
        val json = api.reportSummary(from, to)
        fun rows(key: String): List<ReportRow> = json.optJSONArray(key)?.let { arr ->
            (0 until arr.length()).mapNotNull { i ->
                val r = arr.optJSONObject(i) ?: return@mapNotNull null
                ReportRow(r.optString("status"), r.optInt("count"), r.optLong("amount", r.optLong("sales")), r.optLong("profit"))
            }
        }.orEmpty()
        val period = json.optJSONObject("period")
        val users = json.optJSONArray("users")?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val r = arr.optJSONObject(i) ?: return@mapNotNull null
            ReportUserLevel(r.optString("level"), r.optInt("count"))
        } }.orEmpty()
        val best = json.optJSONArray("best_sellers")?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val r = arr.optJSONObject(i) ?: return@mapNotNull null
            ReportBestSeller(r.optString("name"), r.optInt("sold"), r.optLong("revenue"))
        } }.orEmpty()
        AdminReportData(period?.optString("from") ?: from, period?.optString("to") ?: to,
            rows("transactions"), rows("deposits"), rows("commissions"), users, best)
    }
}
