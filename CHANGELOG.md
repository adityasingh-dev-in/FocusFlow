# Changelog

## Unreleased

### Fix — YouTube Study Mode channel detection on modern YouTube
- Upgraded `ChannelFilter.kt` to fall back to YouTube watch-page accessibility labels (`Subscribe to ...`, `Unsubscribe from ...`, `Go to channel ...`) when newer YouTube Litho layouts omit `channel_name` / `owner_text` view IDs. Still only compares in memory and never logs/stores screen text (Rule 11).
- Added unit tests in `ChannelFilterTest.kt`.

### UI Polish — Unified Blocking tab & organized button layouts
- Replaced the separate YouTube bottom tab with a unified **Blocking** tab (`ui/blocking/BlockingScreen.kt`) containing YouTube blocking/Study Mode, Instagram/Snapchat/Facebook Reels blockers, Whitelist mode, Website & Adult-site blocker, and a link to the offline Study Playlists Player (with Back to Blocking button).
- Cleaned up `LimitsScreen.kt` (now purely permissions + app daily limits) and `StatsScreen.kt` (now purely 7-day chart, insights, schedules, and goals).
- Organized `FocusSections.kt`, `LimitsSections.kt`, and `BlockingScreen.kt` with equal-width button rows, 2-column chip grids, and clear high-contrast active states.

### Fix — Disappearing block overlay on real devices
- Fixed `FocusAccessibilityService.kt` so `TYPE_WINDOW_CONTENT_CHANGED`, System UI, keyboard (IME), and our own `BlockOverlay` window events no longer dismiss an active block overlay over a blocked app.

### Polish — DailyGoal editor & FocusViewModel split
- Added `ui/stats/DailyGoalDialog.kt` and wired daily screen-time goal (15–1440 min) and break reminder interval (10–240 min) editing into `StatsUiState`, `StatsViewModel`, `StatsScreen`, and `MainActivity`.
- Extracted `ui/focus/EmergencyExitController.kt` from `FocusViewModel.kt`.

### Audit cleanup — dynamic theme colors & file splits
- Updated `FocusCard.kt` and `MainActivity.kt` to read `MaterialTheme.colorScheme.background`, `surface`, `primary`, `outline`, and `onSurfaceVariant` so Forest, Ocean, and Ember themes switch full backgrounds cleanly.
- Split `LimitsScreen.kt` into `LimitsSections.kt` + `LimitsScreen.kt` (under 300 lines each).
- Split `FocusScreen.kt` into `FocusSections.kt` + `FocusScreen.kt` (under 300 lines each).
- Extracted `focus/PomodoroTransitions.kt` from `FocusViewModel.kt`.

