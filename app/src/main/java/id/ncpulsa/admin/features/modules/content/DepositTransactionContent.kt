package id.ncpulsa.admin

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun DepositTransactionContent(title: String) {
    when (title) {
        "Deposit" -> PreviewSection("Detail deposit") {
            PreviewRecord("ID Deposit", "DP-••••••", "Status", "Menunggu")
            PreviewRecord("Anggota", "Nama anggota", "Nominal", "Rp —")
            PreviewRecord("Metode", "QRIS / transfer", "Waktu", "— WIB")
            PreviewActionHint("Status Expired ditampilkan terpisah dan tidak dihitung sebagai deposit menunggu.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Tolak") }
                Button(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text("Setujui") }
            }
        }
        "Transaksi" -> PreviewSection("Detail transaksi") {
            PreviewRecord("ID transaksi", "TRX-••••••", "Status", "Pending")
            PreviewRecord("Produk", "Nama produk", "Nominal", "Rp —")
            PreviewRecord("Provider", "Referensi provider", "Waktu", "— WIB")
            PreviewActionHint("Refund atau pengulangan transaksi tidak tersedia dalam pratinjau.")
        }
        else -> Unit
    }
}