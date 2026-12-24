# Changelog

## Unreleased

### Phase 2 — Local database, timer, sessions, and streak
- Added Room (`2.6.1`), KSP (`2.0.21-1.0.28`), Coroutines (`1.9.0`), and Lifecycle ViewModel Compose (`2.8.7`) pinned in `gradle/libs.versions.toml`.
- Added local-only Room database (`Entities.kt`, `AppDao.kt`, `AppDatabase.kt`) with no `fallbackToDestructiveMigration`, no login, and no cloud sync.
- Added `Prefs.kt` for persisting active timer state across app kills and reboots.
- Added `TimerManager.kt`, `TimerNotifications.kt`, `TimerAlarmReceiver.kt`, and `StreakCalculator.kt`.
- Added `FocusUiState.kt`, `FocusViewModel.kt`, and full Phase 2 `FocusScreen.kt` (Timer, Pomodoro, Stopwatch, presets 25/50/90, custom 1–180 min, tag, streak, recent sessions).
- Added Phase 2 permissions to `AndroidManifest.xml`: `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`.
- Added unit tests in `StreakCalculatorTest.kt`.
- Note: Build and device checks are pending JDK 17 and Android SDK installation.

### Phase 1 — Project scaffold, theme, navigation, and rules
- Added `AGENTS.md`, `README.md`, `ARCHITECTURE.md`, and `CHANGELOG.md`.
- Configured single-module Gradle build with Kotlin, Jetpack Compose, Material 3, and pinned versions in `gradle/libs.versions.toml`.
- Added `FocusFlowApp`, `MainActivity` with 4-tab bottom navigation (`Focus`, `YouTube`, `Limits`, `Stats`), `Constants.kt`, `Theme.kt`, and placeholder screen composables.
- Added `AndroidManifest.xml` with `allowBackup="false"`, `strings.xml`, and `themes.xml`.
- Note: Build and device checks are pending JDK 17 and Android SDK installation.
