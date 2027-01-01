package ui.classification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import model.Photo
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors
import ui.theme.TabularMonoSmall
import ui.util.formatBytes
import ui.util.formatMonthYear

@Composable
fun FullscreenPhotoModal(
    photo: Photo,
    month: Int,
    year: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(extendedColors.surfaceLowest)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        AsyncImage(
            model = photo.uri,
            contentDescription = "Fullscreen photo preview",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = extendedColors.surfaceContainer.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, extendedColors.outlineVariant),
            ) {
                Text(
                    text = "${formatMonthYear(month, year)} • ${formatBytes(photo.sizeBytes)}",
                    style = TabularMonoSmall,
                    color = colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }

            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onDismiss),
                shape = CircleShape,
                color = extendedColors.surfaceContainer.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, extendedColors.outlineVariant),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close fullscreen",
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            shape = CircleShape,
            color = extendedColors.surfaceContainer.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, extendedColors.outlineVariant),
        ) {
            Text(
                text = "Tap anywhere to close",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}

@Preview
@Composable
private fun FullscreenPhotoModalPreview() {
    CleanUpTheme {
        FullscreenPhotoModal(
            photo = Photo("1", "", 0L, 2_516_582L),
            month = 12,
            year = 2026,
            onDismiss = {},
        )
    }
}
