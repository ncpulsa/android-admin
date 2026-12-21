package id.ncpulsa.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
            DashboardScreen(onNavigate = onMenuSelected, modifier = Modifier.padding(padding))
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
private fun DashboardScreen(onNavigate: (String) -> Unit, modifier: Modifier = Modifier) {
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
                QuickAction("Pengguna", Icons.Default.People, onClick = { onNavigate("Pengguna") }, modifier = Modifier.weight(1f))
                QuickAction("Deposit", Icons.Default.Savings, onClick = { onNavigate("Deposit") }, modifier = Modifier.weight(1f))
                QuickAction("Chat", Icons.Default.Chat, onClick = { onNavigate("Chat") }, modifier = Modifier.weight(1f))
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
                        Text("Lihat semua", modifier = Modifier.clickable { onNavigate("Audit Log") }, color = TealDark, fontSize = 11.sp)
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
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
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
                OutlinedButton(onClick = { showConfigForm = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Buka formulir pratinjau")
                }
            }
        }
        if (title in listOf("Pengguna", "Verifikasi Identitas", "Chat", "Transaksi", "Deposit", "Produk", "Kategori", "Harga", "Promo", "Manajemen Admin", "Permintaan Hapus Akun")) {
            item {
                OutlinedButton(onClick = { showDetail = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lihat contoh detail")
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

@Composable
private fun ConfigurationFormPreview(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fields = when (title) {
        "Provider" -> listOf("Nama provider", "URL endpoint", "Metode request", "Prioritas", "Status")
        "WhatsApp OTP" -> listOf("Nama provider", "URL endpoint", "Metode POST / GET", "Nama field nomor", "Nama field pesan", "Token API")
        "WhatsApp CS" -> listOf("Nama provider", "URL endpoint", "Metode POST / GET", "Nomor layanan", "Token API")
        "Email SMTP" -> listOf("Host SMTP", "Port", "Username", "Email pengirim", "Password SMTP", "Keamanan TLS / SSL")
        "Google Drive" -> listOf("Folder ID", "Email layanan", "Status akses")
        "Setelan Chat" -> listOf("Pesan sambutan", "Pesan di luar jam layanan", "Batas sesi (menit)", "Aturan setelah status selesai")
        "Rekening Bank" -> listOf("Nama bank", "Nama pemilik", "Nomor rekening", "Status")
        "Wallet" -> listOf("Nama wallet", "Nomor tujuan", "Nama pemilik", "Status")
        "Keamanan Identitas" -> listOf("Masa akses dokumen (menit)", "Kebijakan masking NIK", "Akses dokumen")
        else -> listOf("Email akun demo", "Status akun", "Masa berlaku")
    }
    val values = remember(title) { mutableStateListOf<String>().apply { repeat(fields.size) { add("") } } }
    var showInfo by remember(title) { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Kembali ke $title")
            }
            Text("Formulir $title", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Contoh tata letak input. Isian hanya berada di memori layar dan tidak disimpan.", fontSize = 12.sp, color = Muted)
        }
        item {
            PreviewSection("Konfigurasi") {
                fields.forEachIndexed { index, field ->
                    val secret = field.contains("Token", true) || field.contains("Password", true)
                    OutlinedTextField(
                        value = values[index],
                        onValueChange = { values[index] = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(field) },
                        singleLine = true,
                        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
                        keyboardOptions = if (field.contains("Port") || field.contains("menit")) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                Button(
                    onClick = { showInfo = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Tinjau penyimpanan")
                }
            }
        }
        item {
            PreviewNotice("Tidak ada kredensial nyata. Tombol hanya menampilkan informasi; tidak mengirim request dan tidak menyimpan perubahan.")
        }
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text("Penyimpanan belum tersedia") },
            text = { Text("Formulir $title masih dalam mode desain. Nilai tidak dikirim ke API NcPulsa dan akan hilang saat layar ditutup.") },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) { Text("Mengerti") }
            }
        )
    }
}

@Composable
private fun ModuleDetailPreviewScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Kembali ke $title")
            }
        }
        item {
            Text("Detail $title", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Tampilan contoh detail. Semua nilai adalah placeholder, bukan data anggota atau transaksi nyata.", fontSize = 12.sp, color = Muted)
        }
        item {
            PreviewSection("Informasi utama") {
                when (title) {
                    "Pengguna" -> {
                        PreviewRecord("Nama", "Nama anggota", "ID anggota", "USR-••••••")
                        PreviewRecord("Email", "••••@••••.com", "Nomor HP", "+62 ••••")
                        PreviewRecord("Status akun", "Belum diverifikasi", "Bergabung", "— WIB")
                        PreviewRecord("Saldo", "Rp —", "Total transaksi", "—")
                    }
                    "Verifikasi Identitas" -> {
                        PreviewRecord("Pemohon", "Nama anggota", "Status", "Menunggu")
                        PreviewRecord("NIK", "••••••••••••••••", "Dokumen", "Google Drive")
                        PreviewRecord("Selfie", "Referensi terlindungi", "Diajukan", "— WIB")
                    }
                    "Deposit" -> {
                        PreviewRecord("ID Deposit", "DP-••••••", "Status", "Menunggu")
                        PreviewRecord("Nominal", "Rp —", "Metode", "QRIS / Transfer")
                        PreviewRecord("Referensi", "••••••••", "Dibuat", "— WIB")
                    }
                    "Chat" -> {
                        PreviewRecord("Tiket", "CHAT-••••", "Status", "Pesan Baru")
                        PreviewRecord("Anggota", "Nama anggota", "Dibuat", "— WIB")
                        PreviewChatBubble("Anggota", "Contoh pesan masuk.")
                        PreviewChatBubble("AI", "Contoh balasan otomatis.", isAi = true)
                        PreviewChatBubble("Admin", "Contoh balasan petugas.", isAdmin = true)
                    }
                    "Transaksi" -> {
                        PreviewRecord("ID transaksi", "TRX-••••••", "Status", "Pending")
                        PreviewRecord("Produk", "Nama produk", "Tujuan", "••••••••")
                        PreviewRecord("Harga", "Rp —", "Provider", "Nama provider")
                        PreviewRecord("Waktu", "— WIB", "Ref provider", "••••••")
                    }
                    "Produk", "Kategori", "Harga" -> {
                        PreviewRecord("Nama item", "Nama produk", "SKU", "SKU-••••")
                        PreviewRecord("Kategori", "—", "Status", "Aktif")
                        PreviewRecord("Harga modal", "Rp —", "Harga jual", "Rp —")
                    }
                    "Promo" -> {
                        PreviewRecord("Kode", "PROMO•••", "Status", "Berjalan")
                        PreviewRecord("Diskon", "—", "Kuota", "—")
                        PreviewRecord("Mulai", "— WIB", "Berakhir", "— WIB")
                    }
                    "Manajemen Admin" -> {
                        PreviewRecord("Nama", "Administrator", "Role", "—")
                        PreviewRecord("Email", "••••@••••.com", "Status", "Aktif")
                        PreviewRecord("Login terakhir", "— WIB", "Izin", "Mengikuti role")
                    }
                    "Permintaan Hapus Akun" -> {
                        PreviewRecord("ID permintaan", "DEL-••••", "Status", "Baru")
                        PreviewRecord("Pemohon", "Nama anggota", "Diajukan", "— WIB")
                        PreviewRecord("Pemeriksaan", "Saldo & riwayat transaksi", "Keputusan", "Belum diproses")
                    }
                }
            }
        }
        item {
            PreviewNotice("Mode pratinjau: tombol perubahan, persetujuan, pengiriman, dan penghapusan belum diaktifkan.")
        }
    }
}

