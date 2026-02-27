package org.nvshink.tuner.features.tuner.domain.repository

import kotlinx.coroutines.flow.Flow
import org.nvshink.tuner.features.tuner.domain.entity.Pitch
import org.nvshink.tuner.features.tuner.domain.entity.TunerInputMode

/**
 * Repository interface for tuner data operations.
 * Defines how pitch data is obtained (from mic or BLE).
 */
interface TunerRepository {
    
    /**
     * Get the current input mode
     */
    val inputMode: Flow<TunerInputMode>
    
    /**
     * Get stream of pitch data from the current input source
     */
    fun getPitchStream(): Flow<Pitch>
    
    /**
     * Switch between microphone and Bluetooth input modes
     */
    suspend fun switchInputMode(mode: TunerInputMode)
    
    /**
     * Start listening for pitch data
     */
    suspend fun startListening()
    
    /**
     * Stop listening for pitch data
     */
    suspend fun stopListening()
    
    /**
     * Whether the tuner is currently active
     */
    val isActive: Flow<Boolean>
}
