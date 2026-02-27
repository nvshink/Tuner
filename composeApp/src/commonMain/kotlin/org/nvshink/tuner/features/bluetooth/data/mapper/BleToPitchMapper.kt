package org.nvshink.tuner.features.bluetooth.data.mapper

import org.nvshink.tuner.core.util.Constants
import org.nvshink.tuner.features.bluetooth.domain.entity.BleCharacteristicData
import org.nvshink.tuner.features.tuner.domain.entity.Pitch
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Maps BLE characteristic data to pitch information.
 * Different tuner devices may send data in different formats.
 */
object BleToPitchMapper {
    
    /**
     * Parse frequency from BLE data.
     * Supports multiple common formats:
     * - 4 bytes float (IEEE 754)
     * - 2 bytes unsigned integer (frequency * 10)
     * - Custom protocol
     */
    fun mapToPitch(data: BleCharacteristicData): Pitch? {
        return try {
            when {
                // Format: 4 bytes float (frequency in Hz)
                data.data.size >= 4 -> {
                    val frequency = ByteBuffer.wrap(data.data)
                        .order(ByteOrder.LITTLE_ENDIAN)
                        .float
                    
                    if (frequency.isValidFrequency()) {
                        createPitchFromFrequency(frequency)
                    } else null
                }
                
                // Format: 2 bytes unsigned integer (frequency * 10)
                data.data.size >= 2 -> {
                    val frequency = (data.data[0].toInt() and 0xFF) or 
                        ((data.data[1].toInt() and 0xFF) shl 8)
                    val actualFrequency = frequency / 10f
                    
                    if (actualFrequency.isValidFrequency()) {
                        createPitchFromFrequency(actualFrequency)
                    } else null
                }
                
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    private fun Float.isValidFrequency(): Boolean {
        return this >= Constants.MIN_FREQUENCY.toFloat() && 
            this <= Constants.MAX_FREQUENCY.toFloat()
    }
    
    /**
     * Create a Pitch object from frequency
     */
    private fun createPitchFromFrequency(frequency: Float): Pitch {
        // Calculate note from frequency
        // A4 = 440 Hz = MIDI note 69
        val midiNote = (12 * ln(frequency / Constants.A4_FREQUENCY) / ln(2.0) + Constants.A4_MIDI_NUMBER).toInt()
        
        val noteIndex = midiNote % 12
        val octave = (midiNote / 12) - 1
        
        val noteName = getNoteName(noteIndex)
        
        // Calculate cents deviation
        val exactMidiNote = 12 * ln(frequency / Constants.A4_FREQUENCY) / ln(2.0) + Constants.A4_MIDI_NUMBER
        val cents = ((exactMidiNote - midiNote) * 100).toInt()
        
        return Pitch(
            frequency = frequency,
            note = noteName,
            octave = octave,
            cents = cents,
            amplitude = 1f, // BLE devices typically provide stable signal
            isStable = true
        )
    }
    
    /**
     * Get note name from MIDI note index
     */
    private fun getNoteName(noteIndex: Int): String {
        return when (noteIndex) {
            0 -> "C"
            1 -> "C#"
            2 -> "D"
            3 -> "D#"
            4 -> "E"
            5 -> "F"
            6 -> "F#"
            7 -> "G"
            8 -> "G#"
            9 -> "A"
            10 -> "A#"
            11 -> "B"
            else -> "?"
        }
    }
}
