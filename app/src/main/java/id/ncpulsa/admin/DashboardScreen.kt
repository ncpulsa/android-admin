package id.ncpulsa.admin

import id.ncpulsa.admin.data.dashboard.AdminDashboardData
import id.ncpulsa.admin.data.dashboard.AdminDashboardRepository
import id.ncpulsa.admin.data.network.AdminIdentity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
internal fun DashboardScreen(
    admin: AdminIdentity,
    onNavigate: (String) -> Unit,
    menuItems: List<String>,
    digiflazzAmount: Double?,
    digiflazzMode: String,
    digiflazzLoading: Boolean,
    digiflazzError: String?,
    onRefreshDigiflazz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember(context) { AdminDashboardRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var dashboard by remember { mutableStateOf<AdminDashboardData?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val refreshDashboard: () -> Unit = {
        if (!loading) {
            loading = true
            scope.launch {
                error = null
                runCatching { repository.load(admin) }
                    .onSuccess { dashboard = it }
                    .onFailure { error = it.message ?: "Data dashboard gagal dimuat." }
                loading = false
            }
        }
    }

    LaunchedEffect(repository, reloadSignal, admin.id, admin.username) { refreshDashboard() }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            DashboardDigiflazzCard(
                amount = digiflazzAmount,
                mode = digiflazzMode,
                loading = digiflazzLoading,
                error = digiflazzError,
                onRefresh = onRefreshDigiflazz
            )
        }
        item { DashboardMenuGrid(menuItems = menuItems, onNavigate = onNavigate) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ringkasan Bisnis", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.weight(1f))
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Teal
                    )
                }
            }
        }
        if (error != null) {
            item {
                Text(
                    "Gagal memuat dashboard: $error",
                    color = androidx.compose.ui.graphics.Color(0xFFB42318),
                    fontSize = 12.sp
                )
            }
        }
        item { DashboardSummaryCards(dashboard) }
        item { DashboardActivityCard(dashboard?.recentActivity.orEmpty(), onNavigate) }
        if (dashboard != null) {
            item {
                Text(
                    "Data diperbarui dari server NcPulsa • Waktu WIB",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}
