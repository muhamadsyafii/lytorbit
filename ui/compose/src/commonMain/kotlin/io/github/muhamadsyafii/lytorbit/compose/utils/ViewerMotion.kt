/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose.utils

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.muhamadsyafii.lytorbit.compose.LytorbitRotationState
import io.github.muhamadsyafii.lytorbit.utils.GesturePhysicsUtils
import io.github.muhamadsyafii.lytorbit.utils.TurntableState
import kotlin.math.abs

@Composable
internal fun Modifier.orbitMotion(
    state: LytorbitRotationState,
    count: Int,
    autoSpeed: Double = 0.0,
    snap: Boolean = false,
): Modifier {
    var width by remember { mutableIntStateOf(1) }
    DisposableEffect(state) {
        onDispose {
            state.dragging = false
            state.velocity = 0.0
        }
    }
    val direction = if (snap) -1.0 else 1.0
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    val drag = rememberDraggableState { delta ->
        state.degrees = GesturePhysicsUtils.drag(TurntableState(state.degrees), direction * delta, width.toDouble()).angle
    }
    LaunchedEffect(state, state.revision, state.dragging, autoSpeed, lifecycle, count, snap) {
        if (state.dragging || !lifecycle.isAtLeast(Lifecycle.State.STARTED)) return@LaunchedEffect
        var motion = TurntableState(state.degrees, state.velocity)
        var last = withFrameNanos { it }
        suspend fun tick(): Double {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9).coerceIn(0.0, 0.1)
            last = now
            return dt
        }
        while (abs(motion.velocity) > 3.0) {
            motion = GesturePhysicsUtils.advanceFling(motion, tick())
            state.degrees = motion.angle
            state.velocity = motion.velocity
        }
        state.velocity = 0.0
        if (snap) {
            val target = GesturePhysicsUtils.frameIndex(motion.angle, count) * (360.0 / count)
            while (motion.angle != target || motion.velocity != 0.0) {
                motion = GesturePhysicsUtils.advanceSpring(motion, target, tick())
                state.degrees = motion.angle
            }
        } else if (autoSpeed != 0.0) {
            while (true) state.degrees = GesturePhysicsUtils.wrapDegrees(state.degrees + autoSpeed * tick())
        }
    }
    return onSizeChanged { width = it.width.coerceAtLeast(1) }
        .draggable(drag, Orientation.Horizontal, onDragStarted = {
            state.dragging = true
            state.velocity = 0.0
        }, onDragStopped = { velocity ->
            state.velocity = GesturePhysicsUtils.fling(
                TurntableState(state.degrees), direction * velocity, width.toDouble(),
            ).velocity
            state.dragging = false
        }).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(
                GesturePhysicsUtils.frameIndex(state.degrees, count).toFloat(), 0f..(count - 1).toFloat(),
            )
            setProgress {
                state.rotateTo(it.coerceIn(0f, (count - 1).toFloat()) * (360.0 / count))
                true
            }
        }
}
