package com.gametinder.app.presentation.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.MediaSlide
import com.gametinder.app.presentation.components.ShowroomVideoPlayer
import com.gametinder.app.presentation.theme.GameTinderColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameDetailScreen(
    game: GameCard,
    onBack: () -> Unit,
    onLike: (() -> Unit)? = null,
    onSkip: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val uriHandler = LocalUriHandler.current
    val slides = remember(game.id) { game.allSlides }
    val pagerState = rememberPagerState(pageCount = { slides.size })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GameTinderColors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = if (onLike != null || onSkip != null) 96.dp else 28.dp)
        ) {
            // Hero media pager (all screenshots + video)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(GameTinderColors.Surface)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (val slide = slides[page]) {
                        is MediaSlide.Image -> {
                            AsyncImage(
                                model = slide.url,
                                contentDescription = game.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is MediaSlide.Video -> {
                            ShowroomVideoPlayer(
                                videoUrl = slide.url,
                                isActive = pagerState.currentPage == page,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is MediaSlide.Placeholder -> {
                            Box(
                                modifier = Modifier.fillMaxSize().background(GameTinderColors.SurfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(slide.title, color = GameTinderColors.TextSecondary)
                            }
                        }
                    }
                }

                // Back button overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.62f))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        tint = Color.White
                    )
                }

                // Page counter
                if (slides.size > 1) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${slides.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title & meta row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.displaySmall,
                        color = GameTinderColors.TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        game.releaseDate?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = GameTinderColors.TextSecondary
                            )
                        }
                        game.playtimeHours?.let { hrs ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = GameTinderColors.TextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "~$hrs ч",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GameTinderColors.TextSecondary
                                )
                            }
                        }
                    }
                    if (game.developers.isNotEmpty()) {
                        Text(
                            text = "Разработчик: ${game.developers.joinToString()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GameTinderColors.TextMuted
                        )
                    }
                }

                // Ratings cards
                if (game.metacriticScore != null || game.rawgRating != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        game.metacriticScore?.takeIf { it > 0 }?.let { score ->
                            MetricPill(
                                label = "Metacritic",
                                value = "$score / 100",
                                accent = if (score >= 80) GameTinderColors.LikeGreen else GameTinderColors.UndoGold
                            )
                        }
                        game.rawgRating?.takeIf { it > 0 }?.let { r ->
                            MetricPill(
                                label = "RAWG",
                                value = "${"%.2f".format(r)} / 5",
                                accent = GameTinderColors.ElectricCyan
                            )
                        }
                    }
                }

                // AI Reason Box
                if (game.aiReason.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(GameTinderColors.SurfaceElevated)
                            .border(1.dp, GameTinderColors.FlameCoral.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GameTinderColors.FlameCoral,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Почему тебе зайдёт",
                                style = MaterialTheme.typography.labelLarge,
                                color = GameTinderColors.FlameCoral
                            )
                            Text(
                                text = game.aiReason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = GameTinderColors.TextPrimary
                            )
                        }
                    }
                }

                // External links (Steam / Metacritic)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { runCatching { uriHandler.openUri(game.resolvedSteamUrl) } },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.ElectricCyan)
                    ) {
                        Text(
                            text = "Steam",
                            color = GameTinderColors.Background,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = GameTinderColors.Background,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { runCatching { uriHandler.openUri(game.resolvedMetacriticUrl) } },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GameTinderColors.UndoGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Metacritic", color = GameTinderColors.TextPrimary)
                    }
                }

                // Genres & Tags
                val allTags = (game.genres + game.tags).distinct()
                if (allTags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allTags.forEach { tag ->
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = GameTinderColors.TextPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GameTinderColors.SurfaceElevated)
                                    .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Full Description
                if (game.fullDescription.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Об игре",
                            style = MaterialTheme.typography.titleLarge,
                            color = GameTinderColors.TextPrimary
                        )
                        Text(
                            text = game.fullDescription,
                            style = MaterialTheme.typography.bodyLarge,
                            color = GameTinderColors.TextSecondary
                        )
                    }
                }

                // System Requirements
                if (!game.minimumRequirements.isNullOrBlank() || !game.recommendedRequirements.isNullOrBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(GameTinderColors.Surface)
                            .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Computer,
                                contentDescription = null,
                                tint = GameTinderColors.ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Системные требования (PC)",
                                style = MaterialTheme.typography.titleMedium,
                                color = GameTinderColors.TextPrimary
                            )
                        }
                        game.minimumRequirements?.takeIf { it.isNotBlank() }?.let { min ->
                            Text(
                                text = "Минимальные",
                                style = MaterialTheme.typography.labelLarge,
                                color = GameTinderColors.UndoGold
                            )
                            Text(
                                text = min,
                                style = MaterialTheme.typography.bodySmall,
                                color = GameTinderColors.TextSecondary
                            )
                        }
                        game.recommendedRequirements?.takeIf { it.isNotBlank() }?.let { rec ->
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Рекомендуемые",
                                style = MaterialTheme.typography.labelLarge,
                                color = GameTinderColors.LikeGreen
                            )
                            Text(
                                text = rec,
                                style = MaterialTheme.typography.bodySmall,
                                color = GameTinderColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Floating Bottom Like / Skip Bar
        if (onLike != null || onSkip != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(GameTinderColors.Background.copy(alpha = 0.94f))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (onSkip != null) {
                    OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = GameTinderColors.SkipRed)
                        Spacer(Modifier.width(6.dp))
                        Text("Пропустить", color = GameTinderColors.SkipRed, fontWeight = FontWeight.Bold)
                    }
                }
                if (onLike != null) {
                    Button(
                        onClick = onLike,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.LikeGreen)
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = GameTinderColors.Background)
                        Spacer(Modifier.width(6.dp))
                        Text("Хочу играть", color = GameTinderColors.Background, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String, accent: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = accent)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = GameTinderColors.TextPrimary
        )
    }
}
