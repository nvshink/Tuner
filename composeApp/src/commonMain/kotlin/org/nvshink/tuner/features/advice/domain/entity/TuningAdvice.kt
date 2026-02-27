package org.nvshink.tuner.features.advice.domain.entity

/**
 * Types of tuning problems
 */
enum class ProblemType {
    /**
     * Pitch is too low (string is loose)
     */
    TOO_FLAT,
    
    /**
     * Pitch is too high (string is tight)
     */
    TOO_SHARP,
    
    /**
     * Pitch is in tune
     */
    IN_TUNE,
    
    /**
     * No sound detected
     */
    NO_SIGNAL
}

/**
 * Severity level of the advice
 */
enum class AdviceSeverity {
    /**
     * Everything is fine
     */
    PERFECT,
    
    /**
     * Minor adjustment needed
     */
    INFO,
    
    /**
     * Warning - adjustment needed soon
     */
    WARNING,
    
    /**
     * Critical - immediate adjustment required
     */
    CRITICAL
}

/**
 * Tuning advice entity
 */
data class TuningAdvice(
    /**
     * The problem type
     */
    val problemType: ProblemType,
    
    /**
     * Severity level
     */
    val severity: AdviceSeverity,
    
    /**
     * User-friendly message
     */
    val message: String,
    
    /**
     * Action to take (e.g., "Tighten", "Loosen")
     */
    val action: String,
    
    /**
     * How many cents off
     */
    val centsOff: Int
)
