package id.ncpulsa.admin.data.transactions

internal data class AdminTransactionData(
    val id: String,
    val username: String,
    val productName: String,
    val destination: String,
    val sellingPrice: Long,
    val profit: Long,
    val status: String,
    val serialNumber: String,
    val providerMessage: String,
    val createdAt: String
)

internal data class AdminTransactionsPage(
    val items: List<AdminTransactionData>,
    val total: Int,
    val limit: Int,
    val offset: Int
)
