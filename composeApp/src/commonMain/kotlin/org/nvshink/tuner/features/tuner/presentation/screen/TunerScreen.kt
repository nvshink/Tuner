package org.nvshink.tuner.features.tuner.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.nvshink.tuner.features.advice.domain.entity.AdviceSeverity
import org.nvshink.tuner.features.tuner.domain.entity.TunerInputMode

/**
 * Tuner Screen UI
 */
@Composable
fun TunerScreen(
    state: TunerState,
    onIntent: (TunerIntent) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "Tuner",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Pitch Display
            PitchDisplay(
                pitch = state.currentPitch,
                isListening = state.isListening
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Input Mode Selector
            InputModeSelector(
                currentMode = state.inputMode,
                onModeSelected = { mode ->
                    onIntent(TunerIntent.SwitchInputMode(mode))
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Start/Stop Button
            StartStopButton(
                isListening = state.isListening,
                onStart = { onIntent(TunerIntent.StartListening) },
                onStop = { onIntent(TunerIntent.StopListening) }
            )
            
            // Advice Card
            state.currentAdvice?.let { advice ->
                Spacer(modifier = Modifier.height(16.dp))
                AdviceCard(
                    message = advice.message,
                    action = advice.action,
                    severity = advice.severity
                )
            }
            
            // Error Message
            state.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                ErrorCard(message = error)
            }
        }
    }
}

/**
 * Pitch display showing current note and frequency
 */
@Composable
private fun PitchDisplay(
    pitch: PitchDisplayData?,
    isListening: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (pitch != null && isListening) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Note name
                    Text(
                        text = pitch.note,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (pitch.isInTune) {
                            Color(0xFF4CAF50) // Green
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    
                    // Octave
                    Text(
                        text = pitch.octave.toString(),
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // Frequency
                    Text(
                        text = "%.1f Hz".format(pitch.frequency),
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // Cents deviation
                    Text(
                        text = if (pitch.cents > 0) "+${pitch.cents}" else "${pitch.cents} cents",
                        fontSize = 16.sp,
                        color = if (pitch.isInTune) {
                            Color(0xFF4CAF50)
                        } else if (pitch.cents > 0) {
                            Color(0xFFFF9800) // Orange for sharp
                        } else {
                            Color(0xFFF44336) // Red for flat
                        }
                    )
                }
            } else if (isListening) {
                Text(
                    text = "Listening...",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Press Start to begin",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Input mode selector (Microphone / Bluetooth)
 */
@Composable
private fun InputModeSelector(
    currentMode: TunerInputMode,
    onModeSelected: (TunerInputMode) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = currentMode == TunerInputMode.MICROPHONE,
            onClick = { onModeSelected(TunerInputMode.MICROPHONE) },
            label = { Text("Microphone") }
        )
        FilterChip(
            selected = currentMode == TunerInputMode.BLUETOOTH,
            onClick = { onModeSelected(TunerInputMode.BLUETOOTH) },
            label = { Text("Bluetooth") }
        )
    }
}

/**
 * Start/Stop button
 */
@Composable
private fun StartStopButton(
    isListening: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    Button(
        onClick = { if (isListening) onStop() else onStart() },
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isListening) {
                Color(0xFFF44336) // Red for stop
            } else {
                Color(0xFF4CAF50) // Green for start
            }
        )
    ) {
        Text(
            text = if (isListening) "STOP" else "START",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Advice card showing tuning tips
 */
@Composable
private fun AdviceCard(
    message: String,
    action: String,
    severity: AdviceSeverity
) {
    val backgroundColor = when (severity) {
        AdviceSeverity.PERFECT -> Color(0xFF4CAF50)
        AdviceSeverity.INFO -> Color(0xFF2196F3)
        AdviceSeverity.WARNING -> Color(0xFFFF9800)
        AdviceSeverity.CRITICAL -> Color(0xFFF44336)
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = action,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                color = Color.White
            )
        }
    }
}

/**
 * Error card
 */
@Composable
private fun ErrorCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFCDD2)
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = Color(0xFFF44336)
        )
    }
}
