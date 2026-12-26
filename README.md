<p align="center">
  <img src="docs/logo.png" width="140" alt="GameTinder Logo" />
</p>

<h1 align="center">GameTinder</h1>

<p align="center">
  Android-приложение для подбора ПК-игр в формате свайпов (Showroom / Stories) с нейросетью <b>OpenRouter</b>, базой <b>RAWG</b>, интеграцией <b>Steam</b> и автообновлениями через <b>GitHub Releases</b>.
</p>

---

## Возможности

- **Лента свайпов Showroom (Tinder-стиль):**
  - Вверх/вниз полоски-индикаторы как в Stories: **Обложка → Скриншоты геймплея → Трейлер/видео** (автовоспроизведение без звука через **Media3 ExoPlayer** с кнопкой звука).
  - Переключение слайдов тапом по левой/правой части изображения без конфликта со свайпами карточки.
  - Свайп **вправо (Like)** → «Понравились», **влево (Skip)** → «Пропущенные», кнопка **Undo** → отмена последнего свайпа.
  - Тап по нижней части карточки открывает подробный экран (полное описание, все скриншоты и видео, системные требования PC, ссылки на Steam и Metacritic).
  - Фоновая предзагрузка (**pre-fetching**), когда в стеке остаётся меньше 3 карточек.
- **Умный подбор с ИИ (OpenRouter + RAWG + Steam Store Fallback):**
  - Поддержка любых моделей OpenRouter (по умолчанию `google/gemini-2.5-flash`, также `openai/gpt-4o-mini`, `claude-3.5-haiku`, `deepseek-chat-v3-0324` или кастомный ID).
  - Обогащение через RAWG API + автоматический фолбэк на публичный **Steam Store API** для трейлеров, скриншотов, русских описаний и системных требований.
- **Интеграция со Steam:**
  - Ввод ссылки `steamcommunity.com/id/...` или `/profiles/...` (`ResolveVanityURL` + `GetPlayerSummaries` + `GetOwnedGames`).
  - Сохранение всей библиотеки в **Room** — уже купленные игры **никогда не предлагаются**.
  - Топ-25 игр по часам и недавно запущенные передаются нейросети для точного понимания вкусов.
- **Гибкие фильтры (BottomSheet):**
  - Режим «По моему Steam», «Похожие игры (Vibe Match)», мультивыбор жанров, режим игры, длительность, эпоха/год выхода, настроение, требования к ПК, бюджет (F2P / любые), свободный промпт и кнопка «Полный рандом».
- **Профиль и история (Library):**
  - Аватар, ник, количество игр Steam и кнопка обновления библиотеки.
  - Вкладки «Понравились» / «Пропущенные» с поиском, переносом между списками, удалением и статистикой вкусов.
- **Автообновление через GitHub Releases:**
  - Проверка новых версий с `github.com/Rrepl-ch/gametinder/releases/latest` (автоматически при запуске и вручную в Настройках).
  - Скачивание APK с прогресс-баром и запуск установки через `FileProvider`.

## Стек

- **Kotlin**, **Jetpack Compose**, **Material 3** (тёмная игровая тема), **Coroutines + Flow**
- **MVVM + Clean Architecture** (`minSdk = 33`, `targetSdk = 36`)
- **Koin 4**, **Room 2.8**, **DataStore Preferences**, **Retrofit 2 + OkHttp + Kotlinx Serialization**
- **Coil 2**, **AndroidX Media3 (ExoPlayer)**

## Установка

1. Скачай последний APK из раздела [Releases](https://github.com/Rrepl-ch/gametinder/releases/latest).
2. Установи на Android 13+ (API 33+).
3. В разделе **Настройки** укажи:
   - **OpenRouter API Key** (обязательно)
   - **RAWG API Key** (обязательно)
   - **Steam Web API Key** + ссылку на свой открытый Steam-профиль (опционально)

## Выпуск обновлений через GitHub

Чтобы выпустить новую версию для пользователей приложения:
1. Подними `versionCode` и `versionName` в `app/build.gradle.kts` (например, `2` и `"1.1.0"`).
2. Создай и запушь git-тег `v1.1.0` (или вручную собери `./gradlew assembleRelease` и прикрепи APK в **GitHub Releases**).
3. GitHub Actions workflow `.github/workflows/release.yml` автоматически соберёт APK и опубликует релиз — приложение само предложит пользователям обновиться!
