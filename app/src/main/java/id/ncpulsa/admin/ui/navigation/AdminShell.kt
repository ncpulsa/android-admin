package id.ncpulsa.admin

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

internal val LocalAdminReloadSignal = staticCompositionLocalOf { 0 }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminShell(
    admin: AdminIdentity,
    activeMenu: String,
    onMenuSelected: (String) -> Unit,
    onLogout: () -> Unit
) {
    var loginLogsOpen by remember { mutableStateOf(false) }
    var profileDialogOpen by remember { mutableStateOf(false) }
    var reloadSignal by remember { mutableIntStateOf(0) }
    var exitConfirmationOpen by remember { mutableStateOf(false) }
    val activity = LocalContext.current as? Activity
    val canOpen: (String) -> Boolean = { menu -> AdminPermissionPolicy.canOpen(admin, menu) }
    val visibleGroups = remember(admin) {
        AdminMenuGroups.all.mapNotNull { group ->
            val allowed = group.items.filter { AdminPermissionPolicy.canOpen(admin, it) }
            if (allowed.isEmpty()) null else group.copy(items = allowed)
        }
    }
    val settingsItems = visibleGroups.firstOrNull { it.title == "Pengaturan" }?.items.orEmpty()
    val canOpenSettingsHub = settingsItems.isNotEmpty()
    val safeMenu = if (activeMenu == "Pengaturan" && canOpenSettingsHub) "Pengaturan"
        else if (canOpen(activeMenu)) activeMenu
        else AdminPermissionPolicy.firstAllowedMenu(admin, AdminMenuGroups.all.flatMap { it.items }) ?: "Akses Ditolak"
    val safeSelect: (String) -> Unit = { menu ->
        if (menu == "Pengaturan" && canOpenSettingsHub) onMenuSelected(menu)
        else if (canOpen(menu)) onMenuSelected(menu)
    }

    BackHandler {
        when {
            loginLogsOpen -> loginLogsOpen = false
            profileDialogOpen -> profileDialogOpen = false
            exitConfirmationOpen -> exitConfirmationOpen = false
            safeMenu != "Ringkasan" -> safeSelect(if (safeMenu in settingsItems) "Pengaturan" else "Ringkasan")
            else -> exitConfirmationOpen = true
        }
    }

    Scaffold(
        containerColor = PageBg,
        topBar = {
            if (safeMenu != "Chat") AdminTopBar(
                safeMenu,
                showBack = safeMenu != "Ringkasan",
                onBack = { safeSelect(if (safeMenu in settingsItems) "Pengaturan" else "Ringkasan") },
                onReload = { reloadSignal++ },
                showNotifications = safeMenu == "Ringkasan",
                onNotifications = { loginLogsOpen = true }
            )
        },
        bottomBar = {
            if (shouldShowBottomNavigation(safeMenu)) {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = safeMenu == "Promo",
                        onClick = { safeSelect("Promo") },
                        icon = { Icon(Icons.Default.LocalOffer, contentDescription = "Promo") },
                        label = { Text("Promo") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { loginLogsOpen = true },
                        icon = { Icon(Icons.Default.NotificationsNone, contentDescription = "Notifikasi") },
                        label = { Text("Notifikasi") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { profileDialogOpen = true },
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profil") },
                        label = { Text("Profil") }
                    )
                }
            }
        }
    ) { padding ->
        CompositionLocalProvider(LocalAdminReloadSignal provides reloadSignal) {
            AdminScreenContent(
                safeMenu,
                safeSelect,
                visibleGroups.flatMap { it.items },
                Modifier.padding(padding)
            )
        }
    }

    if (loginLogsOpen) {
        AdminLoginLogDialog(onDismiss = { loginLogsOpen = false })
    }
    if (exitConfirmationOpen) {
        AlertDialog(
            onDismissRequest = { exitConfirmationOpen = false },
            title = { Text("Keluar dari NcPulsa Admin?") },
            text = { Text("Apakah Anda yakin ingin keluar dari aplikasi?") },
            confirmButton = {
                TextButton(onClick = {
                    exitConfirmationOpen = false
                    activity?.finish()
                }) { Text("Keluar", color = Color(0xFFB42318)) }
            },
            dismissButton = {
                TextButton(onClick = { exitConfirmationOpen = false }) { Text("Batal") }
            }
        )
    }
    if (profileDialogOpen) {
        AlertDialog(
            onDismissRequest = { profileDialogOpen = false },
            title = { Text("Profil Admin") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(admin.displayName, fontWeight = FontWeight.SemiBold, color = Ink)
                    Text("Peran: ${admin.role}", color = Muted)
                    Text("Akun NcPulsa Admin", fontSize = 12.sp, color = Muted)
                }
            },
            confirmButton = {
                TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = {
                    profileDialogOpen = false
                    onLogout()
                }) { Text("Keluar Akun", color = Color(0xFFB42318), maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            dismissButton = {
                TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { profileDialogOpen = false }) { Text("Tutup", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminTopBar(
    title: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onReload: () -> Unit,
    showNotifications: Boolean,
    onNotifications: () -> Unit
) {
    TopAppBar(
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali ke halaman sebelumnya", tint = Color.White)
                }
            }
        },
        title = {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
        },
        actions = {
            IconButton(onClick = onReload, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang halaman", tint = Color.White)
            }
            if (showNotifications) {
                IconButton(onClick = onNotifications, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.NotificationsNone, contentDescription = "Riwayat login admin", tint = Color.White)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Teal,
            scrolledContainerColor = Teal,
            navigationIconContentColor = Color.White,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

private fun shouldShowBottomNavigation(menu: String): Boolean = menu == "Promo"

@Composable
private fun AdminScreenContent(menu: String, onNavigate: (String) -> Unit, menuItems: List<String>, modifier: Modifier) {
    when (menu) {
        "Akses Ditolak" -> Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Akses menu belum tersedia", style = MaterialTheme.typography.titleMedium, color = Ink)
            Spacer(Modifier.height(8.dp))
            Text(
                "Akun admin ini belum memiliki izin untuk membuka menu Admin. Hubungi Super Admin untuk penyesuaian hak akses.",
                style = MaterialTheme.typography.bodyMedium,
                color = Muted
            )
        }
        "Ringkasan" -> DashboardScreen(onNavigate = onNavigate, menuItems = menuItems, modifier = modifier)
        "Pengaturan" -> AdminSettingsHubScreen(menuItems = menuItems, onNavigate = onNavigate, modifier = modifier)
        "Pengguna" -> UsersScreen(modifier = modifier)
        "Verifikasi Identitas" -> VerificationScreen(modifier = modifier)
        "Transaksi" -> TransactionsScreen(modifier = modifier)
        "Chat" -> ChatScreen(modifier = modifier, onBackToDashboard = { onNavigate("Ringkasan") })
        "Setelan Chat" -> ChatSettingsScreen(modifier = modifier)
        "Keamanan Identitas" -> IdentitySecurityScreen(modifier = modifier)
        "Akun Demo Play Store" -> DemoAccountScreen(modifier = modifier)
        "Deposit" -> DepositsScreen(modifier = modifier)
        "Wallet" -> WalletScreen(modifier = modifier)
        "Komisi" -> CommissionsScreen(modifier = modifier)
        "Laporan" -> ReportsScreen(modifier = modifier)
        "Audit Log" -> AuditLogScreen(modifier = modifier)
        "Produk" -> ProductsScreen(modifier = modifier)
        "Kategori" -> CategoriesScreen(modifier = modifier)
        "Harga" -> PricingScreen(modifier = modifier)
        "Provider" -> ProviderScreen(modifier = modifier)
        "Katalog Provider" -> CatalogProviderScreen(modifier = modifier)
        "WhatsApp OTP" -> WhatsAppOtpScreen(modifier = modifier)
        "WhatsApp CS" -> WhatsAppCsScreen(modifier = modifier)
        "Email SMTP" -> EmailSmtpScreen(modifier = modifier)
        "Google Drive" -> GoogleDriveAdminScreen(modifier = modifier)
        "Manajemen Admin" -> AdminManagementScreen(modifier = modifier)
        "Permintaan Hapus Akun" -> AccountDeletionScreen(modifier = modifier)
        "Rekening Bank" -> BankAccountsScreen(modifier = modifier)
        "Promo" -> PromotionsScreen(modifier = modifier)
        "Testing Live" -> LiveTestingScreen(modifier = modifier)
        else -> ModulePreviewScreen(menu, modifier)
    }
}
