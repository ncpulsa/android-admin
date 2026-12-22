package id.ncpulsa.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AdminSettingsHubScreen(
    menuItems: List<String>,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val settingsOrder = listOf(
        "Provider", "Katalog Provider", "Keamanan Identitas", "Email SMTP",
        "WhatsApp OTP", "WhatsApp CS", "Google Drive", "Manajemen Admin",
        "Permintaan Hapus Akun", "Akun Demo Play Store"
    )
    val available = settingsOrder.filter { it in menuItems }

    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Pengaturan", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(
            "Kelola konfigurasi dan layanan administrasi NcPulsa.",
            fontSize = 12.sp,
            color = Muted
        )
        available.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onNavigate(item) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = null,
                        tint = TealDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.size(12.dp))
                    Text(
                        item,
                        modifier = Modifier.weight(1f),
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Buka $item",
                        tint = Muted
                    )
                }
            }
        }
        if (available.isEmpty()) {
            Text("Tidak ada menu pengaturan yang tersedia untuk akun ini.", color = Muted, fontSize = 13.sp)
        }
    }
}
