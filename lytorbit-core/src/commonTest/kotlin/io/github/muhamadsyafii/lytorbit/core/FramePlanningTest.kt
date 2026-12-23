/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.core

import io.github.muhamadsyafii.lytorbit.domain.FrameRequest
import io.github.muhamadsyafii.lytorbit.domain.ImageSource
import io.github.muhamadsyafii.lytorbit.domain.PixelSize
import io.github.muhamadsyafii.lytorbit.domain.ProductMediaSource
import io.github.muhamadsyafii.lytorbit.domain.SpriteCell
import io.github.muhamadsyafii.lytorbit.utils.FrameOrderUtils
import io.github.muhamadsyafii.lytorbit.utils.MemoryGuardUtils
import io.github.muhamadsyafii.lytorbit.utils.PixelRect
import io.github.muhamadsyafii.lytorbit.utils.SpriteSheetUtils
import io.github.muhamadsyafii.lytorbit.utils.planDecode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

class FramePlanningTest {
    @Test fun windowIncludesKeyAnglesAndBothNeighborsAcrossTheSeam() {
        assertEquals(listOf(0, 9, 18, 27, 1, 35, 2, 34), FrameOrderUtils.preloadOrder(0, 36, 2))
        for (count in 1..40) {
            val order = FrameOrderUtils.preloadOrder(count - 1, count, 40)
            assertEquals(count - 1, order.first())
            assertEquals(count, order.size)
            assertEquals((0 until count).toSet(), order.toSet())
        }
        assertEquals(8, FrameOrderUtils.preloadOrder(0, Int.MAX_VALUE, 2).size)
    }

    @Test fun nearestUsesCircularDistanceAndDeterministicTies() {
        assertEquals(35, FrameOrderUtils.nearest(0, listOf(9, 35), 36))
        assertEquals(1, FrameOrderUtils.nearest(0, listOf(35, 1), 36))
        assertNull(FrameOrderUtils.nearest(3, emptyList(), 4))
    }

    @Test fun sourceVariantsResolveWithoutReadingFilesOrCopyingImageBuffers() {
        val paths = mutableListOf("/offline/a", "/offline/b")
        val local = ProductMediaSource.LocalFiles(paths)
        paths.clear()
        assertEquals(ImageSource.LocalFile("/offline/b"), local.frameAt(1).source)
        val url = "https://cdn.example/shoe"
        assertEquals(ImageSource.Url(url), ProductMediaSource.ImageUrls(listOf(url)).frameAt(0).source)
        assertEquals(ImageSource.Resource("shoe"), ProductMediaSource.DrawableResource("shoe").frameAt(0).source)
        val bytes = byteArrayOf(42)
        assertSame(bytes, (ProductMediaSource.RawBytes(bytes).frameAt(0).source as ImageSource.Bytes).value)
        assertFailsWith<IllegalArgumentException> { ProductMediaSource.ImageUrls(emptyList()) }
    }

    @Test fun spriteGridUsesAllPixelsAndSupportsPartialLastRow() {
        for (source in listOf(ImageSource.LocalFile("shoe.png"), ImageSource.Url("https://cdn.example/sheet"))) {
            val sheet = ProductMediaSource.SpriteSheet(source, rows = 2, cols = 3, totalFrames = 5)
            val cell = sheet.frameAt(4)
            assertEquals(source, cell.source)
            assertEquals(SpriteCell(1, 1, 2, 3), cell.cell)
            assertEquals(PixelRect(3, 2, 6, 5), SpriteSheetUtils.bounds(cell.cell!!, PixelSize(10, 5)))
            assertEquals(10, SpriteSheetUtils.bounds(SpriteCell(0, 2, 2, 3), PixelSize(10, 5)).right)
            assertFailsWith<IllegalArgumentException> { sheet.frameAt(5) }
            assertFailsWith<IllegalArgumentException> { ProductMediaSource.SpriteSheet(source, 2, 3, 7) }
        }
    }

    @Test fun loaderCanPlanRegionDecodeBeforeAllocatingTheSheet() {
        val sheet = ProductMediaSource.SpriteSheet(ImageSource.Resource("atlas"), 4, 8)
        val request = FrameRequest(sheet.frameAt(31), PixelSize(50, 50), 10_000)
        val plan = request.planDecode(PixelSize(1600, 800))
        assertEquals(PixelRect(1400, 600, 1600, 800), plan.region)
        assertEquals(4, plan.sampleSize)
    }

    @Test fun downsamplingHonorsViewportAndDecodedByteLimitIncludingOddEdges() {
        val src = PixelSize(4000, 2000)
        assertEquals(4, MemoryGuardUtils.sampleSize(src, PixelSize(800, 400), 8_000_000))
        assertEquals(8, MemoryGuardUtils.sampleSize(src, src, 500_000))
        assertEquals(2, MemoryGuardUtils.sampleSize(PixelSize(3, 3), PixelSize(3, 3), 16))
        assertEquals(1, MemoryGuardUtils.sampleSize(PixelSize(1, 1), src, 4))
        assertFailsWith<IllegalArgumentException> { MemoryGuardUtils.sampleSize(src, src, 3) }
    }
}
