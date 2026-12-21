package id.ncpulsa.admin.data.commissions

internal data class AdminCommissionItem(
    val id: String, val userId: String, val username: String, val userName: String,
    val userLevel: String, val transactionId: String, val providerRef: String,
    val destination: String, val productName: String, val amount: Long,
    val status: String, val createdAt: String
)
internal data class AdminCommissionExchange(
    val id: String, val userId: String, val username: String, val userName: String,
    val phone: String, val amount: Long, val status: String, val createdAt: String
)
internal data class AdminCommissionReseller(
    val id: String, val username: String, val name: String, val phone: String,
    val level: String, val status: String, val uplineId: String,
    val downlineCount: Int, val commissionTotal: Long
)
internal data class AdminCommissionSettings(val user: Long, val agen: Long, val reseller: Long)
internal data class AdminCommissionSummary(
    val commissionCount: Int, val approvedAmount: Long, val pendingAmount: Long, val resellerCount: Int
)
internal data class AdminCommissionsData(
    val items: List<AdminCommissionItem>, val exchanges: List<AdminCommissionExchange>,
    val resellers: List<AdminCommissionReseller>, val settings: AdminCommissionSettings,
    val summary: AdminCommissionSummary, val minimumPurchase: Long, val minimumExchange: Long
)
