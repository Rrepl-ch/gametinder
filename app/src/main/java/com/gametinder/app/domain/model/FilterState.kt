package com.gametinder.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class GameGenre(val labelRu: String, val promptValue: String) {
    ACTION("Action", "Action"),
    RPG("RPG", "RPG"),
    SHOOTER("Шутер", "Shooter"),
    STRATEGY("Стратегия", "Strategy"),
    INDIE("Инди", "Indie"),
    HORROR("Хоррор", "Horror"),
    SURVIVAL("Выживание", "Survival"),
    RACING("Гонки", "Racing"),
    ROGUELIKE("Рогалик", "Roguelike"),
    PUZZLE("Головоломка", "Puzzle"),
    SIMULATOR("Симулятор", "Simulator"),
    METROIDVANIA("Метроидвания", "Metroidvania"),
    SOULS_LIKE("Souls-like", "Souls-like"),
    ADVENTURE("Приключение", "Adventure"),
    SANDBOX("Песочница", "Sandbox"),
    CYBERPUNK("Киберпанк", "Cyberpunk / Sci-Fi")
}

@Serializable
enum class GameMode(val labelRu: String, val promptValue: String) {
    SINGLEPLAYER("Одиночная", "Single-player"),
    COOP("Кооператив", "Online Co-op"),
    MULTIPLAYER("Мультиплеер (PvP / MMO)", "Multiplayer PvP / MMO"),
    LOCAL_COOP("Локальный кооп", "Local Co-op / Split-screen")
}

@Serializable
enum class GameDuration(val labelRu: String, val promptValue: String) {
    SHORT("До 5 ч", "Short (under 5 hours)"),
    MEDIUM("5–20 ч", "Medium (5-20 hours)"),
    LONG("20–50 ч", "Long (20-50 hours)"),
    EPIC("50+ ч", "Very long (50+ hours)")
}

@Serializable
enum class GameEra(val labelRu: String, val promptValue: String) {
    NEW("Новинки (2024–2026)", "2024-2026"),
    MODERN("Современные (2018–2023)", "2018-2023"),
    CLASSIC("Классика (2010–2017)", "2010-2017"),
    RETRO("Ретро (до 2010)", "Before 2010")
}

@Serializable
enum class GameMood(val labelRu: String, val promptValue: String) {
    RELAXING("Расслабляющая", "Relaxing / Cozy"),
    STORY("Сюжетная", "Story-rich / Narrative"),
    HARDCORE("Хардкорная", "Hardcore / Challenging"),
    DARK("Мрачная / Атмосферная", "Dark / Atmospheric"),
    DYNAMIC("Весёлая / Динамичная", "Fun / Fast-paced / Dynamic")
}

@Serializable
enum class PcSpec(val labelRu: String, val promptValue: String) {
    LOW("Слабый ПК", "Low-spec PC (integrated GPU / older hardware friendly)"),
    MEDIUM("Средний ПК", "Mid-range PC"),
    HIGH("Топовая графика", "High-end PC / Best graphics")
}

@Serializable
enum class GameBudget(val labelRu: String, val promptValue: String) {
    ANY("Любые", "Any price (paid or free)"),
    FREE("Бесплатные (F2P)", "Free-to-Play only")
}

@Serializable
data class FilterState(
    val useSteamLibrary: Boolean = true,
    val similarGames: String = "",
    val genres: Set<GameGenre> = emptySet(),
    val mode: GameMode? = null,
    val duration: GameDuration? = null,
    val era: GameEra? = null,
    val mood: GameMood? = null,
    val pcSpec: PcSpec? = null,
    val budget: GameBudget = GameBudget.ANY,
    val freePrompt: String = ""
) {
    val activeFilterCount: Int
        get() = genres.size +
            (if (similarGames.isNotBlank()) 1 else 0) +
            (if (mode != null) 1 else 0) +
            (if (duration != null) 1 else 0) +
            (if (era != null) 1 else 0) +
            (if (mood != null) 1 else 0) +
            (if (pcSpec != null) 1 else 0) +
            (if (budget == GameBudget.FREE) 1 else 0) +
            (if (freePrompt.isNotBlank()) 1 else 0)

    val isRandom: Boolean
        get() = activeFilterCount == 0

    companion object {
        val EMPTY = FilterState()
    }
}
