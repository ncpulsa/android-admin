package id.ncpulsa.admin

import androidx.compose.runtime.Composable
@Composable
internal fun ModuleSpecificContent(title: String) {
    when (title) {
        "Pengguna", "Verifikasi Identitas" -> UserIdentityContent(title)
        "Deposit", "Transaksi" -> DepositTransactionContent(title)
        "Chat", "Setelan Chat" -> ChatContent(title)
        "Produk", "Kategori", "Harga", "Katalog Provider",
        "Testing Live", "Provider", "WhatsApp OTP", "WhatsApp CS",
        "Email SMTP", "Google Drive", "Rekening Bank", "Wallet" -> ProviderSettingsContent(title)
        else -> SecurityAdminContent(title)
    }
}