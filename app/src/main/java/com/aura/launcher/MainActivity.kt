package com.aura.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aura.launcher.ui.LauncherEvent
import com.aura.launcher.ui.LauncherViewModel
import com.aura.launcher.ui.components.AppDrawerSheet
import com.aura.launcher.ui.components.DesktopGrid
import com.aura.launcher.ui.components.DesktopHeaderWidgets
import com.aura.launcher.ui.components.QuickSettingsPopup
import com.aura.launcher.ui.components.TaskbarDock
import com.aura.launcher.ui.theme.AuraLauncherTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val changedPkg = intent?.data?.schemeSpecificPart
            viewModel.refreshApps(changedPkg)
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshSystemStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // As a HOME launcher, keep the user on desktop instead of finishing.
                viewModel.handleBackPress()
            }
        })

        registerReceivers()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            AuraLauncherTheme(
                themeMode = state.themeMode,
                palette = state.palette
            ) {
                AuraDesktopScreen(
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        runCatching { unregisterReceiver(packageReceiver) }
        runCatching { unregisterReceiver(batteryReceiver) }
    }

    private fun registerReceivers() {
        val packageFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            this,
            packageReceiver,
            packageFilter,
            ContextCompat.RECEIVER_EXPORTED
        )

        val batteryFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ContextCompat.registerReceiver(
            this,
            batteryReceiver,
            batteryFilter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }
}

@Composable
private fun AuraDesktopScreen(
    viewModel: LauncherViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LauncherEvent.Message -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.text,
                        actionLabel = if (event.undoAction != null) "Undo" else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        event.undoAction?.invoke()
                    }
                }
            }
        }
    }

    // Subtle Material You tonal scrim over the live Android wallpaper for effortless legibility.
    val scrimAlpha = state.wallpaperDimPercent / 100f
    val scrimBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface.copy(alpha = (scrimAlpha * 0.72f).coerceIn(0f, 1f)),
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = (scrimAlpha * 0.45f).coerceIn(0f, 1f)),
            MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = (scrimAlpha * 0.92f).coerceIn(0f, 1f))
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(scrimBrush)
    ) {
        val isWideLayout = maxWidth >= 680.dp
        val horizontalPadding = if (isWideLayout) 28.dp else 16.dp

        // Desktop Surface (Widgets + Pinned Shortcuts Grid)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = horizontalPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedVisibility(
                visible = state.showWidgets,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                DesktopHeaderWidgets(
                    systemStatus = state.systemStatus,
                    pinnedCount = state.desktopPinnedApps.size,
                    totalAppCount = state.allApps.size,
                    isWideLayout = isWideLayout,
                    isReorderMode = state.isReorderMode,
                    onSearchClick = { viewModel.setDrawerOpen(true) },
                    onToggleReorder = { viewModel.toggleReorderMode() },
                    onOpenQuickSettings = { viewModel.toggleQuickSettings() }
                )
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                DesktopGrid(
                    apps = state.desktopPinnedApps,
                    taskbarPinnedIds = state.taskbarPinnedIds,
                    repository = viewModel.repository,
                    density = state.density,
                    showLabels = state.showLabels,
                    isReorderMode = state.isReorderMode,
                    onLaunch = viewModel::launchApp,
                    onUnpinDesktop = viewModel::unpinFromDesktop,
                    onMoveDesktop = viewModel::moveDesktopApp,
                    onMoveToFront = viewModel::moveDesktopAppToFront,
                    onToggleTaskbarPin = { app ->
                        if (app.id in state.taskbarPinnedIds) viewModel.unpinFromTaskbar(app)
                        else viewModel.pinToTaskbar(app)
                    },
                    onOpenDrawer = { viewModel.setDrawerOpen(true) },
                    onToggleReorderMode = { viewModel.toggleReorderMode() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Dim overlay behind App Drawer or Quick Settings
        AnimatedVisibility(
            visible = state.isDrawerOpen || state.isQuickSettingsOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        viewModel.setDrawerOpen(false)
                        viewModel.setQuickSettingsOpen(false)
                    }
            )
        }

        // App Drawer / Start Menu Overlay
        AnimatedVisibility(
            visible = state.isDrawerOpen,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 },
            modifier = Modifier
                .align(if (isWideLayout) Alignment.BottomCenter else Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .padding(
                    start = if (isWideLayout) 28.dp else 10.dp,
                    end = if (isWideLayout) 28.dp else 10.dp,
                    bottom = 86.dp
                )
        ) {
            AppDrawerSheet(
                sections = state.drawerSections,
                availableLetters = state.availableLetters,
                pinnedDesktopApps = state.desktopPinnedApps,
                desktopPinnedIds = state.desktopPinnedIds,
                taskbarPinnedIds = state.taskbarPinnedIds,
                searchQuery = state.searchQuery,
                viewMode = state.drawerViewMode,
                isWideLayout = isWideLayout,
                repository = viewModel.repository,
                onSearchChange = viewModel::updateSearchQuery,
                onViewModeChange = viewModel::setDrawerViewMode,
                onLaunch = viewModel::launchApp,
                onToggleDesktopPin = { app ->
                    if (app.id in state.desktopPinnedIds) viewModel.unpinFromDesktop(app)
                    else viewModel.pinToDesktop(app)
                },
                onToggleTaskbarPin = { app ->
                    if (app.id in state.taskbarPinnedIds) viewModel.unpinFromTaskbar(app)
                    else viewModel.pinToTaskbar(app)
                },
                onClose = { viewModel.setDrawerOpen(false) }
            )
        }

        // Quick Settings Control Center Popup
        AnimatedVisibility(
            visible = state.isQuickSettingsOpen,
            enter = fadeIn() + slideInVertically { it / 4 },
            exit = fadeOut() + slideOutVertically { it / 4 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(
                    start = 16.dp,
                    end = if (isWideLayout) 28.dp else 12.dp,
                    bottom = 86.dp
                )
        ) {
            QuickSettingsPopup(
                themeMode = state.themeMode,
                palette = state.palette,
                density = state.density,
                showWidgets = state.showWidgets,
                showLabels = state.showLabels,
                wallpaperDimPercent = state.wallpaperDimPercent,
                repository = viewModel.repository,
                onThemeModeChange = viewModel::setThemeMode,
                onPaletteChange = viewModel::setPalette,
                onDensityChange = viewModel::setDensity,
                onShowWidgetsChange = viewModel::setShowWidgets,
                onShowLabelsChange = viewModel::setShowLabels,
                onWallpaperDimChange = viewModel::setWallpaperDim,
                onResetDefaults = viewModel::resetPinnedDefaults,
                onClose = { viewModel.setQuickSettingsOpen(false) }
            )
        }

        // Floating Snackbar above taskbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 84.dp, start = 20.dp, end = 20.dp)
        )

        // Bottom Floating Desktop Taskbar / Dock
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = horizontalPadding, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            TaskbarDock(
                pinnedApps = state.taskbarPinnedApps,
                repository = viewModel.repository,
                systemStatus = state.systemStatus,
                isDrawerOpen = state.isDrawerOpen,
                isQuickSettingsOpen = state.isQuickSettingsOpen,
                isWideLayout = isWideLayout,
                onToggleDrawer = viewModel::toggleDrawer,
                onSearchClick = { viewModel.setDrawerOpen(true) },
                onToggleQuickSettings = viewModel::toggleQuickSettings,
                onLaunch = viewModel::launchApp,
                onMoveTaskbarApp = viewModel::moveTaskbarApp,
                onUnpinTaskbarApp = viewModel::unpinFromTaskbar
            )
            Spacer(modifier = Modifier.height(0.dp))
        }
    }
}
