# FocusFlow Architecture

## Current Structure (Phase 3)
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
        │   ├── AndroidManifest.xml  Phase 2-3 permissions + <queries> + TimerAlarmReceiver
        │   ├── res/
        │   │   ├── values/strings.xml
        │   │   ├── values/themes.xml
        │   │   └── xml/data_extraction_rules.xml
        │   └── java/com/focusflow/local/
        │       ├── FocusFlowApp.kt          Manual DI root (local DB, Prefs, timer, usage)
        │       ├── MainActivity.kt          Navigation bar & ON_RESUME permission refresh
        │       ├── core/
        │       │   ├── Constants.kt         Non-UI constants, timings, routes, IDs
        │       │   └── PermissionChecker.kt Permission checks & safe Settings intents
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
        │       ├── usage/
        │       │   ├── UsageEventCalculator.kt Pure resume/pause pairing (unit tested)
        │       │   ├── UsageMonitor.kt      UsageStatsManager.queryEvents wrapper
        │       │   └── InstalledAppsLoader.kt Launchable apps + protected app detection
        │       └── ui/
        │           ├── theme/Theme.kt       Colors, typography (tnum), shapes
        │           ├── components/FocusCard.kt
        │           ├── focus/               FocusUiState, FocusViewModel, FocusScreen
        │           ├── limits/              LimitsUiState, LimitsViewModel, LimitsDialogs, LimitsScreen
        │           ├── youtube/YouTubeScreen.kt
        │           └── stats/StatsScreen.kt
        └── test/java/com/focusflow/local/
            ├── focus/StreakCalculatorTest.kt
            └── usage/UsageEventCalculatorTest.kt
```

## Data Flow (Phase 3)
All data is stored locally on the device in Room SQLite (`focusflow.db`) and `SharedPreferences` (`focusflow_prefs`). There is no login, logout, or remote database.
- `FocusScreen` renders `FocusUiState` and sends events to `FocusViewModel`.
- `LimitsScreen` renders `LimitsUiState` and sends events to `LimitsViewModel`, which combines `InstalledAppsLoader`, `UsageMonitor`, and `AppDao.observeAppRules()`. `MainActivity` refreshes `LimitsViewModel` on every `ON_RESUME`.

## To Change X, Edit Y
- **Timer presets or Pomodoro durations**: `core/Constants.kt`
- **Database schema**: `data/Entities.kt` (must bump `DATABASE_VERSION` in `core/Constants.kt` and add a `Migration` in `data/AppDatabase.kt`)
- **Usage event pairing / midnight clamping**: `usage/UsageEventCalculator.kt`
- **Protected system apps (Rule 12)**: `usage/InstalledAppsLoader.kt`
- **Colors, borders, or corner radii**: `ui/theme/Theme.kt`
- **UI text or notification copy**: `res/values/strings.xml`
- **Library versions**: `gradle/libs.versions.toml`
