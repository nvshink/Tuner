package org.nvshink.tuner.features.tuner.presentation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import org.nvshink.tuner.core.architecture.BaseViewModel
import org.nvshink.tuner.features.advice.domain.usecase.AnalyzeTuningQualityUseCase
import org.nvshink.tuner.features.tuner.domain.entity.TunerInputMode
import org.nvshink.tuner.features.tuner.domain.usecase.ObservePitchUseCase
import org.nvshink.tuner.features.tuner.domain.usecase.StartTunerUseCase
import org.nvshink.tuner.features.tuner.domain.usecase.StopTunerUseCase
import org.nvshink.tuner.features.tuner.domain.usecase.SwitchInputModeUseCase

/**
 * ViewModel for the Tuner screen.
 * Manages pitch detection state and user interactions.
 */
class TunerViewModel(
    private val observePitchUseCase: ObservePitchUseCase,
    private val switchInputModeUseCase: SwitchInputModeUseCase,
    private val startTunerUseCase: StartTunerUseCase,
    private val stopTunerUseCase: StopTunerUseCase,
    private val analyzeTuningQualityUseCase: AnalyzeTuningQualityUseCase,
    scope: CoroutineScope
) : BaseViewModel<TunerState, TunerIntent, TunerEffect>(
    initialState = TunerState(),
    scope = scope
) {
    
    init {
        observePitchChanges()
    }
    
    override fun processIntent(intent: TunerIntent) {
        when (intent) {
            is TunerIntent.StartListening -> handleStartListening()
            is TunerIntent.StopListening -> handleStopListening()
            is TunerIntent.SwitchInputMode -> handleSwitchMode(intent.mode)
            is TunerIntent.ConnectToDevice -> handleConnectDevice(intent.deviceId)
            is TunerIntent.DisconnectDevice -> handleDisconnectDevice()
            is TunerIntent.ScanForDevices -> handleScanDevices()
            is TunerIntent.PermissionsGranted -> handlePermissionsGranted()
            is TunerIntent.PermissionsDenied -> handlePermissionsDenied()
            is TunerIntent.DismissError -> handleDismissError()
            is TunerIntent.DismissAdvice -> handleDismissAdvice()
        }
    }
    
    private fun observePitchChanges() {
        launch {
            observePitchUseCase().collectLatest { pitch ->
                val displayData = PitchDisplayData(
                    note = pitch.note,
                    octave = pitch.octave,
                    frequency = pitch.frequency,
                    cents = pitch.cents,
                    isInTune = pitch.isInTune,
                    isStable = pitch.isStable
                )
                
                updateState {
                    copy(
                        currentPitch = displayData,
                        currentAdvice = analyzeTuningQualityUseCase(pitch.cents)
                    )
                }
            }
        }
    }
    
    private fun handleStartListening() {
        launch {
            try {
                if (!currentState.hasPermissions) {
                    sendEffect(TunerEffect.RequestMicrophonePermission)
                    return@launch
                }
                
                startTunerUseCase()
                updateState { copy(isListening = true, errorMessage = null) }
            } catch (e: Exception) {
                updateState { copy(errorMessage = e.message) }
            }
        }
    }
    
    private fun handleStopListening() {
        launch {
            try {
                stopTunerUseCase()
                updateState { copy(isListening = false) }
            } catch (e: Exception) {
                updateState { copy(errorMessage = e.message) }
            }
        }
    }
    
    private fun handleSwitchMode(mode: TunerInputMode) {
        launch {
            try {
                when (mode) {
                    TunerInputMode.BLUETOOTH -> {
                        // Need Bluetooth permissions
                        if (!currentState.hasPermissions) {
                            sendEffect(TunerEffect.RequestBluetoothPermission)
                            return@launch
                        }
                    }
                    TunerInputMode.MICROPHONE -> {
                        // Need microphone permission
                        if (!currentState.hasPermissions) {
                            sendEffect(TunerEffect.RequestMicrophonePermission)
                            return@launch
                        }
                    }
                }
                
                switchInputModeUseCase(mode)
                updateState { copy(inputMode = mode) }
            } catch (e: Exception) {
                updateState { copy(errorMessage = e.message) }
            }
        }
    }
    
    private fun handleConnectDevice(deviceId: String) {
        // Implementation would connect to BLE device
        // This is handled in BLE feature
    }
    
    private fun handleDisconnectDevice() {
        // Implementation would disconnect from BLE device
    }
    
    private fun handleScanDevices() {
        // Implementation would scan for BLE devices
    }
    
    private fun handlePermissionsGranted() {
        updateState { copy(hasPermissions = true) }
    }
    
    private fun handlePermissionsDenied() {
        updateState { 
            copy(
                hasPermissions = false, 
                errorMessage = "Permissions are required for tuner to work"
            ) 
        }
    }
    
    private fun handleDismissError() {
        updateState { copy(errorMessage = null) }
    }
    
    private fun handleDismissAdvice() {
        updateState { copy(currentAdvice = null) }
    }
}
