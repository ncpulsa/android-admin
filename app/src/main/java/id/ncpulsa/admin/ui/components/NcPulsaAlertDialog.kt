package id.ncpulsa.admin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Shared teal-and-white NcPulsa dialog; preserves existing action slots. */
@Composable
fun NcPulsaAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(26.dp),
    containerColor: Color = Color.White,
    iconContentColor: Color = Color.White,
    titleContentColor: Color = Color.White,
    textContentColor: Color = Color(0xFF172033),
    tonalElevation: androidx.compose.ui.unit.Dp = 0.dp,
    properties: DialogProperties = DialogProperties()
) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            shadowElevation = 18.dp,
            tonalElevation = tonalElevation
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(Color(0xFF079EAA))
                        .padding(horizontal = 20.dp, vertical = 17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (icon != null) {
                        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides iconContentColor) { icon() }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (title != null) {
                            CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides titleContentColor) { title() }
                        } else {
                            Text("Informasi", color = titleContentColor, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
                if (text != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides textContentColor) { text() }
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) dismissButton()
                    if (dismissButton != null) Spacer(Modifier.padding(horizontal = 4.dp))
                    confirmButton()
                }
            }
        }
    }
}
