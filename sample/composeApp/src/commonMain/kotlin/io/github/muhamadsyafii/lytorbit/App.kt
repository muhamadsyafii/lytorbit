/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import io.github.muhamadsyafii.lytorbit.sample.resources.Res
import io.github.muhamadsyafii.lytorbit.sample.resources.lytorbit_logo
import io.github.muhamadsyafii.lytorbit.showcase.Showcase
import org.jetbrains.compose.resources.painterResource

@Composable
fun App() = Showcase()

@Composable
fun lytorbitAppIcon(): Painter = painterResource(Res.drawable.lytorbit_logo)
