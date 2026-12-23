/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.core

import io.github.muhamadsyafii.lytorbit.domain.DecodedFrame
import io.github.muhamadsyafii.lytorbit.domain.FrameRequest
import io.github.muhamadsyafii.lytorbit.domain.ImageSource
import io.github.muhamadsyafii.lytorbit.domain.LytorbitImageLoader
import io.github.muhamadsyafii.lytorbit.domain.PixelSize
import io.github.muhamadsyafii.lytorbit.domain.ProductMediaSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FrameEngineTest {
    private val viewport = PixelSize(100, 80)
    private fun media(count: Int) = ProductMediaSource.LocalFiles(List(count) { it.toString() })
    private val FrameRequest.index: Int get() = (frame.source as ImageSource.LocalFile).path.toInt()

    @Test fun loadsFirstFrameAndKeyAnglesBeforeRefiningWithinTheWindow() = runTest {
        val started = mutableListOf<Int>()
        var active = 0
        var peak = 0
        val loader = LytorbitImageLoader<Int> { request ->
            started += request.index
            peak = maxOf(peak, ++active)
            delay(10)
            active--
            assertEquals(viewport, request.viewport)
            DecodedFrame(request.index, 4)
        }
        val engine = FrameEngine(loader, StandardTestDispatcher(testScheduler), FrameEngineConfig(windowRadius = 2))
        val states = engine.frames(media(36), viewport).toList()
        assertEquals(listOf(0, 9, 18, 27), started.take(4))
        assertEquals(setOf(0, 9, 18, 27, 1, 35, 2, 34), started.toSet())
        assertEquals(3, peak)
        assertEquals(FrameState.Available(0, 0, 0), states.last())
    }

    @Test fun failedFramesFallBackAcrossSeamAndOversizedResultsAreDiscarded() = runTest {
        val loader = LytorbitImageLoader<Int> { request ->
            when (request.index) {
                0 -> DecodedFrame(0, request.maxDecodedBytes + 1)
                2, 7 -> DecodedFrame(request.index, 4)
                else -> error("Unreadable frame")
            }
        }
        val engine = FrameEngine(loader, StandardTestDispatcher(testScheduler), FrameEngineConfig(cacheBytes = 4))
        assertEquals(FrameState.Available(0, 7, 7), engine.frames(media(8), viewport).toList().last())
        assertEquals(FrameState.Unavailable(0), engine.frames(media(1), viewport).toList().last())
    }

    @Test fun aLoaderTimeoutDoesNotCancelTheSession() = runTest {
        val engine = FrameEngine(LytorbitImageLoader { request ->
            if (request.index == 0) withTimeout(5) { awaitCancellation() }
            DecodedFrame(request.index, 4)
        }, StandardTestDispatcher(testScheduler))
        assertEquals(FrameState.Available(0, 1, 1), engine.frames(media(2), viewport).toList().last())
    }

    @Test fun aSingleSlotCacheSkipsSpeculativeDecodesAfterAnExactHit() = runTest {
        val started = mutableListOf<Int>()
        val engine = FrameEngine(LytorbitImageLoader { request ->
            started += request.index
            DecodedFrame(request.index, 4)
        }, StandardTestDispatcher(testScheduler), FrameEngineConfig(maxCachedFrames = 1))
        assertEquals(FrameState.Available(0, 0, 0), engine.frames(media(36), viewport).toList().last())
        assertEquals(listOf(0), started)
    }

    @Test fun seekingCancelsObsoleteWorkAndReusesPreviouslyDecodedFrames() = runTest {
        val requested = MutableStateFlow(0)
        val started = mutableListOf<Int>()
        val cancelled = mutableListOf<Int>()
        val engine = FrameEngine(LytorbitImageLoader { request ->
            started += request.index
            if (request.index !in listOf(0, 5)) {
                try { awaitCancellation() } finally { cancelled += request.index }
            }
            DecodedFrame(request.index, 4)
        }, StandardTestDispatcher(testScheduler))
        val states = mutableListOf<FrameState<Int>>()
        val job = launch { engine.frames(media(36), viewport, requested).toList(states) }
        runCurrent()
        assertEquals(FrameState.Available(0, 0, 0), states.last())
        requested.value = 5
        runCurrent()
        assertEquals(FrameState.Available(5, 5, 5), states.last())
        assertTrue(cancelled.containsAll(listOf(9, 18, 27)))
        requested.value = 0
        runCurrent()
        assertEquals(FrameState.Available(0, 0, 0), states.last())
        assertEquals(1, started.count { it == 0 })
        job.cancelAndJoin()
    }

    @Test fun lifecycleCancellationReleasesAllPermitsSharedByCollectors() = runTest {
        var active = 0
        var finished = 0
        val engine = FrameEngine(LytorbitImageLoader<Int> {
            active++
            try { awaitCancellation() } finally { active--; finished++ }
        }, StandardTestDispatcher(testScheduler), FrameEngineConfig(parallelism = 2))
        val collectors = List(3) { launch { engine.frames(media(36), viewport).collect {} } }
        runCurrent()
        assertEquals(2, active)
        collectors.first().cancelAndJoin()
        runCurrent()
        assertEquals(2, active)
        collectors.drop(1).forEach { it.cancelAndJoin() }
        assertEquals(0, active)
        assertEquals(3, finished)
    }
}
