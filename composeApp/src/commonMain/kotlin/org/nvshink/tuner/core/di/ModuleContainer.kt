package org.nvshink.tuner.core.di

import org.koin.core.module.Module

/**
 * Base interface for Koin modules in the app.
 * Provides a consistent way to define dependencies.
 */
interface AppModule {
    
    /**
     * The Koin module definition
     */
    val module: Module
}

/**
 * Container for all app modules.
 * Aggregates all Koin modules for easy access.
 */
object ModuleContainer {
    
    private val _modules = mutableListOf<AppModule>()
    
    val modules: List<AppModule>
        get() = _modules.toList()
    
    /**
     * Register a new module
     */
    fun register(module: AppModule) {
        _modules.add(module)
    }
    
    /**
     * Get all Koin modules
     */
    fun getKoinModules(): List<Module> {
        return modules.map { it.module }
    }
}

/**
 * DSL function to register modules
 */
fun registerModules(vararg modules: AppModule) {
    modules.forEach { ModuleContainer.register(it) }
}
