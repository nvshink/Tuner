package org.nvshink.tuner.features.advice.domain.usecase

import org.nvshink.tuner.features.advice.domain.entity.AdviceSeverity
import org.nvshink.tuner.features.advice.domain.entity.ProblemType
import org.nvshink.tuner.features.advice.domain.entity.TuningAdvice
import org.nvshink.tuner.core.util.Constants

/**
 * Use case for analyzing tuning quality and generating advice.
 */
class AnalyzeTuningQualityUseCase {
    
    /**
     * Analyze current pitch and generate appropriate advice
     * @param cents Deviation from target note in cents
     * @return TuningAdvice with recommendations
     */
    operator fun invoke(cents: Int): TuningAdvice {
        return when {
            // No sound detected (cents would be 0 or invalid)
            cents == 0 -> createNoSignalAdvice()
            
            // In tune - within threshold
            kotlin.math.abs(cents) <= Constants.IN_TUNE_THRESHOLD -> 
                createInTuneAdvice(cents)
            
            // Too flat (pitch too low)
            cents < -Constants.IN_TUNE_THRESHOLD -> 
                createTooFlatAdvice(cents)
            
            // Too sharp (pitch too high)
            cents > Constants.IN_TUNE_THRESHOLD -> 
                createTooSharpAdvice(cents)
            
            else -> createNoSignalAdvice()
        }
    }
    
    private fun createInTuneAdvice(cents: Int): TuningAdvice {
        return TuningAdvice(
            problemType = ProblemType.IN_TUNE,
            severity = AdviceSeverity.PERFECT,
            message = "Perfect! The note is in tune.",
            action = "Keep it steady",
            centsOff = cents
        )
    }
    
    private fun createTooFlatAdvice(cents: Int): TuningAdvice {
        val severity = when {
            kotlin.math.abs(cents) <= Constants.WARNING_THRESHOLD -> AdviceSeverity.INFO
            kotlin.math.abs(cents) <= 30 -> AdviceSeverity.WARNING
            else -> AdviceSeverity.CRITICAL
        }
        
        val message = when {
            kotlin.math.abs(cents) <= 10 -> "Slightly flat. Turn the tuning peg clockwise to tighten."
            kotlin.math.abs(cents) <= 20 -> "Noticeably flat. Tighten the string a bit more."
            kotlin.math.abs(cents) <= 30 -> "Very flat. The string needs significant tightening."
            else -> "Extremely flat! Loosen the string tension and tune up carefully."
        }
        
        return TuningAdvice(
            problemType = ProblemType.TOO_FLAT,
            severity = severity,
            message = message,
            action = "Tighten",
            centsOff = cents
        )
    }
    
    private fun createTooSharpAdvice(cents: Int): TuningAdvice {
        val severity = when {
            kotlin.math.abs(cents) <= Constants.WARNING_THRESHOLD -> AdviceSeverity.INFO
            kotlin.math.abs(cents) <= 30 -> AdviceSeverity.WARNING
            else -> AdviceSeverity.CRITICAL
        }
        
        val message = when {
            kotlin.math.abs(cents) <= 10 -> "Slightly sharp. Turn the tuning peg counter-clockwise to loosen."
            kotlin.math.abs(cents) <= 20 -> "Noticeably sharp. Loosen the string a bit."
            kotlin.math.abs(cents) <= 30 -> "Very sharp. The string needs significant loosening."
            else -> "Extremely sharp! Loosen the string carefully."
        }
        
        return TuningAdvice(
            problemType = ProblemType.TOO_SHARP,
            severity = severity,
            message = message,
            action = "Loosen",
            centsOff = cents
        )
    }
    
    private fun createNoSignalAdvice(): TuningAdvice {
        return TuningAdvice(
            problemType = ProblemType.NO_SIGNAL,
            severity = AdviceSeverity.INFO,
            message = "No sound detected. Play a note on your instrument.",
            action = "Play",
            centsOff = 0
        )
    }
}
