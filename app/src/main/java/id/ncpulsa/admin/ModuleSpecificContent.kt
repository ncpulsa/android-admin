package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal fun ModuleSpecificContent(title: String) {
    when (title) {
        "Pengguna" -> {
            PreviewSection("Daftar pengguna") {
                PreviewRecord("Nama anggota", "email / nomor tersamarkan", "Status akun", "Aktif")
                PreviewRecord("Tanggal bergabung", "—", "Saldo", "—")
                PreviewActionHint("Buka detail untuk profil, transaksi, komisi, dan verifikasi.")
            }
        }
        "Verifikasi Identitas" -> {
            PreviewSection("Pemeriksaan identitas") {
                PreviewRecord("Pemohon", "Nama anggota", "Status", "Menunggu")
                PreviewRecord("Dokumen", "Pratinjau melalui Google Drive", "Privasi", "Dilindungi")
                PreviewActionHint("Persetujuan atau penolakan memerlukan pemeriksaan dokumen dan catatan admin.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Tolak") }
                    Button(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Setujui") }
                }
            }
        }
        "Deposit" -> {
            PreviewSection("Detail deposit") {
                PreviewRecord("ID Deposit", "DP-••••••", "Status", "Menunggu")
                PreviewRecord("Anggota", "Nama anggota", "Nominal", "Rp —")
                PreviewRecord("Metode", "QRIS / transfer", "Waktu", "— WIB")
                PreviewActionHint("Status Expired ditampilkan terpisah dan tidak dihitung sebagai deposit menunggu.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Tolak") }
                    Button(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Setujui") }
                }
            }
        }
        "Chat" -> {
            PreviewSection("Kotak masuk percakapan") {
                PreviewRecord("Nama anggota", "Cuplikan pesan terakhir", "Status", "Pesan Baru")
                PreviewRecord("Waktu pesan", "— WIB", "Belum dibaca", "—")
                PreviewChatBubble("Anggota", "Contoh area pesan dari anggota.")
                PreviewChatBubble("Admin", "Contoh balasan admin.", isAdmin = true)
                PreviewChatBubble("AI", "Balasan AI akan dibedakan secara visual.", isAi = true)
                PreviewActionHint("Status Selesai mengunci balasan anggota sesuai aturan server.")
            }
        }
        "Setelan Chat" -> PreviewSection("Alur status chat") {
            PreviewRecord("Pesan Baru", "Percakapan masuk", "Diproses", "Admin menangani")
            PreviewRecord("Selesai", "Percakapan ditandai selesai", "Ditutup", "Percakapan ditutup")
            PreviewActionHint("Perbedaan status dan izin balas harus mengikuti kebijakan backend.")
        }
        "Transaksi" -> PreviewSection("Detail transaksi") {
            PreviewRecord("ID transaksi", "TRX-••••••", "Status", "Pending")
            PreviewRecord("Produk", "Nama produk", "Nominal", "Rp —")
            PreviewRecord("Provider", "Referensi provider", "Waktu", "— WIB")
            PreviewActionHint("Refund atau pengulangan transaksi tidak tersedia dalam pratinjau.")
        }
        "Produk", "Kategori", "Harga", "Katalog Provider" -> PreviewSection("Katalog") {
            PreviewRecord("Nama item", "Nama produk / kategori", "Status", "Aktif")
            PreviewRecord("SKU", "SKU-••••", "Kategori", "—")
            PreviewRecord("Harga modal", "Rp —", "Harga jual", "Rp —")
            PreviewActionHint("Perubahan harga harus memperlihatkan nilai lama dan baru sebelum disimpan.")
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Tambah / Edit belum tersedia") }
        }
        "Testing Live" -> PreviewSection("Pemeriksaan koneksi provider") {
            PreviewRecord("Lingkungan", "Belum ditentukan", "Status", "Belum diuji")
            PreviewActionHint("Tidak ada transaksi uji yang dikirim otomatis. Pastikan mode simulasi atau transaksi nyata sebelum pengujian.")
            Button(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Mulai pemeriksaan — belum aktif") }
        }
        "Provider" -> PreviewSection("Status provider") {
            PreviewRecord("Provider utama", "Nama provider", "Koneksi", "Belum diperiksa")
            PreviewRecord("Prioritas", "Sesuai konfigurasi server", "Saldo", "Rp —")
            PreviewActionHint("Token dan kredensial provider selalu disamarkan.")
        }
        "WhatsApp OTP", "WhatsApp CS" -> PreviewSection("Konfigurasi WhatsApp") {
            PreviewRecord("Provider", "Belum terhubung", "Status", "Belum diperiksa")
            PreviewRecord("Metode", "POST / GET", "Prioritas", "—")
            PreviewRecord("Kredensial", "••••••••••", "QR", "Jika didukung provider")
            PreviewActionHint("OTP dan layanan pelanggan memakai konfigurasi terpisah. Uji kirim memerlukan konfirmasi.")
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Uji koneksi belum aktif") }
        }
        "Email SMTP" -> PreviewSection("Pengaturan email") {
            PreviewRecord("Host SMTP", "smtp.example", "Port", "—")
            PreviewRecord("Keamanan", "TLS / SSL", "Pengirim", "—")
            PreviewRecord("Password", "••••••••", "Status", "Belum diperiksa")
            PreviewActionHint("Kredensial tidak ditampilkan penuh dan pengiriman uji belum diaktifkan.")
        }
        "Google Drive" -> PreviewSection("Penyimpanan dokumen") {
            PreviewRecord("Layanan", "Google Drive", "Koneksi", "Belum diperiksa")
            PreviewRecord("Folder tujuan", "Disediakan server", "Akses", "Terbatas")
            PreviewActionHint("Dokumen KTP dan selfie tetap menggunakan Google Drive, tidak dipindahkan ke R2.")
        }
        "Rekening Bank", "Wallet" -> PreviewSection("Metode pembayaran") {
            PreviewRecord("Nama metode", "Bank / wallet", "Status", "Aktif")
            PreviewRecord("Pemilik", "Nama tersamarkan", "Nomor", "•••• ••••")
            PreviewActionHint("Nomor rekening dan identitas pemilik tersamarkan secara default.")
        }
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
