/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.compose.asPainter
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.maxBitmapSize
import coil3.size.Precision
import coil3.size.Scale
import coil3.size.Size
import io.github.muhamadsyafii.lytorbit.compose.utils.SpritePainter
import io.github.muhamadsyafii.lytorbit.compose.utils.coilSize
import io.github.muhamadsyafii.lytorbit.domain.*
import io.github.muhamadsyafii.lytorbit.utils.SpriteSheetUtils

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal expect fun bundleModel(context: PlatformContext, key: String): Any

/**
 * Uses the host's shared Coil loader. Supply a resource resolver for your own bundle keys,
 * or pass a custom LytorbitImageLoader<Painter> to the viewer for authenticated sources.
 */
@Composable
public fun rememberCoilFrameLoader(
    resolveResource: (suspend (String) -> Any)? = null,
): LytorbitImageLoader<Painter> {
    val context = LocalPlatformContext.current
    return remember(context, resolveResource) {
        CoilFrameLoader(context, SingletonImageLoader.get(context), resolveResource)
    }
}

internal class CoilFrameLoader(
    private val context: PlatformContext,
    private val coil: ImageLoader,
    private val resolveResource: (suspend (String) -> Any)? = null,
) : LytorbitImageLoader<Painter> {
    private data class AtlasKey(val source: ImageSource, val size: PixelSize, val budget: Long)
    private data class Loaded(val painter: Painter, val pixels: PixelSize, val bytes: Long)
    private val atlasLock = Mutex()
    private var lastAtlas: Pair<AtlasKey, Loaded>? = null

    override suspend fun load(request: FrameRequest): DecodedFrame<Painter> {
        val size = request.coilSize()
        val source = request.frame.source
        val cell = request.frame.cell
        if (cell == null) {
            val loaded = decode(source, size, request.maxDecodedBytes)
            return DecodedFrame(loaded.painter, loaded.bytes)
        }
        // Coalesce concurrent cell requests, including raw bytes without a Coil cache key.
        val key = AtlasKey(source, size, request.maxDecodedBytes)
        val sheet = atlasLock.withLock {
            lastAtlas?.takeIf { it.first == key }?.second ?: decode(source, size, key.budget).also {
                lastAtlas = key to it
            }
        }
        val region = SpriteSheetUtils.bounds(cell, sheet.pixels)
        return DecodedFrame(SpritePainter(sheet.painter, sheet.pixels, region), sheet.bytes)
    }

    private suspend fun decode(source: ImageSource, size: PixelSize, budget: Long): Loaded {
        val model = when (source) {
            is ImageSource.Bytes -> source.value
            is ImageSource.Url -> source.value
            is ImageSource.LocalFile -> source.path
            is ImageSource.Resource -> resolveResource?.invoke(source.key) ?: bundleModel(context, source.key)
        }
        val result = coil.execute(
            ImageRequest.Builder(context)
                .data(model)
                .size(size.width, size.height)
                .maxBitmapSize(Size(size.width, size.height))
                .scale(Scale.FIT)
                .precision(Precision.EXACT)
                .build(),
        )
        val image = when (result) {
            is SuccessResult -> result.image
            is ErrorResult -> throw result.throwable
        }
        require(image.size in 1..budget)
        return Loaded(image.asPainter(context), PixelSize(image.width, image.height), image.size)
    }
}
