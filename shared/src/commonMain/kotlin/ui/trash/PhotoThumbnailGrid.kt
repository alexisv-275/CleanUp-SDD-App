package ui.trash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import model.Photo
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors

@Composable
fun PhotoThumbnailGrid(
    photos: List<Photo>,
    enabled: Boolean,
    onRecoverPhoto: (String) -> Unit,
    onPhotoClick: (Photo) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = photos,
            key = { it.id },
        ) { photo ->
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extendedColors.surfaceContainerHigh)
                    .clickable(enabled = enabled) { onPhotoClick(photo) },
            ) {
                AsyncImage(
                    model = photo.uri,
                    contentDescription = "Trashed photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clickable(enabled = enabled) { onRecoverPhoto(photo.id) },
                    shape = CircleShape,
                    color = extendedColors.surfaceLowest.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.35f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Recover photo",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PhotoThumbnailGridPreview() {
    CleanUpTheme {
        PhotoThumbnailGrid(
            photos = List(6) { Photo("$it", "", 0L, 750_000L) },
            enabled = true,
            onRecoverPhoto = {},
            modifier = Modifier
                .background(LocalCleanUpColors.current.surfaceContainer)
                .padding(16.dp),
        )
    }
}
