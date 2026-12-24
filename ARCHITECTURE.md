# FocusFlow Architecture

## Current Structure (Phase 1)
```text
FocusFlow/
├── AGENTS.md                        Permanent coding rules
├── README.md                        Build, install, and permissions overview
├── ARCHITECTURE.md                  This file
├── CHANGELOG.md                     Phase history
├── build.gradle.kts                 Top-level plugin aliases
├── settings.gradle.kts              Project name and repositories
├── gradle.properties                JVM and AndroidX flags
├── gradle/
│   └── libs.versions.toml           Pinned library and plugin versions
└── app/
    ├── build.gradle.kts             Android app config (SDK 26..36, Compose)
    ├── proguard-rules.pro           R8 rules placeholder
    └── src/main/
        ├── AndroidManifest.xml      App entry point (Phase 1: no extra permissions)
        ├── res/
        │   ├── values/strings.xml   All UI text
        │   ├── values/themes.xml    Window base theme
        │   └── xml/data_extraction_rules.xml
        └── java/com/focusflow/local/
            ├── FocusFlowApp.kt      Application class (manual DI root)
            ├── MainActivity.kt      Navigation bar and screen host
            ├── core/
            │   └── Constants.kt     Non-UI constants, timings, and tab routes
            └── ui/
                ├── theme/Theme.kt   Color palette, typography, shapes
                ├── focus/FocusScreen.kt
                ├── youtube/YouTubeScreen.kt
                ├── limits/LimitsScreen.kt
                └── stats/StatsScreen.kt
```

## Data Flow (Phase 1)
Screens only render state and pass user events upward. `MainActivity` owns the bottom navigation tab selection and hosts each tab's screen composable inside a Material 3 `Scaffold`.

## To Change X, Edit Y
- **Colors, borders, or corner radii**: `app/src/main/java/com/focusflow/local/ui/theme/Theme.kt`
- **App text or tab labels**: `app/src/main/res/values/strings.xml`
- **Package names, view IDs, URLs, or durations**: `app/src/main/java/com/focusflow/local/core/Constants.kt`
- **Library versions**: `gradle/libs.versions.toml`
- **Bottom navigation tabs**: `app/src/main/java/com/focusflow/local/MainActivity.kt` and `Constants.kt`
