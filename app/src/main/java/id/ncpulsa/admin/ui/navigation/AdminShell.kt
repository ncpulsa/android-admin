package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import id.ncpulsa.admin.data.network.AdminIdentity
import id.ncpulsa.admin.features.users.UsersScreen
import id.ncpulsa.admin.features.transactions.TransactionsScreen
import id.ncpulsa.admin.features.chat.ChatScreen
import id.ncpulsa.admin.features.deposits.DepositsScreen
import id.ncpulsa.admin.features.verification.VerificationScreen
import id.ncpulsa.admin.features.wallet.WalletScreen
import id.ncpulsa.admin.features.commissions.CommissionsScreen
import id.ncpulsa.admin.features.reports.ReportsScreen
import id.ncpulsa.admin.features.audit.AuditLogScreen
import id.ncpulsa.admin.features.catalog.ProductsScreen
import id.ncpulsa.admin.features.catalog.CategoriesScreen
import id.ncpulsa.admin.features.catalog.PricingScreen
import id.ncpulsa.admin.features.provider.ProviderScreen
import id.ncpulsa.admin.features.provider.CatalogProviderScreen
import id.ncpulsa.admin.features.communication.WhatsAppOtpScreen
import id.ncpulsa.admin.features.communication.WhatsAppCsScreen
import id.ncpulsa.admin.features.communication.EmailSmtpScreen
import id.ncpulsa.admin.features.administration.GoogleDriveAdminScreen
import id.ncpulsa.admin.features.administration.AdminManagementScreen
import id.ncpulsa.admin.features.administration.AccountDeletionScreen
import id.ncpulsa.admin.features.administration.ChatSettingsScreen
import id.ncpulsa.admin.features.administration.IdentitySecurityScreen
import id.ncpulsa.admin.features.administration.DemoAccountScreen
import id.ncpulsa.admin.features.finance.BankAccountsScreen
import id.ncpulsa.admin.features.finance.PromotionsScreen
import id.ncpulsa.admin.features.finance.LiveTestingScreen
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminShell(
    admin: AdminIdentity,
    activeMenu: String,
    onMenuSelected: (String) -> Unit,
    onLogout: () -> Unit
) {
    var notificationSettingsOpen by remember { mutableStateOf(false) }
    var logoutConfirmationOpen by remember { mutableStateOf(false) }
    val canOpen: (String) -> Boolean = { menu -> AdminPermissionPolicy.canOpen(admin, menu) }
    val visibleGroups = remember(admin) {
        AdminMenuGroups.all.mapNotNull { group ->
            val allowed = group.items.filter { AdminPermissionPolicy.canOpen(admin, it) }
            if (allowed.isEmpty()) null else group.copy(items = allowed)
        }
    }
    val safeMenu = if (canOpen(activeMenu)) activeMenu
        else visibleGroups.firstOrNull()?.items?.firstOrNull() ?: "Ringkasan"
    val safeSelect: (String) -> Unit = { menu -> if (canOpen(menu)) onMenuSelected(menu) }

    // A permanent drawer replaces the old modal menu: selecting a section changes
    // the main workspace while the navigation remains visible on the left.
    PermanentNavigationDrawer(
        drawerContent = {
            PermanentDrawerSheet(
                modifier = Modifier.width(184.dp),
                drawerContainerColor = Color.White
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
                        Text("NcPulsa", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TealDark)
                        Text("ADMIN CONSOLE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Muted)
                        Spacer(Modifier.height(8.dp))
                        Text(admin.displayName, fontSize = 12.sp, color = Ink, maxLines = 1)
                        Text(admin.role, fontSize = 11.sp, color = Muted, maxLines = 1)
                    }
                    Divider(color = PageBg)
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        groups.forEach { group ->
                            item(key = "heading-${group.title}") {
                                Text(
                                    group.title.uppercase(),
                                    modifier = Modifier.padding(start = 10.dp, top = 14.dp, bottom = 6.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Muted
                                )
                            }
                            items(group.items, key = { it }) { menuItem ->
                                NavigationDrawerItem(
                                    label = { Text(menuItem, fontSize = 12.sp, maxLines = 2) },
                                    selected = safeMenu == menuItem,
                                    onClick = { safeSelect(menuItem) },
                                    modifier = Modifier.padding(vertical = 2.dp),
                                    shape = RoundedCornerShape(9.dp),
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = Teal.copy(alpha = 0.12f),
                                        selectedTextColor = TealDark,
                                        unselectedTextColor = Ink
                                    )
                                )
                            }
                        }
                    }
                    Divider(color = PageBg)
                    NavigationDrawerItem(
                        label = { Text("Keluar", fontSize = 13.sp) },
                        selected = false,
                        onClick = { logoutConfirmationOpen = true },
                        icon = { Icon(Icons.Default.Logout, contentDescription = null) },
                        modifier = Modifier.padding(8.dp),
                        colors = NavigationDrawerItemDefaults.colors(unselectedTextColor = Color(0xFFB42318))
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = PageBg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(safeMenu, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                            Text("NcPulsa Admin Console", fontSize = 11.sp, color = Muted)
                        }
                    },
                    actions = {
                        IconButton(onClick = { notificationSettingsOpen = true }) {
                            Icon(Icons.Default.NotificationsNone, contentDescription = "Pengaturan notifikasi", tint = Ink)
                        }
                        IconButton(onClick = { logoutConfirmationOpen = true }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profil dan keluar", tint = Teal)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            }
        ) { padding ->
            when (safeMenu) {
                "Ringkasan" -> DashboardScreen(onNavigate = safeSelect, modifier = Modifier.padding(padding))
                "Pengguna" -> UsersScreen(modifier = Modifier.padding(padding))
                "Verifikasi Identitas" -> VerificationScreen(modifier = Modifier.padding(padding))
                "Transaksi" -> TransactionsScreen(modifier = Modifier.padding(padding))
                "Chat" -> ChatScreen(modifier = Modifier.padding(padding))
                "Setelan Chat" -> ChatSettingsScreen(modifier = Modifier.padding(padding))
                "Keamanan Identitas" -> IdentitySecurityScreen(modifier = Modifier.padding(padding))
                "Akun Demo Play Store" -> DemoAccountScreen(modifier = Modifier.padding(padding))
                "Deposit" -> DepositsScreen(modifier = Modifier.padding(padding))
                "Wallet" -> WalletScreen(modifier = Modifier.padding(padding))
                "Komisi" -> CommissionsScreen(modifier = Modifier.padding(padding))
                "Laporan" -> ReportsScreen(modifier = Modifier.padding(padding))
                "Audit Log" -> AuditLogScreen(modifier = Modifier.padding(padding))
                "Produk" -> ProductsScreen(modifier = Modifier.padding(padding))
                "Kategori" -> CategoriesScreen(modifier = Modifier.padding(padding))
                "Harga" -> PricingScreen(modifier = Modifier.padding(padding))
                "Provider" -> ProviderScreen(modifier = Modifier.padding(padding))
                "Katalog Provider" -> CatalogProviderScreen(modifier = Modifier.padding(padding))
                "WhatsApp OTP" -> WhatsAppOtpScreen(modifier = Modifier.padding(padding))
                "WhatsApp CS" -> WhatsAppCsScreen(modifier = Modifier.padding(padding))
                "Email SMTP" -> EmailSmtpScreen(modifier = Modifier.padding(padding))
                "Google Drive" -> GoogleDriveAdminScreen(modifier = Modifier.padding(padding))
                "Manajemen Admin" -> AdminManagementScreen(modifier = Modifier.padding(padding))
                "Permintaan Hapus Akun" -> AccountDeletionScreen(modifier = Modifier.padding(padding))
                "Rekening Bank" -> BankAccountsScreen(modifier = Modifier.padding(padding))
                "Promo" -> PromotionsScreen(modifier = Modifier.padding(padding))
                "Testing Live" -> LiveTestingScreen(modifier = Modifier.padding(padding))
                else -> ModulePreviewScreen(safeMenu, Modifier.padding(padding))
            }
        }
    }

    if (notificationSettingsOpen) {
        NotificationSettingsDialog(onDismiss = { notificationSettingsOpen = false })
    }

    if (logoutConfirmationOpen) {
        AlertDialog(
            onDismissRequest = { logoutConfirmationOpen = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Anda akan keluar dari NcPulsa Admin pada perangkat ini. Untuk menggunakan aplikasi kembali, Anda perlu login lagi.") },
            confirmButton = {
                TextButton(onClick = {
                    logoutConfirmationOpen = false
                    onLogout()
                }) { Text("Keluar", color = Color(0xFFB42318)) }
            },
            dismissButton = {
                TextButton(onClick = { logoutConfirmationOpen = false }) { Text("Batal") }
            }
        )
    }
}
