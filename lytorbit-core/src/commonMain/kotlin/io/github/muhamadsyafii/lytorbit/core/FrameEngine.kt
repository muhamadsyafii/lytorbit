/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.core

import io.github.muhamadsyafii.lytorbit.domain.DecodedFrame
import io.github.muhamadsyafii.lytorbit.domain.FrameRequest
import io.github.muhamadsyafii.lytorbit.domain.LytorbitImageLoader
import io.github.muhamadsyafii.lytorbit.domain.PixelSize
import io.github.muhamadsyafii.lytorbit.domain.ProductMediaSource
import io.github.muhamadsyafii.lytorbit.utils.FrameOrderUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

public data class FrameEngineConfig(
    public val cacheBytes: Long = 16L * 1024 * 1024,
    public val maxFrameBytes: Long = minOf(cacheBytes, 4L * 1024 * 1024),
    public val maxCachedFrames: Int = 12,
    public val windowRadius: Int = 3,
    public val parallelism: Int = 3,
) {
    init {
        require(maxFrameBytes in 1..cacheBytes)
        require(maxCachedFrames > 0 && windowRadius >= 0 && parallelism > 0)
    }
}

public sealed interface FrameState<out T : Any> {
    public val requestedIndex: Int
    public data class Loading(override val requestedIndex: Int) : FrameState<Nothing>
    public data class Available<T : Any>(
        override val requestedIndex: Int, public val displayedIndex: Int, public val image: T,
    ) : FrameState<T>
    public data class Unavailable(override val requestedIndex: Int) : FrameState<Nothing>
}

public class FrameEngine<T : Any>(
    private val loader: LytorbitImageLoader<T>,
    private val decodeDispatcher: CoroutineDispatcher,
    private val config: FrameEngineConfig = FrameEngineConfig(),
) {
    private val permits = Semaphore(config.parallelism)

    /**
     * Collect in the viewport's lifecycle scope. Each collector owns its cache; engine-wide
     * permits bound concurrent decodes across collectors. Cancelling collection releases the
     * session and its pending work. A new selection supersedes the previous window.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    public fun frames(
        media: ProductMediaSource,
        viewport: PixelSize,
        selections: Flow<Int> = flowOf(0),
    ): Flow<FrameState<T>> = channelFlow {
        val cache = FrameCache<T>(config.cacheBytes, config.maxCachedFrames)
        val count = media.frameCount
        selections.map { FrameOrderUtils.wrap(it.toLong(), count) }.distinctUntilChanged().collectLatest { requested ->
            var visible = FrameOrderUtils.nearest(requested, cache.indices, count)
            val initial = visible
            if (initial == null) send(FrameState.Loading(requested))
            else send(FrameState.Available(requested, initial, cache[initial]!!.image))

            suspend fun accept(index: Int, frame: DecodedFrame<T>?) {
                if (frame == null) return
                val previous = visible
                val preferred = previous == null ||
                    FrameOrderUtils.nearest(requested, listOf(previous, index), count) == index
                if (cache.put(index, frame, if (preferred) null else previous) && preferred) {
                    visible = index
                    send(FrameState.Available(requested, index, frame.image))
                }
            }

            if (requested !in cache.indices) accept(requested, decode(media, requested, viewport))
            if (visible == requested && (config.maxCachedFrames == 1 || cache[requested]?.byteSize == config.cacheBytes)) {
                return@collectLatest
            }
            val radius = minOf(config.windowRadius, config.maxCachedFrames)
            FrameOrderUtils.preloadOrder(requested, count, radius)
                .filter { it != requested && it !in cache.indices }
                .asFlow()
                .flatMapMerge(config.parallelism) { index -> flow { emit(index to decode(media, index, viewport)) } }
                .buffer(0)
                .collect { (index, frame) -> accept(index, frame) }

            if (visible == null) send(FrameState.Unavailable(requested))
        }
    }.conflate()

    private suspend fun decode(media: ProductMediaSource, index: Int, viewport: PixelSize): DecodedFrame<T>? =
        permits.withPermit {
            try {
                withContext(decodeDispatcher) {
                    loader.load(FrameRequest(media.frameAt(index), viewport, config.maxFrameBytes))
                        .takeIf { it.byteSize <= config.maxFrameBytes }
                }
            } catch (_: TimeoutCancellationException) {
                // A loader's own timeout is a failed frame. A cancelled collector must still exit.
                currentCoroutineContext().ensureActive()
                null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
}
