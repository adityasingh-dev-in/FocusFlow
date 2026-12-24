# FocusFlow Architecture

## Current Structure (Phase 4)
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
        │   ├── AndroidManifest.xml  Permissions, <queries>, TimerAlarmReceiver, AccessibilityService
        │   ├── res/
        │   │   ├── values/strings.xml
        │   │   ├── values/themes.xml
        │   │   └── xml/
        │   │       ├── data_extraction_rules.xml
        │   │       └── accessibility_service_config.xml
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
        │       │   └── Prefs.kt             Active timer & whitelist mode persistence
        │       ├── focus/
        │       │   ├── StreakCalculator.kt  Pure Kotlin streak math (unit tested)
        │       │   ├── TimerNotifications.kt Ongoing/done notifications
        │       │   ├── TimerManager.kt      Start/pause/resume/stop/recover sessions
        │       │   └── TimerAlarmReceiver.kt Completion alarm + BOOT_COMPLETED recovery
        │       ├── usage/
        │       │   ├── UsageEventCalculator.kt Pure resume/pause pairing (unit tested)
        │       │   ├── UsageMonitor.kt      UsageStatsManager.queryEvents wrapper
        │       │   └── InstalledAppsLoader.kt Launchable apps + protected app detection
        │       ├── blocking/
        │       │   ├── BlockRules.kt        Pure Kotlin block decision engine (unit tested)
        │       │   ├── BlockOverlay.kt      TYPE_ACCESSIBILITY_OVERLAY blocked/breathe views
        │       │   └── FocusAccessibilityService.kt Active-app monitor & 10s recheck loop
        │       └── ui/
        │           ├── theme/Theme.kt       Colors, typography (tnum), shapes
        │           ├── components/FocusCard.kt
        │           ├── focus/               FocusUiState, FocusViewModel, FocusScreen
        │           ├── limits/              LimitsUiState, LimitsViewModel, LimitsDialogs, LimitsScreen
        │           ├── youtube/YouTubeScreen.kt
        │           └── stats/StatsScreen.kt
        └── test/java/com/focusflow/local/
            ├── focus/StreakCalculatorTest.kt
            ├── usage/UsageEventCalculatorTest.kt
            └── blocking/BlockRulesTest.kt
```

## Data Flow (Phase 4)
All data is stored locally on the device in Room SQLite (`focusflow.db`) and `SharedPreferences` (`focusflow_prefs`). There is no login, logout, or remote database.
- `FocusAccessibilityService` observes active window packages (never reading/logging screen text), checks rules every 10 seconds with `BlockRules.evaluate(...)`, and displays `BlockOverlay` via `TYPE_ACCESSIBILITY_OVERLAY`.
- `LimitsScreen` displays permissions, whitelist mode toggle, and per-app limits/toggles backed by `LimitsViewModel`.

## To Change X, Edit Y
- **Blocking decision rules / safety end-time check**: `blocking/BlockRules.kt`
- **Overlay layout or buttons**: `blocking/BlockOverlay.kt`
- **10-second recheck interval or grace period**: `core/Constants.kt`
- **Database schema**: `data/Entities.kt` (must bump `DATABASE_VERSION` and add a `Migration`)
- **UI text**: `res/values/strings.xml`
