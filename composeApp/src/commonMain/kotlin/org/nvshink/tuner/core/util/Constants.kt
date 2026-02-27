package org.nvshink.tuner.core.util

/**
 * Constants used throughout the application
 */
object Constants {
    
    /**
     * Standard concert pitch (A4 frequency in Hz)
     */
    const val A4_FREQUENCY = 440.0
    
    /**
     * A4 note number in MIDI standard
     */
    const val A4_MIDI_NUMBER = 69
    
    /**
     * Minimum frequency for pitch detection (Hz)
     */
    const val MIN_FREQUENCY = 20.0
    
    /**
     * Maximum frequency for pitch detection (Hz)
     */
    const val MAX_FREQUENCY = 5000.0
    
    /**
     * Threshold for considering pitch as "in tune" (cents)
     */
    const val IN_TUNE_THRESHOLD = 5
    
    /**
     * Threshold for warning (cents)
     */
    const val WARNING_THRESHOLD = 15
    
    /**
     * Sample rate for audio processing
     */
    const val DEFAULT_SAMPLE_RATE = 44100
    
    /**
     * Buffer size for FFT
     */
    const val FFT_SIZE = 4096
    
    /**
     * BLE Service UUID for tuner devices
     */
    const val BLE_TUNER_SERVICE_UUID = "0000FFE0-0000-1000-8000-00805F9B34FB"
    
    /**
     * BLE Characteristic UUID for frequency data
     */
    const val BLE_FREQUENCY_CHARACTERISTIC_UUID = "0000FFE1-0000-1000-8000-00805F9B34FB"
}

/**
 * Musical note names
 */
enum class NoteName(val displayName: String, val octave: Int) {
    C("C", 0),
    C_SHARP("C#", 0),
    D("D", 0),
    D_SHARP("D#", 0),
    E("E", 0),
    F("F", 0),
    F_SHARP("F#", 0),
    G("G", 0),
    G_SHARP("G#", 0),
    A("A", 0),
    A_SHARP("A#", 0),
    B("B", 0);
    
    companion object {
        /**
         * Get note name from MIDI number
         */
        fun fromMidiNumber(midiNumber: Int): NoteName {
            return entries[midiNumber % 12]
        }
    }
}
