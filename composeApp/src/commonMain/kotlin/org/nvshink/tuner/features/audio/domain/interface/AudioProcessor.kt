package org.nvshink.tuner.features.audio.domain.interface

import org.nvshink.tuner.features.audio.domain.entity.AudioBuffer

/**
 * Interface for audio processing operations.
 * Handles pitch detection from audio samples.
 */
interface AudioProcessor {
    
    /**
     * Detect pitch from audio buffer
     * @param buffer Audio data to analyze
     * @return Detected frequency in Hz, or null if no pitch detected
     */
    fun detectPitch(buffer: AudioBuffer): Float?
    
    /**
     * Calculate signal amplitude
     * @param buffer Audio data to analyze
     * @return Amplitude normalized to 0.0 - 1.0
     */
    fun calculateAmplitude(buffer: AudioBuffer): Float
    
    /**
     * Check if the signal is loud enough to process
     * @param buffer Audio data to check
     * @return true if signal is above threshold
     */
    fun isSignalLoudEnough(buffer: AudioBuffer): Boolean
}
