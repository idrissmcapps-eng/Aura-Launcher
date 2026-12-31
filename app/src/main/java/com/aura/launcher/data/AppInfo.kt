package com.aura.launcher.data

import android.content.ComponentName
import androidx.compose.runtime.Immutable

@Immutable
data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val componentName: ComponentName,
    val isSystemApp: Boolean = false
) {
    /** Stable key used for persisting pinned order and LazyGrid keys. */
    val id: String = componentName.flattenToShortString()

    /** Uppercase letter section used by the A-Z fast scroll rail. */
    val sectionLetter: Char
        get() {
            val first = label.trim().firstOrNull()?.uppercaseChar() ?: '#'
            return if (first in 'A'..'Z') first else '#'
        }
}
