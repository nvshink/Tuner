package org.nvshink.tuner.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.nvshink.tuner.features.audio.domain.entity.AudioBuffer
import org.nvshink.tuner.core.util.Constants

/**
 * Android implementation of AudioCapture using Android MediaRecorder/AudioRecord
 */
actual class AudioCapture {
    
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    
    private val _audioFlow = MutableSharedFlow<AudioBuffer>(replay = 0)
    actual fun getAudioStream(): Flow<AudioBuffer> = _audioFlow.asSharedFlow()
    
    private val scope = CoroutineScope(Dispatchers.IO)
    
    actual suspend fun startRecording() {
        if (isRecording) return
        
        val bufferSize = AudioRecord.getMinBufferSize(
            Constants.DEFAULT_SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            Constants.DEFAULT_SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )
        
        if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
            throw IllegalStateException("Failed to initialize AudioRecord")
        }
        
        audioRecord?.startRecording()
        isRecording = true
        
        scope.launch {
            val buffer = ShortArray(Constants.FFT_SIZE)
            while (isActive && isRecording) {
                val read = audioRecord?.read(buffer, 0, bufferSize) ?: 0
                if (read > 0) {
                    val audioBuffer = AudioBuffer(
                        samples = buffer.copyOf(read),
                        sampleRate = Constants.DEFAULT_SAMPLE_RATE
                    )
                    _audioFlow.emit(audioBuffer)
                }
                delay(10) // Small delay to prevent overwhelming
            }
        }
    }
    
    actual suspend fun stopRecording() {
        isRecording = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
    
    actual val isRecording: Boolean
        get() = isRecording
    
    actual suspend fun requestPermission(): Boolean {
        // Permission request is handled by Activity
        // This is a placeholder for the actual implementation
        return true
    }
    
    actual fun hasPermission(): Boolean {
        // Check will be done through Activity result
        return true
    }
}

/**
 * Android implementation of BluetoothManager using Android Bluetooth API
 */
actual class BluetoothManager {
    
    private val _discoveredDevices = MutableStateFlow<List<BleDeviceInfo>>(emptyList())
    actual fun getDiscoveredDevices(): Flow<List<BleDeviceInfo>> = _discoveredDevices.asStateFlow()
    
    private val _connectionState = MutableStateFlow(BleConnectionState.DISCONNECTED)
    actual fun getConnectionState(): Flow<BleConnectionState> = _connectionState.asStateFlow()
    
    private val _dataFlow = MutableSharedFlow<ByteArray>(replay = 0)
    actual fun getDataStream(): Flow<ByteArray> = _dataFlow.asSharedFlow()
    
    actual suspend fun startScanning() {
        // Implementation would use BluetoothAdapter and BluetoothLeScanner
        _connectionState.value = BleConnectionState.SCANNING
    }
    
    actual suspend fun stopScanning() {
        _connectionState.value = BleConnectionState.DISCONNECTED
    }
    
    actual suspend fun connect(deviceId: String) {
        _connectionState.value = BleConnectionState.CONNECTING
        // Implementation would use BluetoothDevice.connectGatt()
    }
    
    actual suspend fun disconnect() {
        _connectionState.value = BleConnectionState.DISCONNECTED
    }
    
    actual fun isBluetoothEnabled(): Boolean {
        // Would check BluetoothAdapter.getDefaultAdapter().isEnabled
        return true
    }
    
    actual suspend fun requestPermissions(): Boolean {
        // Permission request is handled by Activity
        return true
    }
    
    actual fun hasPermissions(): Boolean {
        // Permission check would be done through Activity result
        return true
    }
}