@Composable
private fun ModuleSummaryStrip(title: String) {
    val metrics = when (title) {
        "Pengguna" -> listOf("Total anggota" to "—", "Aktif" to "—", "Nonaktif" to "—")
        "Verifikasi Identitas" -> listOf("Menunggu" to "—", "Disetujui" to "—", "Ditolak" to "—")
        "Komisi" -> listOf("Periode ini" to "—", "Anggota" to "—", "Total" to "—")
        "Chat" -> listOf("Pesan baru" to "—", "Diproses" to "—", "Selesai" to "—")
        "Deposit" -> listOf("Menunggu" to "—", "Disetujui" to "—", "Expired" to "—")
        "Transaksi" -> listOf("Berhasil" to "—", "Pending" to "—", "Gagal" to "—")
        "Produk", "Kategori", "Harga", "Katalog Provider" -> listOf("Total item" to "—", "Aktif" to "—", "Nonaktif" to "—")
        "Promo" -> listOf("Berjalan" to "—", "Terjadwal" to "—", "Berakhir" to "—")
        "Audit Log" -> listOf("Aktivitas hari ini" to "—", "Admin aktif" to "—", "Perlu tinjau" to "—")
        "Provider" -> listOf("Terhubung" to "—", "Gangguan" to "—", "Nonaktif" to "—")
        "Manajemen Admin" -> listOf("Total admin" to "—", "Aktif" to "—", "Nonaktif" to "—")
        else -> listOf("Permintaan baru" to "—", "Diproses" to "—", "Selesai" to "—")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        metrics.forEach { (label, value) ->
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(Modifier.padding(11.dp)) {
                    Text(value, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(label, color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun ModuleSpecificContent(title: String) {
    when (title) {
        "Pengguna" -> {
            PreviewSection("Daftar pengguna") {
                PreviewRecord("Nama anggota", "email / nomor tersamarkan", "Status akun", "Aktif")
                PreviewRecord("Tanggal bergabung", "—", "Saldo", "—")
                PreviewActionHint("Buka detail untuk profil, transaksi, komisi, dan verifikasi.")
            }
        }
        "Verifikasi Identitas" -> {
            PreviewSection("Pemeriksaan identitas") {
                PreviewRecord("Pemohon", "Nama anggota", "Status", "Menunggu")
                PreviewRecord("Dokumen", "Pratinjau melalui Google Drive", "Privasi", "Dilindungi")
                PreviewActionHint("Persetujuan atau penolakan memerlukan pemeriksaan dokumen dan catatan admin.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Tolak") }
                    Button(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Setujui") }
                }
            }
        }
        "Deposit" -> {
            PreviewSection("Detail deposit") {
                PreviewRecord("ID Deposit", "DP-••••••", "Status", "Menunggu")
                PreviewRecord("Anggota", "Nama anggota", "Nominal", "Rp —")
                PreviewRecord("Metode", "QRIS / transfer", "Waktu", "— WIB")
                PreviewActionHint("Status Expired ditampilkan terpisah dan tidak dihitung sebagai deposit menunggu.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Tolak") }
                    Button(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Setujui") }
                }
            }
        }
        "Chat" -> {
            PreviewSection("Kotak masuk percakapan") {
                PreviewRecord("Nama anggota", "Cuplikan pesan terakhir", "Status", "Pesan Baru")
                PreviewRecord("Waktu pesan", "— WIB", "Belum dibaca", "—")
                PreviewChatBubble("Anggota", "Contoh area pesan dari anggota.")
                PreviewChatBubble("Admin", "Contoh balasan admin.", isAdmin = true)
                PreviewChatBubble("AI", "Balasan AI akan dibedakan secara visual.", isAi = true)
                PreviewActionHint("Status Selesai mengunci balasan anggota sesuai aturan server.")
            }
        }
        "Setelan Chat" -> PreviewSection("Alur status chat") {
            PreviewRecord("Pesan Baru", "Percakapan masuk", "Diproses", "Admin menangani")
            PreviewRecord("Selesai", "Percakapan ditandai selesai", "Ditutup", "Percakapan ditutup")
            PreviewActionHint("Perbedaan status dan izin balas harus mengikuti kebijakan backend.")
        }
        "Transaksi" -> PreviewSection("Detail transaksi") {
            PreviewRecord("ID transaksi", "TRX-••••••", "Status", "Pending")
            PreviewRecord("Produk", "Nama produk", "Nominal", "Rp —")
            PreviewRecord("Provider", "Referensi provider", "Waktu", "— WIB")
            PreviewActionHint("Refund atau pengulangan transaksi tidak tersedia dalam pratinjau.")
        }
        "Produk", "Kategori", "Harga", "Katalog Provider" -> PreviewSection("Katalog") {
            PreviewRecord("Nama item", "Nama produk / kategori", "Status", "Aktif")
            PreviewRecord("SKU", "SKU-••••", "Kategori", "—")
            PreviewRecord("Harga modal", "Rp —", "Harga jual", "Rp —")
            PreviewActionHint("Perubahan harga harus memperlihatkan nilai lama dan baru sebelum disimpan.")
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Tambah / Edit belum tersedia") }
        }
        "Testing Live" -> PreviewSection("Pemeriksaan koneksi provider") {
            PreviewRecord("Lingkungan", "Belum ditentukan", "Status", "Belum diuji")
            PreviewActionHint("Tidak ada transaksi uji yang dikirim otomatis. Pastikan mode simulasi atau transaksi nyata sebelum pengujian.")
            Button(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Mulai pemeriksaan — belum aktif") }
        }
        "Provider" -> PreviewSection("Status provider") {
            PreviewRecord("Provider utama", "Nama provider", "Koneksi", "Belum diperiksa")
            PreviewRecord("Prioritas", "Sesuai konfigurasi server", "Saldo", "Rp —")
            PreviewActionHint("Token dan kredensial provider selalu disamarkan.")
        }
        "WhatsApp OTP", "WhatsApp CS" -> PreviewSection("Konfigurasi WhatsApp") {
            PreviewRecord("Provider", "Belum terhubung", "Status", "Belum diperiksa")
            PreviewRecord("Metode", "POST / GET", "Prioritas", "—")
            PreviewRecord("Kredensial", "••••••••••", "QR", "Jika didukung provider")
            PreviewActionHint("OTP dan layanan pelanggan memakai konfigurasi terpisah. Uji kirim memerlukan konfirmasi.")
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Uji koneksi belum aktif") }
        }
        "Email SMTP" -> PreviewSection("Pengaturan email") {
            PreviewRecord("Host SMTP", "smtp.example", "Port", "—")
            PreviewRecord("Keamanan", "TLS / SSL", "Pengirim", "—")
            PreviewRecord("Password", "••••••••", "Status", "Belum diperiksa")
            PreviewActionHint("Kredensial tidak ditampilkan penuh dan pengiriman uji belum diaktifkan.")
        }
        "Google Drive" -> PreviewSection("Penyimpanan dokumen") {
            PreviewRecord("Layanan", "Google Drive", "Koneksi", "Belum diperiksa")
            PreviewRecord("Folder tujuan", "Disediakan server", "Akses", "Terbatas")
            PreviewActionHint("Dokumen KTP dan selfie tetap menggunakan Google Drive, tidak dipindahkan ke R2.")
        }
        "Rekening Bank", "Wallet" -> PreviewSection("Metode pembayaran") {
            PreviewRecord("Nama metode", "Bank / wallet", "Status", "Aktif")
            PreviewRecord("Pemilik", "Nama tersamarkan", "Nomor", "•••• ••••")
            PreviewActionHint("Nomor rekening dan identitas pemilik tersamarkan secara default.")
        }
        "Laporan" -> PreviewSection("Filter laporan") {
            PreviewRecord("Periode mulai", "Pilih tanggal", "Periode akhir", "Pilih tanggal")
            PreviewRecord("Zona waktu", "Asia/Jakarta", "Ekspor", "Jika API mendukung")
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Tampilkan laporan belum aktif") }
        }
        "Audit Log" -> PreviewSection("Aktivitas admin") {
            PreviewRecord("Pelaku", "Admin", "Aksi", "Perubahan data")
            PreviewRecord("Objek", "—", "Waktu", "— WIB")
            PreviewActionHint("Audit log bersifat baca-saja dan tidak dapat diedit dari aplikasi.")
        }
        "Manajemen Admin" -> PreviewSection("Daftar administrator") {
            PreviewRecord("Nama admin", "Nama dan email", "Peran", "Role")
            PreviewRecord("Status", "Aktif / Nonaktif", "Aktivitas", "— WIB")
            PreviewActionHint("Perubahan peran harus memerlukan otorisasi dan konfirmasi.")
        }
        "Permintaan Hapus Akun" -> PreviewSection("Permintaan penghapusan") {
            PreviewRecord("Pemohon", "Identitas ringkas", "Status", "Baru")
            PreviewRecord("Alasan", "Ringkasan permintaan", "Tanggal", "— WIB")
            PreviewActionHint("Penghapusan permanen hanya melalui endpoint resmi dan pemeriksaan syarat.")
            Button(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB42318))) {
                Text("Hapus permanen — belum aktif")
            }
        }
        "Keamanan Identitas" -> PreviewSection("Perlindungan data") {
            PreviewRecord("Penyimpanan", "Google Drive", "Enkripsi", "Status dari server")
            PreviewRecord("NIK", "Tersamarkan", "Akses", "Berbasis izin")
            PreviewActionHint("Jangan tampilkan NIK penuh atau menyimpan salinan dokumen ke perangkat.")
        }
        "Promo" -> PreviewSection("Manajemen promo") {
            PreviewRecord("Kode promo", "PROMO•••", "Status", "Berjalan")
            PreviewRecord("Periode", "— sampai —", "Kuota", "—")
            PreviewRecord("Penggunaan", "—", "Batas pemakaian", "—")
        }
        "Akun Demo Play Store" -> PreviewSection("Akun demo") {
            PreviewRecord("Status akun", "Belum dibaca dari server", "Masa berlaku", "—")
            PreviewActionHint("Rahasia login tidak ditampilkan di daftar maupun log.")
        }
        else -> PreviewSection("Pengaturan modul") {
            PreviewRecord("Status koneksi", "Belum terhubung", "Sumber data", "API NcPulsa")
            PreviewActionHint("Detail konfigurasi akan disesuaikan setelah audit endpoint dan hak akses.")
        }
    }
}

@Composable
private fun PreviewSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                content()
            }
        )
    }
}

