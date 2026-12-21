package id.ncpulsa.admin.data.wallet

internal data class AdminWalletAccount(
    val userId: String, val username: String, val name: String, val email: String,
    val phone: String, val level: String, val status: String, val balance: Long
)
internal data class AdminWalletPage(
    val items: List<AdminWalletAccount>, val limit: Int, val offset: Int, val search: String
)
