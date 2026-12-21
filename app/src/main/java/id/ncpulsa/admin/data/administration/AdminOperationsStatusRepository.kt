package id.ncpulsa.admin.data.administration

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class ChatAiStatus(
    val configured: Boolean,
    val enabled: Boolean,
    val model: String,
    val fallbackModel: String
)

internal data class IdentitySecurityStatus(
    val configured: Boolean,
    val source: String,
    val canSet: Boolean
)

internal data class DemoAccountStatus(
    val exists: Boolean,
    val username: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val status: String = "",
    val walletBalance: Long = 0,
    val transactionCount: Int = 0,
    val financialActivityCount: Int = 0
)

internal class AdminOperationsStatusRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun currentAdminRole(): String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun chatAiStatus(): ChatAiStatus = withContext(Dispatchers.IO) {
        val json = api.supportAiSettings()
        ChatAiStatus(
            configured = json.optBoolean("configured"),
            enabled = json.optBoolean("enabled"),
            model = json.optString("model"),
            fallbackModel = json.optString("fallback_model")
        )
    }

    suspend fun updateChatAi(apiKey:String,enabled:Boolean):ChatAiStatus = withContext(Dispatchers.IO) {
        val json=api.updateSupportAiSettings(apiKey,enabled)
        ChatAiStatus(json.optBoolean("configured"),json.optBoolean("enabled"),"gemini-3.8-flash","gemini-3.5-flash-lite")
    }

    suspend fun testChatAi():String = withContext(Dispatchers.IO) {
        api.testSupportAiConnection().optString("message","Koneksi AI berhasil diuji.")
    }

    suspend fun setIdentitySecuritySecret(secret:String):String = withContext(Dispatchers.IO) {
        api.setIdentitySecuritySecret(secret).optString("message","Secret keamanan berhasil disimpan.")
    }

    suspend fun identitySecurityStatus(): IdentitySecurityStatus = withContext(Dispatchers.IO) {
        val json = api.identitySecurityStatus()
        IdentitySecurityStatus(
            configured = json.optBoolean("configured"),
            source = json.optString("source"),
            canSet = json.optBoolean("can_set")
        )
    }

    suspend fun createOrResetDemoAccount(password:String):String = withContext(Dispatchers.IO) {
        api.createOrResetDemoAccount(password).optString("message","Akun demo berhasil disimpan.")
    }

    suspend fun currentAdminRole():String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun demoAccountStatus(): DemoAccountStatus = withContext(Dispatchers.IO) {
        val json = api.demoAccountStatus()
        DemoAccountStatus(
            exists = json.optBoolean("exists"),
            username = json.optString("username"),
            name = json.optString("name"),
            email = json.optString("email"),
            phone = json.optString("phone"),
            status = json.optString("status"),
            walletBalance = json.optLong("wallet_balance"),
            transactionCount = json.optInt("transaction_count"),
            financialActivityCount = json.optInt("financial_activity_count")
        )
    }
}
