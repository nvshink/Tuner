package org.nvshink.tuner.features.bluetooth.domain.interface

import kotlinx.coroutines.flow.Flow
import org.nvshink.tuner.features.bluetooth.domain.entity.BleCharacteristicData
import org.nvshink.tuner.features.bluetooth.domain.entity.BleDevice

/**
 * Interface for BLE scanning operations
 */
interface BleScanner {
    
    /**
     * Get flow of discovered devices
     */
    fun getDiscoveredDevices(): Flow<List<BleDevice>>
    
    /**
     * Start scanning for BLE devices
     */
    suspend fun startScanning()
    
    /**
     * Stop scanning
     */
    suspend fun stopScanning()
    
    /**
     * Whether currently scanning
     */
    val isScanning: Boolean
}

/**
 * Interface for BLE connection management
 */
interface BleConnection {
    
    /**
     * Get flow of connection state changes
     */
    fun getConnectionState(): Flow<ConnectionState>
    
    /**
     * Get flow of characteristic data updates
     */
    fun getCharacteristicUpdates(): Flow<BleCharacteristicData>
    
    /**
     * Connect to a device
     */
    suspend fun connect(deviceId: String)
    
    /**
     * Disconnect from current device
     */
    suspend fun disconnect()
    
    /**
     * Whether connected
     */
    val isConnected: Boolean
    
    /**
     * Current connected device
     */
    val connectedDevice: BleDevice?
}

/**
 * BLE connection states
 */
enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING
}
