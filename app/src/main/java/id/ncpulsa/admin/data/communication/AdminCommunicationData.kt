package id.ncpulsa.admin.data.communication

internal data class WhatsAppOtpProvider(
    val id: String, val name: String, val type: String, val endpoint: String,
    val method: String, val enabled: Boolean, val priority: Int, val tokenSaved: Boolean,
    val authHeader: String = "Authorization", val authPrefix: String = "", val contentType: String = "application/json",
    val bodyTemplate: String = "", val queryTemplate: String = ""
)
internal data class WhatsAppGatewayStatus(
    val configured: Boolean, val gatewayUrl: String, val secretSaved: Boolean
)
internal data class CustomerServiceStatus(val number: String)
internal data class EmailBridgeStatus(
    val configured: Boolean, val bridgeUrl: String, val smtpUser: String,
    val secretSaved: Boolean, val smtpHost: String, val smtpPort: Int,
    val encryption: String, val configSource: String
)
