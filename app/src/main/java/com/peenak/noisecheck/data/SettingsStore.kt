package com.peenak.noisecheck.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Small SharedPreferences-backed settings holder. Exposes each setting as a [StateFlow]
 * so Compose can observe it, and persists changes immediately. No network, no new deps.
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("noisecheck_settings", Context.MODE_PRIVATE)

    private val _calibration = MutableStateFlow(prefs.getFloat(KEY_CALIBRATION, 0f))
    /** User calibration trim in dB, added on top of the base offset. Range -20..+20. */
    val calibration: StateFlow<Float> = _calibration.asStateFlow()

    private val _fastResponse = MutableStateFlow(prefs.getBoolean(KEY_FAST_RESPONSE, true))
    /** true = FAST (snappy) meter response, false = SLOW (smoothed/averaged). */
    val fastResponse: StateFlow<Boolean> = _fastResponse.asStateFlow()

    private val _keepAwake = MutableStateFlow(prefs.getBoolean(KEY_KEEP_AWAKE, false))
    /** Keep the screen on while metering. */
    val keepAwake: StateFlow<Boolean> = _keepAwake.asStateFlow()

    fun setCalibration(value: Float) {
        val clamped = value.coerceIn(-20f, 20f)
        _calibration.value = clamped
        prefs.edit().putFloat(KEY_CALIBRATION, clamped).apply()
    }

    fun setFastResponse(value: Boolean) {
        _fastResponse.value = value
        prefs.edit().putBoolean(KEY_FAST_RESPONSE, value).apply()
    }

    fun setKeepAwake(value: Boolean) {
        _keepAwake.value = value
        prefs.edit().putBoolean(KEY_KEEP_AWAKE, value).apply()
    }

    private companion object {
        const val KEY_CALIBRATION = "calibration_trim"
        const val KEY_FAST_RESPONSE = "fast_response"
        const val KEY_KEEP_AWAKE = "keep_awake"
    }
}
