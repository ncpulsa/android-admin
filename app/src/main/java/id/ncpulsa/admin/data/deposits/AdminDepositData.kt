import android.graphics.Bitmap

package id.ncpulsa.admin.data.deposits

internal data class AdminDepositData(
    val id: String, val userId: String, val username: String, val amount: Long,
    val status: String, val expiresAt: String, val createdAt: String,
    val updatedAt: String, val adminNote: String, val hasProof: Boolean
)
internal data class AdminDepositSummary(
    val total: Int, val pending: Int, val approved: Int,
    val rejected: Int, val cancelled: Int, val expired: Int
)
internal data class AdminDepositsPage(
    val items: List<AdminDepositData>, val summary: AdminDepositSummary,
    val limit: Int, val offset: Int
)

internal data class DepositProofPreview(val bitmap: Bitmap, val mimeType: String)
