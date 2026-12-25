package id.ncpulsa.admin

import id.ncpulsa.admin.data.dashboard.AdminDashboardData
import id.ncpulsa.admin.data.dashboard.AdminDashboardRepository
import id.ncpulsa.admin.data.network.AdminIdentity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.drawBehind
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
    onNotifications: () -> Unit,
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
                            Color(0xFFDDF5FA),
                            Color(0xFFCBEAF4),
                            Color(0xFFD8EFF7)
                        )
                    )
                )
                // The shallow curve is centered beneath the balance card, like the
                // Member home screen, while keeping the Menu Utama title on light ground.
                val headerHeight = 230.dp.toPx()
                val curveDepth = 34.dp.toPx()
                val headerPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, headerHeight - curveDepth)
                    cubicTo(
                        size.width * 0.88f,
                        headerHeight + 2.dp.toPx(),
                        size.width * 0.68f,
                        headerHeight,
                        size.width / 2f,
                        headerHeight
                    )
                    cubicTo(
                        size.width * 0.32f,
                        headerHeight,
                        size.width * 0.12f,
                        headerHeight + 2.dp.toPx(),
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
                val dot = Color(0xFF087FA5).copy(alpha = 0.16f)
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
        DashboardWelcomeHeader(
            adminName = admin.displayName,
            onNotifications = onNotifications,
            onRefresh = { refreshDashboard(); onRefreshDigiflazz() }
        )

        Box(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            DashboardDigiflazzCard(
                amount = digiflazzAmount,
                mode = digiflazzMode,
                loading = digiflazzLoading,
                error = digiflazzError,
                compact = compactBalance,
                showDepositButton = menuItems.contains("Deposit Digiflazz"),
                onRefresh = onRefreshDigiflazz,
                onDeposit = { onNavigate("Deposit Digiflazz") }
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { DashboardMenuGrid(menuItems = menuItems, onNavigate = onNavigate) }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF17A2B8), Color(0xFF1596B0))
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Ringkasan Bisnis",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.weight(1f))
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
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

@Composable
private fun DashboardWelcomeHeader(
    adminName: String,
    onNotifications: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(46.dp).clip(RoundedCornerShape(13.dp))
                .background(Color.White.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text("N", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Halo, $adminName",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                "Selamat datang kembali di NcPulsa Admin",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 10.sp,
                maxLines = 1
            )
        }
        IconButton(onClick = onNotifications, modifier = Modifier.size(40.dp)) {
            Icon(Icons.Default.NotificationsNone, contentDescription = "Riwayat login admin", tint = Color.White)
        }
        IconButton(onClick = onRefresh, modifier = Modifier.size(40.dp)) {
            Icon(Icons.Default.Refresh, contentDescription = "Muat ulang dashboard", tint = Color.White)
        }
    }
}
