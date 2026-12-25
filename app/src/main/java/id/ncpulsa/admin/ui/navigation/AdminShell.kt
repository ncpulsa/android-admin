package id.ncpulsa.admin

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.network.AdminIdentity
import id.ncpulsa.admin.data.network.AdminAccessDeniedSignal
import id.ncpulsa.admin.data.navigation.AdminNavigationBadgeRepository
import id.ncpulsa.admin.data.navigation.AdminNavigationBadgeCounts
import id.ncpulsa.admin.data.provider.AdminProviderRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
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
import id.ncpulsa.admin.features.provider.DigiflazzDepositScreen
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
    var accessDeniedOpen by remember { mutableStateOf(false) }
    var reloadSignal by remember { mutableIntStateOf(0) }
    var exitConfirmationOpen by remember { mutableStateOf(false) }
    var logoutConfirmationOpen by remember { mutableStateOf(false) }
    var digiflazzAmount by remember(admin) { mutableStateOf<Double?>(null) }
    var digiflazzMode by remember(admin) { mutableStateOf("development") }
    var digiflazzLoading by remember(admin) { mutableStateOf(false) }
    var digiflazzError by remember(admin) { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val providerRepository = remember(context) { AdminProviderRepository(context) }
    val badgeRepository = remember(context) { AdminNavigationBadgeRepository(context) }
    var navigationBadgeCounts by remember(admin) { mutableStateOf(AdminNavigationBadgeCounts()) }
    val scope = rememberCoroutineScope()
    val refreshDigiflazzBalance: () -> Unit = {
        if (!digiflazzLoading) {
            digiflazzLoading = true
            digiflazzError = null
            scope.launch {
                try {
                    val result = providerRepository.digiflazzBalance()
                    digiflazzAmount = result.amount
                    digiflazzMode = result.mode
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    digiflazzError = failure.message ?: "Saldo Digiflazz gagal dimuat."
                } finally {
                    digiflazzLoading = false
                }
            }
        }
    }
    val logoutAdmin: () -> Unit = {
        digiflazzAmount = null
        digiflazzMode = "development"
        digiflazzError = null
        digiflazzLoading = false
        onLogout()
    }
    val activity = context as? Activity
    // Apply the existing server-aligned permission map to navigation as well as API mutations.
    // The server remains authoritative; this also prevents unauthorized screens from loading data.
    val canOpen: (String) -> Boolean = { menu ->
        when (menu) {
            "Profil" -> true
            "Pengaturan" -> AdminMenuGroups.all.firstOrNull { it.title == "Pengaturan" }
                ?.items.orEmpty().any { AdminPermissionPolicy.canOpen(admin, it) }
            else -> AdminPermissionPolicy.canOpen(admin, menu)
        }
    }
    val visibleGroups = AdminMenuGroups.all.mapNotNull { group ->
        val allowedItems = group.items.filter { AdminPermissionPolicy.canOpen(admin, it) }
        if (allowedItems.isEmpty()) null else group.copy(items = allowedItems)
    }
    val settingsItems = visibleGroups.firstOrNull { it.title == "Pengaturan" }?.items.orEmpty()
    val canOpenSettingsHub = settingsItems.isNotEmpty()
    val safeMenu = activeMenu.takeIf(canOpen)
        ?: AdminPermissionPolicy.firstAllowedMenu(admin, AdminMenuGroups.all.flatMap { it.items })
        ?: "Akses Ditolak"
    LaunchedEffect(admin, safeMenu, reloadSignal) {
        val depositCount = if (canOpen("Deposit")) runCatching { badgeRepository.depositPendingCount() }.getOrNull() else 0
        val transactionCount = if (canOpen("Transaksi")) runCatching { badgeRepository.transactionPendingCount() }.getOrNull() else 0
        val chatCount = if (canOpen("Chat")) runCatching { badgeRepository.newChatTicketCount() }.getOrNull() else 0
        navigationBadgeCounts = navigationBadgeCounts.copy(
            depositPending = depositCount ?: if (canOpen("Deposit")) navigationBadgeCounts.depositPending else 0,
            transactionPending = transactionCount ?: if (canOpen("Transaksi")) navigationBadgeCounts.transactionPending else 0,
            newChatTickets = chatCount ?: if (canOpen("Chat")) navigationBadgeCounts.newChatTickets else 0
        )
    }
    val safeSelect: (String) -> Unit = { menu ->
        if (canOpen(menu)) onMenuSelected(menu)
        else {
            accessDeniedOpen = true
            onMenuSelected("Akses Ditolak")
        }
    }

    LaunchedEffect(Unit) {
        AdminAccessDeniedSignal.events.collect { accessDeniedOpen = true }
    }

    BackHandler {
        when {
            loginLogsOpen -> loginLogsOpen = false
            exitConfirmationOpen -> exitConfirmationOpen = false
            safeMenu != "Ringkasan" -> safeSelect(if (safeMenu in settingsItems) "Pengaturan" else "Ringkasan")
            else -> exitConfirmationOpen = true
        }
    }

    Scaffold(
        containerColor = PageBg,
        topBar = {
            if (safeMenu != "Chat" && safeMenu != "Ringkasan") AdminTopBar(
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
                Box(Modifier.fillMaxWidth().height(70.dp)) {
                    Surface(
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(70.dp),
                        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                        color = Color(0xFF17A2B8),
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            Modifier.fillMaxWidth().height(70.dp)
                                .background(Brush.horizontalGradient(listOf(Color(0xFF17A2B8), Color(0xFF17A2B8), Color(0xFF17A2B8))))
                                .padding(horizontal = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            @Composable
                            fun androidx.compose.foundation.layout.RowScope.AdminNavEntry(
                                icon: androidx.compose.ui.graphics.vector.ImageVector,
                                label: String,
                                selected: Boolean,
                                badgeCount: Int = 0,
                                action: () -> Unit
                            ) {
                                Column(
                                    Modifier.weight(1f).fillMaxHeight()
                                        .clickable(onClick = action).padding(top = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) Badge(
                                                containerColor = Color(0xFFD92D20),
                                                contentColor = Color.White
                                            ) { Text(if (badgeCount > 99) "99+" else badgeCount.toString(), fontSize = 9.sp) }
                                        }
                                    ) {
                                        Icon(
                                            icon,
                                            contentDescription = label,
                                            tint = if (selected) Color.White else Color(0xFFCAC6E8),
                                            modifier = Modifier.size(25.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        label,
                                        fontSize = 9.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                    if (selected) {
                                        Spacer(Modifier.height(3.dp))
                                        Box(Modifier.width(30.dp).height(3.dp).background(Color.White, RoundedCornerShape(8.dp)))
                                    }
                                }
                            }

                            if (canOpen("Ringkasan")) {
                                AdminNavEntry(Icons.Default.Home, "Home", safeMenu == "Ringkasan") {
                                    safeSelect("Ringkasan")
                                }
                            } else {
                                Spacer(Modifier.weight(1f).fillMaxHeight())
                            }
                            if (canOpen("Transaksi")) {
                                AdminNavEntry(Icons.Default.ReceiptLong, "Transaksi", safeMenu == "Transaksi", navigationBadgeCounts.transactionPending) {
                                    safeSelect("Transaksi")
                                }
                            } else {
                                Spacer(Modifier.weight(1f).fillMaxHeight())
                            }
                            Spacer(Modifier.weight(1f))
                            if (canOpen("Chat")) {
                                AdminNavEntry(Icons.Default.ChatBubbleOutline, "Live Chat", false, navigationBadgeCounts.newChatTickets) {
                                    safeSelect("Chat")
                                }
                            } else {
                                Spacer(Modifier.weight(1f).fillMaxHeight())
                            }
                            AdminNavEntry(Icons.Default.AccountCircle, "Profil", safeMenu == "Profil") {
                                safeSelect("Profil")
                            }
                        }
                    }
                    if (canOpen("Deposit")) {
                        Box(
                            Modifier.align(Alignment.TopCenter).offset(y = (-26).dp).size(72.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                onClick = { safeSelect("Deposit") },
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF17A2B8),
                                shadowElevation = 10.dp,
                                border = BorderStroke(4.dp, Color.White),
                                modifier = Modifier.size(66.dp)
                            ) {
                                Box(
                                    Modifier.background(
                                        Brush.linearGradient(listOf(Color(0xFF17A2B8), Color(0xFF17A2B8)))
                                    ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (navigationBadgeCounts.depositPending > 0) Badge(
                                                containerColor = Color(0xFFD92D20),
                                                contentColor = Color.White
                                            ) {
                                                val count = navigationBadgeCounts.depositPending
                                                Text(if (count > 99) "99+" else count.toString(), fontSize = 9.sp)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.AccountBalanceWallet,
                                            contentDescription = "Deposit",
                                            tint = Color.White,
                                            modifier = Modifier.size(29.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        CompositionLocalProvider(LocalAdminReloadSignal provides reloadSignal) {
            AdminScreenContent(
                safeMenu,
                safeSelect,
                visibleGroups.flatMap { it.items },
                Modifier.padding(padding),
                admin,
                { logoutConfirmationOpen = true },
                digiflazzAmount,
                digiflazzMode,
                digiflazzLoading,
                digiflazzError,
                refreshDigiflazzBalance,
                { loginLogsOpen = true }
            )
        }
    }

    if (loginLogsOpen) {
        AdminLoginLogDialog(onDismiss = { loginLogsOpen = false })
    }
    if (accessDeniedOpen) {
        AlertDialog(
            onDismissRequest = { accessDeniedOpen = false },
            title = { Text("Akses Ditolak") },
            text = { Text("Anda belum Ada izin") },
            confirmButton = {
                TextButton(onClick = { accessDeniedOpen = false }) { Text("Mengerti") }
            }
        )
    }
    if (logoutConfirmationOpen) {
        AlertDialog(
            onDismissRequest = { logoutConfirmationOpen = false },
            title = { Text("Keluar Akun?") },
            text = { Text("Apakah Anda yakin ingin mengakhiri sesi admin NcPulsa pada perangkat ini?") },
            confirmButton = {
                TextButton(onClick = {
                    logoutConfirmationOpen = false
                    logoutAdmin()
                }) { Text("Keluar", color = Color(0xFFB42318)) }
            },
            dismissButton = {
                TextButton(onClick = { logoutConfirmationOpen = false }) { Text("Batal") }
            }
        )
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
}

@Composable
private fun AdminProfileScreen(admin: AdminIdentity, onLogout: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Teal, modifier = Modifier.size(72.dp))
                Text(admin.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
                Text("Administrator NcPulsa", style = MaterialTheme.typography.bodyMedium, color = Muted)
                HorizontalDivider(color = Color(0xFFE7EEF0))
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Informasi Akun", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Ink)
                    Text("Nama: ${admin.displayName}", style = MaterialTheme.typography.bodyMedium, color = Ink)
                    Text("Peran: ${admin.role}", style = MaterialTheme.typography.bodyMedium, color = Ink)
                    Text("Status: Sesi aktif", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF16804A))
                }
            }
        }
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB42318))
        ) {
            Text("Keluar Akun", maxLines = 1)
        }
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

// Keep bottom navigation on the main dashboard only; work pages use the full screen.
private fun shouldShowBottomNavigation(menu: String): Boolean =
    menu == "Ringkasan"

@Composable
private fun AdminScreenContent(
    menu: String,
    onNavigate: (String) -> Unit,
    menuItems: List<String>,
    modifier: Modifier,
    admin: AdminIdentity,
    onLogout: () -> Unit,
    digiflazzAmount: Double?,
    digiflazzMode: String,
    digiflazzLoading: Boolean,
    digiflazzError: String?,
    onRefreshDigiflazz: () -> Unit,
    onNotifications: () -> Unit
) {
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
        "Ringkasan" -> DashboardScreen(
            admin = admin,
            onNavigate = onNavigate,
            menuItems = menuItems,
            digiflazzAmount = digiflazzAmount,
            digiflazzMode = digiflazzMode,
            digiflazzLoading = digiflazzLoading,
            digiflazzError = digiflazzError,
            onRefreshDigiflazz = onRefreshDigiflazz,
            onNotifications = onNotifications,
            modifier = modifier
        )
        "Profil" -> ProfessionalAdminProfileScreen(admin = admin, onLogout = onLogout, modifier = modifier)
        "Pengaturan" -> AdminSettingsHubScreen(menuItems = menuItems, onNavigate = onNavigate, modifier = modifier)
        "Pengguna" -> UsersScreen(modifier = modifier)
        "Verifikasi Identitas" -> VerificationScreen(modifier = modifier)
        "Transaksi" -> TransactionsScreen(modifier = modifier)
        "Chat" -> ChatScreen(modifier = modifier, onBackToDashboard = { onNavigate("Ringkasan") })
        "Setelan Chat" -> ChatSettingsScreen(modifier = modifier)
        "Keamanan Identitas" -> IdentitySecurityScreen(modifier = modifier)
        "Akun Demo Play Store" -> DemoAccountScreen(modifier = modifier)
        "Deposit" -> DepositsScreen(modifier = modifier)
        "Deposit Digiflazz" -> DigiflazzDepositScreen(modifier = modifier)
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
