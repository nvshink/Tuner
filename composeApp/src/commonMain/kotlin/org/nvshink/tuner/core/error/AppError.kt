package org.nvshink.tuner.core.error

/**
 * Base class for application errors.
 * Provides a unified way to handle errors across the app.
 */
sealed class AppError(
    val message: String,
    val cause: Throwable? = null
) {
    
    /**
     * Error related to audio recording (microphone)
     */
    data class AudioError(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError(message, cause)
    
    /**
     * Error related to Bluetooth connectivity
     */
    data class BluetoothError(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError(message, cause)
    
    /**
     * Error related to permissions
     */
    data class PermissionError(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError(message, cause)
    
    /**
     * Error related to pitch detection algorithm
     */
    data class PitchDetectionError(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError(message, cause)
    
    /**
     * Unknown/unexpected error
     */
    data class UnknownError(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError(message, cause)
}

/**
 * Interface for error mapping.
 * Converts exceptions to AppError types.
 */
interface ErrorMapper {
    fun map(exception: Throwable): AppError
}

/**
 * Default implementation of ErrorMapper
 */
class DefaultErrorMapper : ErrorMapper {
    override fun map(exception: Throwable): AppError {
        return when (exception) {
            is AppError -> exception
            else -> AppError.UnknownError(
                message = exception.message ?: "Unknown error occurred",
                cause = exception
            )
        }
    }
}
