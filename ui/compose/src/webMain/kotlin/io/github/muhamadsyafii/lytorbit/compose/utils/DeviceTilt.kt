/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

@Composable
internal actual fun rememberDeviceTilt(): Flow<Offset> = remember {
    callbackFlow {
        val remove = listenToOrientation { x, y -> trySend(Offset(x.toFloat(), y.toFloat())) }
        awaitClose { remove() }
    }.conflate().relativeTilt()
}

// Permission prompts on browsers that require them belong to a host-initiated user gesture.
@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun listenToOrientation(report: (Double, Double) -> Unit): () -> Unit = js(
    """(() => {
        const handler = (event) => {
            if (typeof event.beta === "number" && typeof event.gamma === "number") {
                const radians = Math.PI / 180;
                report(Math.sin(event.gamma * radians), Math.sin(event.beta * radians));
            }
        };
        window.addEventListener("deviceorientation", handler);
        return () => window.removeEventListener("deviceorientation", handler);
    })()"""
)
