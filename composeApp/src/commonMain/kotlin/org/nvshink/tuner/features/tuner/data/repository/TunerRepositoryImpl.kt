package org.nvshink.tuner.features.tuner.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import org.nvshink.tuner.features.tuner.data.source.AudioDataSource
import org.nvshink.tuner.features.tuner.data.source.BleDataSource
import org.nvshink.tuner.features.tuner.domain.entity.Pitch
import org.nvshink.tuner.features.tuner.domain.entity.TunerInputMode
import org.nvshink.tuner.features.tuner.domain.repository.TunerRepository

/**
 * Implementation of TunerRepository.
 * Coordinates between audio and BLE data sources based on selected mode.
 */
class TunerRepositoryImpl(
    private val audioDataSource: AudioDataSource,
    private val bleDataSource: BleDataSource
) : TunerRepository {
    
    private val _inputMode = MutableStateFlow(TunerInputMode.MICROPHONE)
    override val inputMode: Flow<TunerInputMode> = _inputMode.asStateFlow()
    
    private val _isActive = MutableStateFlow(false)
    override val isActive: Flow<Boolean> = _isActive.asStateFlow()
    
    override fun getPitchStream(): Flow<Pitch> {
        return combine(
            audioDataSource.getPitchStream(),
            bleDataSource.getPitchStream(),
            _inputMode
        ) { audioPitch, blePitch, mode ->
            when (mode) {
                TunerInputMode.MICROPHONE -> audioPitch
                TunerInputMode.BLUETOOTH -> blePitch
            }
        }
    }
    
    override suspend fun switchInputMode(mode: TunerInputMode) {
        // Stop current source
        when (_inputMode.value) {
            TunerInputMode.MICROPHONE -> audioDataSource.stop()
            TunerInputMode.BLUETOOTH -> bleDataSource.stopScanning()
        }
        
        // Switch mode
        _inputMode.value = mode
        
        // Start new source if was active
        if (_isActive.value) {
            when (mode) {
                TunerInputMode.MICROPHONE -> audioDataSource.start()
                TunerInputMode.BLUETOOTH -> bleDataSource.startScanning()
            }
        }
    }
    
    override suspend fun startListening() {
        _isActive.value = true
        when (_inputMode.value) {
            TunerInputMode.MICROPHONE -> audioDataSource.start()
            TunerInputMode.BLUETOOTH -> bleDataSource.startScanning()
        }
    }
    
    override suspend fun stopListening() {
        _isActive.value = false
        when (_inputMode.value) {
            TunerInputMode.MICROPHONE -> audioDataSource.stop()
            TunerInputMode.BLUETOOTH -> {
                bleDataSource.stopScanning()
                bleDataSource.disconnect()
            }
        }
    }
}
