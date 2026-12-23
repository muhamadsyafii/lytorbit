/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        icon = lytorbitAppIcon(),
        title = "Lytorbit · Sample studio",
        state = rememberWindowState(width = 1100.dp, height = 740.dp),
    ) {
        App()
    }
}
