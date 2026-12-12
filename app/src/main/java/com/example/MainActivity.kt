package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CompassScreen
import com.example.ui.CompassViewModel
import com.example.ui.SplashScreen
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
      var showSplash by rememberSaveable { mutableStateOf(true) }

      LaunchedEffect(showSplash, uiState.isDarkMode) {
        val useDarkBars = showSplash || uiState.isDarkMode
        val barStyle =
          if (useDarkBars) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          }
        enableEdgeToEdge(
          statusBarStyle = barStyle,
          navigationBarStyle = barStyle,
        )
      }

      CompassTheme(darkTheme = if (showSplash) true else uiState.isDarkMode) {
        Crossfade(
          targetState = showSplash,
          animationSpec = tween(durationMillis = 450),
          label = "splash_to_compass",
        ) { isSplash ->
          if (isSplash) {
            SplashScreen(onSplashFinished = { showSplash = false })
          } else {
            CompassScreen(
              uiState = uiState,
              onToggleTargetBearing = viewModel::toggleTargetBearing,
              onToggleTheme = viewModel::toggleDarkMode,
              onToggleHaptics = viewModel::toggleHaptics,
              onOpenCalibration = viewModel::openCalibrationSheet,
              onDismissCalibration = viewModel::dismissCalibrationSheet,
              onOpenStudioInfo = viewModel::openStudioSheet,
              onDismissStudioInfo = viewModel::dismissStudioSheet,
            )
          }
        }
      }
    }
  }
}
