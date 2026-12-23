/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.muhamadsyafii.lytorbit.compose.rememberLytorbitRotationState
import io.github.muhamadsyafii.lytorbit.utils.GesturePhysicsUtils

@Composable
internal fun Showcase() {
    var sceneIndex by rememberSaveable { mutableIntStateOf(Scene.Spin.ordinal) }
    var spinProduct by rememberSaveable { mutableStateOf(SpinProduct.Drill.name) }
    val product = SpinProduct.valueOf(spinProduct)
    var sourceIndex by rememberSaveable { mutableIntStateOf(0) }
    var tiltIndex by rememberSaveable { mutableIntStateOf(3) }
    var auto by rememberSaveable { mutableStateOf(false) }
    var gainIndex by rememberSaveable { mutableIntStateOf(1) }
    val shelf = rememberLytorbitRotationState()
    val spin = key(product) { rememberLytorbitRotationState() }
    val shelfIndex by remember { derivedStateOf { GesturePhysicsUtils.frameIndex(shelf.degrees, products.size) } }
    val scene = Scene.entries[sceneIndex]
    val mode = MediaMode.entries[sourceIndex]
    MaterialTheme(colorScheme = lightColorScheme(primary = Ink, secondary = Muted, surface = Color.White,
        background = Paper, onSurface = Ink, primaryContainer = Acid)) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Paper).safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            val wide = maxWidth >= 820.dp
            val padding = if (wide) 36.dp else 16.dp
            Column(Modifier.widthIn(max = 1160.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = padding, vertical = if (wide) 28.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                StudioHeader()
                HorizontalDivider(color = Rule)
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(if (scene == Scene.Spin) product.title else scene.title, fontSize = if (wide) 48.sp else 34.sp, lineHeight = if (wide) 56.sp else 40.sp,
                            color = Ink, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium)
                        Text(scene.hint, color = Muted, fontSize = 15.sp)
                    }
                    if (wide) Box(Modifier.width(336.dp)) {
                        Choices(Scene.entries.map { it.tab }, sceneIndex) { sceneIndex = it }
                    }
                }
                if (!wide) Choices(Scene.entries.map { it.tab }, sceneIndex) { sceneIndex = it }

                val preview: @Composable () -> Unit = {
                    StudioStage(scene, product, mode, shelf, spin, tiltIndex, gainIndex, auto,
                        height = if (wide) 386.dp else 290.dp,
                        useBundle = { sourceIndex = MediaMode.Bundle.ordinal })
                }
                val controls: @Composable () -> Unit = {
                    Column(Modifier.fillMaxWidth().background(Color.White, Round).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val title = when (scene) {
                            Scene.Shelf -> "On the shelf"
                            Scene.Spin -> "Viewer controls"
                            Scene.Tilt -> "Choose a product"
                        }
                        Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                        HorizontalDivider(color = Rule)
                        if (scene == Scene.Spin) {
                            Caption("PRODUCT")
                            Choices(SpinProduct.entries.map { it.label }, product.ordinal) {
                                spinProduct = SpinProduct.entries[it].name
                            }
                            if (product == SpinProduct.Drill) {
                                Text("36 photographs · 10° between views · available offline",
                                    color = Muted, fontSize = 13.sp)
                                Caption("JUMP TO ANGLE")
                                val angle by remember(spin) { derivedStateOf {
                                    GesturePhysicsUtils.frameIndex(spin.degrees, 36)
                                } }
                                Choices(listOf("0°", "90°", "180°", "270°"),
                                    selected = if (angle % 9 == 0) angle / 9 else -1) {
                                    auto = false
                                    spin.rotateTo(it * 90.0)
                                }
                            } else {
                                Caption("FRAME SOURCE")
                                Choices(MediaMode.entries.map { it.label }, sourceIndex) { sourceIndex = it }
                                Text(when (mode) {
                                    MediaMode.Bundle -> "18 individual images packaged with the app."
                                    MediaMode.Url -> "18 images streamed from GitHub. Requires internet."
                                    MediaMode.Sheet -> "18 cells sliced from one bundled 6 × 3 atlas."
                                }, color = Muted, fontSize = 13.sp)
                            }
                            Row(Modifier.fillMaxWidth().toggleable(auto, role = Role.Switch) { auto = it },
                                verticalAlignment = Alignment.CenterVertically) {
                                Text("Auto-rotate", Modifier.weight(1f), color = Ink)
                                Switch(checked = auto, onCheckedChange = null)
                            }
                            Caption("DRAG SENSITIVITY")
                            Choices(listOf("½×", "1×", "2×"), gainIndex) { gainIndex = it }
                        } else {
                            val selected = if (scene == Scene.Shelf) shelfIndex else tiltIndex
                            products.forEachIndexed { index, product ->
                                Row(Modifier.fillMaxWidth().background(if (index == selected) Paper else Color.White, Round)
                                    .selectable(index == selected, role = Role.RadioButton) {
                                        if (scene == Scene.Shelf) shelf.rotateTo(index * 360.0 / products.size)
                                        else tiltIndex = index
                                    }.heightIn(min = 44.dp).padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(Modifier.size(13.dp).background(product.color, CircleShape))
                                    Text(product.title, Modifier.weight(1f), color = Ink, fontSize = 15.sp)
                                    if (index == selected) Text("●", color = Ink, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
                if (wide) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Box(Modifier.weight(1f)) { preview() }
                        Box(Modifier.width(310.dp)) { controls() }
                    }
                } else {
                    preview()
                    controls()
                }
            }
        }
    }
}
