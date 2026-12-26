package com.gametinder.app.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.gametinder.app.BuildConfig
import com.gametinder.app.core.updater.UpdateState
import com.gametinder.app.domain.repository.AppSettings
import com.gametinder.app.presentation.components.GameLogo
import com.gametinder.app.presentation.theme.GameTinderColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var modelDropdownExpanded by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GameLogo(size = 40.dp)
                Column {
                    Text(
                        text = "Настройки",
                        style = MaterialTheme.typography.headlineMedium,
                        color = GameTinderColors.TextPrimary
                    )
                    Text(
                        text = "GameTinder v${uiState.currentVersion}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GameTinderColors.TextMuted
                    )
                }
            }

            // 1. API Keys Card
            SettingsCard(
                icon = Icons.Rounded.Key,
                title = "API-ключи",
                subtitle = "Хранятся локально в DataStore на твоём устройстве"
            ) {
                SecretField(
                    label = "OpenRouter API Key",
                    value = uiState.openRouterApiKey,
                    onValueChange = viewModel::onOpenRouterKeyChange,
                    placeholder = "sk-or-v1-..."
                )
                SecretField(
                    label = "RAWG API Key",
                    value = uiState.rawgApiKey,
                    onValueChange = viewModel::onRawgKeyChange,
                    placeholder = "Ключ с rawg.io/apidocs"
                )
                SecretField(
                    label = "Steam Web API Key (опционально)",
                    value = uiState.steamApiKey,
                    onValueChange = viewModel::onSteamKeyChange,
                    placeholder = "steamcommunity.com/dev/apikey"
                )
                Button(
                    onClick = viewModel::saveAllSettings,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.FlameCoral)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Сохранить ключи и настройки", fontWeight = FontWeight.Bold)
                }
            }

            // 2. OpenRouter Model Selector
            SettingsCard(
                icon = Icons.Rounded.AutoAwesome,
                title = "Модель ИИ (OpenRouter)",
                subtitle = "Можно выбрать популярную или ввести любой ID модели"
            ) {
                ExposedDropdownMenuBox(
                    expanded = modelDropdownExpanded,
                    onExpandedChange = { modelDropdownExpanded = !modelDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = uiState.openRouterModel,
                        onValueChange = viewModel::onModelChange,
                        label = { Text("ID модели") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelDropdownExpanded) },
                        singleLine = true,
                        colors = settingsFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = modelDropdownExpanded,
                        onDismissRequest = { modelDropdownExpanded = false },
                        containerColor = GameTinderColors.SurfaceHigh
                    ) {
                        AppSettings.PRESET_MODELS.forEach { (id, label) ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(label, color = GameTinderColors.TextPrimary, fontWeight = FontWeight.Medium)
                                        Text(id, color = GameTinderColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                                    }
                                },
                                onClick = {
                                    viewModel.onModelChange(id)
                                    modelDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // 3. Steam Profile Card
            SettingsCard(
                icon = Icons.Rounded.SportsEsports,
                title = "Интеграция со Steam",
                subtitle = "Вставь ссылку /id/... или /profiles/... (профиль должен быть открыт)"
            ) {
                OutlinedTextField(
                    value = uiState.steamProfileUrl,
                    onValueChange = viewModel::onSteamUrlChange,
                    label = { Text("Ссылка на Steam-профиль") },
                    placeholder = { Text("https://steamcommunity.com/id/username") },
                    singleLine = true,
                    colors = settingsFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                uiState.steamProfile?.let { p ->
                    Text(
                        text = "Привязан: ${p.personaName} (${p.ownedGamesCount} игр, ${p.totalPlaytimeHours} ч)",
                        style = MaterialTheme.typography.bodySmall,
                        color = GameTinderColors.LikeGreen
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = viewModel::syncSteam,
                        enabled = !uiState.isSyncingSteam,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.ElectricCyan)
                    ) {
                        if (uiState.isSyncingSteam) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = GameTinderColors.Background
                            )
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, tint = GameTinderColors.Background, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Синхронизировать", color = GameTinderColors.Background, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (uiState.steamProfile != null) {
                        OutlinedButton(
                            onClick = viewModel::unlinkSteam,
                            modifier = Modifier.height(46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.LinkOff, contentDescription = "Отвязать", tint = GameTinderColors.SkipRed)
                        }
                    }
                }
            }

            // 4. GitHub Releases Updater Card
            SettingsCard(
                icon = Icons.Rounded.SystemUpdate,
                title = "Обновления (GitHub)",
                subtitle = "Репозиторий: ${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}"
            ) {
                Text(
                    text = "Текущая версия: v${uiState.currentVersion}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GameTinderColors.TextSecondary
                )
                Button(
                    onClick = viewModel::checkUpdates,
                    enabled = uiState.updateState !is UpdateState.Checking,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.SurfaceHigh)
                ) {
                    if (uiState.updateState is UpdateState.Checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = GameTinderColors.ElectricCyan
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Проверяем…", color = GameTinderColors.TextPrimary)
                    } else {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = GameTinderColors.ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Проверить обновления", color = GameTinderColors.TextPrimary)
                    }
                }
            }

            // 5. Cache & History Card
            SettingsCard(
                icon = Icons.Rounded.CleaningServices,
                title = "Данные и кэш",
                subtitle = "Управление локальной базой Room и кэшем обложек"
            ) {
                OutlinedButton(
                    onClick = viewModel::clearImageCache,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = GameTinderColors.TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Очистить кэш изображений", color = GameTinderColors.TextPrimary)
                }
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = GameTinderColors.SkipRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Сбросить историю свайпов", color = GameTinderColors.SkipRed)
                }
            }

            Spacer(Modifier.height(12.dp))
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

        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                containerColor = GameTinderColors.SurfaceElevated,
                title = { Text("Сбросить историю свайпов?", color = GameTinderColors.TextPrimary) },
                text = {
                    Text(
                        "Все лайкнутые и пропущенные игры будут удалены из локальной базы. Библиотека Steam останется.",
                        color = GameTinderColors.TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showResetConfirm = false
                            viewModel.resetSwipeHistory()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.SkipRed)
                    ) {
                        Text("Сбросить")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirm = false }) {
                        Text("Отмена", color = GameTinderColors.TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GameTinderColors.Surface)
            .border(1.dp, GameTinderColors.Outline, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GameTinderColors.FlameCoral,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = GameTinderColors.TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = GameTinderColors.TextMuted)
            }
        }
        content()
    }
}

@Composable
private fun SecretField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (visible) "Скрыть" else "Показать",
                    tint = GameTinderColors.TextMuted
                )
            }
        },
        colors = settingsFieldColors(),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GameTinderColors.ElectricCyan,
    unfocusedBorderColor = GameTinderColors.Outline,
    focusedContainerColor = GameTinderColors.SurfaceElevated,
    unfocusedContainerColor = GameTinderColors.SurfaceElevated,
    focusedTextColor = GameTinderColors.TextPrimary,
    unfocusedTextColor = GameTinderColors.TextPrimary,
    focusedLabelColor = GameTinderColors.ElectricCyan,
    unfocusedLabelColor = GameTinderColors.TextSecondary,
    focusedPlaceholderColor = GameTinderColors.TextMuted,
    unfocusedPlaceholderColor = GameTinderColors.TextMuted
)
