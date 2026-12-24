package id.ncpulsa.admin

import id.ncpulsa.admin.data.network.AdminIdentity

/** Mirrors API permission routing for menu visibility; server authorization remains authoritative. */
internal object AdminPermissionPolicy {
    private val permissionByMenu = mapOf(
        "Ringkasan" to "dashboard.read",
        "Pengguna" to "users.manage",
        "Verifikasi Identitas" to "users.manage",
        "Komisi" to "wallet.manage",
        "Chat" to "support.manage",
        "Setelan Chat" to "support.manage",
        "Produk" to "products.manage",
        "Kategori" to "products.manage",
        "Harga" to "products.manage",
        "Promo" to "products.manage",
        "Transaksi" to "transactions.manage",
        "Testing Live" to "transactions.manage",
        "Deposit" to "deposits.manage",
        "Deposit Digiflazz" to "provider.manage",
        "Rekening Bank" to "deposits.manage",
        "Wallet" to "wallet.manage",
        "Laporan" to "reports.read",
        "Audit Log" to "reports.read",
        "Provider" to "provider.manage",
        "Katalog Provider" to "provider.manage"
    )

    private val superAdminOnly = setOf(
        "Keamanan Identitas", "Email SMTP", "WhatsApp OTP", "WhatsApp CS",
        "Google Drive", "Manajemen Admin", "Permintaan Hapus Akun", "Akun Demo Play Store"
    )

    fun canOpen(admin: AdminIdentity, menu: String): Boolean {
        if (admin.role == "Super Admin") return true
        if (menu in superAdminOnly) return false
        val required = permissionByMenu[menu] ?: return false
        return required in admin.permissions
    }

    /** Returns the first authorized menu, or null when the account has no menu access. */
    fun firstAllowedMenu(admin: AdminIdentity, menus: Iterable<String>): String? =
        menus.firstOrNull { canOpen(admin, it) }
}
