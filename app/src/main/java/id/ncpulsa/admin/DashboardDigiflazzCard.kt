package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@Composable
fun DashboardDigiflazzCard() {
    val context = LocalContext.current
    val repository = remember(context) { AdminProviderRepository(context) }
    val scope = rememberCoroutineScope()
    var amount by remember { mutableStateOf<Double?>(null) }
    var mode by remember { mutableStateOf("development") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var lastMessage by remember { mutableStateOf<String?>(null) }

    val refreshBalance: () -> Unit = {
        scope.launch {
            loading = true
            error = null
            try {
                val result = repository.digiflazzBalance()
                amount = result.amount
                mode = result.mode
                lastMessage = result.message
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                error = failure.message ?: "Saldo Digiflazz gagal dimuat."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(repository) { refreshBalance() }

    val formattedAmount = amount?.let {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }.format(it)
    } ?: if (loading) "Memuat saldo…" else "Belum tersedia"

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Saldo Digiflazz", color = Muted, fontSize = 12.sp)
                    Text(formattedAmount, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Mode ${mode.replaceFirstChar { it.uppercase() }} • saldo dari server",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
                if (loading) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
                } else {
                    OutlinedButton(onClick = refreshBalance, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Refresh")
                    }
                }
            }
            if (error != null) {
                Text(error.orEmpty(), color = Color(0xFFB42318), fontSize = 11.sp)
            } else if (lastMessage != null && amount != null) {
                Text(lastMessage.orEmpty(), color = Muted, fontSize = 10.sp)
            }
        }
    }
}
