/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.core

import io.github.muhamadsyafii.lytorbit.domain.DecodedFrame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FrameCacheTest {
    @Test fun readsRefreshRecencyAndReplacementAdjustsByteAccounting() {
        val cache = FrameCache<String>(12, 3)
        for (i in 0..2) cache.put(i, DecodedFrame("frame $i", 4))
        assertEquals("frame 0", cache[0]?.image)
        cache.put(3, DecodedFrame("frame 3", 5))
        assertEquals(setOf(0, 3), cache.indices)
        assertEquals(9L, cache.byteSize)
        cache.put(0, DecodedFrame("replacement", 1))
        assertEquals(6L, cache.byteSize)
        assertFalse(cache.put(0, DecodedFrame("oversized", 13)))
        assertEquals("replacement", cache[0]?.image)
    }

    @Test fun visibleFrameSurvivesSpeculativeLoadsAndCountLimit() {
        val cache = FrameCache<Int>(10, 2)
        cache.put(0, DecodedFrame(0, 6))
        cache.put(1, DecodedFrame(1, 2))
        assertTrue(cache.put(2, DecodedFrame(2, 1), protectedIndex = 0))
        assertEquals(setOf(0, 2), cache.indices)
        assertFalse(cache.put(3, DecodedFrame(3, 5), protectedIndex = 0))
        assertEquals(7L, cache.byteSize)
    }
}
