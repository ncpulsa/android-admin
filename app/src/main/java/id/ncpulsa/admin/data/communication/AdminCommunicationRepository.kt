package id.ncpulsa.admin.data.communication

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AdminCommunicationRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun otpProviders(): List<WhatsAppOtpProvider> = withContext(Dispatchers.IO) {
        val rows = api.whatsappOtpProviders().optJSONArray("items")
        rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val r = arr.optJSONObject(i) ?: return@mapNotNull null
            WhatsAppOtpProvider(r.optString("id"), r.optString("provider_name"),
                r.optString("provider_type"), r.optString("api_url"), r.optString("method"),
                r.optInt("enabled") == 1, r.optInt("priority"), r.optInt("token_saved") == 1)
        } }.orEmpty()
    }

    suspend fun gatewayStatus(): WhatsAppGatewayStatus = withContext(Dispatchers.IO) {
        val json = api.whatsappGatewayConfig()
        WhatsAppGatewayStatus(json.optBoolean("configured"), json.optString("gateway_url"),
            json.optBoolean("secret_saved"))
    }

    suspend fun currentAdminRole(): String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun updateCustomerService(number:String) = withContext(Dispatchers.IO) { api.updateCustomerServiceNumber(number) }

    suspend fun customerService(): CustomerServiceStatus = withContext(Dispatchers.IO) {
        val json = api.customerServiceNumber()
        CustomerServiceStatus(json.optString("whatsapp_number"))
    }

    suspend fun currentAdminRole(): String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun updateEmailBridge(secret:String) = withContext(Dispatchers.IO) { api.updateEmailBridgeConfig(secret) }

    suspend fun testEmail(to:String):String = withContext(Dispatchers.IO) {
        api.testEmailBridge(to).optString("message","Email percobaan berhasil dikirim.")
    }

    suspend fun emailStatus(): EmailBridgeStatus = withContext(Dispatchers.IO) {
        val json = api.emailBridgeStatus()
        EmailBridgeStatus(json.optBoolean("configured"), json.optString("bridge_url"),
            json.optString("smtp_user"), json.optBoolean("secret_saved"),
            json.optString("smtp_host"), json.optInt("smtp_port"),
            json.optString("encryption"), json.optString("smtp_config_source"))
    }
}
