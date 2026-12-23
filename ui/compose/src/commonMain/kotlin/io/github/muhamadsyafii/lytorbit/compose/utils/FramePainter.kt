/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose.utils

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import io.github.muhamadsyafii.lytorbit.domain.FrameRequest
import io.github.muhamadsyafii.lytorbit.domain.PixelSize
import io.github.muhamadsyafii.lytorbit.utils.PixelRect
import kotlin.math.sqrt

/** The entire backing bitmap, including a sprite atlas, must fit the frame budget. */
internal fun FrameRequest.coilSize(): PixelSize {
    val cell = frame.cell
    val w = viewport.width.toDouble() * (cell?.cols ?: 1)
    val h = viewport.height.toDouble() * (cell?.rows ?: 1)
    val pixels = maxDecodedBytes / 4
    require(pixels >= 1)
    val scale = minOf(1.0, sqrt(pixels / (w * h)))
    val width = (w * scale).toLong().coerceIn(1, minOf(pixels, Int.MAX_VALUE.toLong())).toInt()
    val height = (h * scale).toLong().coerceIn(1, minOf(pixels / width, Int.MAX_VALUE.toLong())).toInt()
    return PixelSize(width, height)
}

/** Draw only the cell; keep the immutable atlas shared across frames without allocating crops. */
internal class SpritePainter(
    private val sheet: Painter,
    private val pixels: PixelSize,
    private val cell: PixelRect,
) : Painter() {
    override val intrinsicSize = Size((cell.right - cell.left).toFloat(), (cell.bottom - cell.top).toFloat())

    override fun DrawScope.onDraw() {
        val sx = size.width / intrinsicSize.width
        val sy = size.height / intrinsicSize.height
        clipRect {
            translate(-cell.left * sx, -cell.top * sy) {
                with(sheet) { draw(Size(pixels.width * sx, pixels.height * sy)) }
            }
        }
    }
}
