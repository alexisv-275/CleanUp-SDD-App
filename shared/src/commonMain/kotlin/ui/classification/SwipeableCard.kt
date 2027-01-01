package ui.classification

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import model.Photo
import presentation.ClassificationViewModel
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors
import kotlin.math.abs

enum class SwipeDirection {
    LEFT,
    RIGHT,
}

@Composable
fun SwipeableCardStack(
    activePhoto: Photo,
    nextPhoto: Photo?,
    programmaticSwipe: SwipeDirection?,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onCardTap: () -> Unit,
    onAnimationStarted: () -> Unit,
    onAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val scope = rememberCoroutineScope()
    var cardWidthPx by remember { mutableFloatStateOf(1f) }
    val offsetX = remember(activePhoto.id) { Animatable(0f) }

    val thresholdFraction = ClassificationViewModel.SWIPE_THRESHOLD_FRACTION

    LaunchedEffect(activePhoto.id, programmaticSwipe) {
        val direction = programmaticSwipe ?: return@LaunchedEffect
        val targetX = if (direction == SwipeDirection.LEFT) {
            -(cardWidthPx * 1.35f)
        } else {
            cardWidthPx * 1.35f
        }
        var completed = false
        try {
            onAnimationStarted()
            offsetX.animateTo(
                targetValue = targetX,
                animationSpec = tween(durationMillis = 220),
            )
            completed = true
        } finally {
            onAnimationFinished()
        }
        if (completed) {
            if (direction == SwipeDirection.LEFT) {
                onSwipeLeft()
            } else {
                onSwipeRight()
            }
        }
    }

    val dragProgress = (offsetX.value / (cardWidthPx * thresholdFraction).coerceAtLeast(1f))
        .coerceIn(-1f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                if (size.width > 0) cardWidthPx = size.width.toFloat()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (nextPhoto != null) {
            val peekScale = 0.94f + (0.06f * abs(dragProgress))
            val peekAlpha = 0.65f + (0.35f * abs(dragProgress))
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(peekScale)
                    .alpha(peekAlpha),
                shape = RoundedCornerShape(24.dp),
                color = extendedColors.surfaceLow,
                border = BorderStroke(1.dp, extendedColors.outlineVariant),
            ) {
                AsyncImage(
                    model = nextPhoto.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp)),
                )
            }
        }

        val rotationDegrees = (offsetX.value / cardWidthPx.coerceAtLeast(1f)) * 11f
        val deleteAlpha = (-dragProgress).coerceIn(0f, 1f)
        val keepAlpha = dragProgress.coerceIn(0f, 1f)

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = offsetX.value
                    rotationZ = rotationDegrees
                }
                .pointerInput(activePhoto.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val thresholdPx = cardWidthPx * thresholdFraction
                            when {
                                offsetX.value <= -thresholdPx -> {
                                    scope.launch {
                                        var completed = false
                                        try {
                                            onAnimationStarted()
                                            offsetX.animateTo(
                                                targetValue = -(cardWidthPx * 1.35f),
                                                animationSpec = tween(durationMillis = 200),
                                            )
                                            completed = true
                                        } finally {
                                            onAnimationFinished()
                                        }
                                        if (completed) {
                                            onSwipeLeft()
                                        }
                                    }
                                }

                                offsetX.value >= thresholdPx -> {
                                    scope.launch {
                                        var completed = false
                                        try {
                                            onAnimationStarted()
                                            offsetX.animateTo(
                                                targetValue = cardWidthPx * 1.35f,
                                                animationSpec = tween(durationMillis = 200),
                                            )
                                            completed = true
                                        } finally {
                                            onAnimationFinished()
                                        }
                                        if (completed) {
                                            onSwipeRight()
                                        }
                                    }
                                }

                                else -> {
                                    scope.launch {
                                        offsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium,
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(0f, animationSpec = spring())
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount)
                            }
                        },
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCardTap,
                ),
            shape = RoundedCornerShape(24.dp),
            color = extendedColors.surfaceLow,
            border = BorderStroke(1.dp, extendedColors.outlineVariant),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = activePhoto.uri,
                    contentDescription = "Photo to classify",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp)),
                )

                if (deleteAlpha > 0.05f) {
                    SwipeStampBadge(
                        text = "DELETE",
                        borderColor = extendedColors.trash,
                        backgroundColor = extendedColors.trashContainer.copy(alpha = 0.88f),
                        textColor = extendedColors.trash,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(20.dp)
                            .alpha(deleteAlpha),
                    )
                }

                if (keepAlpha > 0.05f) {
                    SwipeStampBadge(
                        text = "KEEP",
                        borderColor = extendedColors.keep,
                        backgroundColor = extendedColors.keepContainer.copy(alpha = 0.88f),
                        textColor = extendedColors.keep,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(20.dp)
                            .alpha(keepAlpha),
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeStampBadge(
    text: String,
    borderColor: Color,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = backgroundColor,
        border = BorderStroke(2.dp, borderColor),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
            ),
            color = textColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Preview
@Composable
private fun SwipeableCardStackPreview() {
    CleanUpTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
        ) {
            SwipeableCardStack(
                activePhoto = Photo("1", "", 0L, 2_400_000L),
                nextPhoto = Photo("2", "", 0L, 1_800_000L),
                programmaticSwipe = null,
                onSwipeLeft = {},
                onSwipeRight = {},
                onCardTap = {},
                onAnimationStarted = {},
                onAnimationFinished = {},
            )
        }
    }
}
