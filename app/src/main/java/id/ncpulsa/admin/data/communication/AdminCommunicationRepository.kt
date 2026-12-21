package id.ncpulsa.admin.data.communication

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AdminCommunicationRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun addOtpProvider(name:String,type:String,endpoint:String,method:String,token:String,enabled:Boolean,priority:Int,authHeader:String,authPrefix:String,contentType:String,bodyTemplate:String,queryTemplate:String) = withContext(Dispatchers.IO) {
        api.addWhatsAppOtpProvider(name,type,endpoint,method,token,enabled,priority,authHeader,authPrefix,contentType,bodyTemplate,queryTemplate)
    }

    suspend fun updateOtpProvider(id:String,name:String,endpoint:String,method:String,token:String,enabled:Boolean,priority:Int,authHeader:String,authPrefix:String,contentType:String,bodyTemplate:String,queryTemplate:String) = withContext(Dispatchers.IO) {
        api.updateWhatsAppOtpProvider(id,name,endpoint,method,token,enabled,priority,authHeader,authPrefix,contentType,bodyTemplate,queryTemplate)
    }

    suspend fun deleteOtpProvider(id:String) = withContext(Dispatchers.IO) { api.deleteWhatsAppOtpProvider(id) }

    suspend fun testOtpProvider(phone:String):String = withContext(Dispatchers.IO) {
        api.testWhatsAppOtpProvider(phone).optString("message","Tes pengiriman berhasil.")
    }

    suspend fun currentAdminRole():String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun otpProviders(): List<WhatsAppOtpProvider> = withContext(Dispatchers.IO) {
        val rows = api.whatsappOtpProviders().optJSONArray("items")
        rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val r = arr.optJSONObject(i) ?: return@mapNotNull null
            WhatsAppOtpProvider(r.optString("id"), r.optString("provider_name"),
                r.optString("provider_type"), r.optString("api_url"), r.optString("method"),
                r.optInt("enabled") == 1, r.optInt("priority"), r.optInt("token_saved") == 1,
                r.optJSONObject("config")?.optString("auth_header") ?: "Authorization",
                r.optJSONObject("config")?.optString("auth_prefix") ?: "",
                r.optJSONObject("config")?.optString("content_type") ?: "application/json",
                r.optJSONObject("config")?.optString("body_template") ?: "",
                r.optJSONObject("config")?.optString("query_template") ?: "")
        } }.orEmpty()
    }

    suspend fun gatewayStatus(): WhatsAppGatewayStatus = withContext(Dispatchers.IO) {
        val json = api.whatsappGatewayConfig()
        WhatsAppGatewayStatus(json.optBoolean("configured"), json.optString("gateway_url"),
            json.optBoolean("secret_saved"))
    }

    suspend fun updateGateway(url:String,secret:String) = withContext(Dispatchers.IO) { api.updateWhatsAppGatewayConfig(url,secret) }
    suspend fun testGateway():String = withContext(Dispatchers.IO) { api.testWhatsAppGateway().optString("message","Gateway berhasil diuji.") }
    suspend fun gatewayRuntimeStatus():String = withContext(Dispatchers.IO) { api.whatsappGatewayRuntimeStatus().toString() }
    suspend fun connectGateway():String = withContext(Dispatchers.IO) { api.connectWhatsAppGateway().toString() }
    suspend fun disconnectGateway():String = withContext(Dispatchers.IO) { api.disconnectWhatsAppGateway().toString() }


    suspend fun updateCustomerService(number:String) = withContext(Dispatchers.IO) { api.updateCustomerServiceNumber(number) }

    suspend fun customerService(): CustomerServiceStatus = withContext(Dispatchers.IO) {
        val json = api.customerServiceNumber()
        CustomerServiceStatus(json.optString("whatsapp_number"))
    }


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
