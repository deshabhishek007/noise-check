package com.peenak.noisecheck.audio

import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Android asks phone makers to tune the VOICE_RECOGNITION microphone source so that a 90 dB SPL
 * tone gives 16-bit samples with an RMS of 2500. Levels are measured from that point.
 * Source: Android Compatibility Definition, section 5.4.2.
 */
private const val REFERENCE_DB = 90.0
private const val REFERENCE_RMS = 2500.0

/** Approximate level of the first [count] samples, with the user's calibration [trim] added. */
fun soundLevel(samples: ShortArray, count: Int, trim: Float): Float {
    var sumSquares = 0.0
    for (i in 0 until count) {
        val v = samples[i].toDouble()
        sumSquares += v * v
    }
    val rms = sqrt(sumSquares / count)
    if (rms <= 0.0) return 0f
    val db = REFERENCE_DB + 20.0 * log10(rms / REFERENCE_RMS) + trim
    return db.toFloat().coerceIn(0f, 130f)
}

/** Decibels are logarithmic, so levels are averaged as energy and converted back. */
fun energyOf(db: Float): Double = 10.0.pow(db / 10.0)

fun levelOf(energy: Double): Float = (10.0 * log10(energy)).toFloat()
