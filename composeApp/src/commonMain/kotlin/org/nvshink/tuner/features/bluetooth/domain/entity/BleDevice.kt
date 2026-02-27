package org.nvshink.tuner.features.bluetooth.domain.entity

/**
 * Represents a BLE device that can be connected to
 */
data class BleDevice(
    /**
     * Unique device identifier
     */
    val id: String,
    
    /**
     * Device display name
     */
    val name: String,
    
    /**
     * Signal strength in dBm
     */
    val rssi: Int,
    
    /**
     * Device UUIDs (services)
     */
    val services: List<String> = emptyList()
) {
    /**
     * Whether this device is a known tuner device
     */
    val isTunerDevice: Boolean
        get() = services.isNotEmpty()
}

/**
 * Raw data received from BLE device
 */
data class BleCharacteristicData(
    /**
     * Raw byte data
     */
    val data: ByteArray,
    
    /**
     * Characteristic UUID
     */
    val characteristicUuid: String,
    
    /**
     * Timestamp of receipt
     */
    val timestamp: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        
        other as BleCharacteristicData
        
        if (!data.contentEquals(other.data)) return false
        if (characteristicUuid != other.characteristicUuid) return false
        if (timestamp != other.timestamp) return false
        
        return true
    }
    
    override fun hashCode(): Int {
        var result = data.contentHashCode()
        result = 31 * result + characteristicUuid.hashCode()
        result = 31 * result + timestamp.hashCode()
        return result
    }
}
