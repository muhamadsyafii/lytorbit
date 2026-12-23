/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.utils

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToLong

/** Clockwise angular position and speed, in degrees and degrees per second. */
public data class TurntableState(public val angle: Double = 0.0, public val velocity: Double = 0.0) {
    init { require(angle.isFinite() && velocity.isFinite()) }
}

public object GesturePhysicsUtils {
    public fun wrapDegrees(angle: Double): Double {
        require(angle.isFinite())
        val remainder = angle % 360.0
        return if (remainder < 0) remainder + 360.0 else remainder
    }

    public fun frameIndex(angle: Double, frameCount: Int): Int {
        require(frameCount > 0)
        return ((wrapDegrees(angle) / 360.0 * frameCount).roundToLong() % frameCount).toInt()
    }

    private fun toDegrees(pixels: Double, pixelsPerTurn: Double): Double {
        require(pixels.isFinite() && pixelsPerTurn.isFinite() && pixelsPerTurn > 0)
        return pixels / pixelsPerTurn * 360.0
    }

    public fun drag(state: TurntableState, deltaPixels: Double, pixelsPerTurn: Double): TurntableState =
        TurntableState(wrapDegrees(state.angle + toDegrees(deltaPixels, pixelsPerTurn)))

    public fun fling(state: TurntableState, pixelsPerSecond: Double, pixelsPerTurn: Double): TurntableState =
        state.copy(velocity = toDegrees(pixelsPerSecond, pixelsPerTurn))

    /** Exact integration of exponential drag for the elapsed number of seconds. */
    public fun advanceFling(state: TurntableState, seconds: Double, friction: Double = 5.0): TurntableState {
        require(seconds.isFinite() && seconds >= 0 && friction.isFinite() && friction > 0)
        val decay = exp(-friction * seconds)
        val travel = state.velocity * (-kotlin.math.expm1(-friction * seconds) / friction)
        return TurntableState(wrapDegrees(state.angle + travel), state.velocity * decay)
    }

    /** Critically damped spring to the nearest equivalent target angle across the 360° seam. */
    public fun advanceSpring(
        state: TurntableState, target: Double, seconds: Double, frequency: Double = 14.0,
    ): TurntableState {
        require(seconds.isFinite() && seconds >= 0 && frequency.isFinite() && frequency > 0)
        val destination = wrapDegrees(target)
        val offset = wrapDegrees(state.angle - destination + 180.0) - 180.0
        val decay = exp(-frequency * seconds)
        if (decay == 0.0) return TurntableState(destination)
        val slope = state.velocity + frequency * offset
        val displacement = (offset + slope * seconds) * decay
        val velocity = (state.velocity - frequency * slope * seconds) * decay
        if (abs(displacement) < 0.0001 && abs(velocity) < 0.0001) return TurntableState(destination)
        return TurntableState(wrapDegrees(destination + displacement), velocity)
    }
}
