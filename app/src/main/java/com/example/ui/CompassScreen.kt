package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.sensor.CardinalDirection
import com.example.sensor.SensorAccuracy
import com.example.ui.components.CalibrationSheet
import com.example.ui.components.CompassDial
import com.example.ui.components.StudioInfoSheet
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonLow
import com.example.ui.theme.EmeraldGood
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun CompassScreen(
  uiState: CompassUiState,
  onToggleTargetBearing: () -> Unit,
  onToggleTheme: () -> Unit,
  onToggleHaptics: () -> Unit,
  onOpenCalibration: () -> Unit,
  onDismissCalibration: () -> Unit,
  onOpenStudioInfo: () -> Unit,
  onDismissStudioInfo: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val haptics = LocalHapticFeedback.current

  var previousCardinal by remember { mutableStateOf(uiState.cardinalDirection) }
  LaunchedEffect(uiState.cardinalDirection, uiState.isHapticsEnabled, uiState.isSensorAvailable) {
    if (uiState.isSensorAvailable && uiState.isHapticsEnabled && uiState.cardinalDirection != previousCardinal) {
      val isMajorCardinal =
        uiState.cardinalDirection in
          setOf(
            CardinalDirection.N,
            CardinalDirection.E,
            CardinalDirection.S,
            CardinalDirection.W,
          )
      if (isMajorCardinal) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      }
    }
    previousCardinal = uiState.cardinalDirection
  }

  val backgroundBrush =
    Brush.verticalGradient(
      colors =
        listOf(
          colorScheme.background,
          colorScheme.surface.copy(alpha = 0.88f),
          colorScheme.background,
        )
    )

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(backgroundBrush)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
      val isWideLayout = maxWidth > 620.dp && maxWidth > maxHeight

      if (isWideLayout) {
        val dialMaxSize = min(maxHeight - 24.dp, maxWidth * 0.46f)
        Row(
          modifier = Modifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          Box(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentAlignment = Alignment.Center,
          ) {
            CompassDial(
              azimuthDegrees = uiState.azimuthDegrees,
              pitchDegrees = uiState.pitchDegrees,
              rollDegrees = uiState.rollDegrees,
              targetBearing = uiState.targetBearing,
              modifier =
                Modifier
                  .size(dialMaxSize)
                  .clip(CircleShape)
                  .clickable(onClick = onToggleTargetBearing)
                  .testTag("compass_dial"),
            )
          }

          Spacer(modifier = Modifier.width(24.dp))

          Column(
            modifier = Modifier.weight(1f).widthIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            TopHeaderBar(
              isDarkMode = uiState.isDarkMode,
              isHapticsEnabled = uiState.isHapticsEnabled,
              onToggleTheme = onToggleTheme,
              onToggleHaptics = onToggleHaptics,
              onOpenStudioInfo = onOpenStudioInfo,
            )

            HeadingReadoutSection(uiState = uiState)

            if (!uiState.isSensorAvailable) {
              SensorUnavailableCard()
            }

            TelemetryRow(
              uiState = uiState,
              onOpenCalibration = onOpenCalibration,
            )

            BearingLockButton(
              targetBearing = uiState.targetBearing,
              onToggleTargetBearing = onToggleTargetBearing,
            )

            StudioFooterChip(onClick = onOpenStudioInfo)
          }
        }
      } else {
        val dialSize = min(maxWidth - 16.dp, maxHeight * 0.43f)
        Column(
          modifier = Modifier.fillMaxSize().widthIn(max = 540.dp).align(Alignment.Center),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          TopHeaderBar(
            isDarkMode = uiState.isDarkMode,
            isHapticsEnabled = uiState.isHapticsEnabled,
            onToggleTheme = onToggleTheme,
            onToggleHaptics = onToggleHaptics,
            onOpenStudioInfo = onOpenStudioInfo,
          )

          HeadingReadoutSection(uiState = uiState)

          Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            CompassDial(
              azimuthDegrees = uiState.azimuthDegrees,
              pitchDegrees = uiState.pitchDegrees,
              rollDegrees = uiState.rollDegrees,
              targetBearing = uiState.targetBearing,
              modifier =
                Modifier
                  .size(dialSize)
                  .clip(CircleShape)
                  .clickable(onClick = onToggleTargetBearing)
                  .testTag("compass_dial"),
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            AnimatedVisibility(
              visible = !uiState.isSensorAvailable,
              enter = fadeIn(),
              exit = fadeOut(),
            ) {
              SensorUnavailableCard()
            }

            TelemetryRow(
              uiState = uiState,
              onOpenCalibration = onOpenCalibration,
            )

            BearingLockButton(
              targetBearing = uiState.targetBearing,
              onToggleTargetBearing = onToggleTargetBearing,
            )

            StudioFooterChip(onClick = onOpenStudioInfo)
          }
        }
      }
    }
  }

  if (uiState.showCalibrationSheet) {
    CalibrationSheet(onDismiss = onDismissCalibration)
  }

  if (uiState.showStudioSheet) {
    StudioInfoSheet(onDismiss = onDismissStudioInfo)
  }
}

