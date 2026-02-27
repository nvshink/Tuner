package org.nvshink.tuner.core.architecture

/**
 * Marker interface for UI State.
 * Represents the current state of the UI.
 */
interface UiState

/**
 * Marker interface for UI Intent.
 * Represents user actions or events that trigger state changes.
 */
interface UiIntent

/**
 * Marker interface for UI Effect.
 * Represents one-time side effects (navigation, toasts, etc.)
 */
interface UiEffect
