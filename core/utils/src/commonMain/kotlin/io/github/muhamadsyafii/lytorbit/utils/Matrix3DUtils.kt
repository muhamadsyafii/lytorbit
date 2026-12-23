/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.utils

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

public data class CarouselTransform(
    public val translationX: Double,
    public val depth: Double,
    public val scale: Double,
    public val rotationY: Double,
    public val alpha: Double,
)

/** Perspective projection of an item on a horizontal orbit. Focus may be fractional during drag. */
public object Matrix3DUtils {
    public fun carousel(
        index: Int, count: Int, focus: Double, radius: Double, cameraDistance: Double, rearAlpha: Double = 0.35,
    ): CarouselTransform {
        require(index in 0 until count && focus.isFinite())
        require(radius.isFinite() && radius >= 0 && cameraDistance.isFinite() && cameraDistance > 0)
        require(rearAlpha in 0.0..1.0)
        val angle = GesturePhysicsUtils.wrapDegrees((index - focus % count) / count * 360 + 180) - 180
        val radians = angle * (PI / 180)
        val facing = cos(radians)
        val depth = radius * (facing - 1)
        val scale = cameraDistance / (cameraDistance - depth)
        return CarouselTransform(radius * sin(radians) * scale, depth, scale, angle,
            rearAlpha + (1 - rearAlpha) * (1 + facing) / 2)
    }
}
