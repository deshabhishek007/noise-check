package com.peenak.noisecheck.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class LevelGraphTest {

    @Test
    fun labelIsCentredOnItsLine() = assertEquals(90f, labelTop(100f, 20, 400f), 0f)

    @Test
    fun labelStaysInsideTheGraph() {
        assertEquals(0f, labelTop(0f, 20, 400f), 0f)
        assertEquals(380f, labelTop(400f, 20, 400f), 0f)
    }

    /** Landscape used to squeeze the graph to nothing, which crashed the app. */
    @Test
    fun graphShorterThanItsLabelDoesNotCrash() = assertEquals(0f, labelTop(0f, 30, 0f), 0f)
}
