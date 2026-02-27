package org.nvshink.tuner.features.tuner.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.nvshink.tuner.features.tuner.domain.entity.Pitch
import org.nvshink.tuner.features.tuner.domain.repository.TunerRepository

/**
 * Use case for observing pitch data from the tuner.
 * Provides a stream of detected pitches.
 */
class ObservePitchUseCase(
    private val repository: TunerRepository
) {
    /**
     * Get the stream of detected pitches
     */
    operator fun invoke(): Flow<Pitch> {
        return repository.getPitchStream()
    }
}

/**
 * Use case for switching between input modes.
 */
class SwitchInputModeUseCase(
    private val repository: TunerRepository
) {
    /**
     * Switch to the specified input mode
     */
    suspend operator fun invoke(mode: org.nvshink.tuner.features.tuner.domain.entity.TunerInputMode) {
        repository.switchInputMode(mode)
    }
}

/**
 * Use case for starting the tuner.
 */
class StartTunerUseCase(
    private val repository: TunerRepository
) {
    /**
     * Start listening for pitch data
     */
    suspend operator fun invoke() {
        repository.startListening()
    }
}

/**
 * Use case for stopping the tuner.
 */
class StopTunerUseCase(
    private val repository: TunerRepository
) {
    /**
     * Stop listening for pitch data
     */
    suspend operator fun invoke() {
        repository.stopListening()
    }
}
