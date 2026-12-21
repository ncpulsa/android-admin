package id.ncpulsa.admin.data.verification

internal data class AdminIdentityVerification(
    val id: String,
    val userId: String,
    val username: String,
    val name: String,
    val phone: String,
    val email: String,
    val nikLast4: String,
    val ocrStatus: String,
    val ocrConfidence: Double?,
    val status: String,
    val submittedAt: String,
    val reviewedAt: String,
    val reviewer: String,
    val reviewNote: String,
    val privacyConsentAt: String
)
