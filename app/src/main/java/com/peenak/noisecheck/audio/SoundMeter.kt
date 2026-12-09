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
import kotlin.math.log10
import kotlin.math.sqrt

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
)

/**
 * Reads the microphone via [AudioRecord], converts each buffer to an approximate decibel
 * value (RMS -> dB) and exposes it as a [StateFlow]. Fully offline; no network access.
 */
class SoundMeter {

    private val sampleRate = 44_100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    /**
     * Base offset in dB. AudioRecord gives us a relative RMS (0..32767); this offset shifts it
     * into a human-friendly SPL-ish range so a quiet room reads ~30-40 and loud environments
     * read ~80-90. [calibrationTrim] is added on top so users can align to a reference meter.
     */
    private val baseOffset = 90f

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
    private var sumDb = 0.0

    // Exponential-moving-average state for response smoothing.
    private var smoothed = Float.NaN

    val isRunning: Boolean
        get() = recordJob?.isActive == true

    @SuppressLint("MissingPermission")
    fun start(scope: CoroutineScope) {
        if (isRunning) return

        val minBuffer = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        if (minBuffer <= 0) return
        val bufferSize = minBuffer * 2

        val record = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            bufferSize,
        )
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            return
        }
        audioRecord = record
        record.startRecording()
        _state.value = _state.value.copy(isRunning = true)

        val samples = ShortArray(bufferSize)
        recordJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                val read = record.read(samples, 0, samples.size)
                if (read <= 0) continue
                val raw = computeDb(samples, read)
                emitReading(smooth(raw))
            }
        }
    }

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

    /** Clears the Low/Avg/High readouts and the graph history but keeps metering. */
    fun reset() {
        sampleCount = 0L
        sumDb = 0.0
        smoothed = Float.NaN
        _state.value = _state.value.copy(
            minDb = null,
            avgDb = null,
            maxDb = null,
            history = emptyList(),
        )
    }

    private fun computeDb(samples: ShortArray, count: Int): Float {
        var sumSquares = 0.0
        for (i in 0 until count) {
            val v = samples[i].toDouble()
            sumSquares += v * v
        }
        val rms = sqrt(sumSquares / count)
        if (rms <= 0.0) return 0f
        val db = 20.0 * log10(rms / 32767.0) + baseOffset + calibrationTrim
        return db.toFloat().coerceIn(0f, 130f)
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
        sumDb += db
        val avg = (sumDb / sampleCount).toFloat()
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