@Composable
private fun TopHeaderBar(
  isDarkMode: Boolean,
  isHapticsEnabled: Boolean,
  onToggleTheme: () -> Unit,
  onToggleHaptics: () -> Unit,
  onOpenStudioInfo: () -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = colorScheme.surface.copy(alpha = 0.78f),
    border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenStudioInfo)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag("header_studio_button"),
      ) {
        Surface(
          shape = CircleShape,
          color = colorScheme.primary.copy(alpha = 0.16f),
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.Explore,
              contentDescription = null,
              tint = colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = stringResource(R.string.title_compass),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.studio_name),
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.secondary,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
        IconButton(
          onClick = onOpenStudioInfo,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("studio_info_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = stringResource(R.string.action_studio_info),
            tint = colorScheme.secondary,
          )
        }

        IconButton(
          onClick = onToggleHaptics,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_haptics_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Vibration,
            contentDescription = stringResource(R.string.action_toggle_haptics),
            tint =
              if (isHapticsEnabled) {
                colorScheme.onSurface
              } else {
                colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
              },
          )
        }

        IconButton(
          onClick = onToggleTheme,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_theme_button"),
        ) {
          Icon(
            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = stringResource(R.string.action_toggle_theme),
            tint = colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun HeadingReadoutSection(uiState: CompassUiState) {
  val colorScheme = MaterialTheme.colorScheme
  val cardinalFullName = cardinalName(uiState.cardinalDirection)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.Center,
    ) {
      Text(
        text = "${uiState.displayDegrees}°",
        style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
        color = colorScheme.onBackground,
        modifier = Modifier.testTag("heading_degrees_text"),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Surface(
        shape = RoundedCornerShape(10.dp),
        color =
          if (uiState.cardinalDirection == CardinalDirection.N) {
            colorScheme.primary.copy(alpha = 0.16f)
          } else {
            colorScheme.surfaceVariant
          },
        modifier = Modifier.padding(bottom = 10.dp),
      ) {
        Text(
          text = "${uiState.cardinalDirection.abbreviation} • $cardinalFullName",
          style = MaterialTheme.typography.labelLarge,
          color =
            if (uiState.cardinalDirection == CardinalDirection.N) {
              colorScheme.primary
            } else {
              colorScheme.onSurface
            },
          modifier =
            Modifier
              .padding(horizontal = 10.dp, vertical = 5.dp)
              .testTag("cardinal_direction_text"),
        )
      }
    }

    val target = uiState.targetBearing
    val delta = uiState.targetDeltaDegrees
    if (target != null && delta != null) {
      Spacer(modifier = Modifier.height(6.dp))
      val absDelta = abs(delta)
      val isAligned = absDelta <= 3
      val guidanceLabel =
        when {
          isAligned -> stringResource(R.string.on_target)
          delta > 0 -> stringResource(R.string.turn_right_format, absDelta)
          else -> stringResource(R.string.turn_left_format, absDelta)
        }
      Surface(
        shape = CircleShape,
        color =
          if (isAligned) {
            EmeraldGood.copy(alpha = 0.18f)
          } else {
            colorScheme.secondary.copy(alpha = 0.15f)
          },
        border =
          BorderStroke(
            width = 1.dp,
            color = if (isAligned) EmeraldGood else colorScheme.secondary.copy(alpha = 0.5f),
          ),
        modifier = Modifier.testTag("target_guidance_badge"),
      ) {
        Text(
          text = "${stringResource(R.string.target_bearing_format, target)}  •  $guidanceLabel",
          style = MaterialTheme.typography.labelMedium,
          color = if (isAligned) EmeraldGood else colorScheme.secondary,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun TelemetryRow(
  uiState: CompassUiState,
  onOpenCalibration: () -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  val (accuracyText, accuracyColor) =
    when (uiState.accuracy) {
      SensorAccuracy.HIGH -> stringResource(R.string.accuracy_high) to EmeraldGood
      SensorAccuracy.MEDIUM -> stringResource(R.string.accuracy_medium) to AmberWarn
      SensorAccuracy.LOW -> stringResource(R.string.accuracy_low) to CrimsonLow
      SensorAccuracy.UNRELIABLE -> stringResource(R.string.accuracy_unreliable) to CrimsonLow
      SensorAccuracy.UNAVAILABLE -> stringResource(R.string.accuracy_low) to CrimsonLow
    }

  val totalTiltDeg = hypot(uiState.pitchDegrees, uiState.rollDegrees).roundToInt()
  val fieldText =
    if (uiState.magneticStrengthUt > 0f) {
      "${uiState.magneticStrengthUt.roundToInt()} µT"
    } else {
      "-- µT"
    }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      onClick = onOpenCalibration,
      shape = RoundedCornerShape(16.dp),
      color = colorScheme.surface,
      border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.7f)),
      modifier =
        Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("calibration_status_card"),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(R.string.accuracy_label),
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = stringResource(R.string.action_calibration_guide),
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accuracyColor)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = accuracyText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            maxLines = 1,
          )
        }
      }
    }

    TelemetryStatCard(
      label = stringResource(R.string.field_strength_label),
      value = fieldText,
      valueColor = colorScheme.onSurface,
      modifier = Modifier.weight(1f).testTag("magnetic_field_card"),
    )

    TelemetryStatCard(
      label = stringResource(R.string.tilt_label),
      value = if (totalTiltDeg <= 2) "0°" else "${totalTiltDeg}°",
      valueColor = if (totalTiltDeg <= 3) EmeraldGood else colorScheme.onSurface,
      modifier = Modifier.weight(0.8f).testTag("tilt_level_card"),
    )
  }
}

