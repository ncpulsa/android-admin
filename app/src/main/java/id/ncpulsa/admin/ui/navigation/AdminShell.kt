package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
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
import kotlinx.coroutines.launch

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
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val canOpen: (String) -> Boolean = { menu -> AdminPermissionPolicy.canOpen(admin, menu) }
    val visibleGroups = remember(admin) {
        AdminMenuGroups.all.mapNotNull { group ->
            val allowed = group.items.filter { AdminPermissionPolicy.canOpen(admin, it) }
            if (allowed.isEmpty()) null else group.copy(items = allowed)
        }
    }
    val safeMenu = if (canOpen(activeMenu)) activeMenu
        else AdminPermissionPolicy.firstAllowedMenu(admin, AdminMenuGroups.all.flatMap { it.items }) ?: "Akses Ditolak"
    val safeSelect: (String) -> Unit = { menu -> if (canOpen(menu)) onMenuSelected(menu) }
    val compact = LocalConfiguration.current.screenWidthDp < 600

    val drawerContent: @Composable () -> Unit = {
        AdminDrawerContent(
            admin = admin,
            groups = visibleGroups,
            activeMenu = safeMenu,
            onMenuSelected = { menu ->
                safeSelect(menu)
                scope.launch { drawerState.close() }
            },
            onLogoutRequest = { logoutConfirmationOpen = true },
        )
    }

    if (compact) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = { ModalDrawerSheet { drawerContent() } },
            gesturesEnabled = true
        ) {
            Scaffold(
                containerColor = PageBg,
                topBar = { AdminTopBar(safeMenu, onNotifications = { notificationSettingsOpen = true }, onProfile = { logoutConfirmationOpen = true }) },
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        NavigationBarItem(
                            selected = safeMenu == "Ringkasan",
                            onClick = { safeSelect("Ringkasan") },
                            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                            label = { Text("Ringkasan", fontSize = 10.sp) }
                        )
                        NavigationBarItem(
                            selected = safeMenu == "Pengguna",
                            onClick = { safeSelect("Pengguna") },
                            icon = { Icon(Icons.Default.People, contentDescription = null) },
                            label = { Text("Pengguna", fontSize = 10.sp) }
                        )
                        NavigationBarItem(
                            selected = safeMenu == "Transaksi",
                            onClick = { safeSelect("Transaksi") },
                            icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null) },
                            label = { Text("Transaksi", fontSize = 10.sp) }
                        )
                        NavigationBarItem(
                            selected = safeMenu !in setOf("Ringkasan", "Pengguna", "Transaksi"),
                            onClick = { scope.launch { drawerState.open() } },
                            icon = { Icon(Icons.Default.MoreHoriz, contentDescription = null) },
                            label = { Text("Lainnya", fontSize = 10.sp) }
                        )
                    }
                }
            ) { padding ->
                AdminScreenContent(safeMenu, safeSelect, Modifier.padding(padding))
            }
        }
    } else {
        PermanentNavigationDrawer(
            drawerContent = {
                PermanentDrawerSheet(
                    modifier = Modifier.width(248.dp),
                    drawerContainerColor = Color.White
                ) { drawerContent() }
            }
        ) {
            Scaffold(
                containerColor = PageBg,
                topBar = { AdminTopBar(safeMenu, onNotifications = { notificationSettingsOpen = true }, onProfile = { logoutConfirmationOpen = true }) }
            ) { padding ->
                AdminScreenContent(safeMenu, safeSelect, Modifier.padding(padding))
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminTopBar(
    title: String,
    onNotifications: () -> Unit,
    onProfile: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Text("NcPulsa Admin Console", fontSize = 11.sp, color = Muted)
            }
        },
        actions = {
            IconButton(onClick = onNotifications) {
                Icon(Icons.Default.NotificationsNone, contentDescription = "Pengaturan notifikasi", tint = Ink)
            }
            IconButton(onClick = onProfile) {
                Icon(Icons.Default.AccountCircle, contentDescription = "Profil dan keluar", tint = Teal)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
private fun AdminDrawerContent(
    admin: AdminIdentity,
    groups: List<AdminMenuGroup>,
    activeMenu: String,
    onMenuSelected: (String) -> Unit,
    onLogoutRequest: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            Text("NcPulsa", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = TealDark)
            Text("ADMIN CONSOLE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Muted)
            Spacer(Modifier.height(10.dp))
            Text(admin.displayName, fontSize = 13.sp, color = Ink, maxLines = 1)
            Text(admin.role, fontSize = 11.sp, color = Muted, maxLines = 1)
        }
        HorizontalDivider(color = PageBg)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
        ) {
            groups.forEach { group ->
                item(key = "heading-${group.title}") {
                    Text(
                        group.title.uppercase(),
                        modifier = Modifier.padding(start = 12.dp, top = 14.dp, bottom = 6.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Muted
                    )
                }
                items(group.items, key = { it }) { menuItem ->
                    NavigationDrawerItem(
                        label = { Text(menuItem, fontSize = 13.sp, maxLines = 2) },
                        selected = activeMenu == menuItem,
                        onClick = { onMenuSelected(menuItem) },
                        modifier = Modifier.padding(vertical = 2.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = Teal.copy(alpha = 0.12f),
                            selectedTextColor = TealDark,
                            unselectedTextColor = Ink
                        )
                    )
                }
            }
        }
        HorizontalDivider(color = PageBg)
        NavigationDrawerItem(
            label = { Text("Keluar", fontSize = 13.sp) },
            selected = false,
            onClick = onLogoutRequest,
            icon = { Icon(Icons.Default.Logout, contentDescription = null) },
            modifier = Modifier.padding(10.dp),
            colors = NavigationDrawerItemDefaults.colors(unselectedTextColor = Color(0xFFB42318))
        )
    }
}

@Composable
private fun AdminScreenContent(menu: String, onNavigate: (String) -> Unit, modifier: Modifier) {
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
        "Ringkasan" -> DashboardScreen(onNavigate = onNavigate, modifier = modifier)
        "Pengguna" -> UsersScreen(modifier = modifier)
        "Verifikasi Identitas" -> VerificationScreen(modifier = modifier)
        "Transaksi" -> TransactionsScreen(modifier = modifier)
        "Chat" -> ChatScreen(modifier = modifier)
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
