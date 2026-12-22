package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ModuleDetailPreviewScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Kembali", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        }
        item {
            Text("Detail $title", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Tampilan contoh detail. Semua nilai adalah placeholder, bukan data anggota atau transaksi nyata.", fontSize = 12.sp, color = Muted)
        }
        item {
            PreviewSection("Informasi utama") {
                when (title) {
                    "Pengguna" -> {
                        PreviewRecord("Nama", "Nama anggota", "ID anggota", "USR-••••••")
                        PreviewRecord("Email", "••••@••••.com", "Nomor HP", "+62 ••••")
                        PreviewRecord("Status akun", "Belum diverifikasi", "Bergabung", "— WIB")
                        PreviewRecord("Saldo", "Rp —", "Total transaksi", "—")
                    }
                    "Verifikasi Identitas" -> {
                        PreviewRecord("Pemohon", "Nama anggota", "Status", "Menunggu")
                        PreviewRecord("NIK", "••••••••••••••••", "Dokumen", "Google Drive")
                        PreviewRecord("Selfie", "Referensi terlindungi", "Diajukan", "— WIB")
                    }
                    "Deposit" -> {
                        PreviewRecord("ID Deposit", "DP-••••••", "Status", "Menunggu")
                        PreviewRecord("Nominal", "Rp —", "Metode", "QRIS / Transfer")
                        PreviewRecord("Referensi", "••••••••", "Dibuat", "— WIB")
                    }
                    "Chat" -> {
                        PreviewRecord("Tiket", "CHAT-••••", "Status", "Pesan Baru")
                        PreviewRecord("Anggota", "Nama anggota", "Dibuat", "— WIB")
                        PreviewChatBubble("Anggota", "Contoh pesan masuk.")
                        PreviewChatBubble("AI", "Contoh balasan otomatis.", isAi = true)
                        PreviewChatBubble("Admin", "Contoh balasan petugas.", isAdmin = true)
                    }
                    "Transaksi" -> {
                        PreviewRecord("ID transaksi", "TRX-••••••", "Status", "Pending")
                        PreviewRecord("Produk", "Nama produk", "Tujuan", "••••••••")
                        PreviewRecord("Harga", "Rp —", "Provider", "Nama provider")
                        PreviewRecord("Waktu", "— WIB", "Ref provider", "••••••")
                    }
                    "Produk", "Kategori", "Harga" -> {
                        PreviewRecord("Nama item", "Nama produk", "SKU", "SKU-••••")
                        PreviewRecord("Kategori", "—", "Status", "Aktif")
                        PreviewRecord("Harga modal", "Rp —", "Harga jual", "Rp —")
                    }
                    "Promo" -> {
                        PreviewRecord("Kode", "PROMO•••", "Status", "Berjalan")
                        PreviewRecord("Diskon", "—", "Kuota", "—")
                        PreviewRecord("Mulai", "— WIB", "Berakhir", "— WIB")
                    }
                    "Manajemen Admin" -> {
                        PreviewRecord("Nama", "Administrator", "Role", "—")
                        PreviewRecord("Email", "••••@••••.com", "Status", "Aktif")
                        PreviewRecord("Login terakhir", "— WIB", "Izin", "Mengikuti role")
                    }
                    "Permintaan Hapus Akun" -> {
                        PreviewRecord("ID permintaan", "DEL-••••", "Status", "Baru")
                        PreviewRecord("Pemohon", "Nama anggota", "Diajukan", "— WIB")
                        PreviewRecord("Pemeriksaan", "Saldo & riwayat transaksi", "Keputusan", "Belum diproses")
                    }
                }
            }
        }
        item {
            PreviewNotice("Mode pratinjau: tombol perubahan, persetujuan, pengiriman, dan penghapusan belum diaktifkan.")
        }
    }
}
