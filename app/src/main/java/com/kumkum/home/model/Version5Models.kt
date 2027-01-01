package com.kumkum.home.model

import androidx.compose.runtime.Immutable

@Immutable
data class StudyData(
    val daysMs: Map<String, Long> = emptyMap(), // YYYY-MM-DD -> ms
    val activeStartedAtMillis: Long? = null,
    val activeEndsAtMillis: Long? = null,
    val pendingCelebration: Boolean = false
)
