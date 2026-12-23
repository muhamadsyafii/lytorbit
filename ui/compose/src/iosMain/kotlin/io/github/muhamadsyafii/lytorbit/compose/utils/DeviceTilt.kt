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
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSOperationQueue

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun rememberDeviceTilt(): Flow<Offset> = remember {
    callbackFlow {
        val manager = CMMotionManager()
        if (!manager.deviceMotionAvailable) {
            close()
            return@callbackFlow
        }
        manager.deviceMotionUpdateInterval = 1.0 / 30
        manager.startDeviceMotionUpdatesToQueue(NSOperationQueue.mainQueue) { motion, _ ->
            motion?.gravity?.useContents { trySend(Offset(x.toFloat(), -y.toFloat())) }
        }
        awaitClose { manager.stopDeviceMotionUpdates() }
    }.conflate().relativeTilt()
}
