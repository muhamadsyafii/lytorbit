/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.core

import io.github.muhamadsyafii.lytorbit.utils.GesturePhysicsUtils
import io.github.muhamadsyafii.lytorbit.utils.Matrix3DUtils
import io.github.muhamadsyafii.lytorbit.utils.TurntableState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GeometryTest {
    @Test fun rotationWrapsAndRoundsToTheClosestFrame() {
        val dragged = GesturePhysicsUtils.drag(TurntableState(), -10.0, 360.0)
        assertEquals(350.0, dragged.angle)
        assertEquals(35, GesturePhysicsUtils.frameIndex(dragged.angle, 36))
        assertEquals(0, GesturePhysicsUtils.frameIndex(719.0, 36))
        assertEquals(1, GesturePhysicsUtils.frameIndex(5.0, 36))
        assertEquals(0, GesturePhysicsUtils.frameIndex(-120.0, 1))
        assertFailsWith<IllegalArgumentException> { GesturePhysicsUtils.frameIndex(0.0, 0) }
    }

    @Test fun exponentialFlingIsIndependentOfTickRate() {
        val initial = GesturePhysicsUtils.fling(TurntableState(350.0), 180.0, 360.0)
        val oneTick = GesturePhysicsUtils.advanceFling(initial, 0.2)
        val twoTicks = GesturePhysicsUtils.advanceFling(GesturePhysicsUtils.advanceFling(initial, 0.1), 0.1)
        assertEquals(oneTick.angle, twoTicks.angle, 1e-9)
        assertEquals(oneTick.velocity, twoTicks.velocity, 1e-9)
        assertTrue(oneTick.velocity in 0.0..179.0)
    }

    @Test fun springCrossesTheSeamOnTheShortArcAndSettles() {
        val start = TurntableState(355.0)
        val tick = GesturePhysicsUtils.advanceSpring(start, 5.0, 0.05)
        assertTrue(tick.angle > start.angle)
        assertTrue(tick.velocity > 0.0)
        assertEquals(TurntableState(5.0), GesturePhysicsUtils.advanceSpring(tick, 5.0, 4.0))
    }

    @Test fun carouselProjectsSymmetricallyAndWrapsFocus() {
        fun at(index: Int, focus: Double = 0.0) = Matrix3DUtils.carousel(index, 4, focus, 100.0, 200.0)
        assertEquals(1.0, at(0).scale)
        assertEquals(1.0, at(0).alpha)
        assertEquals(0.0, at(0).depth)
        assertEquals(-200.0, at(2).depth)
        assertEquals(0.5, at(2).scale)
        assertEquals(0.35, at(2).alpha)
        assertEquals(90.0, at(1).rotationY)
        assertEquals(-at(3).translationX, at(1).translationX, 1e-9)
        assertEquals(at(0, -0.5), at(0, 3.5))
    }
}
