package com.peenak.noisecheck.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Immutable snapshot of the meter for the UI to render.
 *
 * [currentDb], [minDb], [avgDb] and [maxDb] are approximate, uncalibrated SPL-style values.
 * [history] is a fixed-length rolling window (oldest first) used to draw the graph.
 */
data class MeterState(
    val currentDb: Float = 0f,
    val minDb: Float? = null,
    val avgDb: Float? = null,
    val maxDb: Float? = null,
    val history: List<Float> = emptyList(),
    val isRunning: Boolean = false,
    val micUnavailable: Boolean = false,
)

/**
 * Reads the microphone via [AudioRecord], converts each buffer to an approximate decibel
 * value (RMS -> dB) and exposes it as a [StateFlow]. Fully offline; no network access.
 */
class SoundMeter {

    private val sampleRate = 44_100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    /** User calibration trim (dB), updated live from settings. */
    @Volatile
    var calibrationTrim: Float = 0f

    /** true = FAST response (light smoothing), false = SLOW (heavier smoothing). */
    @Volatile
    var fastResponse: Boolean = true

    private val historySize = 120

    private val _state = MutableStateFlow(MeterState())
    val state: StateFlow<MeterState> = _state.asStateFlow()

    private var recordJob: Job? = null
    private var audioRecord: AudioRecord? = null

    // Running-average accumulators (reset with reset()).
    private var sampleCount = 0L
    private var sumEnergy = 0.0

    // Exponential-moving-average state for response smoothing.
    private var smoothed = Float.NaN

    val isRunning: Boolean
        get() = _state.value.isRunning

    // start, stop, reset and each new reading share one lock, so none can overwrite another.

    @SuppressLint("MissingPermission")
    @Synchronized
    fun start(scope: CoroutineScope) {
        if (isRunning) return

        val minBuffer = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        if (minBuffer <= 0) return micFailed()
        val bufferSize = minBuffer * 2

        val record = AudioRecord(
            // Unlike MIC, this source must have automatic gain and noise reduction off by default.
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            sampleRate,
            channelConfig,
            audioFormat,
            bufferSize,
        )
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            return micFailed()
        }
        audioRecord = record
        record.startRecording()
        if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) return micFailed()
        _state.value = _state.value.copy(isRunning = true, micUnavailable = false)

        val samples = ShortArray(bufferSize)
        recordJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                val read = record.read(samples, 0, samples.size)
                synchronized(this@SoundMeter) {
                    when {
                        !isActive -> Unit // Stopped while waiting for this read.
                        read > 0 -> emitReading(smooth(soundLevel(samples, read, calibrationTrim)))
                        else -> micFailed()
                    }
                }
            }
        }
    }

    @Synchronized
    fun stop() {
        recordJob?.cancel()
        recordJob = null
        audioRecord?.let {
            runCatching { it.stop() }
            it.release()
        }
        audioRecord = null
        _state.value = _state.value.copy(isRunning = false)
    }

    private fun micFailed() {
        stop()
        _state.value = _state.value.copy(micUnavailable = true)
    }

    /** Clears the Low/Avg/High readouts and the graph history but keeps metering. */
    @Synchronized
    fun reset() {
        sampleCount = 0L
        sumEnergy = 0.0
        smoothed = Float.NaN
        _state.value = _state.value.copy(
            minDb = null,
            avgDb = null,
            maxDb = null,
            history = emptyList(),
        )
    }

    /** Exponential moving average to tame frame-to-frame jitter. */
    private fun smooth(raw: Float): Float {
        val alpha = if (fastResponse) 0.45f else 0.15f
        smoothed = if (smoothed.isNaN()) raw else alpha * raw + (1 - alpha) * smoothed
        return smoothed
    }

    private fun emitReading(db: Float) {
        val prev = _state.value
        sampleCount += 1
        sumEnergy += energyOf(db)
        val avg = levelOf(sumEnergy / sampleCount)
        val newHistory = (prev.history + db).takeLast(historySize)
        _state.value = prev.copy(
            currentDb = db,
            minDb = if (prev.minDb == null) db else minOf(prev.minDb, db),
            avgDb = avg,
            maxDb = if (prev.maxDb == null) db else maxOf(prev.maxDb, db),
            history = newHistory,
        )
    }
}
