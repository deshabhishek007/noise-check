package com.peenak.noisecheck.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.peenak.noisecheck.audio.MeterState
import com.peenak.noisecheck.audio.noiseLabelFor

@Composable
fun MeterScreen(
    state: MeterState,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenReference: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Branded header row.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BrandMark()
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onOpenReference) { Text("Levels") }
                TextButton(onClick = onOpenSettings) { Text("Settings") }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Current reading — the focal point.
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "%.0f".format(state.currentDb),
                fontSize = 92.sp,
                fontWeight = FontWeight.Light,
                color = colorForDb(state.currentDb),
            )
            Text(text = "dB (approx.)", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(
                text = noiseLabelFor(state.currentDb),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = colorForDb(state.currentDb),
            )
        }

        Spacer(Modifier.height(20.dp))

        // Low / Avg / High readouts.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatTile(label = "Low", value = state.minDb, modifier = Modifier.weight(1f))
            StatTile(label = "Avg", value = state.avgDb, modifier = Modifier.weight(1f))
            StatTile(label = "High", value = state.maxDb, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))

        LevelGraph(
            history = state.history,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            axisColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(20.dp))

        // Controls.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Button(
                onClick = onToggle,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(if (state.isRunning) "Pause" else "Start")
            }
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Reset")
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: Float?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value?.let { "%.0f".format(it) } ?: "—",
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = value?.let { colorForDb(it) } ?: MaterialTheme.colorScheme.onSurface,
        )
    }
}
