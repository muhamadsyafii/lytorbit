/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.domain

public data class PixelSize(public val width: Int, public val height: Int) {
    init { require(width > 0 && height > 0) }
}

public data class FrameRequest(
    public val frame: MediaFrame,
    public val viewport: PixelSize,
    public val maxDecodedBytes: Long,
) {
    init { require(maxDecodedBytes > 0) }
}

/** byteSize is the decoded allocation retained by this image, including shared backing storage. */
public class DecodedFrame<T : Any>(public val image: T, public val byteSize: Long) {
    init { require(byteSize > 0) }
}

/**
 * Called on the engine's injected decode dispatcher. Implementations should cooperate with
 * cancellation, crop the requested cell and honor the byte limit before allocating pixels.
 * Throw an exception for an unreadable frame. Source transport and decoding belong to the adapter.
 */
public fun interface LytorbitImageLoader<T : Any> {
    public suspend fun load(request: FrameRequest): DecodedFrame<T>
}
