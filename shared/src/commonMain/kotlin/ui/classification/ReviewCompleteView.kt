package ui.classification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ui.theme.CleanUpSpacing
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors
import ui.theme.TabularMonoSmall
import ui.util.formatBytes

@Composable
fun ReviewCompleteView(
    keptCount: Int,
    trashCount: Int,
    trashBytes: Long,
    onReviewTrashClick: () -> Unit,
    onReviewAgainClick: () -> Unit,
    onBackToGalleryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalCleanUpColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = CleanUpSpacing.pageMargin),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = extendedColors.surfaceContainer,
            border = BorderStroke(1.dp, extendedColors.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = extendedColors.keepContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = extendedColors.keep,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "All photos reviewed!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(10.dp))

                val summaryText = if (trashCount > 0) {
                    "$keptCount kept • $trashCount in trash • ${formatBytes(trashBytes)}"
                } else {
                    "$keptCount kept • This month is spotless!"
                }

                Text(
                    text = summaryText,
                    style = TabularMonoSmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(28.dp))

                if (trashCount > 0) {
                    Button(
                        onClick = onReviewTrashClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary,
                        ),
                    ) {
                        Text(
                            text = "Review Trash ($trashCount • ${formatBytes(trashBytes)})",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                } else {
                    Button(
                        onClick = onBackToGalleryClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary,
                        ),
                    ) {
                        Text(
                            text = "Back to Gallery",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = onReviewAgainClick) {
                    Text(
                        text = "Review again",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ReviewCompleteWithTrashPreview() {
    CleanUpTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            ReviewCompleteView(
                keptCount = 244,
                trashCount = 6,
                trashBytes = 4_718_592L,
                onReviewTrashClick = {},
                onReviewAgainClick = {},
                onBackToGalleryClick = {},
            )
        }
    }
}