### Phase 11 — Companion banner and home-screen widget
- Added `ui/companion/CompanionMessages.kt`, `CompanionBanner.kt` (minimal, flat, non-shaming nudges with gentle `animateContentSize`), and `CompanionMessagesTest.kt`.
- Added classic `AppWidgetProvider` in `widget/FocusWidgetProvider.kt` with `res/layout/widget_focus.xml` and `res/xml/focus_widget_info.xml` (shows today's study minutes, streak, and quick Start Focus button; zero Glance dependency).
- Wired `CompanionBanner` into `FocusScreen.kt` and registered `FocusWidgetProvider` in `AndroidManifest.xml`.

### Phase 10 — Schedules, goals, reminders, and Regain-style insights
- Bumped `DATABASE_VERSION` to `4` with manual `MIGRATION_3_4` adding `schedules` and `daily_goals` tables.
- Added `focus/ScheduleManager.kt` and wired `ACTION_SCHEDULE_REMINDER` + `BOOT_COMPLETED` rescheduling in `TimerAlarmReceiver.kt` and `AndroidManifest.xml`.
- Added local date-scoped Reels/Shorts scroll counter in `Prefs.kt` and `FocusAccessibilityService.kt` (integer count only, zero screen text stored).
- Added today's insights (Reels scrolled today, YouTube watch minutes today, 7-day time per tag), daily schedules card, and screen-time/break goal display in `StatsScreen.kt`.

### Phase 9 — Website blocker, Adult-site blocker toggle, and Browser Study Mode
- Bumped `DATABASE_VERSION` to `3` with manual `MIGRATION_2_3` adding `blocked_sites` and `allowed_sites` tables.
- Added `blocking/AdultSiteList.kt` (bundled offline starter list) and `blocking/WebsiteBlocker.kt` + `WebsiteBlockerTest.kt` (in-memory URL normalization, subdomain matching, zero URL logging).
- Wired browser address-bar checks into `FocusAccessibilityService.kt` for Chrome, Firefox, Edge, Brave, Opera, and Samsung Internet.
- Added minimal Website Blocker card (adult-site blocker toggle, Browser Study Mode toggle, custom blocked/allowed domains) to `LimitsScreen.kt`.
- Note: Removed Phase 12 (Multiplayer) per user decision so the app stays lightweight, local-only, and distraction-free.

### Phase 8 — Focus sounds foreground service and free color themes
- Added `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK` permissions and registered `SoundService` in `AndroidManifest.xml`.
- Added `focus/SoundService.kt` generating ambient Rain, White Noise, and Lo-Fi Pad audio locally via `AudioTrack` (zero external files, plays with screen off, stops automatically with the session).
- Updated `ui/theme/Theme.kt` with 4 free themes: Midnight (default), Forest, Ocean, and Ember.
- Wired sound and theme selection into `Prefs.kt`, `FocusUiState.kt`, `FocusViewModel.kt`, `FocusScreen.kt`, `TimerManager.kt`, and `MainActivity.kt`.

### Phase 7 — Reels/Shorts blockers, YouTube channel filter, and 7-day Stats chart
- Bumped `DATABASE_VERSION` to `2` with manual `MIGRATION_1_2` adding the `allowed_channels` table (no destructive migration).
- Added `blocking/ReelsDetector.kt` + `ReelsDetectorTest.kt` (player view-ID matching only for YouTube Shorts, Instagram Reels, Snapchat Spotlight, Facebook Reels; 1.5s Back debounce).
- Added `blocking/ChannelFilter.kt` + `ChannelFilterTest.kt` (in-memory YouTube channel comparison against allowed list; zero screen-text logging).
- Wired both detectors into `FocusAccessibilityService.kt`.
- Added `StatsUiState.kt`, `StatsViewModel.kt`, and full `StatsScreen.kt` with native Compose `Canvas` 7-day Study vs. Distracting bar chart, Reels/Shorts toggles, and allowed channel management.

### Phase 6 — YouTube RSS sync and embedded Study player
- Added `INTERNET` permission to `AndroidManifest.xml` (used solely for YouTube RSS sync and embedded player).
- Added `youtube/LinkParser.kt` + `LinkParserTest.kt` (supports playlist ID/URL and `UC...` channel ID; rejects `@handles` clearly).
- Added `youtube/FeedParser.kt` + `FeedParserTest.kt` (XXE-safe JDK XML parsing, no external library added).
- Added `youtube/YouTubeRepository.kt` (merges new videos and metadata without overwriting watched state or `lastPositionSec`).
- Added `youtube/PlayerScreen.kt` (loads IFrame API with base URL `https://com.focusflow.local` to prevent Error 153, blocks navigation out of player, marks watched at 90% or end, covers related videos with end screen, destroys WebView on exit).
- Added `YouTubeUiState.kt`, `YouTubeViewModel.kt`, and full `YouTubeScreen.kt`, wired in `FocusFlowApp.kt` and `MainActivity.kt`.

### Phase 5 — Strict Mode, Device Admin, Emergency Exit, and GitHub Actions
- Added `res/xml/device_admin.xml` and `blocking/AdminReceiver.kt` for optional uninstall prevention (registered with `BIND_DEVICE_ADMIN`).
- Added `blocking/StrictModeHelper.kt` to dynamically resolve Settings and Package Installer packages and validate the emergency exit sentence.
- Updated `BlockRules.kt`, `FocusAccessibilityService.kt`, and `TimerManager.kt` so Strict Mode blocks Settings/installer screens, disables Pause, and logs `EMERGENCY_EXIT` on early exit.
- Added `FocusDialogs.kt`, Strict Mode toggle/confirmation dialog, and typed + 60-second Emergency Exit dialog in `FocusScreen.kt` / `FocusViewModel.kt`.
- Added `.github/workflows/android-build.yml` for cloud builds and unit tests via GitHub Actions.
- Added Strict Mode unit tests in `BlockRulesTest.kt`.
- Note: No new libraries were added. Build and device checks are pending GitHub Actions push or local JDK/SDK install.

### Phase 4 — Accessibility service, overlay blocker, and app limits
- Added `res/xml/accessibility_service_config.xml` (`flagReportViewIds`, `notificationTimeout="150"`, both window event types).
- Registered `FocusAccessibilityService` in `AndroidManifest.xml` with `BIND_ACCESSIBILITY_SERVICE`.
- Added pure Kotlin `blocking/BlockRules.kt` and unit tests in `BlockRulesTest.kt` (protected apps, daily limits, grace period, focus session end-time safety check, whitelist mode, mindful delay).
- Added `blocking/BlockOverlay.kt` using `TYPE_ACCESSIBILITY_OVERLAY` (no "Display over other apps" permission required) with Blocked and 5-second "Pause & Breathe" screens.
- Added `blocking/FocusAccessibilityService.kt` with 10-second active-app rechecks and zero screen-text logging/storage (Rule 11).
- Added whitelist mode toggle to `Prefs.kt`, `LimitsUiState.kt`, `LimitsViewModel.kt`, `LimitsScreen.kt`, and `MainActivity.kt`.
- Note: No new libraries were added. Build and device checks are pending JDK 17 and Android SDK installation.

### Phase 3 — Permissions, usage monitor, and Limits list
- Added `PACKAGE_USAGE_STATS` and `<queries>` (launcher apps only, no `QUERY_ALL_PACKAGES`) to `AndroidManifest.xml`.
- Added `PermissionChecker.kt` for Usage Access, Accessibility, Notifications, and App Info (Android 13+ restricted setting help).
- Added `UsageEventCalculator.kt` and `UsageMonitor.kt` using `UsageStatsManager.queryEvents` with midnight-crossing handling.
- Added `InstalledAppsLoader.kt` flagging protected system apps (dialer, launcher, keyboard, System UI, FocusFlow).
- Added `LimitsUiState.kt`, `LimitsViewModel.kt`, `LimitsDialogs.kt`, and full Phase 3 `LimitsScreen.kt` (permission cards, Accessibility disclosure dialog, search, daily limit editor, `Block in Focus`, and `Distracting` toggles).
- Added `ON_RESUME` refresh in `MainActivity.kt` and unit tests in `UsageEventCalculatorTest.kt`.
- Note: No new libraries were added. Build and device checks are pending JDK 17 and Android SDK installation.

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
