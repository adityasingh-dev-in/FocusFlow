/*
 * File: app/src/main/java/com/focusflow/local/MainActivity.kt
 * Purpose: Hosts the bottom navigation bar, handles permission prompts/resume refreshes, and switches tabs.
 * Called by: Android OS launcher intent defined in AndroidManifest.xml.
 * What can break it: Putting business logic or database queries here makes the activity hard to maintain.
 */
package com.focusflow.local

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.focusflow.local.core.Constants
import com.focusflow.local.ui.blocking.BlockingScreen
import com.focusflow.local.ui.focus.FocusScreen
import com.focusflow.local.ui.focus.FocusViewModel
import com.focusflow.local.ui.limits.LimitsScreen
import com.focusflow.local.ui.limits.LimitsViewModel
import com.focusflow.local.ui.stats.StatsScreen
import com.focusflow.local.ui.stats.StatsViewModel
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowTheme
import com.focusflow.local.ui.youtube.YouTubeScreen
import com.focusflow.local.ui.youtube.YouTubeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FocusFlowNavigationHost()
        }
    }
}

private data class NavTab(
    val route: String,
    @StringRes val labelResId: Int,
    val icon: ImageVector
)

private val mainTabs = listOf(
    NavTab(Constants.ROUTE_FOCUS, R.string.tab_focus, Icons.Outlined.Timer),
    NavTab(Constants.ROUTE_BLOCKING, R.string.tab_blocking, Icons.Outlined.Block),
    NavTab(Constants.ROUTE_LIMITS, R.string.tab_limits, Icons.Outlined.HourglassTop),
    NavTab(Constants.ROUTE_STATS, R.string.tab_stats, Icons.Outlined.BarChart)
)