@Composable
private fun TelemetryStatCard(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = colorScheme.surface,
    border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.7f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun BearingLockButton(
  targetBearing: Int?,
  onToggleTargetBearing: () -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  if (targetBearing == null) {
    Button(
      onClick = onToggleTargetBearing,
      shape = RoundedCornerShape(16.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = colorScheme.primary,
          contentColor = colorScheme.onPrimary,
        ),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("lock_bearing_button"),
    ) {
      Icon(
        imageVector = Icons.Filled.GpsFixed,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.action_lock_bearing),
        style = MaterialTheme.typography.titleMedium,
      )
    }
  } else {
    FilledTonalButton(
      onClick = onToggleTargetBearing,
      shape = RoundedCornerShape(16.dp),
      colors =
        ButtonDefaults.filledTonalButtonColors(
          containerColor = colorScheme.secondary.copy(alpha = 0.18f),
          contentColor = colorScheme.secondary,
        ),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("clear_bearing_button"),
    ) {
      Icon(
        imageVector = Icons.Filled.Close,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.action_clear_bearing),
        style = MaterialTheme.typography.titleMedium,
      )
    }
  }
}

@Composable
private fun StudioFooterChip(onClick: () -> Unit) {
  val colorScheme = MaterialTheme.colorScheme
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = colorScheme.surface.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.45f)),
    modifier = Modifier.testTag("studio_footer_chip"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = stringResource(R.string.created_by_studio),
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.onSurfaceVariant,
      )
      Text(
        text = "•",
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.secondary,
      )
      Text(
        text = stringResource(R.string.studio_app_today_prayer),
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.secondary,
      )
    }
  }
}

@Composable
private fun SensorUnavailableCard() {
  val colorScheme = MaterialTheme.colorScheme
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = CrimsonLow.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, CrimsonLow.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().testTag("sensor_unavailable_card"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Outlined.WarningAmber,
        contentDescription = null,
        tint = CrimsonLow,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = stringResource(R.string.sensor_unavailable_title),
          style = MaterialTheme.typography.labelLarge,
          color = colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.sensor_unavailable_desc),
          style = MaterialTheme.typography.bodyMedium,
          color = colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun cardinalName(direction: CardinalDirection): String =
  when (direction) {
    CardinalDirection.N -> stringResource(R.string.direction_n)
    CardinalDirection.NE -> stringResource(R.string.direction_ne)
    CardinalDirection.E -> stringResource(R.string.direction_e)
    CardinalDirection.SE -> stringResource(R.string.direction_se)
    CardinalDirection.S -> stringResource(R.string.direction_s)
    CardinalDirection.SW -> stringResource(R.string.direction_sw)
    CardinalDirection.W -> stringResource(R.string.direction_w)
    CardinalDirection.NW -> stringResource(R.string.direction_nw)
  }
