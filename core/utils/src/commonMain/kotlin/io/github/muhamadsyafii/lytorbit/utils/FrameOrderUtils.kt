/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.utils

import kotlin.math.abs
import kotlin.math.min

public object FrameOrderUtils {
    public fun wrap(index: Long, count: Int): Int {
        require(count > 0)
        return index.mod(count.toLong()).toInt()
    }

    public fun circularDistance(first: Int, second: Int, count: Int): Int {
        require(first in 0 until count && second in 0 until count)
        val difference = abs(first - second)
        return min(difference, count - difference)
    }

    /** Prefer the lower index on a tie, including across the wraparound seam. */
    public fun nearest(requested: Int, available: Collection<Int>, count: Int): Int? {
        require(requested in 0 until count)
        return available.minWithOrNull(compareBy<Int> { circularDistance(it, requested, count) }.thenBy { it })
    }

    /** Retain global angular coverage, then refine the bounded window around the requested index. */
    public fun preloadOrder(requested: Int, count: Int, radius: Int): List<Int> {
        require(requested in 0 until count && radius >= 0)
        val indices = linkedSetOf(requested)
        for (quarter in 0..3) indices.add((quarter * count.toLong() / 4).toInt())
        for (offset in 1..min(radius, count / 2)) {
            indices.add(wrap(requested.toLong() + offset, count))
            indices.add(wrap(requested.toLong() - offset, count))
        }
        return indices.toList()
    }
}
