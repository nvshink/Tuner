package org.nvshink.tuner

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform