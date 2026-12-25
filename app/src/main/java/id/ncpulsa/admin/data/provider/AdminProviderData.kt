package id.ncpulsa.admin.data.provider

internal data class DigiflazzStatus(
    val state: String, val message: String, val productionEnabled: Boolean,
    val connectionReady: Boolean, val primaryRouteActive: Boolean,
    val checkedAt: String, val checks: List<ProviderCheck>
)
internal data class ProviderCheck(val name: String, val passed: Boolean)
internal data class ProviderLog(
    val id: String, val status: String, val reference: String,
    val httpStatus: Int, val durationMs: Long, val createdAt: String, val summary: String,
    val depositStatus: String = "", val depositResolvedAt: String = "", val depositFailureStage: String = "",
    val depositAccountNo: String = "", val depositAmount: String = "", val depositBank: String = "",
    val depositPaymentMethod: String = "", val depositNotes: String = ""
)
internal data class CatalogProviderInfo(
    val username: String, val configured: Boolean, val mode: String, val endpoint: String
)
internal data class DigiflazzCallbackInfo(
    val endpoint: String, val tokenConfigured: Boolean, val webhookIdConfigured: Boolean,
    val callbackReady: Boolean, val authMode: String, val recent: List<ProviderLog>
)
internal data class DigiflazzProviderSnapshot(
    val status: DigiflazzStatus,
    val productionEnabled: Boolean,
    val updatedAt: String,
    val updatedBy: String,
    val credentialsConfigured: Boolean,
    val username: String,
    val callback: DigiflazzCallbackInfo,
    val logs: List<ProviderLog>
)

internal data class DigiflazzBalance(
    val amount: Double,
    val mode: String,
    val message: String
)
