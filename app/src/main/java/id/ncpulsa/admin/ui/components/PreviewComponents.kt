package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PreviewSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                content()
            }
        )
    }
}

@Composable
internal fun PreviewRecord(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(leftLabel, fontSize = 10.sp, color = Muted)
            Text(leftValue, fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium)
        }
        Column(Modifier.weight(1f)) {
            Text(rightLabel, fontSize = 10.sp, color = Muted)
            Text(rightValue, fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium)
        }
    }
    HorizontalDivider(color = Line.copy(alpha = 0.7f))
}

@Composable
internal fun PreviewActionHint(text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.Info, contentDescription = null, tint = Amber, modifier = Modifier.size(16.dp))
        Text(text, fontSize = 11.sp, color = Muted)
    }
}

@Composable
internal fun PreviewChatBubble(
    sender: String,
    message: String,
    isAdmin: Boolean = false,
    isAi: Boolean = false
) {
    val bubbleColor = when {
        isAdmin -> Teal.copy(alpha = 0.12f)
        isAi -> Color(0xFFF1EAFE)
        else -> PageBg
    }
    val alignment = if (isAdmin) Alignment.End else Alignment.Start
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Text(sender, fontSize = 10.sp, color = Muted, fontWeight = FontWeight.SemiBold)
        Surface(color = bubbleColor, shape = RoundedCornerShape(12.dp)) {
            Text(message, modifier = Modifier.padding(11.dp), fontSize = 12.sp, color = Ink)
        }
    }
}

@Composable
internal fun PreviewNotice(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Default.Info, contentDescription = null, tint = Amber, modifier = Modifier.size(15.dp))
        Text(text, fontSize = 11.sp, color = Muted)
    }
}
