package org.nvshink.tuner.core.architecture

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Base ViewModel class for MVVM architecture.
 * Provides state management and handles UI intents.
 *
 * @param S The UI State type
 * @param I The Intent/Event type
 * @param E The Effect/Side-effect type (optional)
 */
abstract class BaseViewModel<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S,
    protected val scope: CoroutineScope
) {
    
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()
    
    private val _effect = MutableStateFlow<E?>(null)
    val effect: StateFlow<E?> = _effect.asStateFlow()
    
    /**
     * Current state value
     */
    protected val currentState: S
        get() = _state.value
    
    /**
     * Process incoming intents from UI
     */
    abstract fun processIntent(intent: I)
    
    /**
     * Update the UI state
     */
    protected fun updateState(reducer: S.() -> S) {
        _state.value = currentState.reducer()
    }
    
    /**
     * Send a one-time side effect to UI
     */
    protected fun sendEffect(effect: E) {
        _effect.value = effect
    }
    
    /**
     * Clear the current effect after it's been handled
     */
    protected fun clearEffect() {
        _effect.value = null
    }
    
    /**
     * Launch a coroutine in the ViewModel scope
     */
    protected fun launch(block: suspend CoroutineScope.() -> Unit) {
        scope.launch(block = block)
    }
}
