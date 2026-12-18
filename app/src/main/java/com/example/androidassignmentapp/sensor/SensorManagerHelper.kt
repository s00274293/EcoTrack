package com.example.androidassignmentapp.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt


data class SensorData(
    val lightLux: Float = 350f,
    val tiltAngle: Float = 0f,
    val lightCategory: String = "Indoor / Overcast",
    val isLevel: Boolean = true,
    val shakeCount: Int = 0
)


class SensorManagerHelper(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val lightSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val accelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _sensorData = MutableStateFlow(SensorData())
    val sensorData: StateFlow<SensorData> = _sensorData.asStateFlow()

    private var lastShakeTimestamp = 0L
    private val SHAKE_THRESHOLD_GRAVITY = 2.7F

    fun startListening() {
        try {
            lightSensor?.let {
                sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
            accelSensor?.let {
                sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
        } catch (_: Exception) {

        }
    }

    fun stopListening() {
        try {
            sensorManager?.unregisterListener(this)
        } catch (_: Exception) {
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        try {
            when (event.sensor.type) {
                Sensor.TYPE_LIGHT -> {
                    val lux = event.values[0]
                    val category = when {
                        lux >= 10000f -> "Full Sun"
                        lux >= 1000f -> "Partial Shade"
                        lux >= 100f -> "Indoor / Overcast"
                        lux >= 10f -> "Low Light"
                        else -> "Dark"
                    }
                    _sensorData.value = _sensorData.value.copy(
                        lightLux = lux,
                        lightCategory = category
                    )
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]

                    val tiltRad = atan2(y.toDouble(), sqrt((x * x + z * z).toDouble()))
                    val tiltDeg = abs(Math.toDegrees(tiltRad)).toFloat()
                    val isLevel = tiltDeg <= 8.0f

                    val gX = x / SensorManager.GRAVITY_EARTH
                    val gY = y / SensorManager.GRAVITY_EARTH
                    val gZ = z / SensorManager.GRAVITY_EARTH
                    val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

                    var currentShakeCount = _sensorData.value.shakeCount
                    val now = System.currentTimeMillis()
                    if (gForce > SHAKE_THRESHOLD_GRAVITY && now - lastShakeTimestamp > 500) {
                        lastShakeTimestamp = now
                        currentShakeCount++
                    }

                    _sensorData.value = _sensorData.value.copy(
                        tiltAngle = tiltDeg,
                        isLevel = isLevel,
                        shakeCount = currentShakeCount
                    )
                }
            }
        } catch (_: Exception) {
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }
}
