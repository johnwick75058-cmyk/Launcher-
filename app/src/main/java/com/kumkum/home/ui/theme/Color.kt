package com.kumkum.home.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Classic iOS 18 palette aligned to DESIGN.md:
 * - Sky gradient: Deep rose #7A1E42 (top) -> Blush #F9D3E0 (bottom)
 * - Flat translucent surfaces: ~25% white over wallpaper (#40FFFFFF) with thin hairline borders
 * - High-contrast flat translucent sheets/menus for white text legibility
 * - Accent heart pink: #E91E63 (small actions, primary buttons, liquid heart, Study dot)
 */
object KumkumColors {
    // Core design system tokens
    val DeepRose = Color(0xFF7A1E42)
    val BlushPink = Color(0xFFF9D3E0)
    val SoftWhite = Color(0xFFFFFFFF)
    val TextOnLightGlass = Color(0xFF5C1533)
    val AccentHeartPink = Color(0xFFE91E63)

    // Pink sky gradient stops
    val SkyDeepRose = DeepRose
    val SkyRose = Color(0xFFA83E67)
    val SkyWarmPink = Color(0xFFD4769A)
    val SkyPetalPink = Color(0xFFEBAFC6)
    val SkySoftBlush = BlushPink

    // Stars
    val StarWhite = SoftWhite
    val StarBlush = Color(0xFFFFE6F0)

    // iOS 18 flat translucent surfaces (~25% white + thin hairline borders)
    val GlassSurface = Color(0x40FFFFFF)
    val GlassBorder = Color(0x38FFFFFF)
    val GlassPinkTintTop = Color(0x42FFF5F8)
    val GlassPinkTintBottom = Color(0x36FFF0F5)
    val GlassFallbackTop = Color(0x42FFF5F8)
    val GlassFallbackBottom = Color(0x36FFF0F5)
    val GlassBorderTop = Color(0x40FFFFFF)
    val GlassBorderBottom = Color(0x2EFFFFFF)
    val MenuHairline = Color(0x33FFFFFF)

    // Modal sheets & context menus (clean flat translucent dark rose for sharp contrast)
    val DrawerGlassTop = Color(0xE8441227)
    val DrawerGlassBottom = Color(0xEE350D1E)
    val DrawerBorderTop = Color(0x38FFFFFF)
    val DrawerBorderBottom = Color(0x26FFFFFF)
    val DrawerScrim = Color(0xFF200611)

    // App Library search bar
    val SearchGlassTop = Color(0x38FFFFFF)
    val SearchGlassBottom = Color(0x30FFFFFF)
    val SearchBorderTop = Color(0x3DFFFFFF)
    val SearchBorderBottom = Color(0x2BFFFFFF)

    // Setup card surface
    val CardGlassTop = Color(0x40FFFFFF)
    val CardGlassBottom = Color(0x33FFF0F5)
    val CardBorderTop = Color(0x3DFFFFFF)
    val CardBorderBottom = Color(0x2BFFFFFF)

    // Buttons & status
    val ButtonPrimary = AccentHeartPink
    val ButtonPrimaryText = SoftWhite
    val ButtonSuccess = Color(0xFF3FA36C)
    val ButtonSuccessContent = SoftWhite

    // Skeleton placeholder tint
    val SkeletonTint = Color(0x26FFFFFF)

    // Text
    val TextPrimary = SoftWhite
    val TextSecondary = Color(0xF0FFFFFF)
    val TextMuted = Color(0xCCFFFFFF)
    val TextShadow = Color(0x6630081A)
}
