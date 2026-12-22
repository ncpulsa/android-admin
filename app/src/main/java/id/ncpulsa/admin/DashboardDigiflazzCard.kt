package id.ncpulsa.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.provider.AdminProviderRepository
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Dashboard balance card backed by the existing Digiflazz balance API.
 * It refreshes on dashboard entry and every 60 seconds while this card is active.
 * Administrators can also request an immediate manual refresh.
 */
@Composable
fun DashboardDigiflazzCard() {
    val context = LocalContext.current
    val repository = remember(context) { AdminProviderRepository(context) }
    val scope = rememberCoroutineScope()
    val refreshMutex = remember { Mutex() }
    var amount by remember { mutableStateOf<Double?>(null) }
    var mode by remember { mutableStateOf("development") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val refreshBalance: () -> Unit = {
        if (!loading) {
            scope.launch {
                refreshMutex.withLock {
                    loading = true
                    error = null
                    try {
                        val result = repository.digiflazzBalance()
                        amount = result.amount
                        mode = result.mode
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        error = failure.message ?: "Saldo Digiflazz gagal dimuat."
                    } finally {
                        loading = false
                    }
                }
            }
        }
    }

    LaunchedEffect(repository) {
        while (true) {
            refreshBalance()
            delay(60_000)
        }
    }

    val formattedAmount = amount?.let {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }.format(it)
    } ?: if (loading) "Memuat saldo…" else "Belum tersedia"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = TealDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(TealDark, Teal, Color(0xFF16B8C3))
                    )
                )
                .padding(horizontal = 18.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    "SALDO DIGIFLAZZ",
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    formattedAmount,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    "Mode ${mode.replaceFirstChar { it.uppercase() }} • saldo provider",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 10.sp
                )
                if (error != null) {
                    Text(
                        error.orEmpty(),
                        color = Color(0xFFFFE1DE),
                        fontSize = 11.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color.White.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(21.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(onClick = refreshBalance) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh saldo Digiflazz",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}
