package id.ncpulsa.admin

internal data class AdminMenuGroup(
    val title: String,
    val items: List<String>
)

internal object AdminMenuGroups {
    val all = listOf(
        AdminMenuGroup("Dashboard", listOf("Ringkasan")),
        AdminMenuGroup("Manajemen", listOf("Pengguna", "Verifikasi Identitas", "Komisi")),
        AdminMenuGroup("Live Chat", listOf("Chat", "Setelan Chat")),
        AdminMenuGroup("Produk", listOf("Produk", "Kategori", "Harga")),
        AdminMenuGroup("Transaksi & Keuangan", listOf("Transaksi", "Testing Live", "Deposit", "Deposit Digiflazz", "Rekening Bank", "Wallet", "Laporan")),
        AdminMenuGroup("Promosi", listOf("Promo")),
        AdminMenuGroup("Sistem", listOf("Audit Log")),
        AdminMenuGroup("Pengaturan", listOf("Provider", "Katalog Provider", "Keamanan Identitas", "Email SMTP", "WhatsApp OTP", "WhatsApp CS", "Google Drive", "Manajemen Admin", "Permintaan Hapus Akun", "Akun Demo Play Store"))
    )
}