@Composable
private fun FocusFlowNavigationHost() {
    val context = LocalContext.current
    val app = context.applicationContext as FocusFlowApp

    val focusViewModel: FocusViewModel = viewModel(
        factory = FocusViewModel.Factory(
            appContext = app,
            timerManager = app.timerManager,
            dao = app.database.appDao(),
            notifications = app.timerNotifications,
            prefs = app.prefs
        )
    )
    val limitsViewModel: LimitsViewModel = viewModel(
        factory = LimitsViewModel.Factory(
            permissionChecker = app.permissionChecker,
            usageMonitor = app.usageMonitor,
            appsLoader = app.installedAppsLoader,
            dao = app.database.appDao(),
            prefs = app.prefs
        )
    )
    val youTubeViewModel: YouTubeViewModel = viewModel(
        factory = YouTubeViewModel.Factory(repository = app.youTubeRepository)
    )
    val statsViewModel: StatsViewModel = viewModel(
        factory = StatsViewModel.Factory(
            dao = app.database.appDao(),
            prefs = app.prefs,
            usageMonitor = app.usageMonitor,
            scheduleManager = app.scheduleManager
        )
    )

    val focusUiState by focusViewModel.uiState.collectAsState()
    val limitsUiState by limitsViewModel.uiState.collectAsState()
    val youTubeUiState by youTubeViewModel.uiState.collectAsState()
    val statsUiState by statsViewModel.uiState.collectAsState()

    // Recheck permissions and usage totals whenever the user returns from system Settings.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                limitsViewModel.refresh()
                statsViewModel.refreshTodayCounters()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        limitsViewModel.refresh()
        focusViewModel.requestStartSession()
    }

    var selectedRoute by rememberSaveable { mutableStateOf(Constants.ROUTE_FOCUS) }

    FocusFlowTheme(themeId = focusUiState.selectedThemeId) {
        Scaffold(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                ) {
                    mainTabs.forEach { tab ->
                        val label = stringResource(tab.labelResId)
                        NavigationBarItem(
                            selected = selectedRoute == tab.route ||
                                (tab.route == Constants.ROUTE_BLOCKING && selectedRoute == Constants.ROUTE_YOUTUBE),
                            onClick = { selectedRoute = tab.route },
                            icon = { Icon(imageVector = tab.icon, contentDescription = label) },
                            label = { Text(text = label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.outline,
                                unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (selectedRoute) {
            Constants.ROUTE_FOCUS -> FocusScreen(
                uiState = focusUiState,
                onSelectMode = focusViewModel::selectMode,
                onSelectPresetMinutes = focusViewModel::selectPresetMinutes,
                onCustomMinutesChange = focusViewModel::updateCustomMinutes,
                onTagChange = focusViewModel::updateTag,
                onSelectSound = focusViewModel::selectSound,
                onSelectTheme = focusViewModel::selectTheme,
                onToggleStrictMode = focusViewModel::toggleStrictModeSelection,
                onStartClick = {
                    val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !app.timerNotifications.hasNotificationPermission()
                    if (needsPermission) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        focusViewModel.requestStartSession()
                    }
                },
                onConfirmStrictStart = focusViewModel::confirmStartStrictSession,
                onDismissStrictConfirm = focusViewModel::dismissStrictConfirmDialog,
                onPauseClick = focusViewModel::pauseSession,
                onResumeClick = focusViewModel::resumeSession,
                onStopClick = focusViewModel::stopSession,
                onEmergencyInputChange = focusViewModel::updateEmergencyExitInput,
                onConfirmEmergencyExit = focusViewModel::confirmEmergencyExit,
                onDismissEmergencyExit = focusViewModel::dismissEmergencyExitDialog,
                modifier = contentModifier
            )
            Constants.ROUTE_BLOCKING -> BlockingScreen(
                statsUiState = statsUiState,
                limitsUiState = limitsUiState,
                onToggleReels = statsViewModel::toggleReelsSetting,
                onToggleYouTubeStudyMode = statsViewModel::toggleYouTubeStudyMode,
                onChannelInputChange = statsViewModel::updateChannelInput,
                onAddChannel = statsViewModel::addAllowedChannel,
                onRemoveChannel = statsViewModel::removeAllowedChannel,
                onOpenStudyPlayer = { selectedRoute = Constants.ROUTE_YOUTUBE },
                onToggleWhitelistMode = limitsViewModel::toggleWhitelistMode,
                onToggleAdultBlocker = limitsViewModel::toggleAdultSiteBlocker,
                onToggleBrowserStudyMode = limitsViewModel::toggleBrowserStudyMode,
                onBlockedSiteInputChange = limitsViewModel::updateBlockedSiteInput,
                onAllowedSiteInputChange = limitsViewModel::updateAllowedSiteInput,
                onAddBlockedSite = limitsViewModel::addBlockedSite,
                onRemoveBlockedSite = limitsViewModel::removeBlockedSite,
                onAddAllowedSite = limitsViewModel::addAllowedSite,
                onRemoveAllowedSite = limitsViewModel::removeAllowedSite,
                modifier = contentModifier
            )
            Constants.ROUTE_YOUTUBE -> YouTubeScreen(
                uiState = youTubeUiState,
                onInputChange = youTubeViewModel::updateInput,
                onAddClick = youTubeViewModel::addAndSyncFromInput,
                onSelectPlaylist = youTubeViewModel::selectPlaylist,
                onRefreshClick = youTubeViewModel::refreshSelectedPlaylist,
                onVideoClick = youTubeViewModel::openVideo,
                onClosePlayer = youTubeViewModel::closePlayer,
                onProgressUpdate = youTubeViewModel::saveVideoProgress,
                onMarkWatched = youTubeViewModel::markVideoWatched,
                onBackToBlocking = { selectedRoute = Constants.ROUTE_BLOCKING },
                modifier = contentModifier
            )
            Constants.ROUTE_LIMITS -> LimitsScreen(
                uiState = limitsUiState,
                onSearchQueryChange = limitsViewModel::updateSearchQuery,
                onUsageAccessClick = limitsViewModel::onUsageAccessClick,
                onAccessibilityClick = limitsViewModel::onAccessibilityClick,
                onNotificationsClick = limitsViewModel::onNotificationsClick,
                onAppInfoClick = limitsViewModel::onAppInfoClick,
                onDismissAccessibilityDialog = limitsViewModel::dismissAccessibilityDialog,
                onConfirmOpenAccessibility = limitsViewModel::confirmOpenAccessibilitySettings,
                onSetLimitClick = limitsViewModel::openLimitDialog,
                onToggleBlockInFocus = limitsViewModel::toggleBlockInFocus,
                onToggleDistracting = limitsViewModel::toggleDistracting,
                onLimitTextChange = limitsViewModel::updateEditingLimitText,
                onSaveLimit = limitsViewModel::saveEditingLimit,
                onClearLimit = limitsViewModel::clearEditingLimit,
                onDismissLimitDialog = limitsViewModel::dismissLimitDialog,
                modifier = contentModifier
            )
            Constants.ROUTE_STATS -> StatsScreen(
                uiState = statsUiState,
                onAddQuickSchedule = statsViewModel::addQuickMorningSchedule,
                onDeleteSchedule = statsViewModel::deleteSchedule,
                onEditGoalsClick = statsViewModel::openGoalDialog,
                onGoalScreenTimeChange = statsViewModel::updateEditingScreenTimeGoal,
                onGoalBreakReminderChange = statsViewModel::updateEditingBreakReminder,
                onSaveGoals = statsViewModel::saveDailyGoal,
                onDismissGoals = statsViewModel::dismissGoalDialog,
                modifier = contentModifier
            )
            else -> FocusScreen(
                uiState = focusUiState,
                onSelectMode = focusViewModel::selectMode,
                onSelectPresetMinutes = focusViewModel::selectPresetMinutes,
                onCustomMinutesChange = focusViewModel::updateCustomMinutes,
                onTagChange = focusViewModel::updateTag,
                onSelectSound = focusViewModel::selectSound,
                onSelectTheme = focusViewModel::selectTheme,
                onToggleStrictMode = focusViewModel::toggleStrictModeSelection,
                onStartClick = focusViewModel::requestStartSession,
                onConfirmStrictStart = focusViewModel::confirmStartStrictSession,
                onDismissStrictConfirm = focusViewModel::dismissStrictConfirmDialog,
                onPauseClick = focusViewModel::pauseSession,
                onResumeClick = focusViewModel::resumeSession,
                onStopClick = focusViewModel::stopSession,
                onEmergencyInputChange = focusViewModel::updateEmergencyExitInput,
                onConfirmEmergencyExit = focusViewModel::confirmEmergencyExit,
                onDismissEmergencyExit = focusViewModel::dismissEmergencyExitDialog,
                modifier = contentModifier
            )
        }
    }
    }
}
