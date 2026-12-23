/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.showcase

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import io.github.muhamadsyafii.lytorbit.compose.LytorbitRotationState
import io.github.muhamadsyafii.lytorbit.utils.GesturePhysicsUtils
import io.github.muhamadsyafii.lytorbit.utils.TurntableState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Demonstrates driving a hoisted viewer state with a custom drag distance. At 1× the viewer handles input. */
@Composable
internal fun AdjustedDrag(
    rotation: LytorbitRotationState, gain: Double, modifier: Modifier, onAdjusting: (Boolean) -> Unit,
) {
    var width by remember { mutableIntStateOf(1) }
    var coast by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val notify by rememberUpdatedState(onAdjusting)
    val drag = rememberDraggableState { delta ->
        val next = GesturePhysicsUtils.drag(TurntableState(rotation.degrees), delta.toDouble(), width / gain)
        rotation.rotateTo(next.angle)
    }
    DisposableEffect(rotation, gain) {
        onDispose {
            coast?.cancel()
            notify(false)
        }
    }
    Box(modifier.onSizeChanged { width = it.width.coerceAtLeast(1) }.draggable(
        state = drag, orientation = Orientation.Horizontal,
        onDragStarted = {
            coast?.cancel()
            notify(true)
        },
        onDragStopped = { velocity ->
            coast = scope.launch {
                var motion = GesturePhysicsUtils.fling(TurntableState(rotation.degrees), velocity.toDouble(), width / gain)
                var previous = withFrameNanos { it }
                while (abs(motion.velocity) > 3.0) {
                    val now = withFrameNanos { it }
                    motion = GesturePhysicsUtils.advanceFling(motion, ((now - previous) / 1e9).coerceIn(0.0, 0.1))
                    rotation.rotateTo(motion.angle)
                    previous = now
                }
                notify(false)
            }
        },
    ))
}
