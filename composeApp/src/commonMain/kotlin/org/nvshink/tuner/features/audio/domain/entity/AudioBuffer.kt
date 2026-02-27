package org.nvshink.tuner.features.audio.domain.entity

/**
 * Audio buffer containing raw PCM samples
 */
data class AudioBuffer(
    /**
     * Raw audio samples (PCM 16-bit)
     */
    val samples: ShortArray,
    
    /**
     * Sample rate (Hz)
     */
    val sampleRate: Int,
    
    /**
     * Number of channels
     */
    val channels: Int = 1
) {
    /**
     * Convert to float array normalized to -1.0 to 1.0
     */
    fun toFloatArray(): FloatArray {
        return samples.map { it.toFloat() / Short.MAX_VALUE }.toFloatArray()
    }
    
    /**
     * Get buffer duration in seconds
     */
    val durationSeconds: Float
        get() = samples.size.toFloat() / (sampleRate * channels)
}
