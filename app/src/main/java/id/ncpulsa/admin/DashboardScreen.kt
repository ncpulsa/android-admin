package id.ncpulsa.admin

import id.ncpulsa.admin.data.dashboard.AdminDashboardData
import id.ncpulsa.admin.data.dashboard.AdminDashboardRepository
import id.ncpulsa.admin.data.network.AdminIdentity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.drawBehind
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = remember(context) { AdminDashboardRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var dashboard by remember { mutableStateOf<AdminDashboardData?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val compactBalance by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset > 56
        }
    }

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFD9EFF8),
                            Color(0xFFCBE7F4),
                            Color(0xFFD4ECF6)
                        )
                    )
                )
                val headerHeight = 218.dp.toPx()
                val curveDepth = 54.dp.toPx()
                val headerPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, headerHeight - curveDepth)
                    cubicTo(
                        size.width,
                        headerHeight - 18.dp.toPx(),
                        size.width - 52.dp.toPx(),
                        headerHeight,
                        size.width / 2f,
                        headerHeight
                    )
                    cubicTo(
                        52.dp.toPx(),
                        headerHeight,
                        0f,
                        headerHeight - 18.dp.toPx(),
                        0f,
                        headerHeight - curveDepth
                    )
                    close()
                }
                drawPath(
                    path = headerPath,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF17A2B8), Color(0xFF1596B0))
                    )
                )
                val dot = Color(0xFF087FA5).copy(alpha = 0.18f)
                for (row in 0..12) {
                    for (column in 0..7) {
                        drawCircle(
                            color = dot,
                            radius = if ((row + column) % 3 == 0) 3.2.dp.toPx() else 2.2.dp.toPx(),
                            center = Offset(
                                x = (column * 46 + if (row % 2 == 0) 8 else 25).dp.toPx(),
                                y = headerHeight + (row * 38 + 12).dp.toPx()
                            )
                        )
                    }
                }
            }
    ) {
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            DashboardDigiflazzCard(
                amount = digiflazzAmount,
                mode = digiflazzMode,
                loading = digiflazzLoading,
                error = digiflazzError,
                compact = compactBalance,
                onRefresh = onRefreshDigiflazz
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                        color = Color(0xFFB42318),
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
}
