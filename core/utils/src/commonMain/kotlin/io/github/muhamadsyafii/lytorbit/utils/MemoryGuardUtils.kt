/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.utils

import io.github.muhamadsyafii.lytorbit.domain.PixelSize

public object MemoryGuardUtils {
    /**
     * Power-of-two decoder sample. Match the viewport before enforcing the stricter byte ceiling.
     * Dimensions refer to the decoded region (one cell when region decoding a sprite sheet).
     */
    public fun sampleSize(source: PixelSize, viewport: PixelSize, maxBytes: Long, bytesPerPixel: Int = 4): Int {
        require(bytesPerPixel > 0 && maxBytes >= bytesPerPixel)
        var sample = 1
        val pixelBudget = maxBytes / bytesPerPixel
        while (true) {
            val width = (source.width - 1) / sample + 1
            val height = (source.height - 1) / sample + 1
            val overBudget = width.toLong() * height > pixelBudget
            val canHalve = source.width / sample / 2 >= viewport.width &&
                source.height / sample / 2 >= viewport.height
            if (!overBudget && !canHalve) return sample
            require(sample <= Int.MAX_VALUE / 2) { "Budget requires a sample beyond the decoder's Int range" }
            sample *= 2
        }
    }
}
