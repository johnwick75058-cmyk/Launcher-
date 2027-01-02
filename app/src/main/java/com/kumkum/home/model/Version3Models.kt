package com.kumkum.home.model

import androidx.compose.runtime.Immutable

enum class WidgetKind {
    APP_WIDGET,
    TODO_SMALL,
    TODO_WIDE,
    TODO_LARGE,
    TODO_XLARGE
}

@Immutable
data class PlacedWidget(
    val id: String,
    val kind: WidgetKind,
    val appWidgetId: Int = -1,
    val providerComponent: String = "",
    val pageIndex: Int = 0,
    val colSpan: Int = 2,
    val rowSpan: Int = 2
)

@Immutable
data class TodoItem(
    val id: String,
    val text: String,
    val isDone: Boolean = false,
    val createdAt: Long = 0L,
    val completedAt: Long? = null,
    val sortOrder: Int = 0
)

@Immutable
data class ImportantDay(
    val id: String,
    val title: String,
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int, // 1..31
    val hour: Int? = null, // optional 0..23
    val minute: Int? = null,
    val notifyEnabled: Boolean = false
)
