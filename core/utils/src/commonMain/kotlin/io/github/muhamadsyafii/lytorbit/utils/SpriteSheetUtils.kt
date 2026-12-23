/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.utils

import io.github.muhamadsyafii.lytorbit.domain.PixelSize
import io.github.muhamadsyafii.lytorbit.domain.SpriteCell

/** Pixel bounds with exclusive right and bottom edges. */
public data class PixelRect(public val left: Int, public val top: Int, public val right: Int, public val bottom: Int)

public object SpriteSheetUtils {
    public fun bounds(cell: SpriteCell, sheet: PixelSize): PixelRect {
        require(sheet.width >= cell.cols && sheet.height >= cell.rows)
        fun edge(index: Int, pixels: Int, divisions: Int): Int = (index.toLong() * pixels / divisions).toInt()
        return PixelRect(
            edge(cell.column, sheet.width, cell.cols), edge(cell.row, sheet.height, cell.rows),
            edge(cell.column + 1, sheet.width, cell.cols), edge(cell.row + 1, sheet.height, cell.rows),
        )
    }
}
