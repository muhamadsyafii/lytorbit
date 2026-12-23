/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.core

import io.github.muhamadsyafii.lytorbit.domain.DecodedFrame

/** Owned by one collection. Reads move an entry to the most recently used end. */
internal class FrameCache<T : Any>(private val capacityBytes: Long, private val maxEntries: Int) {
    private val entries = linkedMapOf<Int, DecodedFrame<T>>()
    val indices: Set<Int> get() = entries.keys
    var byteSize: Long = 0
        private set

    init { require(capacityBytes > 0 && maxEntries > 0) }

    operator fun get(index: Int): DecodedFrame<T>? {
        val frame = entries.remove(index) ?: return null
        entries[index] = frame
        return frame
    }

    fun put(index: Int, frame: DecodedFrame<T>, protectedIndex: Int? = null): Boolean {
        val pinned = protectedIndex?.takeIf { it != index && it in entries }
        val pinnedSize = pinned?.let { entries.getValue(it).byteSize } ?: 0
        if (frame.byteSize > capacityBytes - pinnedSize || (pinned != null && maxEntries == 1)) return false

        entries.remove(index)?.let { byteSize -= it.byteSize }
        val iterator = entries.iterator()
        while (entries.size >= maxEntries || byteSize > capacityBytes - frame.byteSize) {
            val victim = iterator.next()
            if (victim.key == pinned) continue
            byteSize -= victim.value.byteSize
            iterator.remove()
        }
        entries[index] = frame
        byteSize += frame.byteSize
        return true
    }
}
