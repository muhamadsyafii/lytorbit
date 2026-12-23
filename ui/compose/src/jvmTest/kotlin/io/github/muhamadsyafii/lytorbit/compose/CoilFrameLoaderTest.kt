/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import coil3.ImageLoader
import coil3.PlatformContext
import io.github.muhamadsyafii.lytorbit.domain.*
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking

class CoilFrameLoaderTest {
    @Test
    fun loadsUrlUsingTheDefaultNetworkEngine() = runBlocking {
        val png = BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB)
        png.setRGB(4, 4, java.awt.Color.RED.rgb)
        val bytes = ByteArrayOutputStream().use {
            ImageIO.write(png, "png", it)
            it.toByteArray()
        }
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/product.png") { exchange ->
            exchange.responseHeaders.add("Content-Type", "image/png")
            exchange.sendResponseHeaders(200, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        val context = PlatformContext.INSTANCE
        val coil = ImageLoader.Builder(context).build()
        try {
            server.start()
            val url = "http://127.0.0.1:${server.address.port}/product.png"
            val media = ProductMediaSource.ImageUrls(listOf(url))
            val frame = CoilFrameLoader(context, coil).load(FrameRequest(media.frameAt(0), PixelSize(8, 8), 4096))
            assertEquals(Color.Red, centerPixel(frame.image))
        } finally {
            server.stop(0)
            coil.shutdown()
        }
    }

    @Test
    fun concurrentSpriteFramesShareAnAtlasAndRenderDifferentCells() = runBlocking {
        val sheet = BufferedImage(16, 8, BufferedImage.TYPE_INT_ARGB)
        for (x in 0 until sheet.width) for (y in 0 until sheet.height) {
            sheet.setRGB(x, y, if (x < 8) java.awt.Color.RED.rgb else java.awt.Color.BLUE.rgb)
        }
        val bytes = ByteArrayOutputStream().use { ImageIO.write(sheet, "png", it); it.toByteArray() }
        val context = PlatformContext.INSTANCE
        val coil = ImageLoader.Builder(context).build()
        try {
            var reads = 0
            val loader = CoilFrameLoader(context, coil) { reads++; bytes }
            val media = ProductMediaSource.SpriteSheet(ImageSource.Resource("atlas"), rows = 1, cols = 2)
            val frames = coroutineScope {
                List(2) { i -> async { loader.load(FrameRequest(media.frameAt(i), PixelSize(8, 8), 4096)) } }.awaitAll()
            }
            assertEquals(1, reads)
            assertEquals(Color.Red, centerPixel(frames[0].image))
            assertEquals(Color.Blue, centerPixel(frames[1].image))
        } finally {
            coil.shutdown()
        }
    }

    private fun centerPixel(painter: Painter): Color {
        val bitmap = ImageBitmap(8, 8)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(8f, 8f)) {
            with(painter) { draw(size) }
        }
        return bitmap.toPixelMap()[4, 4]
    }
}