@Composable
private fun PreviewRecord(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(leftLabel, fontSize = 10.sp, color = Muted)
            Text(leftValue, fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium)
        }
        Column(Modifier.weight(1f)) {
            Text(rightLabel, fontSize = 10.sp, color = Muted)
            Text(rightValue, fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium)
        }
    }
    HorizontalDivider(color = Line.copy(alpha = 0.7f))
}

@Composable
private fun PreviewActionHint(text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.Info, contentDescription = null, tint = Amber, modifier = Modifier.size(16.dp))
        Text(text, fontSize = 11.sp, color = Muted)
    }
}

@Composable
private fun PreviewChatBubble(
    sender: String,
    message: String,
    isAdmin: Boolean = false,
    isAi: Boolean = false
) {
    val bubbleColor = when {
        isAdmin -> Teal.copy(alpha = 0.12f)
        isAi -> Color(0xFFF1EAFE)
        else -> PageBg
    }
    val alignment = if (isAdmin) Alignment.End else Alignment.Start
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Text(sender, fontSize = 10.sp, color = Muted, fontWeight = FontWeight.SemiBold)
        Surface(color = bubbleColor, shape = RoundedCornerShape(12.dp)) {
            Text(message, modifier = Modifier.padding(11.dp), fontSize = 12.sp, color = Ink)
        }
    }
}

@Composable
private fun PreviewNotice(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Default.Info, contentDescription = null, tint = Amber, modifier = Modifier.size(15.dp))
        Text(text, fontSize = 11.sp, color = Muted)
    }
}
