/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose

import coil3.PlatformContext

internal actual fun bundleModel(context: PlatformContext, key: String): Any {
    if (':' in key) return key
    val stream = Thread.currentThread().contextClassLoader.getResourceAsStream(key.removePrefix("/"))
    return requireNotNull(stream) { "Unknown classpath resource: $key" }.use { it.readBytes() }
}
