package org.nvshink.tuner.features.tuner.presentation

import org.nvshink.tuner.core.architecture.UiEffect
import org.nvshink.tuner.core.architecture.UiIntent
import org.nvshink.tuner.core.architecture.UiState
import org.nvshink.tuner.features.advice.domain.entity.TuningAdvice
import org.nvshink.tuner.features.tuner.domain.entity.BleConnectionStatus
import org.nvshink.tuner.features.tuner.domain.entity.TunerInputMode

/**
 * UI State for Tuner Screen
 */
data class TunerState(
    /**
     * Current detected pitch (null if no sound detected)
     */
    val currentPitch: PitchDisplayData? = null,
    
    /**
     * Current input mode (microphone or Bluetooth)
     */
    val inputMode: TunerInputMode = TunerInputMode.MICROPHONE,
    
    /**
     * BLE connection status
     */
    val bleStatus: BleConnectionStatus = BleConnectionStatus.DISCONNECTED,
    
    /**
     * Available BLE devices
     */
    val availableDevices: List<BleDeviceItem> = emptyList(),
    
    /**
     * Whether the tuner is currently listening
     */
    val isListening: Boolean = false,
    
    /**
     * Current tuning advice to show
     */
    val currentAdvice: TuningAdvice? = null,
    
    /**
     * Error message (null if no error)
     */
    val errorMessage: String? = null,
    
    /**
     * Whether permissions are granted
     */
    val hasPermissions: Boolean = false
) : UiState

/**
 * Display data for pitch
 */
data class PitchDisplayData(
    val note: String,
    val octave: Int,
    val frequency: Float,
    val cents: Int,
    val isInTune: Boolean,
    val isStable: Boolean
)

/**
 * BLE device display item
 */
data class BleDeviceItem(
    val id: String,
    val name: String,
    val signalStrength: Int
)

/**
 * Intents for Tuner Screen
 */
sealed class TunerIntent : UiIntent {
    /**
     * Start listening for pitch
     */
    data object StartListening : TunerIntent()
    
    /**
     * Stop listening
     */
    data object StopListening : TunerIntent()
    
    /**
     * Switch input mode
     */
    data class SwitchInputMode(val mode: TunerInputMode) : TunerIntent()
    
    /**
     * Connect to BLE device
     */
    data class ConnectToDevice(val deviceId: String) : TunerIntent()
    
    /**
     * Disconnect from BLE device
     */
    data object DisconnectDevice : TunerIntent()
    
    /**
     * Scan for BLE devices
     */
    data object ScanForDevices : TunerIntent()
    
    /**
     * Permissions granted
     */
    data object PermissionsGranted : TunerIntent()
    
    /**
     * Permissions denied
     */
    data object PermissionsDenied : TunerIntent()
    
    /**
     * Dismiss error
     */
    data object DismissError : TunerIntent()
    
    /**
     * Dismiss advice
     */
    data object DismissAdvice : TunerIntent()
}

/**
 * Side effects for Tuner Screen
 */
sealed class TunerEffect : UiEffect {
    /**
     * Request microphone permission
     */
    data object RequestMicrophonePermission : TunerEffect()
    
    /**
     * Request Bluetooth permissions
     */
    data object RequestBluetoothPermission : TunerEffect()
    
    /**
     * Open BLE settings
     */
    data object OpenBleSettings : TunerEffect()
    
    /**
     * Show toast message
     */
    data class ShowToast(val message: String) : TunerEffect()
}
