/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.showcase

import androidx.compose.ui.graphics.Color
import io.github.muhamadsyafii.lytorbit.domain.ImageSource
import io.github.muhamadsyafii.lytorbit.domain.ProductMediaSource

internal enum class Scene(val tab: String, val title: String, val hint: String) {
    Shelf("Carousel", "Café counter", "Drag the shelf to bring a product into focus."),
    Spin("Turntable", "Product turntable", "Drag horizontally to inspect every side."),
    Tilt("Parallax", "Tasting notes", "Drag the card or tilt a supported device.")
}

internal data class Product(val title: String, val category: String, val file: String, val color: Color) {
    val media = ProductMediaSource.DrawableResource(file)
}

internal val products = listOf(
    Product("Brioche burger", "GRILL", "burger.png", Color(0xFFF8CB95)),
    Product("House espresso", "COFFEE", "coffee.png", Color(0xFFE3BEAA)),
    Product("Garden greens", "KITCHEN", "salad.png", Color(0xFFCFDEAF)),
    Product("Pearl milk tea", "TEA BAR", "tea.png", Color(0xFFD6C6DF)),
)

internal enum class SpinProduct(val label: String, val title: String) {
    Drill("Cordless drill", "Bosch PSR 14,4"),
    Mug("Ceramic mug", "Forest stoneware");

    fun media(mode: MediaMode): ProductMediaSource = when (this) {
        Drill -> ProductMediaSource.DrawableResource(List(36) { "drill/${filename(it)}.webp" })
        Mug -> mode.mug()
    }
}

private const val mugFrames = 18
private const val remoteFrames = "https://raw.githubusercontent.com/ahmettasdemirusa/spin360/047906f3f4be745162dbf531f319d7f34284218e/demo/frames/forest"
private fun filename(index: Int) = index.toString().padStart(2, '0')

internal enum class MediaMode(val label: String) {
    Bundle("Bundle"), Url("URL"), Sheet("Sprite sheet");

    fun mug(): ProductMediaSource = when (this) {
        Bundle -> ProductMediaSource.DrawableResource(List(mugFrames) { "mug_${filename(it)}.webp" })
        Url -> ProductMediaSource.ImageUrls(List(mugFrames) { "$remoteFrames/${filename(it * 2)}.webp" })
        Sheet -> ProductMediaSource.SpriteSheet(ImageSource.Resource("mug_sheet.webp"), 3, 6)
    }
}
