package id.ncpulsa.admin

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ModulePreviewScreen(title: String, modifier: Modifier = Modifier) {
    var search by remember(title) { mutableStateOf("") }
    var showDetail by remember(title) { mutableStateOf(false) }
    var showConfigForm by remember(title) { mutableStateOf(false) }
    if (showDetail) {
        ModuleDetailPreviewScreen(title = title, onBack = { showDetail = false }, modifier = modifier)
        return
    }
    if (showConfigForm) {
        ConfigurationFormPreview(title = title, onBack = { showConfigForm = false }, modifier = modifier)
        return
    }
    var selectedFilter by remember(title) { mutableStateOf("Semua") }
    val filters = when (title) {
        "Pengguna" -> listOf("Semua", "Aktif", "Nonaktif")
        "Verifikasi Identitas" -> listOf("Semua", "Menunggu", "Disetujui", "Ditolak")
        "Deposit" -> listOf("Semua", "Menunggu", "Disetujui", "Ditolak", "Expired")
        "Chat" -> listOf("Pesan Baru", "Diproses", "Selesai", "Ditutup")
        "Transaksi" -> listOf("Semua", "Berhasil", "Pending", "Gagal")
        "Produk", "Kategori", "Harga", "Katalog Provider" -> listOf("Semua", "Aktif", "Nonaktif")
        "Permintaan Hapus Akun" -> listOf("Semua", "Baru", "Diproses", "Selesai")
        else -> listOf("Semua", "Aktif", "Nonaktif")
    }
    val helper = when (title) {
        "Pengguna" -> "Cari anggota dan tinjau profil serta aktivitas akun."
        "Verifikasi Identitas" -> "Periksa pengajuan identitas melalui akses dokumen resmi."
        "Komisi" -> "Pantau ringkasan komisi, anggota, dan periode."
        "Chat" -> "Kelola percakapan anggota dan status layanan."
        "Setelan Chat" -> "Atur perilaku percakapan dan alur layanan."
        "Produk" -> "Kelola produk, SKU, kategori, dan status."
        "Kategori" -> "Kelola pengelompokan katalog produk."
        "Harga" -> "Tinjau harga modal, harga jual, dan perubahan."
        "Transaksi" -> "Telusuri transaksi dan detail status provider."
        "Testing Live" -> "Pemeriksaan provider. Pastikan lingkungan uji sebelum tindakan."
        "Deposit" -> "Tinjau pembayaran masuk dan keputusan deposit."
        "Rekening Bank" -> "Kelola rekening tujuan dengan data sensitif tersamarkan."
        "Wallet" -> "Pantau metode dan saldo wallet sesuai izin."
        "Laporan" -> "Pilih periode laporan menggunakan waktu WIB."
        "Promo" -> "Kelola kode promo, periode, kuota, dan penggunaan."
        "Audit Log" -> "Riwayat aktivitas admin bersifat baca-saja."
        "Provider" -> "Pantau koneksi, prioritas, dan status provider."
        "Katalog Provider" -> "Kelola pemetaan SKU dan katalog provider."
        "Keamanan Identitas" -> "Tinjau kebijakan akses dan perlindungan data identitas."
        "Email SMTP" -> "Konfigurasi email keluar dengan kredensial tersamarkan."
        "WhatsApp OTP" -> "Konfigurasi pengiriman OTP, terpisah dari WhatsApp CS."
        "WhatsApp CS" -> "Konfigurasi kanal layanan pelanggan."
        "Google Drive" -> "Status penyimpanan dokumen identitas pada Google Drive."
        "Manajemen Admin" -> "Kelola admin, peran, dan hak akses."
        "Permintaan Hapus Akun" -> "Tinjau permintaan dan persyaratan penghapusan akun."
        "Akun Demo Play Store" -> "Kelola status akun demo untuk kebutuhan pengujian."
        else -> "Pengaturan dan operasional NcPulsa."
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(4.dp))
                Text(helper, fontSize = 13.sp, color = Muted)
            }
        }
        if (title in listOf("Pengguna", "Verifikasi Identitas", "Komisi", "Chat", "Produk", "Kategori", "Harga", "Transaksi", "Deposit", "Promo", "Audit Log", "Provider", "Katalog Provider", "Manajemen Admin", "Permintaan Hapus Akun")) {
            item { ModuleSummaryStrip(title) }
        }
        if (title !in listOf("Setelan Chat", "Testing Live", "Keamanan Identitas", "Email SMTP", "WhatsApp OTP", "WhatsApp CS", "Google Drive", "Akun Demo Play Store", "Laporan")) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Cari pada $title...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Muted) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter, fontSize = 11.sp) },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }
        }
        item { ModuleSpecificContent(title) }
        if (title in listOf("Setelan Chat", "Provider", "WhatsApp OTP", "WhatsApp CS", "Email SMTP", "Google Drive", "Rekening Bank", "Wallet", "Keamanan Identitas", "Akun Demo Play Store")) {
            item {
                OutlinedButton(onClick = { showConfigForm = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Buka Form", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        }
        if (title in listOf("Pengguna", "Verifikasi Identitas", "Chat", "Transaksi", "Deposit", "Produk", "Kategori", "Harga", "Promo", "Manajemen Admin", "Permintaan Hapus Akun")) {
            item {
                OutlinedButton(onClick = { showDetail = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lihat Detail", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        }
        item {
            PreviewNotice(
                text = "Pratinjau desain. Data dan tindakan belum terhubung ke server NcPulsa."
            )
        }
    }
}
