/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.muhamadsyafii.lytorbit.utils.GesturePhysicsUtils

/** Hoist independently for each viewer. The angle survives host recreation. */
@Stable
public class LytorbitRotationState(initialDegrees: Double = 0.0) {
    public var degrees: Double by mutableDoubleStateOf(GesturePhysicsUtils.wrapDegrees(initialDegrees))
        internal set
    internal var dragging by mutableStateOf(false)
    internal var revision by mutableIntStateOf(0)
    internal var velocity = 0.0

    public fun rotateTo(degrees: Double) {
        this.degrees = GesturePhysicsUtils.wrapDegrees(degrees)
        velocity = 0.0
        revision++
    }
}

@Composable
public fun rememberLytorbitRotationState(initialDegrees: Double = 0.0): LytorbitRotationState =
    rememberSaveable(saver = Saver(save = { it.degrees }, restore = { LytorbitRotationState(it) })) {
        LytorbitRotationState(initialDegrees)
    }
