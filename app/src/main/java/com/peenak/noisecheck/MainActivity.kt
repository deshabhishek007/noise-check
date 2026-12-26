package com.peenak.noisecheck

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.peenak.noisecheck.audio.SoundMeter
import com.peenak.noisecheck.data.SettingsStore
import com.peenak.noisecheck.ui.MeterScreen
import com.peenak.noisecheck.ui.ReferenceSheet
import com.peenak.noisecheck.ui.SettingsSheet
import com.peenak.noisecheck.ui.theme.NoiseCheckTheme
import kotlinx.coroutines.CoroutineScope

/** Keeps the meter and its Low/Avg/High when the screen rotates. */
class MeterViewModel : ViewModel() {
    val meter = SoundMeter()

    override fun onCleared() = meter.stop()
}

class MainActivity : ComponentActivity() {

    private val model: MeterViewModel by viewModels()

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
                    NoiseCheckApp(model.meter, model.viewModelScope, settings)
                }
            }
        }
    }
}

private fun canRecord(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED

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

    var hasPermission by remember { mutableStateOf(canRecord(context)) }
    // Android stops showing its permission dialog after repeated denials.
    var permissionBlocked by rememberSaveable { mutableStateOf(false) }
    var pausedByUser by rememberSaveable { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showReference by remember { mutableStateOf(false) }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        permissionBlocked = !granted && !ActivityCompat.shouldShowRequestPermissionRationale(
            context as Activity,
            Manifest.permission.RECORD_AUDIO,
        )
        if (granted) meter.start(scope)
    }

    // Stop metering when the app leaves the foreground; resume on return unless the user paused.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        meter.stop()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        hasPermission = canRecord(context) // It may have been changed in system settings.
        if (hasPermission && !pausedByUser) meter.start(scope)
    }

    if (hasPermission) {
        MeterScreen(
            state = state,
            onToggle = {
                pausedByUser = meter.isRunning
                if (pausedByUser) meter.stop() else meter.start(scope)
            },
            onReset = meter::reset,
            onOpenSettings = { showSettings = true },
            onOpenReference = { showReference = true },
        )
    } else {
        PermissionPrompt(
            blocked = permissionBlocked,
            onRequest = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
            onOpenSettings = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null),
                    ),
                )
            },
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
private fun PermissionPrompt(
    blocked: Boolean,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
) {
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
        if (blocked) {
            Text(
                text = "Microphone access is turned off. Allow it under Permissions in the app's settings.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 24.dp),
            )
        }
        Button(onClick = if (blocked) onOpenSettings else onRequest) {
            Text(if (blocked) "Open settings" else "Grant microphone access")
        }
    }
}
