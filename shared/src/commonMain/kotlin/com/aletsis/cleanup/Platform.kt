package com.aletsis.cleanup

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform