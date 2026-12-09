package com.peenak.noisecheck.audio

/** A row in the "how loud is this?" reference sheet. */
data class ReferenceLevel(val db: Int, val label: String)

/**
 * Everyday sound examples, roughly in dBA. Approximate — phone mics are not calibrated
 * instruments — but useful for giving a reading human meaning.
 */
val referenceLevels = listOf(
    ReferenceLevel(20, "Rustling leaves"),
    ReferenceLevel(30, "Whisper, quiet room"),
    ReferenceLevel(40, "Library, quiet office"),
    ReferenceLevel(50, "Refrigerator, light rain"),
    ReferenceLevel(60, "Normal conversation"),
    ReferenceLevel(70, "Vacuum cleaner, busy street"),
    ReferenceLevel(80, "Alarm clock, city traffic"),
    ReferenceLevel(90, "Lawn mower, hair dryer"),
    ReferenceLevel(100, "Motorcycle, blender"),
    ReferenceLevel(110, "Concert, night club"),
    ReferenceLevel(120, "Ambulance siren, thunder"),
    ReferenceLevel(130, "Jet take-off (painful)"),
)

/** Short label describing the current level, shown under the big number. */
fun noiseLabelFor(db: Float): String = when {
    db < 30f -> "Very quiet"
    db < 45f -> "Quiet"
    db < 60f -> "Moderate"
    db < 70f -> "Conversational"
    db < 85f -> "Loud"
    db < 100f -> "Very loud"
    db < 115f -> "Harmful"
    else -> "Painful"
}
