package com.kumkum.home.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 60-30-10 palette strictly following DESIGN.md:
 * - 60% background gradient: Deep rose #7A1E42 (top) -> Blush #F9D3E0 (bottom)
 * - 30% glass surfaces: #FFF0F5 at 22% opacity + 1dp #FFFFFF55 border
 * - 10% accent heart pink: #E91E63 (small actions, primary CTA, liquid heart, Study dot)
 * - Text: #FFFFFF on dark areas / solid accent; #5C1533 on light glass.
 */
object KumkumColors {
    // Primary design system tokens
    val DeepRose = Color(0xFF7A1E42)
    val BlushPink = Color(0xFFF9D3E0)
    val SoftWhite = Color(0xFFFFFFFF)
    val GlassBaseWhite = Color(0xFFFFF0F5)
    val TextOnLightGlass = Color(0xFF5C1533)
    val AccentHeartPink = Color(0xFFE91E63)

    // 60% pink shooting-stars sky gradient
    val SkyDeepRose = DeepRose
    val SkyRose = Color(0xFFA83E67)
    val SkyWarmPink = Color(0xFFD4769A)
    val SkyPetalPink = Color(0xFFEBAFC6)
    val SkySoftBlush = BlushPink

    // Stars
    val StarWhite = SoftWhite
    val StarBlush = Color(0xFFFFE6F0)

    // 30% frosted pink glass surfaces (#FFF0F5 @ 22% + 1dp #FFFFFF55 border)
    val GlassSurface = Color(0x38FFF0F5)
    val GlassBorder = Color(0x55FFFFFF)
    val GlassPinkTintTop = Color(0x45FFF0F5)
    val GlassPinkTintBottom = Color(0x2EFFD6E5)
    val GlassFallbackTop = Color(0x4CFFF0F5)
    val GlassFallbackBottom = Color(0x36F9D3E0)
    val GlassBorderTop = Color(0x78FFFFFF)
    val GlassBorderBottom = Color(0x3DFFFFFF)
    val GlassRimHighlight = Color(0x99FFFFFF)
    val MenuHairline = Color(0x33FFFFFF)

    // Rich rose glass for modal menus, sheets, and Spotlight search legibility
    val DrawerGlassTop = Color(0xC2561530)
    val DrawerGlassBottom = Color(0xD63E0D22)
    val DrawerBorderTop = Color(0x66FFFFFF)
    val DrawerBorderBottom = Color(0x2EFFFFFF)
    val DrawerScrim = Color(0xFF280816)

    // Search pills (Spotlight & App Library)
    val SearchGlassTop = Color(0x3DFFF0F5)
    val SearchGlassBottom = Color(0x28FFF0F5)
    val SearchBorderTop = Color(0x66FFFFFF)
    val SearchBorderBottom = Color(0x40FFFFFF)

    // Setup card glass
    val CardGlassTop = Color(0x45FFF0F5)
    val CardGlassBottom = Color(0x30F9D3E0)
    val CardBorderTop = Color(0x78FFFFFF)
    val CardBorderBottom = Color(0x42FFFFFF)

    // Buttons & status
    val ButtonPrimary = AccentHeartPink
    val ButtonPrimaryText = SoftWhite
    val ButtonLightText = TextOnLightGlass
    val ButtonSuccess = Color(0xFF3FA36C)
    val ButtonSuccessContent = SoftWhite

    // Skeleton placeholder tint (exact card/tile shape)
    val SkeletonTint = Color(0x2EFFF0F5)

    // Text
    val TextPrimary = SoftWhite
    val TextSecondary = Color(0xF2FFFFFF)
    val TextMuted = Color(0xD1FFF0F5)
    val TextShadow = Color(0x7A3C0B20)
}
