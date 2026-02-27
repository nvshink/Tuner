package org.nvshink.tuner.platform

import kotlinx.coroutines.flow.Flow
import org.nvshink.tuner.features.audio.domain.entity.AudioBuffer

/**
 * Expect declaration for platform-specific audio capture.
 * Implemented in androidMain and iosMain.
 */
expect class AudioCapture() {
    /**
     * Get flow of audio buffers from microphone
     */
    fun getAudioStream(): Flow<AudioBuffer>
    
    /**
     * Start recording
     */
    suspend fun startRecording()
    
    /**
     * Stop recording
     */
    suspend fun stopRecording()
    
    /**
     * Whether currently recording
     */
    val isRecording: Boolean
    
    /**
     * Request microphone permission
     */
    suspend fun requestPermission(): Boolean
    
    /**
     * Check if permission is granted
     */
    fun hasPermission(): Boolean
}

/**
 * Expect declaration for platform-specific Bluetooth manager.
 * Implemented in androidMain and iosMain.
 */
expect class BluetoothManager() {
    /**
     * Get flow of discovered BLE devices
     */
    fun getDiscoveredDevices(): Flow<List<BleDeviceInfo>>
    
    /**
     * Get flow of connection state
     */
    fun getConnectionState(): Flow<BleConnectionState>
    
    /**
     * Get flow of received data
     */
    fun getDataStream(): Flow<ByteArray>
    
    /**
     * Start scanning for devices
     */
    suspend fun startScanning()
    
    /**
     * Stop scanning
     */
    suspend fun stopScanning()
    
    /**
     * Connect to device
     */
    suspend fun connect(deviceId: String)
    
    /**
     * Disconnect
     */
    suspend fun disconnect()
    
    /**
     * Check if Bluetooth is enabled
     */
    fun isBluetoothEnabled(): Boolean
    
    /**
     * Request Bluetooth permissions
     */
    suspend fun requestPermissions(): Boolean
    
    /**
     * Check if permissions are granted
     */
    fun hasPermissions(): Boolean
}

/**
 * BLE device info for platform
 */
data class BleDeviceInfo(
    val id: String,
    val name: String,
    val rssi: Int
)

/**
 * BLE connection state
 */
enum class BleConnectionState {
    DISCONNECTED,
    SCANNING,
    CONNECTING,
    CONNECTED,
    ERROR
}
