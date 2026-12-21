package id.ncpulsa.admin.data.deposits

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.IOException
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Access to existing deposit list and decision endpoints. */
internal class AdminDepositsRepository(context: Context) {
    private val context = context.applicationContext
    private val api = AdminApiClient(AdminSessionStore(this.context))
    suspend fun loadProof(id: String): DepositProofPreview = withContext(Dispatchers.IO) {
        val (bytes, mime) = api.depositProof(id)
        val bitmap = when (mime) {
            "image/jpeg", "image/png" -> {
                val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                    ?: throw IOException("File bukti gambar tidak dapat dibaca.")
            }
            "application/pdf" -> {
                val file = File.createTempFile("deposit-proof-", ".pdf", context.cacheDir)
                try {
                    file.writeBytes(bytes)
                    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                        PdfRenderer(descriptor).use { renderer ->
                            if (renderer.pageCount < 1) throw IOException("PDF bukti tidak memiliki halaman.")
                            renderer.openPage(0).use { page ->
                                val scale = minOf(1f, 1500f / maxOf(page.width, page.height).toFloat())
                                val width = (page.width * scale).toInt().coerceAtLeast(1)
                                val height = (page.height * scale).toInt().coerceAtLeast(1)
                                Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { image ->
                                    page.render(image, Rect(0, 0, width, height), null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                }
                            }
                        }
                    }
                } finally {
                    file.delete()
                }
            }
            else -> throw IOException("Format bukti tidak didukung: $mime")
        }
        DepositProofPreview(bitmap, mime)
    }

    suspend fun decide(id: String, decision: String, note: String) = withContext(Dispatchers.IO) {
        require(id.isNotBlank() && decision in setOf("approved", "rejected") && note.length <= 500)
        api.decideDeposit(id, decision, note)
    }

    suspend fun loadPage(limit: Int = 10, offset: Int = 0, status: String = "all"): AdminDepositsPage =
        withContext(Dispatchers.IO) {
            require(limit in 1..100 && offset >= 0)
            require(status in setOf("all", "pending", "approved", "rejected", "cancelled", "expired"))
            val payload = api.deposits(limit, offset, status)
            val items = payload.optJSONArray("items")?.let { rows ->
                (0 until rows.length()).mapNotNull { index ->
                    val row = rows.optJSONObject(index) ?: return@mapNotNull null
                    AdminDepositData(
                        id = row.optString("id"), userId = row.optString("user_id"),
                        username = row.optString("username"), amount = row.optLong("amount"),
                        status = row.optString("status"), expiresAt = row.optString("expires_at"),
                        createdAt = row.optString("created_at"), updatedAt = row.optString("updated_at"),
                        adminNote = row.optString("admin_note"), hasProof = row.optInt("has_proof") == 1
                    )
                }
            }.orEmpty()
            val summary = payload.optJSONObject("summary")
            AdminDepositsPage(
                items = items,
                summary = AdminDepositSummary(
                    total = summary?.optInt("total") ?: 0, pending = summary?.optInt("pending") ?: 0,
                    approved = summary?.optInt("approved") ?: 0, rejected = summary?.optInt("rejected") ?: 0,
                    cancelled = summary?.optInt("cancelled") ?: 0, expired = summary?.optInt("expired") ?: 0
                ),
                limit = payload.optInt("limit", limit), offset = payload.optInt("offset", offset)
            )
        }
}
