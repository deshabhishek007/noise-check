package com.peenak.noisecheck

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.peenak.noisecheck.audio.SoundMeter
import com.peenak.noisecheck.data.SettingsStore
import com.peenak.noisecheck.ui.MeterScreen
import com.peenak.noisecheck.ui.ReferenceSheet
import com.peenak.noisecheck.ui.SettingsSheet
import com.peenak.noisecheck.ui.theme.NoiseCheckTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MainActivity : ComponentActivity() {

    private val meter = SoundMeter()
    private val meterScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = SettingsStore(this)
        enableEdgeToEdge()
        setContent {
            NoiseCheckTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    NoiseCheckApp(meter, meterScope, settings)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        meter.stop()
    }
}

@Composable
private fun NoiseCheckApp(
    meter: SoundMeter,
    scope: CoroutineScope,
    settings: SettingsStore,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val state by meter.state.collectAsStateWithLifecycle()

    val calibration by settings.calibration.collectAsStateWithLifecycle()
    val fastResponse by settings.fastResponse.collectAsStateWithLifecycle()
    val keepAwake by settings.keepAwake.collectAsStateWithLifecycle()

    // Push settings into the audio engine and honour keep-awake.
    meter.calibrationTrim = calibration
    meter.fastResponse = fastResponse
    view.keepScreenOn = keepAwake

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var showSettings by remember { mutableStateOf(false) }
    var showReference by remember { mutableStateOf(false) }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (granted) meter.start(scope)
    }

    // Pause metering when the app leaves the foreground; resume on return.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        meter.stop()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        if (hasPermission && !meter.isRunning) meter.start(scope)
    }

    if (hasPermission) {
        MeterScreen(
            state = state,
            onToggle = { if (meter.isRunning) meter.stop() else meter.start(scope) },
            onReset = meter::reset,
            onOpenSettings = { showSettings = true },
            onOpenReference = { showReference = true },
        )
    } else {
        PermissionPrompt(
            onRequest = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
        )
    }

    if (showSettings) {
        SettingsSheet(
            calibration = calibration,
            fastResponse = fastResponse,
            keepAwake = keepAwake,
            currentDb = state.currentDb,
            onCalibration = settings::setCalibration,
            onFastResponse = settings::setFastResponse,
            onKeepAwake = settings::setKeepAwake,
            onDismiss = { showSettings = false },
        )
    }
    if (showReference) {
        ReferenceSheet(onDismiss = { showReference = false })
    }
}

@Composable
private fun PermissionPrompt(onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Noise Check needs your microphone to measure sound levels.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "Audio is analysed on-device only — the app has no internet access.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
        )
        Button(onClick = onRequest) {
            Text("Grant microphone access")
        }
    }
}
