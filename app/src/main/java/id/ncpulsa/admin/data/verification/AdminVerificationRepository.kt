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
        // Keep decoded identity photos small enough for lower-memory Android devices.
        // Decoding remains on Dispatchers.IO and RGB_565 uses roughly half the pixel memory
        // of ARGB_8888. The original private image bytes are not written to disk.
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 1200 || bounds.outHeight / sampleSize > 1200) {
            sampleSize *= 2
        }
        try {
            BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size,
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
            ) ?: throw IOException("Foto identitas tidak dapat dibaca.")
        } catch (failure: OutOfMemoryError) {
            throw IOException("Memori tidak cukup untuk membuka foto identitas. Tutup aplikasi lain lalu coba lagi.", failure)
        }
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
