package com.ute.techdash.ui.theme.hardware_mp.sensores_mp

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.sqrt

data class DatosVector3D(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    val magnitud: Float
        get() = sqrt(x * x + y * y + z * z)
}

data class EstadoSensoresDisponibles(
    val tieneAcelerometro: Boolean = false,
    val tieneGiroscopio: Boolean = false,
    val tieneLuz: Boolean = false,
    val tieneProximidad: Boolean = false,
    val tieneMagnetometro: Boolean = false
)

class SensoresRepository(context: Context) {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    fun sensoresDisponibles(): EstadoSensoresDisponibles = EstadoSensoresDisponibles(
        tieneAcelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null,
        tieneGiroscopio = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null,
        tieneLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) != null,
        tieneProximidad = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) != null,
        tieneMagnetometro = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null
    )

    fun totalSensoresDispositivo(): Int =
        sensorManager.getSensorList(Sensor.TYPE_ALL).size

    fun acelerometroFlow(): Flow<DatosVector3D> =
        sensorVector3DFlow(Sensor.TYPE_ACCELEROMETER)

    fun giroscopioFlow(): Flow<DatosVector3D> =
        sensorVector3DFlow(Sensor.TYPE_GYROSCOPE)

    fun magnetometroFlow(): Flow<DatosVector3D> =
        sensorVector3DFlow(Sensor.TYPE_MAGNETIC_FIELD)

    fun luzFlow(): Flow<Float> =
        sensorEscalarFlow(Sensor.TYPE_LIGHT)

    fun proximidadFlow(): Flow<Float> =
        sensorEscalarFlow(Sensor.TYPE_PROXIMITY)

    private fun sensorVector3DFlow(tipoSensor: Int): Flow<DatosVector3D> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(tipoSensor)
        if (sensor == null) {
            close()
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.values.size >= 3) {
                    trySend(
                        DatosVector3D(
                            x = event.values[0],
                            y = event.values[1],
                            z = event.values[2]
                        )
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    private fun sensorEscalarFlow(tipoSensor: Int): Flow<Float> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(tipoSensor)
        if (sensor == null) {
            close()
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.values.isNotEmpty()) {
                    trySend(event.values[0])
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
