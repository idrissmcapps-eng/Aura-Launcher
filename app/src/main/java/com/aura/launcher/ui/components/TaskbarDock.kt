package com.aura.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aura.launcher.data.AppInfo
import com.aura.launcher.data.AppRepository
import com.aura.launcher.ui.SystemStatus
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TaskbarDock(
    pinnedApps: List<AppInfo>,
    repository: AppRepository,
    systemStatus: SystemStatus,
    isDrawerOpen: Boolean,
    isQuickSettingsOpen: Boolean,
    isWideLayout: Boolean,
    onToggleDrawer: () -> Unit,
    onSearchClick: () -> Unit,
    onToggleQuickSettings: () -> Unit,
    onLaunch: (AppInfo) -> Unit,
    onMoveTaskbarApp: (AppInfo, Int) -> Unit,
    onUnpinTaskbarApp: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val trayTime = systemStatus.now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    val trayDate = systemStatus.now.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))

    val startButtonBg by animateColorAsState(
        targetValue = if (isDrawerOpen) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.primaryContainer,
        label = "startButtonBg"
    )
    val startButtonFg by animateColorAsState(
        targetValue = if (isDrawerOpen) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onPrimaryContainer,
        label = "startButtonFg"
    )

    val trayBg by animateColorAsState(
        targetValue = if (isQuickSettingsOpen) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
        label = "trayBg"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.34f),
                RoundedCornerShape(30.dp)
            ),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
        tonalElevation = 10.dp,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left: Start / App Drawer Button
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(startButtonBg)
                    .clickable(onClick = onToggleDrawer)
                    .padding(horizontal = if (isWideLayout) 16.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = "App drawer",
                    tint = startButtonFg,
                    modifier = Modifier.size(22.dp)
                )
                if (isWideLayout) {
                    Text(
                        text = "Apps",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = startButtonFg
                    )
                }
            }

            if (isWideLayout) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.8f))
                        .clickable(onClick = onSearchClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search apps",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            )

            // Center: Pinned Taskbar Apps
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                pinnedApps.forEachIndexed { index, app ->
                    TaskbarAppIcon(
                        app = app,
                        index = index,
                        totalCount = pinnedApps.size,
                        repository = repository,
                        onLaunch = { onLaunch(app) },
                        onMoveLeft = { onMoveTaskbarApp(app, -1) },
                        onMoveRight = { onMoveTaskbarApp(app, 1) },
                        onUnpin = { onUnpinTaskbarApp(app) }
                    )
                }
            }

            // Right: Desktop System Tray
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(trayBg)
                    .clickable(onClick = onToggleQuickSettings)
                    .padding(horizontal = if (isWideLayout) 14.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isWideLayout) 10.dp else 6.dp)
            ) {
                if (isWideLayout) {
                    DesktopNetworkBadge(isWifiConnected = systemStatus.isWifiConnected)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (systemStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Battery",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${systemStatus.batteryPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = trayTime,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = trayDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Quick settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = trayTime,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskbarAppIcon(
    app: AppInfo,
    index: Int,
    totalCount: Int,
    repository: AppRepository,
    onLaunch: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onUnpin: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(
                    onClick = onLaunch,
                    onLongClick = { menuExpanded = true }
                )
                .padding(horizontal = 4.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIconImage(
                app = app,
                repository = repository,
                size = 42.dp,
                cornerRadius = 13.dp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            DropdownMenuItem(
                text = { Text("Open ${app.label}") },
                leadingIcon = { Icon(Icons.Rounded.OpenInNew, null) },
                onClick = {
                    menuExpanded = false
                    onLaunch()
                }
            )
            if (index > 0) {
                DropdownMenuItem(
                    text = { Text("Move left") },
                    leadingIcon = { Icon(Icons.Rounded.ArrowBack, null) },
                    onClick = {
                        menuExpanded = false
                        onMoveLeft()
                    }
                )
            }
            if (index < totalCount - 1) {
                DropdownMenuItem(
                    text = { Text("Move right") },
                    leadingIcon = { Icon(Icons.Rounded.ArrowForward, null) },
                    onClick = {
                        menuExpanded = false
                        onMoveRight()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text("Remove from taskbar") },
                leadingIcon = { Icon(Icons.Rounded.Close, null) },
                onClick = {
                    menuExpanded = false
                    onUnpin()
                }
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("App info") },
                leadingIcon = { Icon(Icons.Rounded.Info, null) },
                onClick = {
                    menuExpanded = false
                    repository.openAppInfo(app)
                }
            )
        }
    }
}
