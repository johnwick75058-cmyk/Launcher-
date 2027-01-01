package com.kumkum.home.model

import androidx.compose.runtime.Immutable

@Immutable
data class AppEntry(
    val label: String,
    val packageName: String,
    val activityName: String
) {
    val componentKey: String
        get() = "$packageName/$activityName"
}
