/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.muhamadsyafii.lytorbit.compose.utils.orbitMotion
import io.github.muhamadsyafii.lytorbit.utils.Matrix3DUtils
import kotlin.math.roundToInt

/** Product slots share a cylindrical stage. Horizontal drags coast and spring to a product. */
@Composable
public fun Lytorbit3DCarousel(
    itemCount: Int,
    modifier: Modifier = Modifier,
    state: LytorbitRotationState = rememberLytorbitRotationState(),
    itemContent: @Composable (index: Int) -> Unit,
) {
    require(itemCount > 0)
    Layout(
        modifier = modifier.fillMaxWidth().aspectRatio(1.8f).clipToBounds().orbitMotion(state, itemCount, snap = true),
        content = {
            repeat(itemCount) { index ->
                Box(contentAlignment = Alignment.Center) { itemContent(index) }
            }
        },
    ) { measurables, constraints ->
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else maxOf(constraints.minWidth, 320.dp.roundToPx())
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else maxOf(constraints.minHeight, (width / 1.8f).roundToInt())
        val cardWidth = (width * 0.49f).roundToInt()
        val card = Constraints(minWidth = cardWidth, maxWidth = cardWidth, maxHeight = height)
        val items = measurables.map { it.measure(card) }
        val camera = width.coerceAtLeast(1) * 1.6
        val shadow = 14.dp.toPx()
        val outline = RoundedCornerShape(8.dp)
        layout(width, height) {
            val focus = state.degrees / 360.0 * itemCount
            items.forEachIndexed { index, item ->
                val t = Matrix3DUtils.carousel(index, itemCount, focus, width * 0.33, camera)
                item.placeWithLayer((width - item.width) / 2, (height - item.height) / 2, zIndex = t.scale.toFloat()) {
                    translationX = t.translationX.toFloat()
                    rotationY = t.rotationY.toFloat() * 0.45f
                    scaleX = t.scale.toFloat()
                    scaleY = scaleX
                    alpha = t.alpha.toFloat()
                    cameraDistance = camera.toFloat()
                    shape = outline
                    shadowElevation = shadow * alpha * scaleX
                }
            }
        }
    }
}
