package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sensor.CompassMath
import com.example.ui.theme.EmeraldGood
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CompassDial(
  azimuthDegrees: Float,
  pitchDegrees: Float,
  rollDegrees: Float,
  targetBearing: Int?,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val textMeasurer = rememberTextMeasurer()

  val northColor = colorScheme.primary
  val dialSurfaceColor = colorScheme.surface
  val dialElevatedColor = colorScheme.surfaceVariant
  val borderColor = colorScheme.outline
  val primaryTextColor = colorScheme.onSurface
  val mutedTextColor = colorScheme.onSurfaceVariant
  val targetColor = colorScheme.secondary

  val cardinalStyle =
    remember(primaryTextColor) {
      TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = primaryTextColor,
      )
    }
  val northStyle =
    remember(northColor) {
      TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = northColor,
      )
    }
  val intercardinalStyle =
    remember(mutedTextColor) {
      TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = mutedTextColor,
      )
    }
  val degreeLabelStyle =
    remember(mutedTextColor) {
      TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = mutedTextColor,
      )
    }

  val cardinalLabels =
    remember(northStyle, cardinalStyle, intercardinalStyle) {
      listOf(
        0f to textMeasurer.measure("N", northStyle),
        45f to textMeasurer.measure("NE", intercardinalStyle),
        90f to textMeasurer.measure("E", cardinalStyle),
        135f to textMeasurer.measure("SE", intercardinalStyle),
        180f to textMeasurer.measure("S", cardinalStyle),
        225f to textMeasurer.measure("SW", intercardinalStyle),
        270f to textMeasurer.measure("W", cardinalStyle),
        315f to textMeasurer.measure("NW", intercardinalStyle),
      )
    }

  val degreeLabels =
    remember(degreeLabelStyle) {
      (0 until 360 step 30).map { deg ->
        deg.toFloat() to textMeasurer.measure(deg.toString(), degreeLabelStyle)
      }
    }

  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .semantics {
          contentDescription = "Compass dial showing ${CompassMath.roundedDegrees(azimuthDegrees)} degrees"
        },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val radius = size.minDimension / 2f
      val center = Offset(size.width / 2f, size.height / 2f)

      val outerBezelRadius = radius * 0.94f
      val tickOuterRadius = radius * 0.89f
      val degreeTextRadius = radius * 0.72f
      val cardinalRadius = radius * 0.54f
      val levelRingRadius = radius * 0.24f

      // Subtle ambient dial background with depth gradient
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(dialElevatedColor, dialSurfaceColor),
            center = center,
            radius = outerBezelRadius,
          ),
        radius = outerBezelRadius,
        center = center,
      )

      // Outer metallic highlight bezel ring
      drawCircle(
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                borderColor.copy(alpha = 0.95f),
                borderColor.copy(alpha = 0.35f),
                targetColor.copy(alpha = 0.35f),
                borderColor.copy(alpha = 0.85f),
              ),
          ),
        radius = outerBezelRadius,
        center = center,
        style = Stroke(width = 2.5.dp.toPx()),
      )

      // Subtle inner precision ring
      drawCircle(
        color = borderColor.copy(alpha = 0.45f),
        radius = radius * 0.41f,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
      )

      // Target deviation arc in fixed screen space (between top lubber line and target bearing)
      if (targetBearing != null) {
        val delta = CompassMath.shortestAngleDelta(azimuthDegrees, targetBearing.toFloat())
        val absDelta = abs(delta)
        val arcColor = if (absDelta <= 3f) EmeraldGood else targetColor
        val arcRadius = outerBezelRadius - 3.dp.toPx()
        drawArc(
          color = arcColor.copy(alpha = 0.30f),
          startAngle = -90f,
          sweepAngle = delta,
          useCenter = false,
          topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
          size = Size(arcRadius * 2f, arcRadius * 2f),
          style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Butt),
        )
      }

      // Rotating compass rose (counter-rotated by azimuth so current heading aligns at 12 o'clock)
      rotate(degrees = -azimuthDegrees, pivot = center) {
        // Sculpted subtle 4-point directional star behind the level reticle
        val starOuter = radius * 0.40f
        val starInner = radius * 0.25f
        val starWidth = 8.dp.toPx()

        val northRay =
          Path().apply {
            moveTo(center.x, center.y - starOuter)
            lineTo(center.x + starWidth, center.y - starInner)
            lineTo(center.x - starWidth, center.y - starInner)
            close()
          }
        drawPath(path = northRay, color = northColor.copy(alpha = 0.85f))

        listOf(90f, 180f, 270f).forEach { dirDeg ->
          rotate(degrees = dirDeg, pivot = center) {
            val ray =
              Path().apply {
                moveTo(center.x, center.y - starOuter * 0.92f)
                lineTo(center.x + starWidth * 0.8f, center.y - starInner)
                lineTo(center.x - starWidth * 0.8f, center.y - starInner)
                close()
              }
            drawPath(path = ray, color = mutedTextColor.copy(alpha = 0.28f))
          }
        }
        // Degree tick marks every 2 degrees
        for (deg in 0 until 360 step 2) {
          val isMajor = deg % 30 == 0
          val isMedium = deg % 10 == 0
          val isNorth = deg == 0

          val tickLength =
            when {
              isMajor -> 14.dp.toPx()
              isMedium -> 9.dp.toPx()
              else -> 4.5.dp.toPx()
            }
          val strokeWidth =
            when {
              isNorth -> 3.dp.toPx()
              isMajor -> 2.dp.toPx()
              isMedium -> 1.4.dp.toPx()
              else -> 1.dp.toPx()
            }
          val tickColor =
            when {
              isNorth -> northColor
              isMajor -> primaryTextColor
              isMedium -> mutedTextColor.copy(alpha = 0.85f)
              else -> mutedTextColor.copy(alpha = 0.35f)
            }

          val angleRad = (deg - 90.0) * (PI / 180.0)
          val startX = center.x + (tickOuterRadius - tickLength) * cos(angleRad).toFloat()
          val startY = center.y + (tickOuterRadius - tickLength) * sin(angleRad).toFloat()
          val endX = center.x + tickOuterRadius * cos(angleRad).toFloat()
          val endY = center.y + tickOuterRadius * sin(angleRad).toFloat()

          drawLine(
            color = tickColor,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
          )
        }

        // North pointer triangle on the bezel
        val northTipY = center.y - tickOuterRadius - 2.dp.toPx()
        val northBaseY = center.y - tickOuterRadius + 10.dp.toPx()
        val northTriangle =
          Path().apply {
            moveTo(center.x, northTipY)
            lineTo(center.x - 5.dp.toPx(), northBaseY)
            lineTo(center.x + 5.dp.toPx(), northBaseY)
            close()
          }
        drawPath(path = northTriangle, color = northColor)

        // Degree numbers every 30° (rotated upright relative to screen)
        degreeLabels.forEach { (deg, layoutResult) ->
          val angleRad = (deg - 90.0) * (PI / 180.0)
          val textCenterX = center.x + degreeTextRadius * cos(angleRad).toFloat()
          val textCenterY = center.y + degreeTextRadius * sin(angleRad).toFloat()

          rotate(degrees = azimuthDegrees, pivot = Offset(textCenterX, textCenterY)) {
            drawText(
              textLayoutResult = layoutResult,
              topLeft =
                Offset(
                  x = textCenterX - layoutResult.size.width / 2f,
                  y = textCenterY - layoutResult.size.height / 2f,
                ),
            )
          }
        }

        // Cardinal & intercardinal labels (N, NE, E, SE, S, SW, W, NW)
        cardinalLabels.forEach { (deg, layoutResult) ->
          val labelRadius = if (deg % 90f == 0f) cardinalRadius else cardinalRadius * 1.04f
          val angleRad = (deg - 90.0) * (PI / 180.0)
          val textCenterX = center.x + labelRadius * cos(angleRad).toFloat()
          val textCenterY = center.y + labelRadius * sin(angleRad).toFloat()

          rotate(degrees = azimuthDegrees, pivot = Offset(textCenterX, textCenterY)) {
            drawText(
              textLayoutResult = layoutResult,
              topLeft =
                Offset(
                  x = textCenterX - layoutResult.size.width / 2f,
                  y = textCenterY - layoutResult.size.height / 2f,
                ),
            )
          }
        }

        // Target bearing marker pinned to the dial
        if (targetBearing != null) {
          val targetAngleRad = (targetBearing - 90.0) * (PI / 180.0)
          val markerOuterR = outerBezelRadius + 1.dp.toPx()
          val markerInnerR = tickOuterRadius - 14.dp.toPx()
          val startX = center.x + markerInnerR * cos(targetAngleRad).toFloat()
          val startY = center.y + markerInnerR * sin(targetAngleRad).toFloat()
          val endX = center.x + markerOuterR * cos(targetAngleRad).toFloat()
          val endY = center.y + markerOuterR * sin(targetAngleRad).toFloat()

          drawLine(
            color = targetColor,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
          )

          drawCircle(
            color = targetColor,
            radius = 5.dp.toPx(),
            center = Offset(endX, endY),
          )
        }
      }

      // Fixed center bubble level reticle
      val isLevel = abs(pitchDegrees) <= 3f && abs(rollDegrees) <= 3f
      val levelAccent = if (isLevel) EmeraldGood else mutedTextColor.copy(alpha = 0.65f)

      drawCircle(
        color = borderColor,
        radius = levelRingRadius,
        center = center,
        style = Stroke(width = 1.5.dp.toPx()),
      )

      // Crosshairs inside level ring
      val crossLen = levelRingRadius * 0.45f
      drawLine(
        color = borderColor.copy(alpha = 0.7f),
        start = Offset(center.x - crossLen, center.y),
        end = Offset(center.x + crossLen, center.y),
        strokeWidth = 1.dp.toPx(),
      )
      drawLine(
        color = borderColor.copy(alpha = 0.7f),
        start = Offset(center.x, center.y - crossLen),
        end = Offset(center.x, center.y + crossLen),
        strokeWidth = 1.dp.toPx(),
      )

      // Tilt bubble dot
      val maxTiltOffset = levelRingRadius * 0.65f
      val normalizedRoll = (rollDegrees / 35f).coerceIn(-1f, 1f)
      val normalizedPitch = (pitchDegrees / 35f).coerceIn(-1f, 1f)
      val bubbleCenter =
        Offset(
          x = center.x - normalizedRoll * maxTiltOffset,
          y = center.y - normalizedPitch * maxTiltOffset,
        )

      drawCircle(
        color = levelAccent.copy(alpha = 0.22f),
        radius = 12.dp.toPx(),
        center = bubbleCenter,
      )
      drawCircle(
        color = levelAccent,
        radius = 5.5.dp.toPx(),
        center = bubbleCenter,
      )

      // Fixed top lubber line (phone forward heading indicator)
      val lubberTop = center.y - outerBezelRadius - 12.dp.toPx()
      val lubberBottom = center.y - tickOuterRadius + 6.dp.toPx()
      drawLine(
        color = northColor,
        start = Offset(center.x, lubberTop),
        end = Offset(center.x, lubberBottom),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
      // Small crown cap above lubber line
      drawCircle(
        color = Color.White,
        radius = 2.5.dp.toPx(),
        center = Offset(center.x, lubberTop + 1.dp.toPx()),
      )
      drawCircle(
        color = northColor,
        radius = 4.dp.toPx(),
        center = Offset(center.x, lubberTop + 1.dp.toPx()),
        style = Stroke(width = 2.dp.toPx()),
      )
    }
  }
}
