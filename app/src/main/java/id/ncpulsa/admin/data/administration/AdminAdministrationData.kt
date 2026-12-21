package id.ncpulsa.admin.data.administration

internal data class DriveAdminStatus(
    val configured: Boolean, val connected: Boolean, val clientId: String,
    val secretSaved: Boolean, val googleEmail: String, val message: String
)
internal data class ManagedAdmin(
    val id: String, val username: String, val displayName: String,
    val email: String, val status: String, val roleId: String,
    val roleName: String, val lastLoginAt: String
)
internal data class AdminRole(val id: String, val name: String, val description: String)
internal data class AccountDeletionRequest(
    val id: String, val userId: String, val username: String, val name: String,
    val email: String, val phone: String, val reason: String, val status: String,
    val adminNote: String, val requestedAt: String, val reviewedAt: String,
    val completedAt: String, val walletBalance: Long, val commissionBalance: Long
)
