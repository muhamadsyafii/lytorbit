/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Optional annotation for a point on a cylindrical product. Place inside the turntable's
 * annotation slot. Height is normalized from top (0) to bottom (1); the rear half is hidden.
 */
@Composable
public fun LytorbitHotspot(
    azimuthDegrees: Double,
    displayedDegrees: Double,
    heightFraction: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    require(heightFraction in 0f..1f && azimuthDegrees.isFinite() && displayedDegrees.isFinite())
    val radians = (azimuthDegrees - displayedDegrees) * (PI / 180)
    if (cos(radians) <= 0.0) return
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val children = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val x = (width * (0.5 + 0.5 * sin(radians))).roundToInt()
        val y = (height * heightFraction).roundToInt()
        layout(width, height) {
            children.forEach { it.place(x - it.width / 2, y - it.height / 2) }
        }
    }
}
