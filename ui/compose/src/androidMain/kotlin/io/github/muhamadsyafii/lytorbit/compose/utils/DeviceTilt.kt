/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose.utils

import android.content.Context
import android.hardware.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*

@Composable
internal actual fun rememberDeviceTilt(): Flow<Offset> {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        callbackFlow {
            val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val sensor = manager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
                ?: manager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            if (manager == null || sensor == null) {
                close()
                return@callbackFlow
            }
            val matrix = FloatArray(9)
            val listener = object : SensorEventListener {
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                override fun onSensorChanged(event: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(matrix, event.values)
                    trySend(Offset(matrix[6], -matrix[7]))
                }
            }
            if (!manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)) close()
            awaitClose { manager.unregisterListener(listener) }
        }.conflate().relativeTilt()
    }
}
