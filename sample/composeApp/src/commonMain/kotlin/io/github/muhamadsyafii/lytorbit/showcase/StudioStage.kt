/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.muhamadsyafii.lytorbit.compose.*
import io.github.muhamadsyafii.lytorbit.core.*
import io.github.muhamadsyafii.lytorbit.sample.resources.Res
import io.github.muhamadsyafii.lytorbit.utils.GesturePhysicsUtils

@Composable
internal fun StudioStage(
    scene: Scene, spinProduct: SpinProduct, mode: MediaMode, shelf: LytorbitRotationState, spin: LytorbitRotationState,
    tiltIndex: Int, gainIndex: Int, auto: Boolean, height: Dp, useBundle: () -> Unit,
) {
    val loader = rememberCoilFrameLoader { name -> Res.readBytes("files/studio/$name") }
    val engine = rememberLytorbitFrameEngine(loader, config = FrameEngineConfig(
        cacheBytes = 8L * 1024 * 1024, maxFrameBytes = 3L * 1024 * 1024, maxCachedFrames = 8,
        windowRadius = 2, parallelism = 2))
    val media = remember(spinProduct, mode) { spinProduct.media(mode) }
    val photoStage = scene == Scene.Spin && spinProduct == SpinProduct.Drill
    Column(Modifier.fillMaxWidth().clip(Round).background(Ink)) {
        Box(Modifier.fillMaxWidth().height(height).background(if (photoStage) Color.White else Ink), contentAlignment = Alignment.Center) {
            if (!photoStage) StageBackdrop()
            when (scene) {
                Scene.Shelf -> Lytorbit3DCarousel(products.size, Modifier.fillMaxSize(), shelf) { index ->
                    val product = products[index]
                    Column(Modifier.padding(4.dp).widthIn(max = 240.dp).clip(RoundedCornerShape(14.dp))
                        .background(product.color).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Caption(product.category, Ink)
                        LytorbitProductImage(product.media, product.title, Modifier.size((height * .41f).coerceAtMost(160.dp)), engine)
                        Text(product.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Ink,
                            fontFamily = FontFamily.Serif)
                    }
                }
                Scene.Spin -> key(media) {
                    var retry by remember { mutableIntStateOf(0) }
                    Box(Modifier.size(height - 36.dp).clip(Round), contentAlignment = Alignment.Center) {
                        val gain = when (gainIndex) { 0 -> 0.5; 2 -> 2.0; else -> 1.0 }
                        var adjusting by remember(gain) { mutableStateOf(false) }
                        var ready by remember(retry) { mutableStateOf(false) }
                        key(retry) {
                            Lytorbit360Turntable(media, spinProduct.title, Modifier.fillMaxSize(), spin,
                                autoRotateDegreesPerSecond = if (auto && !adjusting) 40.0 else 0.0,
                                engine = engine, placeholder = { state ->
                                    LoadStatus(state, retry = { retry++ },
                                        useBundle = if (spinProduct == SpinProduct.Mug && mode == MediaMode.Url) useBundle else null)
                                }, annotation = { SideEffect { ready = true } })
                        }
                        if (ready && gain != 1.0) {
                            AdjustedDrag(spin, gain, Modifier.matchParentSize()) { adjusting = it }
                        }
                    }
                }
                Scene.Tilt -> {
                    val product = products[tiltIndex]
                    Box(Modifier.size(height - 44.dp).clip(Round).background(product.color).padding(20.dp)) {
                        Lytorbit25DCard(product.media, product.title, Modifier.fillMaxSize(), engine = engine)
                        Caption(product.category, Ink)
                        Text(product.title, Modifier.align(Alignment.BottomStart), color = Ink, fontSize = 24.sp,
                            fontFamily = FontFamily.Serif)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Color(0xFF18251F)).padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            val text = when (scene) { Scene.Shelf -> "PERSPECTIVE"; Scene.Spin -> "TURNTABLE"; Scene.Tilt -> "PARALLAX" }
            Caption(text, Acid)
            val position by remember(scene, tiltIndex, media, spin) { derivedStateOf {
                when (scene) {
                    Scene.Shelf -> "${GesturePhysicsUtils.frameIndex(shelf.degrees, products.size) + 1} / ${products.size}"
                    Scene.Spin -> "${GesturePhysicsUtils.frameIndex(spin.degrees, media.frameCount) + 1} / ${media.frameCount}"
                    Scene.Tilt -> "Single image"
                }
            } }
            Caption(position, Color.White)
        }
    }
}

@Composable
private fun LoadStatus(state: FrameState<Painter>, retry: () -> Unit, useBundle: (() -> Unit)?) {
    if (state is FrameState.Unavailable) {
        Column(Modifier.background(Paper, Round).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Images unavailable", color = Ink)
            TextButton(onClick = retry) { Text("Retry") }
            if (useBundle != null) TextButton(onClick = useBundle) { Text("Use bundle") }
        }
    } else CircularProgressIndicator(Modifier.size(28.dp), color = Acid, strokeWidth = 2.dp)
}
