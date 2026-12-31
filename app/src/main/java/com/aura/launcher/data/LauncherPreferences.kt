package com.aura.launcher.data

import android.content.Context
import android.content.SharedPreferences

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

enum class MaterialPalette(val label: String, val previewHex: Long) {
    DYNAMIC("Wallpaper", 0xFF6750A4),
    LAVENDER("Lavender", 0xFF6750A4),
    SAGE("Sage", 0xFF3E6A52),
    OCEAN("Ocean", 0xFF1F6396),
    TERRACOTTA("Terracotta", 0xFF9C4330),
    AMBER("Amber", 0xFF8C5B00)
}

enum class DrawerViewMode {
    GRID,
    LIST
}

enum class DesktopDensity(val label: String, val minCellDp: Int) {
    COMFORTABLE("Comfortable", 96),
    COMPACT("Compact", 78)
}

data class PersistedSettings(
    val desktopPinnedIds: List<String>,
    val taskbarPinnedIds: List<String>,
    val hasInitializedDefaults: Boolean,
    val themeMode: ThemeMode,
    val palette: MaterialPalette,
    val drawerViewMode: DrawerViewMode,
    val density: DesktopDensity,
    val showWidgets: Boolean,
    val showLabels: Boolean,
    val wallpaperDimPercent: Int
)

class LauncherPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("aura_launcher_prefs", Context.MODE_PRIVATE)

    fun read(): PersistedSettings {
        return PersistedSettings(
            desktopPinnedIds = decodeList(prefs.getString(KEY_DESKTOP_PINS, "")),
            taskbarPinnedIds = decodeList(prefs.getString(KEY_TASKBAR_PINS, "")),
            hasInitializedDefaults = prefs.getBoolean(KEY_INITIALIZED, false),
            themeMode = runCatching {
                ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)!!)
            }.getOrDefault(ThemeMode.SYSTEM),
            palette = runCatching {
                MaterialPalette.valueOf(prefs.getString(KEY_PALETTE, MaterialPalette.DYNAMIC.name)!!)
            }.getOrDefault(MaterialPalette.DYNAMIC),
            drawerViewMode = runCatching {
                DrawerViewMode.valueOf(prefs.getString(KEY_DRAWER_MODE, DrawerViewMode.GRID.name)!!)
            }.getOrDefault(DrawerViewMode.GRID),
            density = runCatching {
                DesktopDensity.valueOf(prefs.getString(KEY_DENSITY, DesktopDensity.COMFORTABLE.name)!!)
            }.getOrDefault(DesktopDensity.COMFORTABLE),
            showWidgets = prefs.getBoolean(KEY_SHOW_WIDGETS, true),
            showLabels = prefs.getBoolean(KEY_SHOW_LABELS, true),
            wallpaperDimPercent = prefs.getInt(KEY_WALLPAPER_DIM, 28).coerceIn(0, 85)
        )
    }

    fun saveDesktopPins(ids: List<String>) {
        prefs.edit()
            .putString(KEY_DESKTOP_PINS, encodeList(ids))
            .putBoolean(KEY_INITIALIZED, true)
            .apply()
    }

    fun saveTaskbarPins(ids: List<String>) {
        prefs.edit()
            .putString(KEY_TASKBAR_PINS, encodeList(ids))
            .putBoolean(KEY_INITIALIZED, true)
            .apply()
    }

    fun markInitialized() {
        prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
    }

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun savePalette(palette: MaterialPalette) {
        prefs.edit().putString(KEY_PALETTE, palette.name).apply()
    }

    fun saveDrawerViewMode(mode: DrawerViewMode) {
        prefs.edit().putString(KEY_DRAWER_MODE, mode.name).apply()
    }

    fun saveDensity(density: DesktopDensity) {
        prefs.edit().putString(KEY_DENSITY, density.name).apply()
    }

    fun saveShowWidgets(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_WIDGETS, show).apply()
    }

    fun saveShowLabels(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_LABELS, show).apply()
    }

    fun saveWallpaperDim(percent: Int) {
        prefs.edit().putInt(KEY_WALLPAPER_DIM, percent.coerceIn(0, 85)).apply()
    }

    private fun encodeList(items: List<String>): String = items.joinToString(DELIMITER)

    private fun decodeList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(DELIMITER).filter { it.isNotBlank() }
    }

    companion object {
        private const val DELIMITER = "||"
        private const val KEY_DESKTOP_PINS = "desktop_pins"
        private const val KEY_TASKBAR_PINS = "taskbar_pins"
        private const val KEY_INITIALIZED = "initialized_defaults"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_PALETTE = "palette"
        private const val KEY_DRAWER_MODE = "drawer_view_mode"
        private const val KEY_DENSITY = "density"
        private const val KEY_SHOW_WIDGETS = "show_widgets"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_WALLPAPER_DIM = "wallpaper_dim"
    }
}
