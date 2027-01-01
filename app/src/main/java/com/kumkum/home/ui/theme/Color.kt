package com.kumkum.home.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palette strictly following DESIGN.md:
 * Deep rose #8E2A4E, Blush pink #F7C8D8, Soft white #FFF7FA, Accent heart pink #E91E63 (~5% small actions).
 */
object KumkumColors {
    // Primary design system tokens
    val DeepRose = Color(0xFF8E2A4E)
    val BlushPink = Color(0xFFF7C8D8)
    val SoftWhite = Color(0xFFFFF7FA)
    val AccentHeartPink = Color(0xFFE91E63)

    // Pink shooting-stars sky gradient (warm deep rose top -> blush pink bottom)
    val SkyDeepRose = DeepRose
    val SkyRose = Color(0xFFB3446D)
    val SkyWarmPink = Color(0xFFD67397)
    val SkyPetalPink = Color(0xFFEBA0BC)
    val SkySoftBlush = BlushPink

    // Stars
    val StarWhite = SoftWhite
    val StarBlush = Color(0xFFFFE5EE)

    // Frosted glass dock & pills
    val GlassPinkTintTop = Color(0x52FFF7FA)
    val GlassPinkTintBottom = Color(0x30F7C8D8)
    val GlassFallbackTop = Color(0x6BFFF7FA)
    val GlassFallbackBottom = Color(0x45F7C8D8)
    val GlassBorderTop = Color(0xB8FFF7FA)
    val GlassBorderBottom = Color(0x42F7C8D8)
    val GlassRimHighlight = Color(0xA6FFF7FA)

    // Darker frosted rose glass for App Drawer & modal sheets
    val DrawerGlassTop = Color(0xC95C1C34)
    val DrawerGlassBottom = Color(0xDB421124)
    val DrawerBorderTop = Color(0x7AFFF7FA)
    val DrawerBorderBottom = Color(0x28FFF7FA)
    val DrawerScrim = Color(0xFF2B0B1B)

    // Search pill inside drawer & pickers
    val SearchGlassTop = Color(0x42FFF7FA)
    val SearchGlassBottom = Color(0x28F7C8D8)
    val SearchBorderTop = Color(0x94FFF7FA)
    val SearchBorderBottom = Color(0x3AF7C8D8)

    // Setup card glass
    val CardGlassTop = Color(0x59FFF7FA)
    val CardGlassBottom = Color(0x3BF7C8D8)
    val CardBorderTop = Color(0xBFFFF7FA)
    val CardBorderBottom = Color(0x48F7C8D8)

    // Buttons & status
    val ButtonPrimary = SoftWhite
    val ButtonPrimaryText = DeepRose
    val ButtonSuccess = Color(0xFF3FA36C)
    val ButtonSuccessContent = SoftWhite

    // Skeleton placeholder tint (exact card shape)
    val SkeletonTint = Color(0x29FFF7FA)

    // Text
    val TextPrimary = SoftWhite
    val TextSecondary = Color(0xF0FFF7FA)
    val TextMuted = Color(0xCCF7C8D8)
    val TextShadow = Color(0x73440E27)
}
