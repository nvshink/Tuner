package org.nvshink.tuner.features.tuner.domain.entity

/**
 * Represents a detected pitch with all relevant information
 */
data class Pitch(
    /**
     * Detected frequency in Hz
     */
    val frequency: Float,
    
    /**
     * Detected note (e.g., "A", "C#", "Bb")
     */
    val note: String,
    
    /**
     * Note octave (e.g., 4 for A4)
     */
    val octave: Int,
    
    /**
     * Deviation from target note in cents (-50 to +50)
     * Negative = too flat, Positive = too sharp
     */
    val cents: Int,
    
    /**
     * Signal amplitude (0.0 to 1.0)
     */
    val amplitude: Float = 0f,
    
    /**
     * Whether the pitch is stable (not fluctuating)
     */
    val isStable: Boolean = false
) {
    /**
     * Whether the pitch is in tune (within threshold)
     */
    val isInTune: Boolean
        get() = kotlin.math.abs(cents) <= 5
    
    /**
     * Whether the pitch is too flat
     */
    val isFlat: Boolean
        get() = cents < -5
    
    /**
     * Whether the pitch is too sharp
     */
    val isSharp: Boolean
        get() = cents > 5
    
    /**
     * Full note name with octave (e.g., "A4", "C#5")
     */
    val fullNoteName: String
        get() = "$note$octave"
}
