package ui.gallery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import presentation.MonthSummaryUi
import ui.theme.CleanUpSpacing
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors
import ui.theme.TabularMonoSmall
import ui.util.formatBytes
import ui.util.formatMonthYear

@Composable
fun MonthCard(
    month: MonthSummaryUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.surfaceContainer,
        border = BorderStroke(1.dp, extendedColors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CleanUpSpacing.gutterMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extendedColors.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                if (month.latestPhotoUri != null) {
                    AsyncImage(
                        model = month.latestPhotoUri,
                        contentDescription = formatMonthYear(month.month, month.year),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Photo,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = formatMonthYear(month.month, month.year),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = "${month.reviewedCount}/${month.totalPhotos} photos • ${formatBytes(month.totalSizeBytes)}",
                    style = TabularMonoSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (month.trashedCount > 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = CircleShape,
                        color = extendedColors.trashContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = extendedColors.trash,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "${month.trashedCount} in trash",
                                style = MaterialTheme.typography.labelSmall,
                                color = extendedColors.onTrashContainer,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            MonthProgressRing(
                progressPercent = month.progressPercent,
                isCompleted = month.isCompleted,
            )
        }
    }
}

@Composable
private fun MonthProgressRing(
    progressPercent: Int,
    isCompleted: Boolean,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme

    if (isCompleted) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(extendedColors.keepContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Completed",
                tint = extendedColors.keep,
                modifier = Modifier.size(24.dp),
            )
        }
    } else {
        val sweepAngle = (progressPercent.coerceIn(0, 100) / 100f) * 360f
        val trackColor = extendedColors.outlineVariant
        val progressColor = colorScheme.primary

        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                val strokeWidth = 4.dp.toPx()
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                if (sweepAngle > 0f) {
                    drawArc(
                        color = progressColor,
                        startAngle = -90f,
                        sweepAngle = sweepAngle.coerceAtLeast(8f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            }
            Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = colorScheme.onSurface,
            )
        }
    }
}

@Preview
@Composable
private fun MonthCardPreview() {
    CleanUpTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MonthCard(
                month = MonthSummaryUi(
                    month = 12,
                    year = 2026,
                    latestPhotoUri = null,
                    totalPhotos = 249,
                    reviewedCount = 6,
                    trashedCount = 6,
                    totalSizeBytes = 385_351_680L,
                    trashedSizeBytes = 4_718_592L,
                    progressPercent = 2,
                    isCompleted = false,
                ),
                onClick = {},
            )
            MonthCard(
                month = MonthSummaryUi(
                    month = 10,
                    year = 2026,
                    latestPhotoUri = null,
                    totalPhotos = 115,
                    reviewedCount = 115,
                    trashedCount = 0,
                    totalSizeBytes = 141_348_044L,
                    trashedSizeBytes = 0L,
                    progressPercent = 100,
                    isCompleted = true,
                ),
                onClick = {},
            )
            MonthCard(
                month = MonthSummaryUi(
                    month = 8,
                    year = 2026,
                    latestPhotoUri = null,
                    totalPhotos = 204,
                    reviewedCount = 0,
                    trashedCount = 0,
                    totalSizeBytes = 331_874_304L,
                    trashedSizeBytes = 0L,
                    progressPercent = 0,
                    isCompleted = false,
                ),
                onClick = {},
            )
        }
    }
}
