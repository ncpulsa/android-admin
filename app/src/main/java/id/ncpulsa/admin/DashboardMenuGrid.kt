package id.ncpulsa.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun DashboardMenuGrid(
    menuItems: List<String>,
    onNavigate: (String) -> Unit
) {
    val preferredOrder = listOf(
        "Promo", "Chat", "Deposit", "Transaksi",
        "Pengguna", "Verifikasi Identitas", "Produk", "Kategori",
        "Wallet", "Komisi", "Laporan", "Pengaturan"
    )
    val settingsMenus = setOf(
        "Provider", "Katalog Provider", "Keamanan Identitas", "Email SMTP",
        "WhatsApp OTP", "WhatsApp CS", "Google Drive", "Manajemen Admin",
        "Permintaan Hapus Akun", "Akun Demo Play Store"
    )
    val orderedItems = preferredOrder.filter { it != "Pengaturan" && it in menuItems } +
        if (menuItems.any { it in settingsMenus }) listOf("Pengaturan") else emptyList()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.width(5.dp).height(30.dp).background(Color(0xFF17A2B8), RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(9.dp))
            Text("Menu Utama", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        orderedItems.chunked(4).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { menu ->
                    DashboardMenuTile(
                        menu = menu,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(menu) }
                    )
                }
                repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DashboardMenuTile(
    menu: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val (label, icon) = menuPresentation(menu)
    Card(
        modifier = modifier.height(108.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, Color(0xFFE2EEF5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color.White, Color(0xFFF2FAFB))
                    )
                )
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFFE4F7F9), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color(0xFF17A2B8),
                    modifier = Modifier.size(27.dp)
                )
            }
            Text(
                text = label,
                color = Color(0xFF17445A),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun menuPresentation(menu: String): Pair<String, ImageVector> = when (menu) {
    "Ringkasan" -> "Dashboard" to Icons.Filled.Home
    "Chat" -> "Live Chat" to Icons.Filled.Chat
    "Deposit" -> "Deposit" to Icons.Filled.AccountBalanceWallet
    "Transaksi" -> "Transaksi" to Icons.Filled.ReceiptLong
    "Pengguna" -> "Pengguna" to Icons.Filled.People
    "Verifikasi Identitas" -> "Verifikasi" to Icons.Filled.VerifiedUser
    "Produk" -> "Produk" to Icons.Filled.Inventory
    "Kategori" -> "Kategori" to Icons.Filled.Category
    "Harga" -> "Harga" to Icons.Filled.AttachMoney
    "Rekening Bank" -> "Rekening" to Icons.Filled.AccountBalance
    "Wallet" -> "Wallet" to Icons.Filled.AccountBalanceWallet
    "Komisi" -> "Komisi" to Icons.Filled.Payments
    "Laporan" -> "Laporan" to Icons.Filled.Assessment
    "Promo" -> "Promo" to Icons.Filled.LocalOffer
    "Audit Log" -> "Audit Log" to Icons.Filled.History
    "Provider" -> "Provider" to Icons.Filled.Settings
    "Pengaturan" -> "Pengaturan" to Icons.Filled.Settings
    "Katalog Provider" -> "Katalog" to Icons.Filled.Store
    "Keamanan Identitas" -> "Keamanan" to Icons.Filled.Security
    "Email SMTP" -> "Email SMTP" to Icons.Filled.Email
    "WhatsApp OTP" -> "WA OTP" to Icons.Filled.Sms
    "WhatsApp CS" -> "WA CS" to Icons.Filled.SupportAgent
    "Google Drive" -> "Drive" to Icons.Filled.Cloud
    "Manajemen Admin" -> "Admin" to Icons.Filled.AdminPanelSettings
    "Permintaan Hapus Akun" -> "Hapus Akun" to Icons.Filled.PersonRemove
    "Akun Demo Play Store" -> "Akun Demo" to Icons.Filled.PhoneAndroid
    "Testing Live" -> "Testing Live" to Icons.Filled.Science
    "Setelan Chat" -> "Setelan Chat" to Icons.Filled.Tune
    else -> menu.take(12) to Icons.Filled.Dashboard
}
