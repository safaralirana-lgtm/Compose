package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalibrationSheet(
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val colorScheme = MaterialTheme.colorScheme

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colorScheme.surface,
    contentColor = colorScheme.onSurface,
    modifier = modifier.testTag("calibration_sheet"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.calibration_title),
        style = MaterialTheme.typography.headlineMedium,
        color = colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.calibration_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Figure-8 motion illustration
      Surface(
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().height(110.dp),
      ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val rx = size.width * 0.24f
          val ry = size.height * 0.30f

          val figureEightPath =
            Path().apply {
              moveTo(cx, cy)
              cubicTo(cx - rx * 0.6f, cy - ry * 1.4f, cx - rx * 1.3f, cy - ry * 1.2f, cx - rx, cy)
              cubicTo(cx - rx * 0.7f, cy + ry * 1.2f, cx - rx * 0.3f, cy + ry * 1.1f, cx, cy)
              cubicTo(cx + rx * 0.3f, cy - ry * 1.1f, cx + rx * 0.7f, cy - ry * 1.2f, cx + rx, cy)
              cubicTo(cx + rx * 1.3f, cy + ry * 1.2f, cx + rx * 0.6f, cy + ry * 1.4f, cx, cy)
            }

          drawPath(
            path = figureEightPath,
            color = colorScheme.secondary,
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
          )
          drawCircle(
            color = colorScheme.primary,
            radius = 6.dp.toPx(),
            center = Offset(cx, cy),
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      CalibrationTipRow(
        icon = Icons.Outlined.Explore,
        text = stringResource(R.string.calibration_tip_1),
      )
      Spacer(modifier = Modifier.height(12.dp))
      CalibrationTipRow(
        icon = Icons.Outlined.Sensors,
        text = stringResource(R.string.calibration_tip_2),
      )
      Spacer(modifier = Modifier.height(12.dp))
      CalibrationTipRow(
        icon = Icons.Outlined.Straighten,
        text = stringResource(R.string.calibration_tip_3),
      )

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("calibration_done_button"),
      ) {
        Text(
          text = stringResource(R.string.action_done),
          style = MaterialTheme.typography.titleMedium,
        )
      }
    }
  }
}

@Composable
private fun CalibrationTipRow(
  icon: ImageVector,
  text: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Start,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.secondary,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
