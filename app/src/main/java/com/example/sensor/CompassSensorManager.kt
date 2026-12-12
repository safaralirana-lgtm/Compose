package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import android.view.WindowManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class SensorAccuracy {
  HIGH,
  MEDIUM,
  LOW,
  UNRELIABLE,
  UNAVAILABLE,
}

enum class CardinalDirection(val abbreviation: String) {
  N("N"),
  NE("NE"),
  E("E"),
  SE("SE"),
  S("S"),
  SW("SW"),
  W("W"),
  NW("NW"),
}

data class CompassReading(
  val azimuthDegrees: Float = 0f,
  val pitchDegrees: Float = 0f,
  val rollDegrees: Float = 0f,
  val magneticStrengthUt: Float = 0f,
  val accuracy: SensorAccuracy = SensorAccuracy.UNAVAILABLE,
  val isSensorAvailable: Boolean = true,
)

object CompassMath {

  fun normalizeDegrees(degrees: Float): Float {
    val mod = degrees % 360f
    return if (mod < 0f) mod + 360f else mod
  }

  /**
   * Returns signed shortest angular difference in [-180, 180] from [current] to [target].
   * Positive means clockwise (turn right), negative means counter-clockwise (turn left).
   */
  fun shortestAngleDelta(current: Float, target: Float): Float {
    val diff = normalizeDegrees(target) - normalizeDegrees(current)
    return when {
      diff > 180f -> diff - 360f
      diff < -180f -> diff + 360f
      else -> diff
    }
  }

  /**
   * Circular exponential low-pass filter to smoothly interpolate angles across the 359°/0° boundary.
   */
  fun smoothAngle(previousDeg: Float, targetDeg: Float, alpha: Float = 0.18f): Float {
    val prevRad = previousDeg * (PI / 180.0)
    val targetRad = targetDeg * (PI / 180.0)
    val sinVal = (1.0 - alpha) * sin(prevRad) + alpha * sin(targetRad)
    val cosVal = (1.0 - alpha) * cos(prevRad) + alpha * cos(targetRad)
    val smoothedDeg = atan2(sinVal, cosVal) * (180.0 / PI)
    return normalizeDegrees(smoothedDeg.toFloat())
  }

  fun cardinalDirection(degrees: Float): CardinalDirection {
    val normalized = normalizeDegrees(degrees)
    val index = ((normalized + 22.5f) / 45f).toInt() % 8
    return CardinalDirection.entries[index]
  }

  fun roundedDegrees(degrees: Float): Int {
    val rounded = normalizeDegrees(degrees).roundToInt()
    return if (rounded >= 360) 0 else rounded
  }
}

class CompassSensorManager(context: Context) {

  private val appContext = context.applicationContext
  private val sensorManager =
    appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

  private val rotationVectorSensor: Sensor? =
    sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
  private val accelerometerSensor: Sensor? =
    sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
  private val magnetometerSensor: Sensor? =
    sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

  val hasCompassHardware: Boolean
    get() =
      rotationVectorSensor != null ||
        (accelerometerSensor != null && magnetometerSensor != null)

