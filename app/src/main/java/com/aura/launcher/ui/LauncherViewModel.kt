package com.aura.launcher.ui

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aura.launcher.data.AppInfo
import com.aura.launcher.data.AppRepository
import com.aura.launcher.data.DesktopDensity
import com.aura.launcher.data.DrawerViewMode
import com.aura.launcher.data.LauncherPreferences
import com.aura.launcher.data.MaterialPalette
import com.aura.launcher.data.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class SystemStatus(
    val now: LocalDateTime = LocalDateTime.now(),
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = true
)

data class DrawerSection(
    val letter: Char,
    val apps: List<AppInfo>
)

data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppInfo> = emptyList(),
    val desktopPinnedApps: List<AppInfo> = emptyList(),
    val taskbarPinnedApps: List<AppInfo> = emptyList(),
    val desktopPinnedIds: Set<String> = emptySet(),
    val taskbarPinnedIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val isDrawerOpen: Boolean = false,
    val isQuickSettingsOpen: Boolean = false,
    val isReorderMode: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palette: MaterialPalette = MaterialPalette.DYNAMIC,
    val drawerViewMode: DrawerViewMode = DrawerViewMode.GRID,
    val density: DesktopDensity = DesktopDensity.COMFORTABLE,
    val showWidgets: Boolean = true,
    val showLabels: Boolean = true,
    val wallpaperDimPercent: Int = 28,
    val systemStatus: SystemStatus = SystemStatus()
) {
    val filteredApps: List<AppInfo>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return allApps
            return allApps.filter {
                it.label.contains(q, ignoreCase = true) ||
                    it.packageName.contains(q, ignoreCase = true)
            }
        }

    val drawerSections: List<DrawerSection>
        get() = filteredApps
            .groupBy { it.sectionLetter }
            .toSortedMap(compareBy { if (it == '#') 'Z' + 1 else it })
            .map { (letter, apps) -> DrawerSection(letter, apps) }

    val availableLetters: List<Char>
        get() = drawerSections.map { it.letter }
}

