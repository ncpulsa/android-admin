package id.ncpulsa.admin

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun UserIdentityContent(title: String) {
    when (title) {
        "Pengguna" -> PreviewSection("Daftar pengguna") {
            PreviewRecord("Nama anggota", "email / nomor tersamarkan", "Status akun", "Aktif")
            PreviewRecord("Tanggal bergabung", "—", "Saldo", "—")
            PreviewActionHint("Buka detail untuk profil, transaksi, komisi, dan verifikasi.")
        }
        "Verifikasi Identitas" -> PreviewSection("Pemeriksaan identitas") {
            PreviewRecord("Pemohon", "Nama anggota", "Status", "Menunggu")
            PreviewRecord("Dokumen", "Pratinjau melalui Google Drive", "Privasi", "Dilindungi")
            PreviewActionHint("Persetujuan atau penolakan memerlukan pemeriksaan dokumen dan catatan admin.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Tolak", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                Button(onClick = { }, enabled = false, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Setujui", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
        }
        else -> Unit
    }
}