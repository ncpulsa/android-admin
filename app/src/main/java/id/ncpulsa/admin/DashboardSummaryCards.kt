package id.ncpulsa.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardSummaryCards() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardSummaryCard("Total Pengguna", "—", "Data server", androidx.compose.material.icons.Icons.Default.People, Modifier.weight(1f))
            DashboardSummaryCard("Transaksi Hari Ini", "—", "Data server", androidx.compose.material.icons.Icons.Default.ReceiptLong, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardSummaryCard("Deposit Menunggu", "—", "Tidak termasuk expired", androidx.compose.material.icons.Icons.Default.HourglassTop, Modifier.weight(1f))
            DashboardSummaryCard("Keuntungan Bersih", "—", "Menunggu definisi API", androidx.compose.material.icons.Icons.Default.AccountBalanceWallet, Modifier.weight(1f))
        }
    }
}

@Composable
private fun DashboardSummaryCard(
    title: String,
    value: String,
    note: String,
    icon: ImageVector,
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
