package id.ncpulsa.admin

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

/**
 * Sticky dashboard balance card. The compact state follows the Member home
 * behavior while keeping the Admin provider balance and refresh action intact.
 */
@Composable
fun DashboardDigiflazzCard(
    amount: Double?,
    mode: String,
    loading: Boolean,
    error: String?,
    compact: Boolean = false,
    showDepositButton: Boolean = true,
    onRefresh: () -> Unit,
    onDeposit: () -> Unit = {}
) {
    val context = LocalContext.current
    val copyBalance: () -> Unit = {
        amount?.let { value ->
            val rawAmount = value.toLong().toString()
            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Saldo Digiflazz", rawAmount))
            android.widget.Toast.makeText(context, "Saldo Digiflazz disalin", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    val formattedAmount = amount?.let {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }.format(it)
    } ?: if (loading) "Memuat saldo…" else "Belum tersedia"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 14.dp)
                    .fillMaxWidth()
                    .height(20.dp)
            ) {
                val centerX = size.width / 2f
                val curve = Path().apply {
                    moveTo(centerX - 38.dp.toPx(), 0f)
                    quadraticTo(centerX, 16.dp.toPx(), centerX + 38.dp.toPx(), 0f)
                }
                drawPath(
                    path = curve,
                    color = Color(0xFF17A2B8),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17A2B8)),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
            Box(
                Modifier.background(
                    Brush.linearGradient(listOf(Color(0xFF17A2B8), Color(0xFF1596B0)))
                )
            ) {
                if (compact) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(9.dp))
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                "SALDO DIGIFLAZZ",
                                color = Color.White.copy(alpha = 0.82f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (loading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(17.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    formattedAmount,
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        if (amount != null && !loading) {
                            IconButton(onClick = copyBalance, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Salin saldo Digiflazz", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (showDepositButton) {
                            TextButton(onClick = onDeposit, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)) {
                                Text("Deposit", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(19.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            IconButton(onClick = onRefresh, modifier = Modifier.size(30.dp)) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Refresh saldo Digiflazz",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                "SALDO DIGIFLAZZ",
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.weight(1f))
                            if (!loading) {
                                IconButton(onClick = onRefresh, modifier = Modifier.size(30.dp)) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Refresh saldo Digiflazz",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(19.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            }
                            Icon(
                                Icons.Default.VerifiedUser,
                                contentDescription = "Koneksi provider",
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            formattedAmount,
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    "Saldo provider Digiflazz",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 10.sp
                                )
                                Text(
                                    "Mode ${mode.replaceFirstChar { it.uppercase() }}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                "Provider aktif",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (error != null) {
                            Text(error, color = Color(0xFFFFE1DE), fontSize = 11.sp)
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (amount != null) {
                                TextButton(onClick = copyBalance, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Salin saldo", color = Color.White, fontSize = 10.sp)
                                }
                            }
                            if (showDepositButton) {
                                OutlinedButton(
                                    onClick = onDeposit,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text("Deposit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}
