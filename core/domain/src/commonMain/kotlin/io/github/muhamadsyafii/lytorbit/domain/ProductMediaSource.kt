/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.domain

/** A reference resolved by the client's loader. Resource keys belong to the application's bundle. */
public sealed interface ImageSource {
    public data class Url(public val value: String) : ImageSource {
        init { require(value.isNotBlank()) }
    }

    public data class LocalFile(public val path: String) : ImageSource {
        init { require(path.isNotBlank()) }
    }

    public data class Resource(public val key: String) : ImageSource {
        init { require(key.isNotBlank()) }
    }

    /** Borrowed encoded data. Keep the array unchanged while the media is in use. */
    public class Bytes(public val value: ByteArray) : ImageSource {
        init { require(value.isNotEmpty()) }
    }
}

/** Cell coordinates in the original sheet, before viewport downsampling. */
public data class SpriteCell(
    public val row: Int,
    public val column: Int,
    public val rows: Int,
    public val cols: Int,
) {
    init { require(row in 0 until rows && column in 0 until cols) }
}

public data class MediaFrame(public val source: ImageSource, public val cell: SpriteCell? = null)

public sealed interface ProductMediaSource {
    public val frameCount: Int
    public fun frameAt(index: Int): MediaFrame

    public sealed class Sequence protected constructor(private val sources: List<ImageSource>) : ProductMediaSource {
        init { require(sources.isNotEmpty()) }
        final override val frameCount: Int get() = sources.size
        final override fun frameAt(index: Int): MediaFrame = MediaFrame(sources[index])
    }

    public class ImageUrls(urls: List<String>) : Sequence(urls.map(ImageSource::Url))
    public class LocalFiles(paths: List<String>) : Sequence(paths.map(ImageSource::LocalFile))
    public class DrawableResource(keys: List<String>) : Sequence(keys.map(ImageSource::Resource)) {
        public constructor(key: String) : this(listOf(key))
    }
    public class RawBytes(frames: List<ByteArray>) : Sequence(frames.map(ImageSource::Bytes)) {
        public constructor(bytes: ByteArray) : this(listOf(bytes))
    }

    public class SpriteSheet(
        public val source: ImageSource,
        public val rows: Int,
        public val cols: Int,
        totalFrames: Int = (rows.toLong() * cols).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
    ) : ProductMediaSource {
        init { require(rows > 0 && cols > 0 && totalFrames.toLong() in 1..rows.toLong() * cols) }
        override val frameCount: Int = totalFrames

        override fun frameAt(index: Int): MediaFrame {
            require(index in 0 until frameCount)
            return MediaFrame(source, SpriteCell(index / cols, index % cols, rows, cols))
        }
    }
}
