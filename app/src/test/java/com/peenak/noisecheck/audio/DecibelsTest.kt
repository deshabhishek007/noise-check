package com.peenak.noisecheck.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DecibelsTest {

    /** A square wave, so its RMS equals [amplitude]. */
    private fun level(amplitude: Int, trim: Float = 0f): Float {
        val samples = ShortArray(100) { (if (it % 2 == 0) amplitude else -amplitude).toShort() }
        return soundLevel(samples, samples.size, trim)
    }

    @Test
    fun androidReferenceToneReads90() = assertEquals(90f, level(2500), 0.01f)

    @Test
    fun loudSoundReadsAbove100WithoutCalibration() = assertTrue(level(32767) > 100f)

    @Test
    fun tenTimesTheAmplitudeAdds20Db() = assertEquals(20f, level(2500) - level(250), 0.01f)

    @Test
    fun calibrationShiftsTheReading() = assertEquals(85f, level(2500, trim = -5f), 0.01f)

    @Test
    fun silenceReadsZero() = assertEquals(0f, level(0), 0f)

    @Test
    fun onlyTheSamplesReadAreCounted() {
        val samples = shortArrayOf(2500, -2500, 32767, 32767)
        assertEquals(90f, soundLevel(samples, 2, 0f), 0.01f)
    }

    @Test
    fun averageOfQuietAndLoudFollowsTheEnergy() =
        assertEquals(87f, levelOf((energyOf(50f) + energyOf(90f)) / 2), 0.1f)
}
