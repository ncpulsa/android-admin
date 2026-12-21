package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(onNavigate: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { DashboardHeader() }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ringkasan Bisnis", fontSize = 17.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text("Hari ini", fontSize = 11.sp, color = TealDark, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            }
        }
        item { DashboardSummaryCards() }
        item { DashboardDigiflazzCard() }
        item { DashboardQuickActions(onNavigate) }
        item { DashboardActivityCard(onNavigate) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Amber, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("Pratinjau desain — belum menggunakan data server.", color = Muted, fontSize = 11.sp)
            }
        }
    }
}
