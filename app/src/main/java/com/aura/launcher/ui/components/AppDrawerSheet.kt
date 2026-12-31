package com.aura.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aura.launcher.data.AppInfo
import com.aura.launcher.data.AppRepository
import com.aura.launcher.data.DrawerViewMode
import com.aura.launcher.ui.DrawerSection
import kotlinx.coroutines.launch

@Composable
fun AppDrawerSheet(
    sections: List<DrawerSection>,
    availableLetters: List<Char>,
    pinnedDesktopApps: List<AppInfo>,
    desktopPinnedIds: Set<String>,
    taskbarPinnedIds: Set<String>,
    searchQuery: String,
    viewMode: DrawerViewMode,
    isWideLayout: Boolean,
    repository: AppRepository,
    onSearchChange: (String) -> Unit,
    onViewModeChange: (DrawerViewMode) -> Unit,
    onLaunch: (AppInfo) -> Unit,
    onToggleDesktopPin: (AppInfo) -> Unit,
    onToggleTaskbarPin: (AppInfo) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var activeScrubLetter by remember { mutableStateOf<Char?>(null) }

    // Precompute LazyColumn item index for every section letter (accounting for optional pinned strip).
    val hasPinnedHeader = searchQuery.isBlank() && pinnedDesktopApps.isNotEmpty()
    val letterToIndex = remember(sections, viewMode, hasPinnedHeader, isWideLayout) {
        val columns = if (isWideLayout) 5 else 4
        val map = mutableMapOf<Char, Int>()
        var cursor = if (hasPinnedHeader) 1 else 0
        sections.forEach { section ->
            map[section.letter] = cursor
            cursor += 1 // section header item
            cursor += if (viewMode == DrawerViewMode.LIST) {
                section.apps.size
            } else {
                (section.apps.size + columns - 1) / columns
            }
        }
        map
    }

    val flatFirstApp = sections.firstOrNull()?.apps?.firstOrNull()
    val columns = if (isWideLayout) 5 else 4

    Surface(
        modifier = modifier
            .then(
                if (isWideLayout) Modifier.widthIn(max = 780.dp).heightIn(max = 580.dp).fillMaxWidth(0.88f)
                else Modifier.fillMaxWidth().fillMaxHeight(0.84f)
            )
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                RoundedCornerShape(32.dp)
            ),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
        tonalElevation = 12.dp,
        shadowElevation = 20.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Drag handle bar & header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }

            // Search bar + View mode toggle + Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search installed apps...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { flatFirstApp?.let(onLaunch) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onSearchChange("") }
                        )
                    }
                }

                // Grid / List toggle
                IconButton(
                    onClick = {
                        val next = if (viewMode == DrawerViewMode.GRID) DrawerViewMode.LIST else DrawerViewMode.GRID
                        onViewModeChange(next)
                    }
                ) {
                    Icon(
                        imageVector = if (viewMode == DrawerViewMode.GRID) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                        contentDescription = "Toggle list or grid view",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close app drawer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Main scrollable drawer area + A-Z fast scroll rail
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (sections.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No apps match \"$searchQuery\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try another name or clear the search.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 42.dp, // leave clean room for A-Z rail
                            top = 4.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (hasPinnedHeader) {
                            item(key = "pinned_strip") {
                                PinnedStrip(
                                    apps = pinnedDesktopApps,
                                    repository = repository,
                                    onLaunch = onLaunch
                                )
                            }
                        }

                        sections.forEach { section ->
                            item(key = "header_${section.letter}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp, bottom = 4.dp, start = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = section.letter.toString(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )
                                }
                            }

                            if (viewMode == DrawerViewMode.LIST) {
                                items(
                                    items = section.apps,
                                    key = { "list_${it.id}" }
                                ) { app ->
                                    DrawerListRow(
                                        app = app,
                                        isDesktopPinned = app.id in desktopPinnedIds,
                                        isTaskbarPinned = app.id in taskbarPinnedIds,
                                        repository = repository,
                                        onLaunch = { onLaunch(app) },
                                        onToggleDesktopPin = { onToggleDesktopPin(app) },
                                        onToggleTaskbarPin = { onToggleTaskbarPin(app) }
                                    )
                                }
                            } else {
                                val rows = section.apps.chunked(columns)
                                items(
                                    items = rows,
                                    key = { row -> "grid_${section.letter}_${row.first().id}" }
                                ) { rowApps ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowApps.forEach { app ->
                                            DrawerGridCell(
                                                app = app,
                                                isDesktopPinned = app.id in desktopPinnedIds,
                                                isTaskbarPinned = app.id in taskbarPinnedIds,
                                                repository = repository,
                                                onLaunch = { onLaunch(app) },
                                                onToggleDesktopPin = { onToggleDesktopPin(app) },
                                                onToggleTaskbarPin = { onToggleTaskbarPin(app) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(columns - rowApps.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Edge: A-Z Fast Scroll Rail
                if (availableLetters.size > 1) {
                    FastScrollRail(
                        letters = availableLetters,
                        activeLetter = activeScrubLetter,
                        onLetterSelected = { letter ->
                            if (activeScrubLetter != letter) {
                                activeScrubLetter = letter
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                letterToIndex[letter]?.let { idx ->
                                    coroutineScope.launch {
                                        listState.scrollToItem(idx)
                                    }
                                }
                            }
                        },
                        onDragFinished = { activeScrubLetter = null },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 6.dp, top = 8.dp, bottom = 12.dp)
                    )
                }

                // Floating Material You Letter Indicator Bubble
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeScrubLetter != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.primary,
                        shadowElevation = 12.dp
                    ) {
                        Box(
                            modifier = Modifier.size(84.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeScrubLetter?.toString().orEmpty(),
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinnedStrip(
    apps: List<AppInfo>,
    repository: AppRepository,
    onLaunch: (AppInfo) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Text(
            text = "Pinned Favorites",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(items = apps.take(10), key = { "pin_${it.id}" }) { app ->
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onLaunch(app) }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AppIconImage(
                        app = app,
                        repository = repository,
                        size = 46.dp,
                        cornerRadius = 14.dp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(top = 10.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerGridCell(
    app: AppInfo,
    isDesktopPinned: Boolean,
    isTaskbarPinned: Boolean,
    repository: AppRepository,
    onLaunch: () -> Unit,
    onToggleDesktopPin: () -> Unit,
    onToggleTaskbarPin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .combinedClickable(
                    onClick = onLaunch,
                    onLongClick = { menuExpanded = true }
                )
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                AppIconImage(
                    app = app,
                    repository = repository,
                    size = 48.dp,
                    cornerRadius = 14.dp
                )
                if (isDesktopPinned) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        AppContextMenu(
            expanded = menuExpanded,
            app = app,
            isDesktopPinned = isDesktopPinned,
            isTaskbarPinned = isTaskbarPinned,
            repository = repository,
            onDismiss = { menuExpanded = false },
            onLaunch = onLaunch,
            onToggleDesktopPin = onToggleDesktopPin,
            onToggleTaskbarPin = onToggleTaskbarPin
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerListRow(
    app: AppInfo,
    isDesktopPinned: Boolean,
    isTaskbarPinned: Boolean,
    repository: AppRepository,
    onLaunch: () -> Unit,
    onToggleDesktopPin: () -> Unit,
    onToggleTaskbarPin: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .combinedClickable(
                    onClick = onLaunch,
                    onLongClick = { menuExpanded = true }
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppIconImage(
                app = app,
                repository = repository,
                size = 42.dp,
                cornerRadius = 12.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = CircleShape,
                color = if (isDesktopPinned) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onToggleDesktopPin)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = if (isDesktopPinned) "Unpin from desktop" else "Pin to desktop",
                    tint = if (isDesktopPinned) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp).size(16.dp)
                )
            }
        }

        AppContextMenu(
            expanded = menuExpanded,
            app = app,
            isDesktopPinned = isDesktopPinned,
            isTaskbarPinned = isTaskbarPinned,
            repository = repository,
            onDismiss = { menuExpanded = false },
            onLaunch = onLaunch,
            onToggleDesktopPin = onToggleDesktopPin,
            onToggleTaskbarPin = onToggleTaskbarPin
        )
    }
}

@Composable
private fun AppContextMenu(
    expanded: Boolean,
    app: AppInfo,
    isDesktopPinned: Boolean,
    isTaskbarPinned: Boolean,
    repository: AppRepository,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onToggleDesktopPin: () -> Unit,
    onToggleTaskbarPin: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        DropdownMenuItem(
            text = { Text("Open") },
            leadingIcon = { Icon(Icons.Rounded.OpenInNew, null) },
            onClick = {
                onDismiss()
                onLaunch()
            }
        )
        DropdownMenuItem(
            text = { Text(if (isDesktopPinned) "Unpin from desktop" else "Pin to desktop") },
            leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
            onClick = {
                onDismiss()
                onToggleDesktopPin()
            }
        )
        DropdownMenuItem(
            text = { Text(if (isTaskbarPinned) "Remove from taskbar" else "Pin to taskbar") },
            leadingIcon = { Icon(Icons.Rounded.Dock, null) },
            onClick = {
                onDismiss()
                onToggleTaskbarPin()
            }
        )
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("App info") },
            leadingIcon = { Icon(Icons.Rounded.Info, null) },
            onClick = {
                onDismiss()
                repository.openAppInfo(app)
            }
        )
        if (!app.isSystemApp) {
            DropdownMenuItem(
                text = { Text("Uninstall") },
                leadingIcon = { Icon(Icons.Rounded.Delete, null) },
                onClick = {
                    onDismiss()
                    repository.requestUninstall(app)
                }
            )
        }
    }
}

@Composable
private fun FastScrollRail(
    letters: List<Char>,
    activeLetter: Char?,
    onLetterSelected: (Char) -> Unit,
    onDragFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var railHeightPx by remember { mutableStateOf(1) }

    Column(
        modifier = modifier
            .width(28.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f))
            .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
            .pointerInput(letters, railHeightPx) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        val ratio = (offset.y / railHeightPx).coerceIn(0f, 0.999f)
                        onLetterSelected(letters[(ratio * letters.size).toInt()])
                    },
                    onVerticalDrag = { change, _ ->
                        val ratio = (change.position.y / railHeightPx).coerceIn(0f, 0.999f)
                        onLetterSelected(letters[(ratio * letters.size).toInt()])
                    },
                    onDragEnd = onDragFinished,
                    onDragCancel = onDragFinished
                )
            }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        letters.forEach { letter ->
            val isActive = activeLetter == letter
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (isActive) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable {
                        onLetterSelected(letter)
                        onDragFinished()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = if (isActive) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
