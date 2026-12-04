package org.example.mro

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform