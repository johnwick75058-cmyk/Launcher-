package com.kumkum.home.model

import androidx.compose.runtime.Immutable

/**
 * Built-in minimal pink live wallpapers (plus Gallery Photo).
 * Default: BLUSH_GRADIENT.
 */
@Immutable
enum class LiveWallpaperType(
    val id: String,
    val title: String,
    val subtitle: String
) {
    BLUSH_GRADIENT(
        id = "blush_gradient",
        title = "Blush Gradient",
        subtitle = "Soft pink gradient slowly breathing"
    ),
    ROSE_PETALS(
        id = "rose_petals",
        title = "Rose Petals",
        subtitle = "Soft petals drifting down gently"
    ),
    SHOOTING_STARS(
        id = "shooting_stars",
        title = "Shooting Stars",
        subtitle = "Deep rose sky with occasional streaks"
    ),
    PINK_CLOUDS(
        id = "pink_clouds",
        title = "Pink Clouds",
        subtitle = "Soft pink clouds drifting sideways"
    ),
    HEART_BUBBLES(
        id = "heart_bubbles",
        title = "Heart Bubbles",
        subtitle = "Sparse translucent hearts rising"
    ),
    MINIMAL_LINES(
        id = "minimal_lines",
        title = "Minimal Lines",
        subtitle = "Thin white curved lines on blush pink"
    ),
    CUSTOM_PHOTO(
        id = "custom_photo",
        title = "Gallery Photo",
        subtitle = "Choose any photo from your phone"
    );

    companion object {
        val DEFAULT = BLUSH_GRADIENT

        fun fromId(id: String?): LiveWallpaperType {
            return entries.firstOrNull { it.id == id } ?: DEFAULT
        }
    }
}
