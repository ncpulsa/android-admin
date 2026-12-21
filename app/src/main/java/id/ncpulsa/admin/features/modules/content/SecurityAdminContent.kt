package id.ncpulsa.admin

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier

@Composable
internal fun SecurityAdminContent(title: String) {
    when (title) {
        "Laporan" -> PreviewSection("Filter laporan") {
            PreviewRecord("Periode mulai", "Pilih tanggal", "Periode akhir", "Pilih tanggal")
            PreviewRecord("Zona waktu", "Asia/Jakarta", "Ekspor", "Jika API mendukung")
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Tampilkan laporan belum aktif") }
        }
        "Audit Log" -> PreviewSection("Aktivitas admin") {
            PreviewRecord("Pelaku", "Admin", "Aksi", "Perubahan data")
            PreviewRecord("Objek", "—", "Waktu", "— WIB")
            PreviewActionHint("Audit log bersifat baca-saja dan tidak dapat diedit dari aplikasi.")
        }
        "Manajemen Admin" -> PreviewSection("Daftar administrator") {
            PreviewRecord("Nama admin", "Nama dan email", "Peran", "Role")
            PreviewRecord("Status", "Aktif / Nonaktif", "Aktivitas", "— WIB")
            PreviewActionHint("Perubahan peran harus memerlukan otorisasi dan konfirmasi.")
        }
        "Permintaan Hapus Akun" -> PreviewSection("Permintaan penghapusan") {
            PreviewRecord("Pemohon", "Identitas ringkas", "Status", "Baru")
            PreviewRecord("Alasan", "Ringkasan permintaan", "Tanggal", "— WIB")
            PreviewActionHint("Penghapusan permanen hanya melalui endpoint resmi dan pemeriksaan syarat.")
            Button(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB42318))) {
                Text("Hapus permanen — belum aktif")
            }
        }
        "Keamanan Identitas" -> PreviewSection("Perlindungan data") {
            PreviewRecord("Penyimpanan", "Google Drive", "Enkripsi", "Status dari server")
            PreviewRecord("NIK", "Tersamarkan", "Akses", "Berbasis izin")
            PreviewActionHint("Jangan tampilkan NIK penuh atau menyimpan salinan dokumen ke perangkat.")
        }
        "Promo" -> PreviewSection("Manajemen promo") {
            PreviewRecord("Kode promo", "PROMO•••", "Status", "Berjalan")
            PreviewRecord("Periode", "— sampai —", "Kuota", "—")
            PreviewRecord("Penggunaan", "—", "Batas pemakaian", "—")
        }
        "Akun Demo Play Store" -> PreviewSection("Akun demo") {
            PreviewRecord("Status akun", "Belum dibaca dari server", "Masa berlaku", "—")
            PreviewActionHint("Rahasia login tidak ditampilkan di daftar maupun log.")
        }
        else -> PreviewSection("Pengaturan modul") {
            PreviewRecord("Status koneksi", "Belum terhubung", "Sumber data", "API NcPulsa")
            PreviewActionHint("Detail konfigurasi akan disesuaikan setelah audit endpoint dan hak akses.")
        }
    }
}