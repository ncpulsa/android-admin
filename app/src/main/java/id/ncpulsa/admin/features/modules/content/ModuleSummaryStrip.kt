package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ModuleSummaryStrip(title: String) {
    val metrics = when (title) {
        "Pengguna" -> listOf("Total anggota" to "—", "Aktif" to "—", "Nonaktif" to "—")
        "Verifikasi Identitas" -> listOf("Menunggu" to "—", "Disetujui" to "—", "Ditolak" to "—")
        "Komisi" -> listOf("Periode ini" to "—", "Anggota" to "—", "Total" to "—")
        "Chat" -> listOf("Pesan baru" to "—", "Diproses" to "—", "Selesai" to "—")
        "Deposit" -> listOf("Menunggu" to "—", "Disetujui" to "—", "Expired" to "—")
        "Transaksi" -> listOf("Berhasil" to "—", "Pending" to "—", "Gagal" to "—")
        "Produk", "Kategori", "Harga", "Katalog Provider" -> listOf("Total item" to "—", "Aktif" to "—", "Nonaktif" to "—")
        "Promo" -> listOf("Berjalan" to "—", "Terjadwal" to "—", "Berakhir" to "—")
        "Audit Log" -> listOf("Aktivitas hari ini" to "—", "Admin aktif" to "—", "Perlu tinjau" to "—")
        "Provider" -> listOf("Terhubung" to "—", "Gangguan" to "—", "Nonaktif" to "—")
        "Manajemen Admin" -> listOf("Total admin" to "—", "Aktif" to "—", "Nonaktif" to "—")
        else -> listOf("Permintaan baru" to "—", "Diproses" to "—", "Selesai" to "—")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        metrics.forEach { (label, value) ->
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(Modifier.padding(11.dp)) {
                    Text(value, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(label, color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}