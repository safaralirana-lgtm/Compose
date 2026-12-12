package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.SignalCoralDark
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateObsidian
import com.example.ui.theme.SnowWhite
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  onSplashFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val needleAngle = remember { Animatable(-125f) }
  val contentAlpha = remember { Animatable(0f) }
  val loadingProgress = remember { Animatable(0f) }

  val infiniteTransition = rememberInfiniteTransition(label = "splash_orbit")
  val orbitRotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 14000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "orbit_rotation",
    )

  LaunchedEffect(Unit) {
    contentAlpha.animateTo(1f, animationSpec = tween(500))
  }

  LaunchedEffect(Unit) {
    needleAngle.animateTo(
      targetValue = 18f,
      animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
    )
    needleAngle.animateTo(
      targetValue = 0f,
      animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
    )
  }

  LaunchedEffect(Unit) {
    loadingProgress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 2250, easing = FastOutSlowInEasing),
    )
    delay(200)
    onSplashFinished()
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(SlateObsidian)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onSplashFinished,
        )
        .testTag("splash_screen"),
  ) {
    // Generated luxury astrolabe backdrop
    Image(
      painter = painterResource(id = R.drawable.img_splash_backdrop_1797076030392),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().alpha(0.72f),
    )

    // Soft scrim gradient for crisp foreground typography contrast
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  SlateObsidian.copy(alpha = 0.72f),
                  SlateObsidian.copy(alpha = 0.35f),
                  SlateObsidian.copy(alpha = 0.92f),
                )
            )
          )
    )

    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 24.dp, vertical = 20.dp)
          .alpha(contentAlpha.value),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top studio badge
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier.testTag("splash_built_with_badge"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = SkyCyan,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.built_with_studio),
            style = MaterialTheme.typography.labelMedium,
            color = SnowWhite,
          )
        }
      }

      // Center animated compass emblem & title
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Box(
          modifier = Modifier.size(164.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension * 0.46f
            val innerR = size.minDimension * 0.35f

            // Ambient center glow
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      SkyCyan.copy(alpha = 0.22f),
                      SignalCoralDark.copy(alpha = 0.08f),
                      Color.Transparent,
                    ),
                  center = center,
                  radius = outerR * 1.15f,
                ),
              radius = outerR * 1.15f,
              center = center,
            )

            // Rotating dashed precision ring
            rotate(degrees = orbitRotation, pivot = center) {
              for (deg in 0 until 360 step 15) {
                val rad = Math.toRadians(deg.toDouble())
                val len = if (deg % 45 == 0) 10.dp.toPx() else 5.dp.toPx()
                val start =
                  Offset(
                    x = center.x + (outerR - len) * kotlin.math.cos(rad).toFloat(),
                    y = center.y + (outerR - len) * kotlin.math.sin(rad).toFloat(),
                  )
                val end =
                  Offset(
                    x = center.x + outerR * kotlin.math.cos(rad).toFloat(),
                    y = center.y + outerR * kotlin.math.sin(rad).toFloat(),
                  )
                drawLine(
                  color =
                    if (deg % 90 == 0) {
                      SkyCyan.copy(alpha = 0.8f)
                    } else {
                      Color.White.copy(alpha = 0.28f)
                    },
                  start = start,
                  end = end,
                  strokeWidth = if (deg % 90 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
            }

            // Inner ring
            drawCircle(
              color = Color.White.copy(alpha = 0.16f),
              radius = innerR,
              center = center,
              style = Stroke(width = 1.5.dp.toPx()),
            )

            // Animated diamond compass needle
            rotate(degrees = needleAngle.value, pivot = center) {
              val needleHalfWidth = 13.dp.toPx()
              val tipLen = innerR * 0.92f

              val northHalf =
                Path().apply {
                  moveTo(center.x, center.y - tipLen)
                  lineTo(center.x + needleHalfWidth, center.y)
                  lineTo(center.x - needleHalfWidth, center.y)
                  close()
                }
              drawPath(path = northHalf, color = SignalCoralDark)

              val southHalf =
                Path().apply {
                  moveTo(center.x, center.y + tipLen)
                  lineTo(center.x + needleHalfWidth, center.y)
                  lineTo(center.x - needleHalfWidth, center.y)
                  close()
                }
              drawPath(path = southHalf, color = Color(0xFFE2E8F0))

              // Center jewel pivot
              drawCircle(
                color = SlateObsidian,
                radius = 5.5.dp.toPx(),
                center = center,
              )
              drawCircle(
                color = Color.White,
                radius = 2.5.dp.toPx(),
                center = center,
              )
            }
          }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = stringResource(R.string.title_compass),
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp, lineHeight = 48.sp),
            color = SnowWhite,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.splash_tagline),
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFCBD5E1),
            textAlign = TextAlign.Center,
          )
        }

        // Smooth loading bar
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.widthIn(max = 240.dp).padding(top = 8.dp),
        ) {
          LinearProgressIndicator(
            progress = { loadingProgress.value },
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
            color = SkyCyan,
            trackColor = Color.White.copy(alpha = 0.12f),
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(R.string.splash_loading),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8),
          )
        }
      }

      // Bottom studio attribution & Another App showcase card
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
      ) {
        Text(
          text = stringResource(R.string.created_by_studio),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = SnowWhite,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("splash_created_by_text"),
        )

        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color.White.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
          modifier = Modifier.fillMaxWidth().testTag("splash_another_app_card"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = SkyCyan.copy(alpha = 0.16f),
              modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Outlined.Mosque,
                  contentDescription = null,
                  tint = SkyCyan,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.another_app_label).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SkyCyan,
              )
              Text(
                text = stringResource(R.string.another_app_name),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = SnowWhite,
              )
            }
            Surface(
              shape = CircleShape,
              color = SignalCoralDark.copy(alpha = 0.18f),
            ) {
              Text(
                text = stringResource(R.string.studio_name),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFCA5A5),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }
  }
}
