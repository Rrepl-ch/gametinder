package com.gametinder.app.presentation.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gametinder.app.core.common.AppError
import com.gametinder.app.domain.model.SwipeStatus
import com.gametinder.app.presentation.components.GameCardShimmer
import com.gametinder.app.presentation.components.GameLogo
import com.gametinder.app.presentation.detail.GameDetailScreen
import com.gametinder.app.presentation.theme.GameTinderColors

@Composable
fun DiscoverScreen(
    viewModel: DiscoverViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var programmaticSwipe by remember { mutableStateOf<SwipeStatus?>(null) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    LaunchedEffect(uiState.cardStack.firstOrNull()?.id) {
        programmaticSwipe = null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GameTinderColors.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameLogo(size = 34.dp)
                    Column {
                        Text(
                            text = "GameTinder",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = GameTinderColors.TextPrimary
                        )
                        if (uiState.isPrefetching) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(10.dp),
                                    strokeWidth = 1.5.dp,
                                    color = GameTinderColors.ElectricCyan
                                )
                                Text(
                                    text = "Подбираем ещё…",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GameTinderColors.ElectricCyan
                                )
                            }
                        } else if (uiState.steamProfile != null && uiState.filters.useSteamLibrary) {
                            Text(
                                text = "Steam: ${uiState.steamProfile?.ownedGamesCount} игр",
                                style = MaterialTheme.typography.labelMedium,
                                color = GameTinderColors.TextSecondary
                            )
                        }
                    }
                }

                // Filter button with badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(GameTinderColors.SurfaceElevated)
                        .border(
                            width = 1.dp,
                            color = if (uiState.filters.activeFilterCount > 0) {
                                GameTinderColors.FlameCoral
                            } else {
                                GameTinderColors.Outline
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { viewModel.openFilterSheet() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Фильтры",
                        tint = if (uiState.filters.activeFilterCount > 0) {
                            GameTinderColors.FlameCoral
                        } else {
                            GameTinderColors.TextPrimary
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (uiState.filters.activeFilterCount > 0) {
                            "Фильтры (${uiState.filters.activeFilterCount})"
                        } else {
                            "Фильтры"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = GameTinderColors.TextPrimary
                    )
                }
            }

            // Card Deck Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !uiState.hasApiKeys && uiState.cardStack.isEmpty() -> {
                        OnboardingKeysCard(onOpenSettings = onNavigateToSettings)
                    }
                    uiState.isLoadingInitial -> {
                        GameCardShimmer(modifier = Modifier.fillMaxSize())
                    }
                    uiState.error != null && uiState.cardStack.isEmpty() -> {
                        ErrorStateCard(
                            error = uiState.error!!,
                            onRetry = viewModel::retry,
                            onOpenSettings = onNavigateToSettings
                        )
                    }
                    uiState.cardStack.isEmpty() -> {
                        EmptyDeckCard(
                            onRefresh = viewModel::retry,
                            onOpenFilters = viewModel::openFilterSheet
                        )
                    }
                    else -> {
                        val visibleCards = uiState.cardStack.take(3).reversed()
                        visibleCards.forEachIndexed { idx, card ->
                            val positionFromTop = visibleCards.lastIndex - idx
                            val isTop = positionFromTop == 0
                            val scale = 1f - (positionFromTop * 0.045f)
                            val yOffset = (positionFromTop * 10).dp

                            SwipeableGameCard(
                                game = card,
                                isTopCard = isTop,
                                programmaticSwipe = if (isTop) programmaticSwipe else null,
                                onSwiped = { status ->
                                    programmaticSwipe = null
                                    viewModel.swipeTopCard(status)
                                },
                                onOpenDetails = { viewModel.openGameDetail(card) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = yOffset)
                                    .scale(scale)
                            )
                        }
                    }
                }
            }

            // Bottom Action Buttons (Skip, Undo, Like)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Пропустить",
                    tint = GameTinderColors.SkipRed,
                    size = 64.dp,
                    iconSize = 30.dp,
                    enabled = uiState.cardStack.isNotEmpty() && programmaticSwipe == null,
                    onClick = { programmaticSwipe = SwipeStatus.SKIPPED }
                )
                Spacer(Modifier.width(24.dp))
                ActionCircleButton(
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Назад",
                    tint = GameTinderColors.UndoGold,
                    size = 50.dp,
                    iconSize = 24.dp,
                    enabled = uiState.canUndo,
                    onClick = viewModel::undo
                )
                Spacer(Modifier.width(24.dp))
                ActionCircleButton(
                    icon = Icons.Rounded.Favorite,
                    contentDescription = "Нравится",
                    tint = GameTinderColors.LikeGreen,
                    size = 64.dp,
                    iconSize = 30.dp,
                    enabled = uiState.cardStack.isNotEmpty() && programmaticSwipe == null,
                    onClick = { programmaticSwipe = SwipeStatus.LIKED }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 88.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = GameTinderColors.SurfaceHigh,
                contentColor = GameTinderColors.TextPrimary
            )
        }

        if (uiState.isFilterSheetVisible) {
            FilterBottomSheet(
                initialFilters = uiState.filters,
                steamProfile = uiState.steamProfile,
                onApply = viewModel::applyFilters,
                onResetRandom = viewModel::resetFiltersToRandom,
                onDismiss = viewModel::closeFilterSheet
            )
        }

        uiState.selectedGameForDetail?.let { detailGame ->
            GameDetailScreen(
                game = detailGame,
                onBack = viewModel::closeGameDetail,
                onLike = { viewModel.swipeFromDetail(detailGame, SwipeStatus.LIKED) },
                onSkip = { viewModel.swipeFromDetail(detailGame, SwipeStatus.SKIPPED) }
            )
        }
    }
}

