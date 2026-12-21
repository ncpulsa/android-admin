package id.ncpulsa.admin.data.users

internal data class AdminUserData(
    val id: String,
    val username: String,
    val name: String,
    val email: String,
    val phone: String,
    val level: String,
    val status: String,
    val balance: Long,
    val isDemo: Boolean
)
