package com.peenak.noisecheck.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    calibration: Float,
    fastResponse: Boolean,
    keepAwake: Boolean,
    currentDb: Float,
    onCalibration: (Float) -> Unit,
    onFastResponse: (Boolean) -> Unit,
    onKeepAwake: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = "Settings", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)

            Spacer(Modifier.height(8.dp))

            // Calibration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Calibration", fontWeight = FontWeight.Medium)
                Text(
                    text = "%+.0f dB".format(calibration),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Now reading %.0f dB. Adjust to match a known meter.".format(currentDb),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedIconButton(
                    onClick = { onCalibration((calibration - 1f).coerceAtLeast(-20f)) },
                    modifier = Modifier.size(40.dp),
                ) { Text("−", fontSize = 20.sp) }
                Slider(
                    value = calibration,
                    onValueChange = onCalibration,
                    valueRange = -20f..20f,
                    steps = 39,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                )
                OutlinedIconButton(
                    onClick = { onCalibration((calibration + 1f).coerceAtMost(20f)) },
                    modifier = Modifier.size(40.dp),
                ) { Text("+", fontSize = 20.sp) }
            }

            SettingToggle(
                title = "Fast response",
                subtitle = if (fastResponse) "Snappy, follows quick changes" else "Smoothed, steadier reading",
                checked = fastResponse,
                onCheckedChange = onFastResponse,
            )

            SettingToggle(
                title = "Keep screen awake",
                subtitle = "Stay on while measuring",
                checked = keepAwake,
                onCheckedChange = onKeepAwake,
            )
        }
    }
}

@Composable
private fun SettingToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
