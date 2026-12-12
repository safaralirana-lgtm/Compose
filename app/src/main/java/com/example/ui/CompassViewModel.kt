package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sensor.CardinalDirection
import com.example.sensor.CompassMath
import com.example.sensor.CompassReading
import com.example.sensor.CompassSensorManager
import com.example.sensor.SensorAccuracy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CompassUiState(
  val azimuthDegrees: Float = 0f,
  val displayDegrees: Int = 0,
  val cardinalDirection: CardinalDirection = CardinalDirection.N,
  val pitchDegrees: Float = 0f,
  val rollDegrees: Float = 0f,
  val magneticStrengthUt: Float = 0f,
  val accuracy: SensorAccuracy = SensorAccuracy.MEDIUM,
  val isSensorAvailable: Boolean = true,
  val targetBearing: Int? = null,
  val isDarkMode: Boolean = true,
  val isHapticsEnabled: Boolean = true,
  val showCalibrationSheet: Boolean = false,
) {
  val targetDeltaDegrees: Int?
    get() =
      targetBearing?.let { target ->
        CompassMath.shortestAngleDelta(displayDegrees.toFloat(), target.toFloat()).toInt()
      }
}

class CompassViewModel(application: Application) : AndroidViewModel(application) {

  private val sensorManager = CompassSensorManager(application)

  private val _uiState =
    MutableStateFlow(
      CompassUiState(
        isSensorAvailable = sensorManager.hasCompassHardware,
        accuracy =
          if (sensorManager.hasCompassHardware) {
            SensorAccuracy.MEDIUM
          } else {
            SensorAccuracy.UNAVAILABLE
          },
      )
    )
  val uiState: StateFlow<CompassUiState> = _uiState.asStateFlow()

  init {
    observeSensor()
  }

  private fun observeSensor() {
    viewModelScope.launch {
      sensorManager.observeCompass().collect { reading: CompassReading ->
        val rounded = CompassMath.roundedDegrees(reading.azimuthDegrees)
        _uiState.update { current ->
          current.copy(
            azimuthDegrees = reading.azimuthDegrees,
            displayDegrees = rounded,
            cardinalDirection = CompassMath.cardinalDirection(reading.azimuthDegrees),
            pitchDegrees = reading.pitchDegrees,
            rollDegrees = reading.rollDegrees,
            magneticStrengthUt = reading.magneticStrengthUt,
            accuracy = reading.accuracy,
            isSensorAvailable = reading.isSensorAvailable,
          )
        }
      }
    }
  }

  fun toggleTargetBearing() {
    _uiState.update { current ->
      val nextTarget =
        if (current.targetBearing == null) {
          current.displayDegrees
        } else {
          null
        }
      current.copy(targetBearing = nextTarget)
    }
  }

  fun setTargetBearing(degrees: Int) {
    val normalized = CompassMath.roundedDegrees(degrees.toFloat())
    _uiState.update { it.copy(targetBearing = normalized) }
  }

  fun clearTargetBearing() {
    _uiState.update { it.copy(targetBearing = null) }
  }

  fun toggleDarkMode() {
    _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
  }

  fun toggleHaptics() {
    _uiState.update { it.copy(isHapticsEnabled = !it.isHapticsEnabled) }
  }

  fun openCalibrationSheet() {
    _uiState.update { it.copy(showCalibrationSheet = true) }
  }

  fun dismissCalibrationSheet() {
    _uiState.update { it.copy(showCalibrationSheet = false) }
  }
}