sealed interface LauncherEvent {
    data class Message(val text: String, val undoAction: (() -> Unit)? = null) : LauncherEvent
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    val repository = AppRepository(application)
    private val preferences = LauncherPreferences(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LauncherEvent>()
    val events: SharedFlow<LauncherEvent> = _events.asSharedFlow()

    private var desktopOrder: MutableList<String> = mutableListOf()
    private var taskbarOrder: MutableList<String> = mutableListOf()
    private var hasInitializedDefaults = false

    init {
        val saved = preferences.read()
        desktopOrder = saved.desktopPinnedIds.toMutableList()
        taskbarOrder = saved.taskbarPinnedIds.toMutableList()
        hasInitializedDefaults = saved.hasInitializedDefaults

        _uiState.update {
            it.copy(
                themeMode = saved.themeMode,
                palette = saved.palette,
                drawerViewMode = saved.drawerViewMode,
                density = saved.density,
                showWidgets = saved.showWidgets,
                showLabels = saved.showLabels,
                wallpaperDimPercent = saved.wallpaperDimPercent
            )
        }

        refreshApps()
        refreshSystemStatus()
        startClockTicker()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                refreshSystemStatus()
                val nowMs = System.currentTimeMillis()
                val delayMs = 60_000L - (nowMs % 60_000L) + 150L
                delay(delayMs.coerceAtLeast(1_000L))
            }
        }
    }

    fun refreshSystemStatus() {
        val app = getApplication<Application>()
        val batteryIntent = runCatching {
            app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()

        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val cm = app.getSystemService(ConnectivityManager::class.java)
        val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        _uiState.update {
            it.copy(
                systemStatus = SystemStatus(
                    now = LocalDateTime.now(),
                    batteryPercent = percent.coerceIn(0, 100),
                    isCharging = isCharging,
                    isWifiConnected = isWifi
                )
            )
        }
    }

    fun refreshApps(changedPackage: String? = null) {
        if (changedPackage != null) {
            repository.clearIconCache(changedPackage)
        }
        viewModelScope.launch {
            val apps = repository.loadLaunchableApps()
            val byId = apps.associateBy { it.id }

            if (!hasInitializedDefaults && apps.isNotEmpty()) {
                val seededDesktop = pickDefaultFavorites(apps, maxCount = 8)
                val seededTaskbar = pickDefaultFavorites(apps, maxCount = 5)
                desktopOrder = seededDesktop.map { it.id }.toMutableList()
                taskbarOrder = seededTaskbar.map { it.id }.toMutableList()
                hasInitializedDefaults = true
                preferences.saveDesktopPins(desktopOrder)
                preferences.saveTaskbarPins(taskbarOrder)
            } else {
                // Keep only installed apps in the saved orders.
                val validDesktop = desktopOrder.filter { it in byId }
                val validTaskbar = taskbarOrder.filter { it in byId }
                if (validDesktop.size != desktopOrder.size) {
                    desktopOrder = validDesktop.toMutableList()
                    preferences.saveDesktopPins(desktopOrder)
                }
                if (validTaskbar.size != taskbarOrder.size) {
                    taskbarOrder = validTaskbar.toMutableList()
                    preferences.saveTaskbarPins(taskbarOrder)
                }
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    allApps = apps,
                    desktopPinnedApps = desktopOrder.mapNotNull { id -> byId[id] },
                    taskbarPinnedApps = taskbarOrder.mapNotNull { id -> byId[id] },
                    desktopPinnedIds = desktopOrder.toSet(),
                    taskbarPinnedIds = taskbarOrder.toSet()
                )
            }
        }
    }

    private fun pickDefaultFavorites(apps: List<AppInfo>, maxCount: Int): List<AppInfo> {
        val preferredKeywords = listOf(
            "phone", "dialer", "messages", "messaging", "sms",
            "chrome", "browser", "camera", "photos", "gallery",
            "settings", "calendar", "mail", "gmail", "clock", "maps", "music", "play"
        )
        val picked = mutableListOf<AppInfo>()
        for (keyword in preferredKeywords) {
            if (picked.size >= maxCount) break
            val match = apps.firstOrNull { app ->
                app !in picked && (
                    app.label.contains(keyword, ignoreCase = true) ||
                        app.packageName.contains(keyword, ignoreCase = true)
                    )
            }
            if (match != null) picked.add(match)
        }
        for (app in apps) {
            if (picked.size >= maxCount) break
            if (app !in picked) picked.add(app)
        }
        return picked
    }

    fun setDrawerOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isDrawerOpen = open,
                isQuickSettingsOpen = if (open) false else it.isQuickSettingsOpen,
                searchQuery = if (!open) "" else it.searchQuery
            )
        }
    }

    fun toggleDrawer() {
        setDrawerOpen(!_uiState.value.isDrawerOpen)
    }

    fun setQuickSettingsOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isQuickSettingsOpen = open,
                isDrawerOpen = if (open) false else it.isDrawerOpen
            )
        }
    }

    fun toggleQuickSettings() {
        setQuickSettingsOpen(!_uiState.value.isQuickSettingsOpen)
    }

    fun setReorderMode(enabled: Boolean) {
        _uiState.update { it.copy(isReorderMode = enabled) }
    }

    fun toggleReorderMode() {
        _uiState.update { it.copy(isReorderMode = !it.isReorderMode) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun handleBackPress(): Boolean {
        val state = _uiState.value
        return when {
            state.isQuickSettingsOpen -> {
                setQuickSettingsOpen(false)
                true
            }
            state.isDrawerOpen -> {
                setDrawerOpen(false)
                true
            }
            state.isReorderMode -> {
                setReorderMode(false)
                true
            }
            else -> false
        }
    }

    fun launchApp(app: AppInfo) {
        val ok = repository.launchApp(app)
        if (ok) {
            setDrawerOpen(false)
            setQuickSettingsOpen(false)
        } else {
            emitMessage("Could not open ${app.label}")
        }
    }

    fun pinToDesktop(app: AppInfo) {
        if (app.id in desktopOrder) return
        desktopOrder.add(app.id)
        preferences.saveDesktopPins(desktopOrder)
        syncPinnedLists()
        emitMessage("Pinned ${app.label} to desktop")
    }

    fun unpinFromDesktop(app: AppInfo) {
        val previousIndex = desktopOrder.indexOf(app.id)
        if (previousIndex == -1) return
        desktopOrder.removeAt(previousIndex)
        preferences.saveDesktopPins(desktopOrder)
        syncPinnedLists()
        emitMessage("Unpinned ${app.label}") {
            desktopOrder.add(previousIndex.coerceIn(0, desktopOrder.size), app.id)
            preferences.saveDesktopPins(desktopOrder)
            syncPinnedLists()
        }
    }

    fun moveDesktopApp(app: AppInfo, delta: Int) {
        val idx = desktopOrder.indexOf(app.id)
        if (idx == -1) return
        val target = (idx + delta).coerceIn(0, desktopOrder.lastIndex)
        if (target == idx) return
        desktopOrder.removeAt(idx)
        desktopOrder.add(target, app.id)
        preferences.saveDesktopPins(desktopOrder)
        syncPinnedLists()
    }

    fun moveDesktopAppToFront(app: AppInfo) {
        val idx = desktopOrder.indexOf(app.id)
        if (idx <= 0) return
        desktopOrder.removeAt(idx)
        desktopOrder.add(0, app.id)
        preferences.saveDesktopPins(desktopOrder)
        syncPinnedLists()
        emitMessage("Moved ${app.label} to first")
    }

    fun pinToTaskbar(app: AppInfo) {
        if (app.id in taskbarOrder) return
        if (taskbarOrder.size >= MAX_TASKBAR_PINS) {
            emitMessage("Taskbar holds up to $MAX_TASKBAR_PINS apps — unpin one first")
            return
        }
        taskbarOrder.add(app.id)
        preferences.saveTaskbarPins(taskbarOrder)
        syncPinnedLists()
        emitMessage("Pinned ${app.label} to taskbar")
    }

    fun unpinFromTaskbar(app: AppInfo) {
        val previousIndex = taskbarOrder.indexOf(app.id)
        if (previousIndex == -1) return
        taskbarOrder.removeAt(previousIndex)
        preferences.saveTaskbarPins(taskbarOrder)
        syncPinnedLists()
        emitMessage("Removed ${app.label} from taskbar") {
            if (taskbarOrder.size < MAX_TASKBAR_PINS) {
                taskbarOrder.add(previousIndex.coerceIn(0, taskbarOrder.size), app.id)
                preferences.saveTaskbarPins(taskbarOrder)
                syncPinnedLists()
            }
        }
    }

    fun moveTaskbarApp(app: AppInfo, delta: Int) {
        val idx = taskbarOrder.indexOf(app.id)
        if (idx == -1) return
        val target = (idx + delta).coerceIn(0, taskbarOrder.lastIndex)
        if (target == idx) return
        taskbarOrder.removeAt(idx)
        taskbarOrder.add(target, app.id)
        preferences.saveTaskbarPins(taskbarOrder)
        syncPinnedLists()
    }

    fun setThemeMode(mode: ThemeMode) {
        preferences.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setPalette(palette: MaterialPalette) {
        preferences.savePalette(palette)
        _uiState.update { it.copy(palette = palette) }
    }

    fun setDrawerViewMode(mode: DrawerViewMode) {
        preferences.saveDrawerViewMode(mode)
        _uiState.update { it.copy(drawerViewMode = mode) }
    }

    fun setDensity(density: DesktopDensity) {
        preferences.saveDensity(density)
        _uiState.update { it.copy(density = density) }
    }

    fun setShowWidgets(show: Boolean) {
        preferences.saveShowWidgets(show)
        _uiState.update { it.copy(showWidgets = show) }
    }

    fun setShowLabels(show: Boolean) {
        preferences.saveShowLabels(show)
        _uiState.update { it.copy(showLabels = show) }
    }

    fun setWallpaperDim(percent: Int) {
        val clamped = percent.coerceIn(0, 85)
        preferences.saveWallpaperDim(clamped)
        _uiState.update { it.copy(wallpaperDimPercent = clamped) }
    }

    fun resetPinnedDefaults() {
        val apps = _uiState.value.allApps
        desktopOrder = pickDefaultFavorites(apps, maxCount = 8).map { it.id }.toMutableList()
        taskbarOrder = pickDefaultFavorites(apps, maxCount = 5).map { it.id }.toMutableList()
        preferences.saveDesktopPins(desktopOrder)
        preferences.saveTaskbarPins(taskbarOrder)
        syncPinnedLists()
        emitMessage("Restored default desktop & taskbar apps")
    }

    private fun syncPinnedLists() {
        val byId = _uiState.value.allApps.associateBy { it.id }
        _uiState.update {
            it.copy(
                desktopPinnedApps = desktopOrder.mapNotNull { id -> byId[id] },
                taskbarPinnedApps = taskbarOrder.mapNotNull { id -> byId[id] },
                desktopPinnedIds = desktopOrder.toSet(),
                taskbarPinnedIds = taskbarOrder.toSet()
            )
        }
    }

    private fun emitMessage(text: String, undoAction: (() -> Unit)? = null) {
        viewModelScope.launch {
            _events.emit(LauncherEvent.Message(text, undoAction))
        }
    }

    companion object {
        const val MAX_TASKBAR_PINS = 6
    }
}
