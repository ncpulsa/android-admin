package id.ncpulsa.admin.data.provider

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal class AdminProviderRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun currentAdminRole():String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun setProduction(enabled:Boolean):String = withContext(Dispatchers.IO) {
        api.setDigiflazzProduction(enabled).optString("message",if(enabled)"Mode Production aktif." else "Mode Production nonaktif.")
    }
    suspend fun saveWebhookId(value:String) = withContext(Dispatchers.IO) { api.updateDigiflazzWebhookId(value) }
    suspend fun saveWebhookSecret(value:String) = withContext(Dispatchers.IO) { api.updateDigiflazzWebhookSecret(value) }
    suspend fun pingWebhook():String = withContext(Dispatchers.IO) { api.pingDigiflazzWebhook().optString("message","Ping webhook dikirim. Periksa riwayat callback.") }
    suspend fun saveCatalogCredentials(username:String,key:String) = withContext(Dispatchers.IO) { api.saveCatalogCredentials(username,key) }
    suspend fun syncCatalog():String = withContext(Dispatchers.IO) { api.syncCatalog().optString("message","Sinkronisasi katalog selesai.") }

    suspend fun createDigiflazzDeposit(amount: Long, accountType: String, bank: String, ownerName: String): JSONObject =
        withContext(Dispatchers.IO) { api.createDigiflazzDeposit(amount, accountType, bank, ownerName) }

    suspend fun setDigiflazzDepositStatus(refId: String, status: String): JSONObject =
        withContext(Dispatchers.IO) { api.setDigiflazzDepositStatus(refId, status) }

    suspend fun digiflazzBalance(): DigiflazzBalance = withContext(Dispatchers.IO) {
        val payload = api.digiflazzBalance()
        // Worker GET /api/provider/digiflazz/balance returns `balance` (not `deposit`).
        // Keep `deposit` as a compatibility fallback for older relay responses.
        val amount = when {
            payload.has("balance") && !payload.isNull("balance") -> payload.optDouble("balance", Double.NaN)
            payload.has("deposit") && !payload.isNull("deposit") -> payload.optDouble("deposit", Double.NaN)
            else -> Double.NaN
        }
        require(amount.isFinite() && amount >= 0.0) {
            payload.optString("message").ifBlank { "Server tidak mengirim nilai saldo Digiflazz yang valid." }
        }
        DigiflazzBalance(amount, payload.optString("mode").ifBlank {
            if (payload.optBoolean("live")) "production" else "unknown"
        },
            payload.optString("message").ifBlank { "Saldo berhasil dibaca." })
    }

    suspend fun digiflazzSnapshot(): DigiflazzProviderSnapshot = withContext(Dispatchers.IO) {
        // These independent, read-only requests can share one screen-load window.
        // Launch them together instead of waiting for five network round trips in series.
        val statusRequest = async { api.digiflazzStatus() }
        val controlRequest = async { api.digiflazzControl() }
        val credentialsRequest = async { api.digiflazzCredentials() }
        val callbackRequest = async { api.digiflazzCallbackStatus() }
        val logsRequest = async { api.digiflazzLogs() }
        val statusJson = statusRequest.await()
        val controlJson = controlRequest.await()
        val credentials = credentialsRequest.await()
        val callbackJson = callbackRequest.await()
        val logsJson = logsRequest.await()
        val checksJson = statusJson.optJSONObject("checks") ?: JSONObject()
        val checks = checksJson.keys().asSequence().map { key ->
            ProviderCheck(key, checksJson.optBoolean(key))
        }.toList()
        val recent = callbackJson.optJSONArray("recent")
        val callbackLogs = recent?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val row = arr.optJSONObject(i) ?: return@mapNotNull null
            ProviderLog(row.optString("id"), "", row.optString("request_ref"),
                row.optInt("http_status"), 0L, row.optString("created_at"), "")
        } }.orEmpty()
        DigiflazzProviderSnapshot(
            status = DigiflazzStatus(statusJson.optString("state"), statusJson.optString("message"),
                statusJson.optBoolean("productionEnabled"), statusJson.optBoolean("connectionReady"),
                statusJson.optBoolean("primaryRouteActive"), statusJson.optString("checkedAt"), checks),
            productionEnabled = controlJson.optBoolean("productionEnabled"),
            updatedAt = controlJson.optString("updatedAt"),
            updatedBy = controlJson.optString("updatedBy"),
            credentialsConfigured = credentials.optBoolean("productionConfigured"),
            username = credentials.optString("username"),
            callback = DigiflazzCallbackInfo(callbackJson.optString("endpoint"),
                callbackJson.optBoolean("tokenConfigured"), callbackJson.optBoolean("webhookIdConfigured"),
                callbackJson.optBoolean("callbackReady"), callbackJson.optString("authMode"), callbackLogs),
            logs = parseLogs(logsJson)
        )
    }

    suspend fun catalogSnapshot(): Pair<CatalogProviderInfo, List<ProviderLog>> = withContext(Dispatchers.IO) {
        // Credentials metadata and logs are independent GETs; overlap their latency.
        val credentialsRequest = async { api.catalogCredentials() }
        val logsRequest = async { api.catalogLogs() }
        val credentials = credentialsRequest.await()
        val logs = logsRequest.await()
        CatalogProviderInfo(credentials.optString("username"), credentials.optBoolean("configured"),
            credentials.optString("mode"), credentials.optString("endpoint")) to parseCatalogLogs(logs)
    }

    private fun parseLogs(json: JSONObject): List<ProviderLog> {
        val rows = json.optJSONArray("items")
        return rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val row = arr.optJSONObject(i) ?: return@mapNotNull null
            val requestRef = row.optString("request_ref")
            if (requestRef.startsWith("deposit-reservation:")) return@mapNotNull null
            val responseBody = runCatching { JSONObject(row.optString("response_body")) }.getOrNull()
            val ticketData = responseBody?.optJSONObject("data") ?: responseBody
            val rawAmount = ticketData?.opt("amount")?.toString().orEmpty().takeIf { it != "null" }.orEmpty()
            ProviderLog(row.optString("id"), row.optString("mode"), requestRef.substringAfterLast(':'),
                row.optInt("http_status"), row.optLong("duration_ms"), row.optString("created_at"), "",
                row.optString("deposit_status"), row.optString("deposit_resolved_at"), row.optString("deposit_failure_stage"),
                ticketData?.optString("account_no").orEmpty(), rawAmount,
                ticketData?.optString("bank").orEmpty(), ticketData?.optString("payment_method").orEmpty(),
                ticketData?.optString("notes").orEmpty())
        } }?.take(100).orEmpty()
    }

    private fun parseCatalogLogs(json: JSONObject): List<ProviderLog> {
        val rows = json.optJSONArray("items")
        return rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val row = arr.optJSONObject(i) ?: return@mapNotNull null
            ProviderLog(row.optString("id"), row.optString("status"), "", 0,
                0L, row.optString("created_at"), row.optString("summary"))
        } }?.take(20).orEmpty()
    }
}
