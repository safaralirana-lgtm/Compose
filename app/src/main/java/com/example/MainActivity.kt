package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CompassScreen
import com.example.ui.CompassViewModel
import com.example.ui.theme.CompassTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )

    setContent {
      val viewModel: CompassViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      LaunchedEffect(uiState.isDarkMode) {
        val barStyle =
          if (uiState.isDarkMode) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          }
        enableEdgeToEdge(
          statusBarStyle = barStyle,
          navigationBarStyle = barStyle,
        )
      }

      CompassTheme(darkTheme = uiState.isDarkMode) {
        CompassScreen(
          uiState = uiState,
          onToggleTargetBearing = viewModel::toggleTargetBearing,
          onToggleTheme = viewModel::toggleDarkMode,
          onToggleHaptics = viewModel::toggleHaptics,
          onOpenCalibration = viewModel::openCalibrationSheet,
          onDismissCalibration = viewModel::dismissCalibrationSheet,
        )
      }
    }
  }
}
