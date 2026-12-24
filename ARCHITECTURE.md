# FocusFlow Architecture

## Current Structure (Phase 2)
```text
FocusFlow/
├── AGENTS.md                        Permanent coding rules
├── README.md                        Build, install, and permissions overview
├── ARCHITECTURE.md                  This file
├── CHANGELOG.md                     Phase history
├── build.gradle.kts                 Top-level plugin aliases (incl. KSP)
├── settings.gradle.kts              Project name and repositories
├── gradle.properties                JVM and AndroidX flags
├── gradle/
│   └── libs.versions.toml           Pinned library and plugin versions
└── app/
    ├── build.gradle.kts             Android app config (SDK 26..36, Compose, Room)
    ├── proguard-rules.pro           R8 rules placeholder
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml  Phase 2 permissions + TimerAlarmReceiver
        │   ├── res/
        │   │   ├── values/strings.xml
        │   │   ├── values/themes.xml
        │   │   └── xml/data_extraction_rules.xml
        │   └── java/com/focusflow/local/
        │       ├── FocusFlowApp.kt          Manual DI root (local DB, Prefs, TimerManager)
        │       ├── MainActivity.kt          Navigation bar & notification permission prompt
        │       ├── core/Constants.kt        Non-UI constants, timings, routes, IDs
        │       ├── data/
        │       │   ├── Entities.kt          Room tables (100% local SQLite)
        │       │   ├── AppDao.kt            Local SQL queries
        │       │   ├── AppDatabase.kt       Room DB (no destructive migration)
        │       │   └── Prefs.kt             Active timer persistence
        │       ├── focus/
        │       │   ├── StreakCalculator.kt  Pure Kotlin streak math (unit tested)
        │       │   ├── TimerNotifications.kt Ongoing/done notifications
        │       │   ├── TimerManager.kt      Start/pause/resume/stop/recover sessions
        │       │   └── TimerAlarmReceiver.kt Completion alarm + BOOT_COMPLETED recovery
        │       └── ui/
        │           ├── theme/Theme.kt       Colors, typography (tnum), shapes
        │           ├── components/FocusCard.kt
        │           ├── focus/
        │           │   ├── FocusUiState.kt
        │           │   ├── FocusViewModel.kt
        │           │   └── FocusScreen.kt
        │           ├── youtube/YouTubeScreen.kt
        │           ├── limits/LimitsScreen.kt
        │           └── stats/StatsScreen.kt
        └── test/java/com/focusflow/local/focus/
            └── StreakCalculatorTest.kt
```

## Data Flow (Phase 2)
All data is stored locally on the device in Room SQLite (`focusflow.db`) and `SharedPreferences` (`focusflow_prefs`). There is no login, logout, or remote database.
`FocusScreen` renders `FocusUiState` and sends button events to `FocusViewModel`. `FocusViewModel` delegates timer persistence and alarms to `TimerManager` and reads sessions/streak reactively from `AppDao`.

## To Change X, Edit Y
- **Timer presets or Pomodoro durations**: `app/src/main/java/com/focusflow/local/core/Constants.kt`
- **Database schema**: `data/Entities.kt` (must bump `DATABASE_VERSION` in `Constants.kt` and add a `Migration` in `data/AppDatabase.kt`)
- **Streak calculation**: `focus/StreakCalculator.kt`
- **Colors, borders, or corner radii**: `ui/theme/Theme.kt`
- **UI text or notification copy**: `res/values/strings.xml`
- **Library versions**: `gradle/libs.versions.toml`