@Composable
private fun ActionCircleButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    size: Dp,
    iconSize: Dp,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val activeTint = if (enabled) tint else GameTinderColors.TextMuted.copy(alpha = 0.4f)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(elevation = if (enabled) 10.dp else 0.dp, shape = CircleShape, ambientColor = tint, spotColor = tint)
            .clip(CircleShape)
            .background(GameTinderColors.SurfaceElevated)
            .border(1.5.dp, activeTint.copy(alpha = if (enabled) 0.7f else 0.25f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = activeTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun OnboardingKeysCard(onOpenSettings: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(GameTinderColors.Surface)
            .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(28.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GameLogo(size = 84.dp)
        Text(
            text = "Добро пожаловать в GameTinder",
            style = MaterialTheme.typography.headlineSmall,
            color = GameTinderColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Чтобы нейросеть начала подбирать ПК-игры с обложками, скриншотами и трейлерами, укажи OpenRouter API Key и RAWG API Key в Настройках.\n\nSteam Web API Key — по желанию, для анализа твоей библиотеки.",
            style = MaterialTheme.typography.bodyMedium,
            color = GameTinderColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onOpenSettings,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.FlameCoral),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Перейти в Настройки", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ErrorStateCard(
    error: AppError,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val needsSettings = error is AppError.MissingApiKey || error is AppError.InvalidApiKey
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(GameTinderColors.Surface)
            .border(1.dp, GameTinderColors.SkipRed.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
            .padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = if (error is AppError.Network) Icons.Rounded.WifiOff else Icons.Rounded.Settings,
            contentDescription = null,
            tint = GameTinderColors.SkipRed,
            modifier = Modifier.size(44.dp)
        )
        Text(
            text = when (error) {
                is AppError.Network -> "Нет соединения"
                is AppError.InvalidApiKey, is AppError.MissingApiKey -> "Проверь API-ключи"
                is AppError.RateLimited -> "Лимит запросов"
                else -> "Что-то пошло не так"
            },
            style = MaterialTheme.typography.titleLarge,
            color = GameTinderColors.TextPrimary
        )
        Text(
            text = error.message,
            style = MaterialTheme.typography.bodyMedium,
            color = GameTinderColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (needsSettings) {
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.FlameCoral),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Настройки")
                }
            }
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.SurfaceHigh),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Повторить")
            }
        }
    }
}

@Composable
private fun EmptyDeckCard(
    onRefresh: () -> Unit,
    onOpenFilters: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(GameTinderColors.Surface)
            .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(28.dp))
            .padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = GameTinderColors.ElectricCyan,
            modifier = Modifier.size(44.dp)
        )
        Text(
            text = "Карточки закончились",
            style = MaterialTheme.typography.titleLarge,
            color = GameTinderColors.TextPrimary
        )
        Text(
            text = "Загрузим новую пачку рекомендаций от ИИ или изменим фильтры.",
            style = MaterialTheme.typography.bodyMedium,
            color = GameTinderColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onOpenFilters,
                colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.SurfaceHigh),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Фильтры")
            }
            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.FlameCoral),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Ещё игр")
            }
        }
    }
}
