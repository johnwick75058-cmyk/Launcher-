package com.kumkum.home.model

import androidx.compose.runtime.Immutable

@Immutable
data class AppEntry(
    val label: String,
    val packageName: String,
    val activityName: String,
    val category: Int = -1,
    val firstInstallTime: Long = 0L
) {
    val componentKey: String
        get() = "$packageName/$activityName"
}
