package com.gametinder.app.presentation.discover

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.MediaSlide
import com.gametinder.app.domain.model.SwipeStatus
import com.gametinder.app.presentation.components.ShowroomVideoPlayer
import com.gametinder.app.presentation.components.shimmerBrush
import com.gametinder.app.presentation.theme.GameTinderColors
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwipeableGameCard(
    game: GameCard,
    isTopCard: Boolean,
    programmaticSwipe: SwipeStatus?,
    onSwiped: (SwipeStatus) -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
    val swipeThreshold = screenWidthPx * 0.30f

    val offsetX = remember(game.id) { Animatable(0f) }
    var currentSlideIndex by remember(game.id) { mutableIntStateOf(0) }
    val slides = remember(game.id) { game.allSlides }
    val safeIndex = currentSlideIndex.coerceIn(0, (slides.size - 1).coerceAtLeast(0))

    LaunchedEffect(programmaticSwipe, isTopCard) {
        if (isTopCard && programmaticSwipe != null) {
            val targetX = if (programmaticSwipe == SwipeStatus.LIKED) screenWidthPx * 1.45f else -screenWidthPx * 1.45f
            offsetX.animateTo(targetX, tween(durationMillis = 260))
            onSwiped(programmaticSwipe)
        }
    }

    val rotationDeg = (offsetX.value / screenWidthPx) * 14f
    val likeAlpha = ((offsetX.value / swipeThreshold).coerceIn(0f, 1f))
    val skipAlpha = ((-offsetX.value / swipeThreshold).coerceIn(0f, 1f))

    val cardShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(offsetX.value.roundToInt(), (abs(offsetX.value) * 0.04f).roundToInt()) }
            .rotate(rotationDeg)
            .clip(cardShape)
            .background(GameTinderColors.Surface)
            .border(
                width = 1.dp,
                color = when {
                    likeAlpha > 0.15f -> GameTinderColors.LikeGreen.copy(alpha = likeAlpha)
                    skipAlpha > 0.15f -> GameTinderColors.SkipRed.copy(alpha = skipAlpha)
                    else -> GameTinderColors.Outline.copy(alpha = 0.7f)
                },
                shape = cardShape
            )
            .then(
                if (isTopCard) {
                    Modifier.pointerInput(game.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    when {
                                        offsetX.value > swipeThreshold -> {
                                            offsetX.animateTo(screenWidthPx * 1.45f, tween(220))
                                            onSwiped(SwipeStatus.LIKED)
                                        }
                                        offsetX.value < -swipeThreshold -> {
                                            offsetX.animateTo(-screenWidthPx * 1.45f, tween(220))
                                            onSwiped(SwipeStatus.SKIPPED)
                                        }
                                        else -> {
                                            offsetX.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch { offsetX.animateTo(0f, spring()) }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        // 1. Media Showroom Slide
        when (val slide = slides[safeIndex]) {
            is MediaSlide.Image -> {
                SubcomposeAsyncImage(
                    model = slide.url,
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(shimmerBrush())
                        )
                    },
                    error = {
                        GameMediaPlaceholder(title = game.title)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            is MediaSlide.Video -> {
                ShowroomVideoPlayer(
                    videoUrl = slide.url,
                    isActive = isTopCard,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is MediaSlide.Placeholder -> {
                GameMediaPlaceholder(title = slide.title)
            }
        }

        // 2. Top gradient scrim + Stories progress bars
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .background(GameTinderColors.CardTopScrim)
                .align(Alignment.TopCenter)
        )

        if (slides.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                slides.forEachIndexed { idx, slide ->
                    val isSelected = idx == safeIndex
                    val isPassed = idx < safeIndex
                    val isVideo = slide is MediaSlide.Video
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isSelected) 4.dp else 3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                when {
                                    isSelected && isVideo -> GameTinderColors.ElectricCyan
                                    isSelected -> Color.White
                                    isPassed -> Color.White.copy(alpha = 0.72f)
                                    isVideo -> GameTinderColors.ElectricCyan.copy(alpha = 0.45f)
                                    else -> Color.White.copy(alpha = 0.30f)
                                }
                            )
                    )
                }
            }
        }

        // Subtle video indicator badge when a trailer exists on another slide
        if (game.videoUrl != null && slides[safeIndex] !is MediaSlide.Video) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 28.dp, end = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.58f))
                    .border(1.dp, GameTinderColors.ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .clickable {
                        val vidIdx = slides.indexOfFirst { it is MediaSlide.Video }
                        if (vidIdx >= 0) currentSlideIndex = vidIdx
                    }
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Трейлер",
                    tint = GameTinderColors.ElectricCyan,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Видео",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }
        }

        // 3. Tap Left / Right zones on media area to flip Showroom slides
        if (isTopCard && slides.size > 1) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.60f)
                    .align(Alignment.TopCenter)
                    .pointerInput(game.id, slides.size) {
                        detectTapGestures { offset ->
                            if (offset.x < size.width * 0.40f) {
                                currentSlideIndex = (currentSlideIndex - 1).coerceAtLeast(0)
                            } else {
                                currentSlideIndex = (currentSlideIndex + 1).coerceAtMost(slides.lastIndex)
                            }
                        }
                    }
            )
        }

        // 4. Swipe Stamps (LIKE / SKIP)
        if (likeAlpha > 0.05f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 56.dp, start = 22.dp)
                    .rotate(-14f)
                    .alpha(likeAlpha)
                    .border(3.dp, GameTinderColors.LikeGreen, RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "LIKE",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = GameTinderColors.LikeGreen
                )
            }
        }

        if (skipAlpha > 0.05f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 56.dp, end = 22.dp)
                    .rotate(14f)
                    .alpha(skipAlpha)
                    .border(3.dp, GameTinderColors.SkipRed, RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "SKIP",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = GameTinderColors.SkipRed
                )
            }
        }

        // 5. Bottom Info Block (over rich dark gradient scrim) — tap to open GameDetailScreen
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.20f to Color(0x990B0814),
                        0.55f to Color(0xE80B0814),
                        1.0f to Color(0xFA0B0814)
                    )
                )
                .clickable(
                    enabled = isTopCard,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onOpenDetails
                )
                .padding(start = 18.dp, end = 18.dp, top = 56.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Title + year + rating row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = GameTinderColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        game.year?.let { yr ->
                            Text(
                                text = yr.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = GameTinderColors.TextSecondary
                            )
                        }
                        game.playtimeHours?.let { hrs ->
                            Text(
                                text = "• ~$hrs ч",
                                style = MaterialTheme.typography.labelLarge,
                                color = GameTinderColors.TextSecondary
                            )
                        }
                        Text(
                            text = "• Подробнее",
                            style = MaterialTheme.typography.labelMedium,
                            color = GameTinderColors.ElectricCyan
                        )
                    }
                }

                game.displayRating?.let { rating ->
                    val badgeColor = when {
                        game.isMetacriticRating && (game.metacriticScore ?: 0) >= 80 -> GameTinderColors.LikeGreen
                        game.isMetacriticRating && (game.metacriticScore ?: 0) >= 65 -> GameTinderColors.UndoGold
                        else -> GameTinderColors.ElectricCyan
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeColor.copy(alpha = 0.16f))
                            .border(1.dp, badgeColor.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (!game.isMetacriticRating) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = rating,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = badgeColor
                        )
                    }
                }
            }

            // Short description (2-3 lines with ellipsis)
            if (game.shortDescription.isNotBlank()) {
                Text(
                    text = game.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GameTinderColors.TextPrimary.copy(alpha = 0.86f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 2-3 main tags
            val pills = remember(game.id) { (game.genres + game.tags).distinct().take(3) }
            if (pills.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pills.forEach { tag ->
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = GameTinderColors.TextPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(GameTinderColors.SurfaceHigh.copy(alpha = 0.88f))
                                .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Compact AI Reason badge
            if (game.aiReason.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    GameTinderColors.FlameCoral.copy(alpha = 0.22f),
                                    GameTinderColors.ElectricCyan.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = GameTinderColors.FlameCoral.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(GameTinderColors.BrandGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = game.aiReason,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = GameTinderColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Открыть детали",
                        tint = GameTinderColors.TextSecondary,
                        modifier = Modifier.size(16.dp).align(Alignment.CenterVertically)
                    )
                }
            }
        }
    }
}

@Composable
private fun GameMediaPlaceholder(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(GameTinderColors.SurfaceHigh, GameTinderColors.Background)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(28.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SportsEsports,
                contentDescription = null,
                tint = GameTinderColors.FlameCoral.copy(alpha = 0.65f),
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = GameTinderColors.TextSecondary
            )
        }
    }
}
