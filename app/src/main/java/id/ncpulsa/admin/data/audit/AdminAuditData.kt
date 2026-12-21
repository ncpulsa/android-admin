package id.ncpulsa.admin.data.audit

internal data class AdminAuditEntry(
    val id: String, val action: String, val entity: String, val entityId: String,
    val admin: String, val createdAt: String
)
