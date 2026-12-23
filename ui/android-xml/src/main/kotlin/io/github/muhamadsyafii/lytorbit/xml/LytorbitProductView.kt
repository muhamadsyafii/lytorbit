/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.xml

import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.AbstractComposeView
import io.github.muhamadsyafii.lytorbit.compose.*
import io.github.muhamadsyafii.lytorbit.core.FrameEngineConfig
import io.github.muhamadsyafii.lytorbit.domain.LytorbitImageLoader
import io.github.muhamadsyafii.lytorbit.domain.ProductMediaSource

/** Inflate in an Android layout, then bind product media with showTurntable or showCarousel. */
public class LytorbitProductView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : AbstractComposeView(context, attrs, defStyleAttr) {
    private var product by mutableStateOf<ProductMediaSource?>(null)
    private var products by mutableStateOf(emptyList<ProductMediaSource>())
    public var autoRotateDegreesPerSecond: Double by mutableDoubleStateOf(0.0)
    public var imageLoader: LytorbitImageLoader<Painter>? by mutableStateOf(null)

    public fun showTurntable(media: ProductMediaSource) {
        products = emptyList()
        product = media
    }

    public fun showCarousel(media: List<ProductMediaSource>) {
        product = null
        products = media.toList()
    }

    @Composable
    override fun Content() {
        val loader = imageLoader ?: rememberCoilFrameLoader()
        val current = product
        if (current != null) {
            key(current) {
                Lytorbit360Turntable(current, contentDescription?.toString(), Modifier.fillMaxSize(),
                    autoRotateDegreesPerSecond = autoRotateDegreesPerSecond, engine = rememberLytorbitFrameEngine(loader))
            }
        } else if (products.isNotEmpty()) {
            val engine = rememberLytorbitFrameEngine(loader, config = FrameEngineConfig(maxCachedFrames = 1))
            Lytorbit3DCarousel(products.size, Modifier.fillMaxSize()) { index ->
                LytorbitProductImage(products[index], null, engine = engine)
            }
        }
    }
}
