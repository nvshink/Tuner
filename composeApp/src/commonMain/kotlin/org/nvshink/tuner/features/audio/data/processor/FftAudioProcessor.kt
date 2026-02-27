package org.nvshink.tuner.features.audio.data.processor

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import org.nvshink.tuner.features.audio.domain.entity.AudioBuffer
import org.nvshink.tuner.features.audio.domain.interface.AudioProcessor
import org.nvshink.tuner.core.util.Constants

/**
 * FFT-based audio processor for pitch detection.
 * Uses Fast Fourier Transform to analyze audio frequencies.
 */
class FftAudioProcessor : AudioProcessor {
    
    companion object {
        private const val AMPLITUDE_THRESHOLD = 0.01f
        private const val MIN_AMPLITUDE = 0.001f
    }
    
    /**
     * Detect pitch using FFT and autocorrelation hybrid approach
     */
    override fun detectPitch(buffer: AudioBuffer): Float? {
        val floatSamples = buffer.toFloatArray()
        
        // Check if signal is loud enough
        if (!isSignalLoudEnough(buffer)) {
            return null
        }
        
        // Use YIN algorithm for more accurate pitch detection
        return detectPitchYin(floatSamples, buffer.sampleRate)
    }
    
    /**
     * YIN pitch detection algorithm
     * More accurate than simple FFT for musical instruments
     */
    private fun detectPitchYin(samples: FloatArray, sampleRate: Int): Float? {
        val bufferSize = samples.size
        val halfBuffer = bufferSize / 2
        
        // Calculate difference function
        val difference = FloatArray(halfBuffer)
        for (tau in 0 until halfBuffer) {
            difference[tau] = 0f
            for (i in 0 until halfBuffer) {
                val delta = samples[i] - samples[i + tau]
                difference[tau] += delta * delta
            }
        }
        
        // Cumulative mean normalized difference
        val cmnd = FloatArray(halfBuffer)
        cmnd[0] = 1f
        var runningSum = 0f
        for (tau in 1 until halfBuffer) {
            runningSum += difference[tau]
            cmnd[tau] = difference[tau] * tau / runningSum
        }
        
        // Find the first minimum below threshold
        var tauEstimate = -1
        for (tau in 2 until halfBuffer) {
            if (cmnd[tau] < 0.1f) {
                while (tau + 1 < halfBuffer && cmnd[tau + 1] < cmnd[tau]) {
                    tauEstimate = tau + 1
                }
                if (tauEstimate == -1) {
                    tauEstimate = tau
                }
                break
            }
        }
        
        if (tauEstimate == -1) {
            return null
        }
        
        // Parabolic interpolation for better accuracy
        val betterTau = parabolicInterpolation(cmnd, tauEstimate)
        
        val frequency = sampleRate / betterTau
        
        // Validate frequency range
        if (frequency < Constants.MIN_FREQUENCY.toFloat() || 
            frequency > Constants.MAX_FREQUENCY.toFloat()) {
            return null
        }
        
        return frequency
    }
    
    /**
     * Parabolic interpolation for sub-sample accuracy
     */
    private fun parabolicInterpolation(array: FloatArray, x: Int): Float {
        if (x < 1 || x >= array.size - 1) {
            return x.toFloat()
        }
        
        val s0 = array[x - 1]
        val s1 = array[x]
        val s2 = array[x + 1]
        
        val a = (s0 + s2 - 2 * s1) / 2
        val b = (s2 - s0) / 2
        
        if (a == 0f) {
            return x.toFloat()
        }
        
        return x - b / (2 * a)
    }
    
    override fun calculateAmplitude(buffer: AudioBuffer): Float {
        val floatSamples = buffer.toFloatArray()
        
        // Calculate RMS (Root Mean Square)
        var sum = 0f
        for (sample in floatSamples) {
            sum += sample * sample
        }
        val rms = sqrt(sum / floatSamples.size)
        
        // Convert to normalized amplitude (0-1)
        return (rms / 0.5f).coerceIn(0f, 1f)
    }
    
    override fun isSignalLoudEnough(buffer: AudioBuffer): Float {
        val amplitude = calculateAmplitude(buffer)
        return amplitude > AMPLITUDE_THRESHOLD
    }
}
