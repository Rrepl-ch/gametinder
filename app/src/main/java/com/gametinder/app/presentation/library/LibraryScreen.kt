package com.gametinder.app.presentation.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.SteamProfile
import com.gametinder.app.domain.model.SwipeStatus
import com.gametinder.app.presentation.detail.GameDetailScreen
import com.gametinder.app.presentation.theme.GameTinderColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        val msg = uiState.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeMessage()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GameTinderColors.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Профиль и история",
                style = MaterialTheme.typography.headlineMedium,
                color = GameTinderColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
            )

            // Steam profile block
            SteamProfileBanner(
                profile = uiState.steamProfile,
                isRefreshing = uiState.isRefreshingSteam,
                onRefresh = viewModel::refreshSteamLibrary,
                onLinkClick = onNavigateToSettings,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(12.dp))

            // Taste statistics row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(
                    label = "Нравится",
                    value = uiState.stats.likedCount.toString(),
                    accent = GameTinderColors.LikeGreen,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Пропущено",
                    value = uiState.stats.skippedCount.toString(),
                    accent = GameTinderColors.SkipRed,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Ср. рейтинг",
                    value = uiState.stats.averageLikedRating?.let { "${"%.0f".format(it)}" } ?: "—",
                    accent = GameTinderColors.ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            if (uiState.stats.topGenres.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.stats.topGenres.forEach { (genre, count) ->
                        Text(
                            text = "$genre • $count",
                            style = MaterialTheme.typography.labelMedium,
                            color = GameTinderColors.TextSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(GameTinderColors.SurfaceElevated)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("Поиск по названию или жанру…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = GameTinderColors.TextMuted) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Очистить", tint = GameTinderColors.TextMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GameTinderColors.ElectricCyan,
                    unfocusedBorderColor = GameTinderColors.Outline,
                    focusedContainerColor = GameTinderColors.Surface,
                    unfocusedContainerColor = GameTinderColors.Surface,
                    focusedTextColor = GameTinderColors.TextPrimary,
                    unfocusedTextColor = GameTinderColors.TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Tabs
            val selectedTabIndex = if (uiState.selectedTab == SwipeStatus.LIKED) 0 else 1
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = GameTinderColors.Background,
                contentColor = GameTinderColors.TextPrimary,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedTabIndex]),
                        color = if (selectedTabIndex == 0) GameTinderColors.LikeGreen else GameTinderColors.SkipRed
                    )
                },
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { viewModel.selectTab(SwipeStatus.LIKED) },
                    text = { Text("Понравились (${uiState.stats.likedCount})", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { viewModel.selectTab(SwipeStatus.SKIPPED) },
                    text = { Text("Пропущенные (${uiState.stats.skippedCount})", fontWeight = FontWeight.SemiBold) }
                )
            }

            if (uiState.games.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (uiState.selectedTab == SwipeStatus.LIKED) {
                            "Здесь появятся игры, которые ты лайкнул"
                        } else {
                            "Список пропущенных игр пуст"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = GameTinderColors.TextMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.games, key = { it.id }) { game ->
                        LibraryGameRow(
                            game = game,
                            currentTab = uiState.selectedTab,
                            onClick = { viewModel.openDetail(game) },
                            onMoveToLiked = { viewModel.moveGame(game, SwipeStatus.LIKED) },
                            onMoveToSkipped = { viewModel.moveGame(game, SwipeStatus.SKIPPED) },
                            onDelete = { viewModel.deleteGame(game) }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = GameTinderColors.SurfaceHigh,
                contentColor = GameTinderColors.TextPrimary
            )
        }

        uiState.selectedGameForDetail?.let { detailGame ->
            GameDetailScreen(
                game = detailGame,
                onBack = viewModel::closeDetail,
                onLike = if (uiState.selectedTab == SwipeStatus.SKIPPED) {
                    {
                        viewModel.moveGame(detailGame, SwipeStatus.LIKED)
                        viewModel.closeDetail()
                    }
                } else null,
                onSkip = if (uiState.selectedTab == SwipeStatus.LIKED) {
                    {
                        viewModel.moveGame(detailGame, SwipeStatus.SKIPPED)
                        viewModel.closeDetail()
                    }
                } else null
            )
        }
    }
}

@Composable
private fun SteamProfileBanner(
    profile: SteamProfile?,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onLinkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(GameTinderColors.SurfaceElevated)
            .border(1.dp, GameTinderColors.ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .clickable(enabled = profile == null, onClick = onLinkClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (profile != null && profile.avatarUrl.isNotBlank()) {
            AsyncImage(
                model = profile.avatarUrl,
                contentDescription = profile.personaName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, GameTinderColors.ElectricCyan, CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GameTinderColors.SurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = GameTinderColors.ElectricCyan
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            if (profile != null) {
                Text(
                    text = profile.personaName,
                    style = MaterialTheme.typography.titleMedium,
                    color = GameTinderColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${profile.ownedGamesCount} игр • ${profile.totalPlaytimeHours} ч наиграно",
                    style = MaterialTheme.typography.bodySmall,
                    color = GameTinderColors.TextSecondary
                )
            } else {
                Text(
                    text = "Steam не привязан",
                    style = MaterialTheme.typography.titleMedium,
                    color = GameTinderColors.TextPrimary
                )
                Text(
                    text = "Нажми, чтобы указать профиль в Настройках",
                    style = MaterialTheme.typography.bodySmall,
                    color = GameTinderColors.ElectricCyan
                )
            }
        }

        if (profile != null) {
            IconButton(onClick = onRefresh, enabled = !isRefreshing) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = GameTinderColors.ElectricCyan
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Обновить библиотеку Steam",
                        tint = GameTinderColors.ElectricCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(GameTinderColors.Surface)
            .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = GameTinderColors.TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun LibraryGameRow(
    game: GameCard,
    currentTab: SwipeStatus,
    onClick: () -> Unit,
    onMoveToLiked: () -> Unit,
    onMoveToSkipped: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GameTinderColors.Surface)
            .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = game.coverUrl,
            contentDescription = game.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 74.dp, height = 74.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GameTinderColors.SurfaceHigh)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleMedium,
                color = GameTinderColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                game.year?.let {
                    Text(it.toString(), style = MaterialTheme.typography.bodySmall, color = GameTinderColors.TextSecondary)
                }
                game.displayRating?.let { rating ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = GameTinderColors.UndoGold, modifier = Modifier.size(12.dp))
                        Text(rating, style = MaterialTheme.typography.bodySmall, color = GameTinderColors.UndoGold)
                    }
                }
            }
            if (game.genres.isNotEmpty()) {
                Text(
                    text = game.genres.take(2).joinToString(" • "),
                    style = MaterialTheme.typography.labelMedium,
                    color = GameTinderColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (currentTab == SwipeStatus.SKIPPED) {
            IconButton(onClick = onMoveToLiked) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "В понравившиеся",
                    tint = GameTinderColors.LikeGreen
                )
            }
        } else {
            IconButton(onClick = onMoveToSkipped) {
                Icon(
                    imageVector = Icons.Rounded.FavoriteBorder,
                    contentDescription = "В пропущенные",
                    tint = GameTinderColors.TextMuted
                )
            }
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Удалить",
                tint = GameTinderColors.SkipRed.copy(alpha = 0.85f)
            )
        }
    }
}
