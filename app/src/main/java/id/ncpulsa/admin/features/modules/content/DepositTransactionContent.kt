package id.ncpulsa.admin

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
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
                OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Tolak", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                Button(onClick = { }, enabled = false, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Setujui", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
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