/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.muhamadsyafii.lytorbit.compose.utils.orbitMotion
import io.github.muhamadsyafii.lytorbit.compose.utils.parallaxTilt
import io.github.muhamadsyafii.lytorbit.core.FrameEngine
import io.github.muhamadsyafii.lytorbit.core.FrameEngineConfig
import io.github.muhamadsyafii.lytorbit.core.FrameState
import io.github.muhamadsyafii.lytorbit.domain.LytorbitImageLoader
import io.github.muhamadsyafii.lytorbit.domain.PixelSize
import io.github.muhamadsyafii.lytorbit.domain.ProductMediaSource
import io.github.muhamadsyafii.lytorbit.utils.GesturePhysicsUtils
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*

@Composable
public fun rememberLytorbitFrameEngine(
    loader: LytorbitImageLoader<Painter> = rememberCoilFrameLoader(),
    decodeDispatcher: CoroutineDispatcher = Dispatchers.Default,
    config: FrameEngineConfig = FrameEngineConfig(),
): FrameEngine<Painter> = remember(loader, decodeDispatcher, config) { FrameEngine(loader, decodeDispatcher, config) }

/**
 * Drag horizontally or supply a signed auto-rotation speed (degrees/second). A single image
 * uses tilt. The overlay is laid out over the fitted image and receives the displayed frame's
 * angle, including when the core substitutes a nearby frame after a partial load failure.
 */
@Composable
public fun Lytorbit360Turntable(
    media: ProductMediaSource,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    state: LytorbitRotationState = rememberLytorbitRotationState(),
    autoRotateDegreesPerSecond: Double = 0.0,
    engine: FrameEngine<Painter> = rememberLytorbitFrameEngine(),
    placeholder: @Composable (FrameState<Painter>) -> Unit = {},
    annotation: @Composable BoxScope.(displayedDegrees: Double) -> Unit = {},
) {
    require(autoRotateDegreesPerSecond.isFinite())
    if (media.frameCount == 1) {
        Lytorbit25DCard(media, contentDescription, modifier, engine, placeholder) { annotation(0.0) }
        return
    }
    val motion = modifier.orbitMotion(state, media.frameCount, autoSpeed = autoRotateDegreesPerSecond)
    FrameSurface(media, contentDescription, motion, engine,
        selection = { GesturePhysicsUtils.frameIndex(state.degrees, media.frameCount) },
        placeholder = placeholder, annotation = annotation)
}

/** A single product image with drag tilt and device motion on supported mobile hosts. */
@Composable
public fun Lytorbit25DCard(
    media: ProductMediaSource,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    engine: FrameEngine<Painter> = rememberLytorbitFrameEngine(),
    placeholder: @Composable (FrameState<Painter>) -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    require(media.frameCount == 1)
    FrameSurface(media, contentDescription, modifier.parallaxTilt(), engine, { 0 }, placeholder) { overlay() }
}

/** Single-frame product preview, suitable for a carousel slot with a shared engine. */
@Composable
public fun LytorbitProductImage(
    media: ProductMediaSource,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    engine: FrameEngine<Painter> = rememberLytorbitFrameEngine(config = FrameEngineConfig(maxCachedFrames = 1)),
): Unit = FrameSurface(media, contentDescription, modifier, engine, { 0 }, {}, {})

@Composable
private fun FrameSurface(
    media: ProductMediaSource,
    description: String?,
    modifier: Modifier,
    engine: FrameEngine<Painter>,
    selection: () -> Int,
    placeholder: @Composable (FrameState<Painter>) -> Unit,
    annotation: @Composable BoxScope.(Double) -> Unit,
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val currentSelection by rememberUpdatedState(selection)
    Box(modifier.fillMaxWidth().aspectRatio(1f).onSizeChanged { size = it }, contentAlignment = Alignment.Center) {
        if (size.width <= 0 || size.height <= 0) return@Box
        key(engine, media, size) {
            val frames = remember {
                val viewport = PixelSize(size.width, size.height)
                flow {
                    // Finish the first decode even if a cold network request spans many drag ticks.
                    val ready = MutableStateFlow(false)
                    val indices = flow {
                        emit(0)
                        ready.first { it }
                        emitAll(snapshotFlow { currentSelection() })
                    }
                    engine.frames(media, viewport, indices).collect {
                        emit(it)
                        if (it !is FrameState.Loading) ready.value = true
                    }
                }
            }
            when (val frame = frames.collectAsStateWithLifecycle(FrameState.Loading(0)).value) {
                is FrameState.Available -> {
                    val dimensions = frame.image.intrinsicSize
                    val bounds = if (dimensions.isSpecified && dimensions.width > 0 && dimensions.height > 0) {
                        Modifier.aspectRatio(dimensions.width / dimensions.height)
                    } else Modifier.fillMaxSize()
                    Box(bounds) {
                        Image(frame.image, description, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        annotation(frame.displayedIndex * (360.0 / media.frameCount))
                    }
                }
                else -> placeholder(frame)
            }
        }
    }
}
