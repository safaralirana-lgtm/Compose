package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.WbTwilight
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioInfoSheet(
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
    modifier = modifier.testTag("studio_info_sheet"),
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
      Surface(
        shape = CircleShape,
        color = colorScheme.primary.copy(alpha = 0.14f),
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(28.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = stringResource(R.string.studio_name),
        style = MaterialTheme.typography.headlineMedium,
        color = colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.created_by_ryaan),
        style = MaterialTheme.typography.labelLarge,
        color = colorScheme.secondary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.studio_sheet_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = stringResource(R.string.studio_featured_title),
        style = MaterialTheme.typography.labelMedium,
        color = colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(10.dp))

      StudioAppItemCard(
        icon = Icons.Outlined.WbTwilight,
        title = stringResource(R.string.studio_app_today_prayer),
        description = stringResource(R.string.studio_app_today_prayer_desc),
        badge = stringResource(R.string.studio_name),
      )

      Spacer(modifier = Modifier.height(10.dp))

      StudioAppItemCard(
        icon = Icons.Outlined.Mosque,
        title = stringResource(R.string.studio_app_ryaan_islamic),
        description = stringResource(R.string.studio_app_ryaan_islamic_desc),
        badge = stringResource(R.string.studio_name),
      )

      Spacer(modifier = Modifier.height(10.dp))

      StudioAppItemCard(
        icon = Icons.Outlined.Explore,
        title = stringResource(R.string.title_compass),
        description = stringResource(R.string.built_with_studio),
        badge = stringResource(R.string.created_by_ryaan),
      )

      Spacer(modifier = Modifier.height(22.dp))

      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("studio_sheet_done_button"),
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
private fun StudioAppItemCard(
  icon: ImageVector,
  title: String,
  description: String,
  badge: String,
) {
  val colorScheme = MaterialTheme.colorScheme
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = colorScheme.surfaceVariant.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.secondary.copy(alpha = 0.15f),
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colorScheme.secondary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            color = colorScheme.onSurface,
          )
          Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.primary,
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
          color = colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
