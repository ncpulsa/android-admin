package id.ncpulsa.admin.data.provider

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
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
        val statusJson = api.digiflazzStatus()
        val controlJson = api.digiflazzControl()
        val credentials = api.digiflazzCredentials()
        val callbackJson = api.digiflazzCallbackStatus()
        val logsJson = api.digiflazzLogs()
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
        val credentials = api.catalogCredentials()
        val logs = api.catalogLogs()
        CatalogProviderInfo(credentials.optString("username"), credentials.optBoolean("configured"),
            credentials.optString("mode"), credentials.optString("endpoint")) to parseCatalogLogs(logs)
    }

    private fun parseLogs(json: JSONObject): List<ProviderLog> {
        val rows = json.optJSONArray("items")
        return rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val row = arr.optJSONObject(i) ?: return@mapNotNull null
            ProviderLog(row.optString("id"), row.optString("mode"), row.optString("request_ref"),
                row.optInt("http_status"), row.optLong("duration_ms"), row.optString("created_at"), "")
        } }?.take(50).orEmpty()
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
