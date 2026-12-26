package com.gametinder.app.presentation.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gametinder.app.domain.model.FilterState
import com.gametinder.app.domain.model.GameBudget
import com.gametinder.app.domain.model.GameDuration
import com.gametinder.app.domain.model.GameEra
import com.gametinder.app.domain.model.GameGenre
import com.gametinder.app.domain.model.GameMode
import com.gametinder.app.domain.model.GameMood
import com.gametinder.app.domain.model.PcSpec
import com.gametinder.app.domain.model.SteamProfile
import com.gametinder.app.presentation.theme.GameTinderColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    initialFilters: FilterState,
    steamProfile: SteamProfile?,
    onApply: (FilterState) -> Unit,
    onResetRandom: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(initialFilters) { mutableStateOf(initialFilters) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GameTinderColors.Surface,
        dragHandle = {
            Spacer(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(GameTinderColors.Outline)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Фильтры подбора",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GameTinderColors.TextPrimary
                )
                OutlinedButton(
                    onClick = { onResetRandom() },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = GameTinderColors.ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text("Полный рандом", color = GameTinderColors.ElectricCyan)
                }
            }

            // Steam library toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GameTinderColors.SurfaceElevated)
                    .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "По моему Steam",
                        style = MaterialTheme.typography.titleMedium,
                        color = GameTinderColors.TextPrimary
                    )
                    Text(
                        text = if (steamProfile != null) {
                            "${steamProfile.personaName} • ${steamProfile.ownedGamesCount} игр учитывается и исключается"
                        } else {
                            "Привяжи Steam-профиль в Настройках для точных рекомендаций"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = GameTinderColors.TextSecondary
                    )
                }
                Switch(
                    checked = draft.useSteamLibrary,
                    onCheckedChange = { draft = draft.copy(useSteamLibrary = it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = GameTinderColors.ElectricCyan
                    )
                )
            }

            // Vibe Match
            FilterSection("Похожие игры (Vibe Match)") {
                OutlinedTextField(
                    value = draft.similarGames,
                    onValueChange = { draft = draft.copy(similarGames = it) },
                    placeholder = { Text("Например: Ведьмак 3, Watch Dogs 2") },
                    singleLine = true,
                    colors = filterFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Genres multi-select
            FilterSection("Жанры (можно несколько)") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameGenre.entries.forEach { genre ->
                        val selected = genre in draft.genres
                        GameFilterChip(
                            label = genre.labelRu,
                            selected = selected,
                            onClick = {
                                val updated = if (selected) draft.genres - genre else draft.genres + genre
                                draft = draft.copy(genres = updated)
                            }
                        )
                    }
                }
            }

            // Mode
            FilterSection("Режим игры") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameMode.entries.forEach { mode ->
                        GameFilterChip(
                            label = mode.labelRu,
                            selected = draft.mode == mode,
                            onClick = { draft = draft.copy(mode = if (draft.mode == mode) null else mode) }
                        )
                    }
                }
            }

            // Duration
            FilterSection("Длительность") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameDuration.entries.forEach { dur ->
                        GameFilterChip(
                            label = dur.labelRu,
                            selected = draft.duration == dur,
                            onClick = { draft = draft.copy(duration = if (draft.duration == dur) null else dur) }
                        )
                    }
                }
            }

            // Era
            FilterSection("Эпоха / Год выхода") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameEra.entries.forEach { era ->
                        GameFilterChip(
                            label = era.labelRu,
                            selected = draft.era == era,
                            onClick = { draft = draft.copy(era = if (draft.era == era) null else era) }
                        )
                    }
                }
            }

            // Mood
            FilterSection("Настроение (Vibe)") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameMood.entries.forEach { mood ->
                        GameFilterChip(
                            label = mood.labelRu,
                            selected = draft.mood == mood,
                            onClick = { draft = draft.copy(mood = if (draft.mood == mood) null else mood) }
                        )
                    }
                }
            }

            // PC Spec
            FilterSection("Требования к ПК") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcSpec.entries.forEach { spec ->
                        GameFilterChip(
                            label = spec.labelRu,
                            selected = draft.pcSpec == spec,
                            onClick = { draft = draft.copy(pcSpec = if (draft.pcSpec == spec) null else spec) }
                        )
                    }
                }
            }

            // Budget
            FilterSection("Бюджет") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameBudget.entries.forEach { budget ->
                        GameFilterChip(
                            label = budget.labelRu,
                            selected = draft.budget == budget,
                            onClick = { draft = draft.copy(budget = budget) }
                        )
                    }
                }
            }

            // Free prompt
            FilterSection("Опиши словами, чего хочется") {
                OutlinedTextField(
                    value = draft.freePrompt,
                    onValueChange = { draft = draft.copy(freePrompt = it) },
                    placeholder = { Text("Мрачный сюжет с крутой боёвкой и без гринда…") },
                    minLines = 2,
                    maxLines = 4,
                    colors = filterFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { draft = FilterState(useSteamLibrary = draft.useSteamLibrary) },
                    modifier = Modifier.height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Button(
                    onClick = { onApply(draft) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.FlameCoral)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = if (draft.activeFilterCount > 0) {
                            "Подобрать (${draft.activeFilterCount})"
                        } else {
                            "Подобрать рандом"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = GameTinderColors.TextPrimary
        )
        content()
    }
}

@Composable
private fun GameFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = GameTinderColors.SurfaceElevated,
            labelColor = GameTinderColors.TextSecondary,
            selectedContainerColor = GameTinderColors.FlameCoral.copy(alpha = 0.24f),
            selectedLabelColor = GameTinderColors.TextPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = GameTinderColors.Outline,
            selectedBorderColor = GameTinderColors.FlameCoral
        )
    )
}

@Composable
private fun filterFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GameTinderColors.ElectricCyan,
    unfocusedBorderColor = GameTinderColors.Outline,
    focusedContainerColor = GameTinderColors.SurfaceElevated,
    unfocusedContainerColor = GameTinderColors.SurfaceElevated,
    focusedTextColor = GameTinderColors.TextPrimary,
    unfocusedTextColor = GameTinderColors.TextPrimary,
    focusedPlaceholderColor = GameTinderColors.TextMuted,
    unfocusedPlaceholderColor = GameTinderColors.TextMuted
)
