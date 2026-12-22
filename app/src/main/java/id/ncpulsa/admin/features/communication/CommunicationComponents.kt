package id.ncpulsa.admin.features.communication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted

@Composable internal fun CommunicationInfoCard(title: String, rows: List<Pair<String,String>>, note: String? = null) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            rows.forEach { (label,value) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, color = Muted, fontSize = 10.sp)
                    Text(value, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (!note.isNullOrBlank()) Text(note, color = Muted, fontSize = 10.sp)
        }
    }
}
@Composable internal fun CommunicationScreenHeader(title: String, subtitle: String, loading: Boolean, onRefresh: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        else TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onRefresh) { Text("Muat ulang", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
    }
}
