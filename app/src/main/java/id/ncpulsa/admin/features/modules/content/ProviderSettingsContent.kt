package id.ncpulsa.admin

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun ProviderSettingsContent(title: String) {
    when (title) {
        "Produk", "Kategori", "Harga", "Katalog Provider" -> PreviewSection("Katalog") {
            PreviewRecord("Nama item", "Nama produk / kategori", "Status", "Aktif")
            PreviewRecord("SKU", "SKU-••••", "Kategori", "—")
            PreviewRecord("Harga modal", "Rp —", "Harga jual", "Rp —")
            PreviewActionHint("Perubahan harga harus memperlihatkan nilai lama dan baru sebelum disimpan.")
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Belum tersedia", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
        "Testing Live" -> PreviewSection("Pemeriksaan koneksi provider") {
            PreviewRecord("Lingkungan", "Belum ditentukan", "Status", "Belum diuji")
            PreviewActionHint("Tidak ada transaksi uji yang dikirim otomatis. Pastikan mode simulasi atau transaksi nyata sebelum pengujian.")
            Button(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Belum aktif", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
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
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Belum aktif", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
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
        else -> Unit
    }
}