  fun observeCompass(): Flow<CompassReading> = callbackFlow {
    val manager = sensorManager
    if (manager == null || !hasCompassHardware) {
      trySend(
        CompassReading(
          accuracy = SensorAccuracy.UNAVAILABLE,
          isSensorAvailable = false,
        )
      )
      awaitClose {}
      return@callbackFlow
    }

    var hasInitialAngle = false
    var smoothedAzimuth = 0f
    var smoothedPitch = 0f
    var smoothedRoll = 0f
    var currentMagneticStrength = 0f
    var currentAccuracy =
      if (magnetometerSensor != null) SensorAccuracy.MEDIUM else SensorAccuracy.HIGH

    val gravity = FloatArray(3)
    val geomagnetic = FloatArray(3)
    var hasGravity = false
    var hasGeomagnetic = false

    val rotationMatrix = FloatArray(9)
    val remappedMatrix = FloatArray(9)
    val orientation = FloatArray(3)

    fun emitOrientation(rawRotationMatrix: FloatArray) {
      val (axisX, axisY) = getDisplayAxisMapping()
      SensorManager.remapCoordinateSystem(rawRotationMatrix, axisX, axisY, remappedMatrix)
      SensorManager.getOrientation(remappedMatrix, orientation)

      val rawAzimuth = CompassMath.normalizeDegrees(Math.toDegrees(orientation[0].toDouble()).toFloat())
      val rawPitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
      val rawRoll = Math.toDegrees(orientation[2].toDouble()).toFloat()

      if (!hasInitialAngle) {
        smoothedAzimuth = rawAzimuth
        smoothedPitch = rawPitch
        smoothedRoll = rawRoll
        hasInitialAngle = true
      } else {
        smoothedAzimuth = CompassMath.smoothAngle(smoothedAzimuth, rawAzimuth, alpha = 0.16f)
        smoothedPitch = smoothedPitch + 0.18f * (rawPitch - smoothedPitch)
        smoothedRoll = smoothedRoll + 0.18f * (rawRoll - smoothedRoll)
      }

      trySend(
        CompassReading(
          azimuthDegrees = smoothedAzimuth,
          pitchDegrees = smoothedPitch,
          rollDegrees = smoothedRoll,
          magneticStrengthUt = currentMagneticStrength,
          accuracy = currentAccuracy,
          isSensorAvailable = true,
        )
      )
    }

    val listener =
      object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
              SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
              emitOrientation(rotationMatrix)
            }

            Sensor.TYPE_ACCELEROMETER -> {
              System.arraycopy(event.values, 0, gravity, 0, 3)
              hasGravity = true
              if (rotationVectorSensor == null && hasGeomagnetic) {
                if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                  emitOrientation(rotationMatrix)
                }
              }
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
              System.arraycopy(event.values, 0, geomagnetic, 0, 3)
              hasGeomagnetic = true
              val x = event.values[0]
              val y = event.values[1]
              val z = event.values[2]
              currentMagneticStrength = sqrt(x * x + y * y + z * z)

              if (rotationVectorSensor == null && hasGravity) {
                if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                  emitOrientation(rotationMatrix)
                }
              }
            }
          }
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
          if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD ||
            (magnetometerSensor == null && sensor.type == Sensor.TYPE_ROTATION_VECTOR)
          ) {
            currentAccuracy = mapAccuracy(accuracy)
          }
        }
      }

    // Emit initial default while waiting for first sensor event
    trySend(
      CompassReading(
        accuracy = currentAccuracy,
        isSensorAvailable = true,
      )
    )

    if (rotationVectorSensor != null) {
      manager.registerListener(listener, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
    }
    if (rotationVectorSensor == null && accelerometerSensor != null) {
      manager.registerListener(listener, accelerometerSensor, SensorManager.SENSOR_DELAY_UI)
    }
    if (magnetometerSensor != null) {
      manager.registerListener(listener, magnetometerSensor, SensorManager.SENSOR_DELAY_UI)
    }

    awaitClose { manager.unregisterListener(listener) }
  }

  private fun mapAccuracy(accuracy: Int): SensorAccuracy =
    when (accuracy) {
      SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> SensorAccuracy.HIGH
      SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> SensorAccuracy.MEDIUM
      SensorManager.SENSOR_STATUS_ACCURACY_LOW -> SensorAccuracy.LOW
      else -> SensorAccuracy.UNRELIABLE
    }

  @Suppress("DEPRECATION")
  private fun getDisplayAxisMapping(): Pair<Int, Int> {
    val displayManager =
      appContext.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
    val rotation =
      displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
        ?: (appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)
          ?.defaultDisplay
          ?.rotation
        ?: Surface.ROTATION_0

    return when (rotation) {
      Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
      Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
      Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
      else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
    }
  }
}
