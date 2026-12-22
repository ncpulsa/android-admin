package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.staticCompositionLocalOf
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

internal val LocalAdminReloadSignal = staticCompositionLocalOf { 0 }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminShell(
    admin: AdminIdentity,
    activeMenu: String,
    onMenuSelected: (String) -> Unit,
    onLogout: () -> Unit
) {
    var notificationSettingsOpen by remember { mutableStateOf(false) }
    var profileDialogOpen by remember { mutableStateOf(false) }
    var reloadSignal by remember { mutableIntStateOf(0) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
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
            onClose = { scope.launch { drawerState.close() } },
            showClose = compact,
        )
    }

    if (compact) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = { ModalDrawerSheet(modifier = Modifier.widthIn(max = 320.dp)) { drawerContent() } },
            gesturesEnabled = true
        ) {
            Scaffold(
                containerColor = PageBg,
                topBar = {
                    if (safeMenu != "Chat") AdminTopBar(
                        safeMenu,
                        showBack = safeMenu != "Ringkasan",
                        onBack = { safeSelect(if (safeMenu in settingsItems) "Pengaturan" else "Ringkasan") },
                        onMenu = { scope.launch { drawerState.open() } },
                        onReload = { reloadSignal++ },
                        onNotifications = { notificationSettingsOpen = true },
                        onProfile = { profileDialogOpen = true }
                    )
                },
                bottomBar = {
                    if (shouldShowBottomNavigation(safeMenu)) {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = true,
                                onClick = { safeSelect("Ringkasan") },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Home") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { notificationSettingsOpen = true },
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
                    AdminScreenContent(safeMenu, safeSelect, visibleGroups.flatMap { it.items }, Modifier.padding(padding))
                }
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
                topBar = { if (safeMenu != "Chat") AdminTopBar(safeMenu, showBack = safeMenu != "Ringkasan", onBack = { safeSelect(if (safeMenu in settingsItems) "Pengaturan" else "Ringkasan") }, onReload = { reloadSignal++ }, onNotifications = { notificationSettingsOpen = true }, onProfile = { profileDialogOpen = true }) }
            ) { padding ->
                CompositionLocalProvider(LocalAdminReloadSignal provides reloadSignal) {
                    AdminScreenContent(safeMenu, safeSelect, visibleGroups.flatMap { it.items }, Modifier.padding(padding))
                }
            }
        }
    }

    if (notificationSettingsOpen) {
        NotificationSettingsDialog(onDismiss = { notificationSettingsOpen = false })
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
                }) { Text("Keluar", color = Color(0xFFB42318), maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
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
    onMenu: (() -> Unit)? = null,
    onReload: () -> Unit,
    onNotifications: () -> Unit,
    onProfile: () -> Unit
) {
    TopAppBar(
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali ke halaman sebelumnya", tint = Color.White)
                }
            } else if (onMenu != null) {
                IconButton(onClick = onMenu, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Menu, contentDescription = "Buka menu navigasi", tint = Color.White)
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
            IconButton(onClick = onNotifications, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.NotificationsNone, contentDescription = "Pengaturan notifikasi", tint = Color.White)
            }
            IconButton(onClick = onProfile, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.AccountCircle, contentDescription = "Profil dan keluar", tint = Color.White)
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

private fun shouldShowBottomNavigation(menu: String): Boolean = menu == "Ringkasan"

@Composable
private fun AdminDrawerContent(
    admin: AdminIdentity,
    groups: List<AdminMenuGroup>,
    activeMenu: String,
    onMenuSelected: (String) -> Unit,
    onClose: () -> Unit,
    showClose: Boolean,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                Text("NcPulsa", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = TealDark)
                Text("ADMIN CONSOLE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Muted)
                Spacer(Modifier.height(10.dp))
                Text(admin.displayName, fontSize = 13.sp, color = Ink, maxLines = 1)
                Text(admin.role, fontSize = 11.sp, color = Muted, maxLines = 1)
            }
            if (showClose) {
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup menu", tint = Ink)
                }
            }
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
                        label = { Text(menuItem, fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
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
    }
}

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
