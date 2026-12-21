package id.ncpulsa.admin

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

@Composable
fun DashboardActivityCard(onNavigate: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row {
                Text("Aktivitas Terbaru", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text("Lihat semua", modifier = Modifier.clickable { onNavigate("Audit Log") }, color = TealDark, fontSize = 11.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text("Aktivitas akan ditampilkan setelah aplikasi terhubung ke API NcPulsa.", color = Muted, fontSize = 13.sp)
        }
    }
}
