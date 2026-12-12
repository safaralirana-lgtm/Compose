package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = SignalCoralDark,
    onPrimary = Color.White,
    secondary = SkyCyan,
    onSecondary = SlateObsidian,
    tertiary = EmeraldGood,
    background = SlateObsidian,
    onBackground = SnowWhite,
    surface = SlateSurface,
    onSurface = SnowWhite,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = MutedSlate,
    outline = SlateBorder,
    error = CrimsonLow,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SignalCoralLight,
    onPrimary = Color.White,
    secondary = OceanBlue,
    onSecondary = Color.White,
    tertiary = EmeraldGood,
    background = AlabasterBg,
    onBackground = DeepNavy,
    surface = CrispWhite,
    onSurface = DeepNavy,
    surfaceVariant = SoftSteel,
    onSurfaceVariant = CoolSlate,
    outline = SteelBorder,
    error = CrimsonLow,
  )

@Composable
fun CompassTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = CompassTypography,
    content = content,
  )
}
