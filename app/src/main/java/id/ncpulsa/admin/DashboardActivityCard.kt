package id.ncpulsa.admin

import id.ncpulsa.admin.data.dashboard.AdminDashboardActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun DashboardActivityCard(
    activities: List<AdminDashboardActivity>,
    onNavigate: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row {
                Text("Aktivitas Terbaru", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text(
                    "Lihat semua",
                    modifier = Modifier.clickable { onNavigate("Audit Log") },
                    color = TealDark, fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            if (activities.isEmpty()) {
                Text("Belum ada aktivitas admin yang tercatat.", color = Muted, fontSize = 13.sp)
            } else {
                activities.take(6).forEachIndexed { index, activity ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                        Text(actionLabel(activity.action), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Admin: ${activity.adminName.ifBlank { "Tidak diketahui" }} • ${formatWib(activity.createdAt)}",
                            color = Muted, fontSize = 10.sp
                        )
                    }
                    if (index != activities.take(6).lastIndex) {
                        androidx.compose.material3.HorizontalDivider(color = PageBg)
                    }
                }
            }
        }
    }
}

private fun actionLabel(action: String): String {
    val readable = action.replace('.', ' ').replace('_', ' ').trim()
    return readable.replaceFirstChar { if (it.isLowerCase()) it.uppercase(Locale("id", "ID")) else it.toString() }
        .ifBlank { "Aktivitas admin" }
}

private fun formatWib(value: String): String = runCatching {
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    Instant.parse(value).atZone(ZoneId.of("Asia/Jakarta")).format(formatter) + " WIB"
}.getOrElse { "Waktu tidak tersedia" }
