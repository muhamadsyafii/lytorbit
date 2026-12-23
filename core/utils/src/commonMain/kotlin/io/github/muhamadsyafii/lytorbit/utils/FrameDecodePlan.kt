/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.utils

import io.github.muhamadsyafii.lytorbit.domain.FrameRequest
import io.github.muhamadsyafii.lytorbit.domain.PixelSize

/** Region in the encoded image and power-of-two sample to apply when decoding that region. */
public data class FrameDecodePlan(public val region: PixelRect, public val sampleSize: Int)

/** Call after probing image dimensions, before allocating a bitmap or decoding a sprite cell. */
public fun FrameRequest.planDecode(encodedSize: PixelSize, bytesPerPixel: Int = 4): FrameDecodePlan {
    val region = frame.cell?.let { SpriteSheetUtils.bounds(it, encodedSize) }
        ?: PixelRect(0, 0, encodedSize.width, encodedSize.height)
    val regionSize = PixelSize(region.right - region.left, region.bottom - region.top)
    return FrameDecodePlan(region, MemoryGuardUtils.sampleSize(regionSize, viewport, maxDecodedBytes, bytesPerPixel))
}
