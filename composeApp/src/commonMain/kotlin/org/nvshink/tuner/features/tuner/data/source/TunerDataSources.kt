package org.nvshink.tuner.features.tuner.data.source

import kotlinx.coroutines.flow.Flow
import org.nvshink.tuner.features.tuner.domain.entity.Pitch

/**
 * Interface for audio data source (microphone input)
 */
interface AudioDataSource {
    /**
     * Get stream of pitch data from microphone
     */
    fun getPitchStream(): Flow<Pitch>
    
    /**
     * Start audio capture
     */
    suspend fun start()
    
    /**
     * Stop audio capture
     */
    suspend fun stop()
    
    /**
     * Whether audio capture is active
     */
    val isActive: Boolean
}

/**
 * Interface for BLE data source
 */
interface BleDataSource {
    /**
     * Get stream of pitch data from BLE device
     */
    fun getPitchStream(): Flow<Pitch>
    
    /**
     * Start scanning for BLE tuner devices
     */
    suspend fun startScanning()
    
    /**
     * Stop scanning
     */
    suspend fun stopScanning()
    
    /**
     * Connect to a specific device by ID
     */
    suspend fun connect(deviceId: String)
    
    /**
     * Disconnect from current device
     */
    suspend fun disconnect()
    
    /**
     * Whether BLE is connected
     */
    val isConnected: Boolean
}
