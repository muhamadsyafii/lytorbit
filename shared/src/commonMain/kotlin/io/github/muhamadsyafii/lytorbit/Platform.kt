package io.github.muhamadsyafii.lytorbit

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
