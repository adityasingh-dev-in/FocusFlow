/*
 * File: app/src/main/java/com/focusflow/local/ui/limits/LimitsViewModel.kt
 * Purpose: Loads permissions, launchable apps, daily usage, and Room AppRules for the Limits tab.
 * Called by: MainActivity and LimitsScreen.
 * What can break it: Never allow blocking or setting limits on protected system apps (Rule 12).
 */
package com.focusflow.local.ui.limits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.focusflow.local.blocking.WebsiteBlocker
import com.focusflow.local.core.Constants
import com.focusflow.local.core.PermissionChecker
import com.focusflow.local.data.AllowedSite
import com.focusflow.local.data.AppDao
import com.focusflow.local.data.AppRule
import com.focusflow.local.data.BlockedSite
import com.focusflow.local.data.Prefs
import com.focusflow.local.usage.InstalledAppInfo
import com.focusflow.local.usage.InstalledAppsLoader
import com.focusflow.local.usage.UsageMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LimitsViewModel(
    private val permissionChecker: PermissionChecker,
    private val usageMonitor: UsageMonitor,
    private val appsLoader: InstalledAppsLoader,
    private val dao: AppDao,
    private val prefs: Prefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(LimitsUiState())
    val uiState: StateFlow<LimitsUiState> = _uiState.asStateFlow()

    private var cachedInstalledApps: List<InstalledAppInfo> = emptyList()
    private var cachedUsageMinutes: Map<String, Int> = emptyMap()
    private var cachedRulesByPackage: Map<String, AppRule> = emptyMap()

    init {
        observeAppRules()
        observeSites()
        refresh()
    }

    fun refresh() {
        val status = permissionChecker.checkAll()
        val whitelist = prefs.isWhitelistModeEnabled()
        val adult = prefs.isAdultSiteBlockerEnabled()
        val browserStudy = prefs.isBrowserStudyModeEnabled()
        _uiState.update {
            it.copy(
                permissions = status,
                whitelistModeEnabled = whitelist,
                adultSiteBlockerEnabled = adult,
                browserStudyModeEnabled = browserStudy,
                settingsOpenError = false
            )
        }

        viewModelScope.launch {
            val (apps, usage) = withContext(Dispatchers.IO) {
                Pair(
                    appsLoader.loadLaunchableApps(),
                    usageMonitor.queryTodayUsedMinutes()
                )
            }
            cachedInstalledApps = apps
            cachedUsageMinutes = usage
            rebuildAppItems()
        }
    }

    fun toggleWhitelistMode() {
        val next = !_uiState.value.whitelistModeEnabled
        prefs.setWhitelistModeEnabled(next)
        _uiState.update { it.copy(whitelistModeEnabled = next) }
    }

    fun toggleAdultSiteBlocker() {
        val next = !_uiState.value.adultSiteBlockerEnabled
        prefs.setAdultSiteBlockerEnabled(next)
        _uiState.update { it.copy(adultSiteBlockerEnabled = next) }
    }

    fun toggleBrowserStudyMode() {
        val next = !_uiState.value.browserStudyModeEnabled
        prefs.setBrowserStudyModeEnabled(next)
        _uiState.update { it.copy(browserStudyModeEnabled = next) }
    }

    fun updateBlockedSiteInput(input: String) {
        _uiState.update { it.copy(blockedSiteInput = input) }
    }

    fun updateAllowedSiteInput(input: String) {
        _uiState.update { it.copy(allowedSiteInput = input) }
    }

    fun addBlockedSite() {
        val domain = WebsiteBlocker.normalizeDomain(_uiState.value.blockedSiteInput) ?: return
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertBlockedSite(BlockedSite(domain = domain, addedAtMs = System.currentTimeMillis()))
        }
        _uiState.update { it.copy(blockedSiteInput = "") }
    }

    fun removeBlockedSite(domain: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteBlockedSite(domain)
        }
    }

    fun addAllowedSite() {
        val domain = WebsiteBlocker.normalizeDomain(_uiState.value.allowedSiteInput) ?: return
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertAllowedSite(AllowedSite(domain = domain, addedAtMs = System.currentTimeMillis()))
        }
        _uiState.update { it.copy(allowedSiteInput = "") }
    }

    fun removeAllowedSite(domain: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAllowedSite(domain)
        }
    }

    private fun observeSites() {
        viewModelScope.launch {
            dao.observeBlockedSites().collect { list ->
                _uiState.update { state -> state.copy(blockedSites = list.map { it.domain }) }
            }
        }
        viewModelScope.launch {
            dao.observeAllowedSites().collect { list ->
                _uiState.update { state -> state.copy(allowedSites = list.map { it.domain }) }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onUsageAccessClick() {
        val opened = permissionChecker.openUsageAccessSettings()
        if (!opened) {
            _uiState.update { it.copy(settingsOpenError = true) }
        }
    }

    fun onNotificationsClick() {
        val opened = permissionChecker.openNotificationSettings()
        if (!opened) {
            _uiState.update { it.copy(settingsOpenError = true) }
        }
    }

    fun onAppInfoClick() {
        val opened = permissionChecker.openAppInfoSettings()
        if (!opened) {
            _uiState.update { it.copy(settingsOpenError = true) }
        }
    }

    fun onAccessibilityClick() {
        _uiState.update { it.copy(showAccessibilityExplanationDialog = true) }
    }

    fun dismissAccessibilityDialog() {
        _uiState.update { it.copy(showAccessibilityExplanationDialog = false) }
    }

    fun confirmOpenAccessibilitySettings() {
        _uiState.update { it.copy(showAccessibilityExplanationDialog = false) }
        val opened = permissionChecker.openAccessibilitySettings()
        if (!opened) {
            _uiState.update { it.copy(settingsOpenError = true) }
        }
    }

    fun openLimitDialog(item: AppLimitItem) {
        if (item.isProtected) {
            return
        }
        _uiState.update {
            it.copy(
                editingApp = item,
                editingLimitText = item.dailyLimitMinutes?.toString() ?: "",
                editingLimitError = false
            )
        }
    }

    fun dismissLimitDialog() {
        _uiState.update {
            it.copy(editingApp = null, editingLimitText = "", editingLimitError = false)
        }
    }

    fun updateEditingLimitText(input: String) {
        val digitsOnly = input.filter { it.isDigit() }
        val parsed = digitsOnly.toIntOrNull()
        val isValid = digitsOnly.isEmpty() || (
            parsed != null &&
                parsed in Constants.APP_LIMIT_MIN_MINUTES..Constants.APP_LIMIT_MAX_MINUTES
            )
        _uiState.update {
            it.copy(editingLimitText = digitsOnly, editingLimitError = !isValid)
        }
    }

    fun saveEditingLimit() {
        val state = _uiState.value
        val target = state.editingApp ?: return
        if (target.isProtected) {
            dismissLimitDialog()
            return
        }
        val parsed = state.editingLimitText.toIntOrNull()
        if (parsed == null ||
            parsed !in Constants.APP_LIMIT_MIN_MINUTES..Constants.APP_LIMIT_MAX_MINUTES
        ) {
            _uiState.update { it.copy(editingLimitError = true) }
            return
        }
        saveRuleUpdate(target) { current -> current.copy(dailyLimitMinutes = parsed) }
        dismissLimitDialog()
    }

    fun clearEditingLimit() {
        val target = _uiState.value.editingApp ?: return
        saveRuleUpdate(target) { current -> current.copy(dailyLimitMinutes = null) }
        dismissLimitDialog()
    }

    fun toggleBlockInFocus(item: AppLimitItem) {
        if (item.isProtected) {
            return
        }
        saveRuleUpdate(item) { current -> current.copy(blockInFocus = !current.blockInFocus) }
    }

    fun toggleDistracting(item: AppLimitItem) {
        if (item.isProtected) {
            return
        }
        saveRuleUpdate(item) { current -> current.copy(isDistracting = !current.isDistracting) }
    }

    private fun saveRuleUpdate(item: AppLimitItem, transform: (AppRule) -> AppRule) {
        viewModelScope.launch(Dispatchers.IO) {
            val base = cachedRulesByPackage[item.packageName] ?: AppRule(
                packageName = item.packageName,
                appName = item.appName
            )
            dao.upsertAppRule(transform(base))
        }
    }

    private fun observeAppRules() {
        viewModelScope.launch {
            dao.observeAppRules().collect { rules ->
                cachedRulesByPackage = rules.associateBy { it.packageName }
                rebuildAppItems()
            }
        }
    }

    private fun rebuildAppItems() {
        val items = cachedInstalledApps.map { app ->
            val rule = cachedRulesByPackage[app.packageName]
            AppLimitItem(
                packageName = app.packageName,
                appName = app.appName,
                usedMinutesToday = cachedUsageMinutes[app.packageName] ?: 0,
                dailyLimitMinutes = if (app.isProtected) null else rule?.dailyLimitMinutes,
                blockInFocus = if (app.isProtected) false else (rule?.blockInFocus ?: false),
                isDistracting = if (app.isProtected) false else (rule?.isDistracting ?: false),
                isProtected = app.isProtected
            )
        }
        _uiState.update { it.copy(apps = items) }
    }

    class Factory(
        private val permissionChecker: PermissionChecker,
        private val usageMonitor: UsageMonitor,
        private val appsLoader: InstalledAppsLoader,
        private val dao: AppDao,
        private val prefs: Prefs
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LimitsViewModel(permissionChecker, usageMonitor, appsLoader, dao, prefs) as T
        }
    }
}
