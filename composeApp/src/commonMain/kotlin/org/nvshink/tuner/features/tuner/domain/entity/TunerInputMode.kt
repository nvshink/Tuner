package org.nvshink.tuner.features.tuner.domain.entity

/**
 * Represents the input mode for the tuner
 */
enum class TunerInputMode {
    /**
     * Use device microphone for pitch detection
     */
    MICROPHONE,
    
    /**
     * Use BLE device for pitch data
     */
    BLUETOOTH
}

/**
 * Connection status for BLE device
 */
enum class BleConnectionStatus {
    /**
     * Not connected
     */
    DISCONNECTED,
    
    /**
     * Scanning for devices
     */
    SCANNING,
    
    /**
     * Connecting to device
     */
    CONNECTING,
    
    /**
     * Connected and receiving data
     */
    CONNECTED,
    
    /**
     * Connection error
     */
    ERROR
}
