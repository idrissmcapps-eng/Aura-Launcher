# Aura Launcher

A **Material You–styled Desktop UI Android Launcher** built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

## Features

- **Material You Dynamic Theming**: Automatically derives colors from your Android 12+ wallpaper (`Wallpaper` dynamic mode), plus 5 built-in tonal palettes (**Lavender**, **Sage**, **Ocean**, **Terracotta**, **Amber**) and **System / Dark / Light** modes.
- **Desktop UI & Floating Taskbar Dock**:
  - Expressive desktop widgets: live clock & greeting card, interactive battery ring, quick search pill, and arrange toggle.
  - Floating bottom taskbar with Start/Apps button, pinned dock apps (up to 6, reorderable & removable), and a live system tray (Wi-Fi, battery, clock, date).
  - Adaptive layout for phones, tablets, foldables, and desktop/landscape screens.
- **Pin, Unpin & Reorder Favorites**:
  - Pin apps to the **Desktop Grid** and/or **Taskbar Dock** directly from the app drawer.
  - Enter **Arrange Mode** to move pinned apps earlier/later or unpin with one tap.
  - Long-press any desktop or taskbar icon for quick actions (Open, Move to first, Move earlier/later, Pin/Remove taskbar, Unpin, App info, Uninstall).
  - Includes **Undo** snackbars and persistent order across restarts.
- **Searchable App Drawer with A–Z Fast Scroll**:
  - Floating desktop Start Menu card on wide screens; expressive bottom sheet on narrow phones.
  - Live search filtering (by app name or package name) with **Enter** to launch the top result.
  - **Grid / List** view toggle and a pinned favorites strip.
  - Touch-and-drag **A–Z Fast-Scroll Rail** with haptic ticks and a floating letter indicator bubble.
- **Control Center Quick Settings**:
  - Appearance mode, Material You palette picker, Desktop grid density (`Comfortable` / `Compact`), widget/label toggles, wallpaper tint dim slider, OS shortcuts (Wi-Fi, Settings, Default Home), and default reset.

## Built APK

```
app/build/outputs/apk/debug/app-debug.apk
```

### Install via ADB

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then press the **Home** button on your Android device (or go to **Settings → Apps → Default apps → Home app**) and select **Aura Launcher**.

## Build from Source

Requirements: JDK 17+, Gradle 8.8+, Android SDK (platform `35`).

```bash
gradle assembleDebug
```

## Project Structure

- `app/src/main/java/com/aura/launcher/MainActivity.kt` — Edge-to-edge desktop host, adaptive layout, package/battery receivers
- `app/src/main/java/com/aura/launcher/data/AppInfo.kt` — Immutable app model with alphabet section helper
- `app/src/main/java/com/aura/launcher/data/AppRepository.kt` — Package discovery, LRU icon caching, launching, app info & settings intents
- `app/src/main/java/com/aura/launcher/data/LauncherPreferences.kt` — SharedPreferences persistence for pinned order & settings
- `app/src/main/java/com/aura/launcher/ui/LauncherViewModel.kt` — State management, search, A–Z grouping, reordering, undo events
- `app/src/main/java/com/aura/launcher/ui/theme/Theme.kt` — Material You dynamic & tonal color schemes
- `app/src/main/java/com/aura/launcher/ui/components/` — `DesktopWidgets`, `DesktopGrid`, `TaskbarDock`, `AppDrawerSheet`, `QuickSettingsPopup`, `AppIconImage`
