package com.aura.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.VerticalAlignTop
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aura.launcher.data.AppInfo
import com.aura.launcher.data.AppRepository
import com.aura.launcher.data.DesktopDensity

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopGrid(
    apps: List<AppInfo>,
    taskbarPinnedIds: Set<String>,
    repository: AppRepository,
    density: DesktopDensity,
    showLabels: Boolean,
    isReorderMode: Boolean,
    onLaunch: (AppInfo) -> Unit,
    onUnpinDesktop: (AppInfo) -> Unit,
    onMoveDesktop: (AppInfo, Int) -> Unit,
    onMoveToFront: (AppInfo) -> Unit,
    onToggleTaskbarPin: (AppInfo) -> Unit,
    onOpenDrawer: () -> Unit,
    onToggleReorderMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isReorderMode) "Arrange Desktop" else "Pinned Desktop",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = "${apps.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            if (isReorderMode) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleReorderMode)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Finish arranging",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            } else {
                Text(
                    text = "Long-press icon for options",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
            }
        }

        if (apps.isEmpty()) {
            EmptyDesktopCard(onOpenDrawer = onOpenDrawer)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = density.minCellDp.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(
                    items = apps,
                    key = { _, app -> app.id }
                ) { index, app ->
                    DesktopAppTile(
                        app = app,
                        index = index,
                        totalCount = apps.size,
                        isOnTaskbar = app.id in taskbarPinnedIds,
                        repository = repository,
                        showLabel = showLabels,
                        isCompact = density == DesktopDensity.COMPACT,
                        isReorderMode = isReorderMode,
                        onLaunch = { onLaunch(app) },
                        onUnpin = { onUnpinDesktop(app) },
                        onMoveLeft = { onMoveDesktop(app, -1) },
                        onMoveRight = { onMoveDesktop(app, 1) },
                        onMoveToFront = { onMoveToFront(app) },
                        onToggleTaskbar = { onToggleTaskbarPin(app) },
                        onEnterReorderMode = { if (!isReorderMode) onToggleReorderMode() },
                        modifier = Modifier.animateItem(
                            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            placementSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    )
                }

                item(key = "add_desktop_shortcut") {
                    AddShortcutTile(
                        isCompact = density == DesktopDensity.COMPACT,
                        showLabel = showLabels,
                        onClick = onOpenDrawer
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DesktopAppTile(
    app: AppInfo,
    index: Int,
    totalCount: Int,
    isOnTaskbar: Boolean,
    repository: AppRepository,
    showLabel: Boolean,
    isCompact: Boolean,
    isReorderMode: Boolean,
    onLaunch: () -> Unit,
    onUnpin: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onMoveToFront: () -> Unit,
    onToggleTaskbar: () -> Unit,
    onEnterReorderMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val iconSize = if (isCompact) 48.dp else 56.dp
    val tileShape = RoundedCornerShape(22.dp)

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tileShape)
                .background(
                    if (isReorderMode) {
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.42f)
                    }
                )
                .border(
                    width = if (isReorderMode) 1.dp else 0.75.dp,
                    color = if (isReorderMode) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
                    },
                    shape = tileShape
                )
                .combinedClickable(
                    onClick = {
                        if (!isReorderMode) onLaunch()
                    },
                    onLongClick = { menuExpanded = true }
                )
                .padding(vertical = if (isCompact) 10.dp else 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                AppIconImage(
                    app = app,
                    repository = repository,
                    size = iconSize,
                    cornerRadius = if (isCompact) 14.dp else 17.dp
                )

                if (isReorderMode) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .clickable(onClick = onUnpin),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Unpin ${app.label}",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            if (showLabel) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            AnimatedVisibility(
                visible = isReorderMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniOrderButton(
                        icon = Icons.Rounded.ArrowBack,
                        enabled = index > 0,
                        contentDescription = "Move earlier",
                        onClick = onMoveLeft
                    )
                    MiniOrderButton(
                        icon = Icons.Rounded.ArrowForward,
                        enabled = index < totalCount - 1,
                        contentDescription = "Move later",
                        onClick = onMoveRight
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            DropdownMenuItem(
                text = { Text("Open") },
                leadingIcon = { Icon(Icons.Rounded.OpenInNew, null) },
                onClick = {
                    menuExpanded = false
                    onLaunch()
                }
            )
            DropdownMenuItem(
                text = { Text("Arrange desktop") },
                leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                onClick = {
                    menuExpanded = false
                    onEnterReorderMode()
                }
            )
            if (index > 0) {
                DropdownMenuItem(
                    text = { Text("Move to first") },
                    leadingIcon = { Icon(Icons.Rounded.VerticalAlignTop, null) },
                    onClick = {
                        menuExpanded = false
                        onMoveToFront()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Move earlier") },
                    leadingIcon = { Icon(Icons.Rounded.ArrowBack, null) },
                    onClick = {
                        menuExpanded = false
                        onMoveLeft()
                    }
                )
            }
            if (index < totalCount - 1) {
                DropdownMenuItem(
                    text = { Text("Move later") },
                    leadingIcon = { Icon(Icons.Rounded.ArrowForward, null) },
                    onClick = {
                        menuExpanded = false
                        onMoveRight()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text(if (isOnTaskbar) "Remove from taskbar" else "Pin to taskbar") },
                leadingIcon = { Icon(Icons.Rounded.Dock, null) },
                onClick = {
                    menuExpanded = false
                    onToggleTaskbar()
                }
            )
            DropdownMenuItem(
                text = { Text("Unpin from desktop") },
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
            if (!app.isSystemApp) {
                DropdownMenuItem(
                    text = { Text("Uninstall") },
                    leadingIcon = { Icon(Icons.Rounded.Delete, null) },
                    onClick = {
                        menuExpanded = false
                        repository.requestUninstall(app)
                    }
                )
            }
        }
    }
}

@Composable
private fun MiniOrderButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(
                if (enabled) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f)
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun AddShortcutTile(
    isCompact: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit
) {
    val iconSize = if (isCompact) 48.dp else 56.dp
    val tileShape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tileShape)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                tileShape
            )
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.25f))
            .clickable(onClick = onClick)
            .padding(vertical = if (isCompact) 10.dp else 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape(if (isCompact) 14.dp else 17.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Pin app",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pin app",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyDesktopCard(onOpenDrawer: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                RoundedCornerShape(28.dp)
            ),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "Your desktop is clear",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Open the app drawer and long-press any app to pin it here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenDrawer)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Open App Drawer",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
