/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose.utils

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

@Composable
internal expect fun rememberDeviceTilt(): Flow<Offset>

internal fun Flow<Offset>.relativeTilt(): Flow<Offset> = flow {
    var neutral: Offset? = null
    collect { sample ->
        val origin = neutral ?: sample.also { neutral = it }
        emit(sample - origin)
    }
}

@Composable
internal fun Modifier.parallaxTilt(): Modifier {
    val sensor by rememberDeviceTilt().collectAsStateWithLifecycle(initialValue = Offset.Zero)
    var drag by remember { mutableStateOf(Offset.Zero) }
    return pointerInput(Unit) {
        detectDragGestures(onDragEnd = { drag = Offset.Zero }, onDragCancel = { drag = Offset.Zero }) { change, delta ->
            change.consume()
            drag = Offset(
                (drag.x + 2 * delta.x / size.width.coerceAtLeast(1)).coerceIn(-1f, 1f),
                (drag.y + 2 * delta.y / size.height.coerceAtLeast(1)).coerceIn(-1f, 1f),
            )
        }
    }.graphicsLayer {
        rotationY = (drag.x + sensor.x).coerceIn(-1f, 1f) * 14
        rotationX = -(drag.y + sensor.y).coerceIn(-1f, 1f) * 14
        cameraDistance = 2f * maxOf(1f, size.width, size.height)
    }
}
