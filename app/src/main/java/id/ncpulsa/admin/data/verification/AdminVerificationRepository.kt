package id.ncpulsa.admin.data.verification

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

internal class AdminVerificationRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))
    suspend fun decide(id: String, status: String, note: String) = withContext(Dispatchers.IO) {
        require(id.isNotBlank() && status in setOf("approved", "rejected") && note.length <= 500)
        require(status != "rejected" || note.trim().length >= 3)
        api.decideIdentityVerification(id, status, note)
    }

    suspend fun loadPhoto(id: String, kind: String): Bitmap = withContext(Dispatchers.IO) {
        require(kind in setOf("ktp", "selfie"))
        val bytes = api.identityVerificationPhoto(id, kind)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IOException("Dimensi foto identitas tidak valid.")
        }
        // Avoid decoding a full-resolution camera image into an unnecessarily large bitmap.
        // This work stays on Dispatchers.IO so image decoding does not block the Compose UI thread.
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 1600 || bounds.outHeight / sampleSize > 1600) {
            sampleSize *= 2
        }
        BitmapFactory.decodeByteArray(
            bytes, 0, bytes.size,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: throw IOException("Foto identitas tidak dapat dibaca.")
    }

    suspend fun load(status: String = "pending"): List<AdminIdentityVerification> = withContext(Dispatchers.IO) {
        val payload = api.identityVerifications(status)
        payload.optJSONArray("items")?.let { rows ->
            (0 until rows.length()).mapNotNull { index ->
                val row = rows.optJSONObject(index) ?: return@mapNotNull null
                val confidence = if (row.isNull("ocr_confidence")) null else row.optDouble("ocr_confidence")
                AdminIdentityVerification(
                    id = row.optString("id"), userId = row.optString("user_id"),
                    username = row.optString("username"), name = row.optString("name"),
                    phone = row.optString("phone"), email = row.optString("email"),
                    nikLast4 = row.optString("nik_last4"), ocrStatus = row.optString("ocr_status"),
                    ocrConfidence = confidence, status = row.optString("status"),
                    submittedAt = row.optString("submitted_at"), reviewedAt = row.optString("reviewed_at"),
                    reviewer = row.optString("reviewer"), reviewNote = row.optString("review_note"),
                    privacyConsentAt = row.optString("privacy_consent_at")
                )
            }
        }.orEmpty()
    }
}
