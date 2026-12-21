package id.ncpulsa.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Teal = Color(0xFF17A2B8)
private val TealDark = Color(0xFF117A8B)
private val PageBg = Color(0xFFF4F7F8)
private val Ink = Color(0xFF1F2933)
private val Muted = Color(0xFF64748B)
private val Line = Color(0xFFE2E8F0)
private val Green = Color(0xFF16845B)
private val Amber = Color(0xFFB7791F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NcPulsaAdminApp() }
    }
}

@Composable
private fun NcPulsaAdminApp() {
    var loggedIn by remember { mutableStateOf(false) }
    var activeMenu by remember { mutableStateOf("Ringkasan") }
    var drawerOpen by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Teal,
            onPrimary = Color.White,
            background = PageBg,
            surface = Color.White,
            onSurface = Ink
        )
    ) {
        if (!loggedIn) {
            LoginScreen(onPreview = { loggedIn = true })
        } else {
            AdminShell(
                activeMenu = activeMenu,
                onMenuSelected = { activeMenu = it; drawerOpen = false },
                drawerOpen = drawerOpen,
                onDrawerChange = { drawerOpen = it },
                onLogout = { loggedIn = false }
            )
        }
    }
}

@Composable
private fun LoginScreen(onPreview: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().background(PageBg).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(64.dp).background(Teal, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text("NcPulsa", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("ADMIN CONSOLE", fontSize = 12.sp, letterSpacing = 2.sp, color = Muted)
        Spacer(Modifier.height(34.dp))
        Text("Masuk ke akun admin", fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("Gunakan akun admin NcPulsa yang sudah terdaftar.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email admin") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onPreview,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Lihat Pratinjau Desain", fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(14.dp))
        Text(
            "MODE DESAIN — tombol hanya membuka pratinjau. Login server belum diaktifkan.",
            color = Muted, fontSize = 11.sp
        )
    }
}

private val menuGroups = listOf(
    "Dashboard" to listOf("Ringkasan"),
    "Manajemen" to listOf("Pengguna", "Verifikasi Identitas", "Komisi"),
    "Live Chat" to listOf("Chat", "Setelan Chat"),
    "Produk" to listOf("Produk", "Kategori", "Harga"),
    "Transaksi & Keuangan" to listOf("Transaksi", "Testing Live", "Deposit", "Rekening Bank", "Wallet", "Laporan"),
    "Promosi" to listOf("Promo"),
    "Sistem" to listOf("Audit Log"),
    "Pengaturan" to listOf("Provider", "Katalog Provider", "Keamanan Identitas", "Email SMTP", "WhatsApp OTP", "WhatsApp CS", "Google Drive", "Manajemen Admin", "Permintaan Hapus Akun", "Akun Demo Play Store")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminShell(
    activeMenu: String,
    onMenuSelected: (String) -> Unit,
    drawerOpen: Boolean,
    onDrawerChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        containerColor = PageBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(activeMenu, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                        Text("NcPulsa Admin Console", fontSize = 11.sp, color = Muted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { onDrawerChange(true) }) {
                        Icon(Icons.Default.Menu, contentDescription = "Buka menu", tint = Ink)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.NotificationsNone, contentDescription = "Notifikasi", tint = Ink)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil dan keluar", tint = Teal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val destinations = listOf("Ringkasan", "Pengguna", "Transaksi", "Lainnya")
                val icons = listOf(Icons.Default.Dashboard, Icons.Default.People, Icons.Default.ReceiptLong, Icons.Default.Apps)
                destinations.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = if (label == "Lainnya") false else activeMenu == label,
                        onClick = {
                            if (label == "Lainnya") onDrawerChange(true) else onMenuSelected(label)
                        },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        if (activeMenu == "Ringkasan") {
            DashboardScreen(Modifier.padding(padding))
        } else {
            ModulePreviewScreen(activeMenu, Modifier.padding(padding))
        }
    }

    if (drawerOpen) {
        ModalNavigationDrawerContent(
            activeMenu = activeMenu,
            onSelect = onMenuSelected,
            onClose = { onDrawerChange(false) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModalNavigationDrawerContent(
    activeMenu: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onClose, containerColor = Color.White) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Semua Menu", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = "Tutup menu") }
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp).padding(horizontal = 12.dp)
        ) {
            menuGroups.forEach { (group, menuItems) ->
                item {
                    Text(
                        group.uppercase(),
                        modifier = Modifier.padding(start = 12.dp, top = 14.dp, bottom = 6.dp),
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Muted
                    )
                }
                items(menuItems) { menuItem ->
                    NavigationDrawerItem(
                        label = { Text(menuItem, fontSize = 14.sp) },
                        selected = activeMenu == menuItem,
                        onClick = { onSelect(menuItem) },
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
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun DashboardScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Teal),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Selamat datang,", color = Color.White.copy(alpha = 0.88f), fontSize = 13.sp)
                        Text("Administrator NcPulsa", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Text("Ringkasan operasional • WIB", color = Color.White.copy(alpha = 0.88f), fontSize = 11.sp)
                    }
                    Box(
                        Modifier.size(46.dp).background(Color.White.copy(alpha = 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(27.dp))
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ringkasan Bisnis", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text("Hari ini", fontSize = 11.sp, color = TealDark, fontWeight = FontWeight.SemiBold)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Total Pengguna", "—", "Data server", Icons.Default.People, Modifier.weight(1f))
                    SummaryCard("Transaksi Hari Ini", "—", "Data server", Icons.Default.ReceiptLong, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Deposit Menunggu", "—", "Tidak termasuk expired", Icons.Default.HourglassTop, Modifier.weight(1f))
                    SummaryCard("Keuntungan Bersih", "—", "Menunggu definisi API", Icons.Default.AccountBalanceWallet, Modifier.weight(1f))
                }
            }
        }
        item { DigiflazzCard() }
        item {
            Text("Akses Cepat", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("Pengguna", Icons.Default.People, Modifier.weight(1f))
                QuickAction("Deposit", Icons.Default.Savings, Modifier.weight(1f))
                QuickAction("Chat", Icons.Default.Chat, Modifier.weight(1f))
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Aktivitas Terbaru", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.weight(1f))
                        Text("Lihat semua", color = TealDark, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Aktivitas akan ditampilkan setelah aplikasi terhubung ke API NcPulsa.", color = Muted, fontSize = 13.sp)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Amber, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("Pratinjau desain — belum menggunakan data server.", color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    note: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                Modifier.size(34.dp).background(Teal.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = TealDark, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(3.dp))
            Text(note, fontSize = 10.sp, color = Muted)
        }
    }
}

@Composable
private fun DigiflazzCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Saldo Digiflazz", color = Muted, fontSize = 12.sp)
                    Text("Rp —", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Belum diperbarui dari server", color = Muted, fontSize = 11.sp)
                }
                OutlinedButton(onClick = { }, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Refresh")
                }
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable { },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = TealDark)
            Spacer(Modifier.height(6.dp))
            Text(label, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun ModulePreviewScreen(title: String, modifier: Modifier = Modifier) {
    var search by remember(title) { mutableStateOf("") }
    val helper = when (title) {
        "Pengguna" -> "Kelola akun, status anggota, dan detail pengguna."
        "Verifikasi Identitas" -> "Tinjau status verifikasi dan dokumen sesuai akses admin."
        "Komisi" -> "Pantau komisi dan ringkasan pencatatan."
        "Chat", "Setelan Chat" -> "Kelola percakapan dan alur layanan pelanggan."
        "Transaksi", "Deposit", "Wallet", "Rekening Bank", "Laporan" -> "Pantau transaksi dan keuangan dengan filter yang jelas."
        "Produk", "Kategori", "Harga", "Katalog Provider" -> "Kelola katalog dan informasi produk."
        else -> "Kelola konfigurasi dan aktivitas sistem NcPulsa."
    }
    val filters = when (title) {
        "Pengguna" -> listOf("Semua", "Aktif", "Nonaktif")
        "Deposit" -> listOf("Semua", "Menunggu", "Disetujui", "Ditolak")
        "Chat" -> listOf("Pesan Baru", "Diproses", "Selesai", "Ditutup")
        "Transaksi" -> listOf("Semua", "Berhasil", "Pending", "Gagal")
        else -> listOf("Semua", "Aktif", "Nonaktif")
    }
    var selectedFilter by remember(title) { mutableStateOf(filters.first()) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(4.dp))
                Text(helper, fontSize = 13.sp, color = Muted)
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Cari $title...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Muted) },
                shape = RoundedCornerShape(12.dp)
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(48.dp).background(Teal.copy(alpha = 0.10f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Dns, contentDescription = null, tint = TealDark, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Tampilan $title", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Daftar dan detail akan diisi dari API NcPulsa setelah audit endpoint dan hak akses selesai.",
                        fontSize = 12.sp, color = Muted
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("MODE DESAIN • DATA BELUM TERHUBUNG", fontSize = 10.sp, color = Amber, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
