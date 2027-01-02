package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Royal Obsidian & 24K Gold Palette
val ObsidianBlack = Color(0xFF050507)
val DeepNight = Color(0xFF0A0A0F)
val VelvetCharcoal = Color(0xFF111117)
val RoyalElevated = Color(0xFF181820)
val RoyalSurfaceHighlight = Color(0xFF212029)

val RoyalGold = Color(0xFFD4AF37)
val ChampagneGold = Color(0xFFF3D98B)
val BurnishedGold = Color(0xFFB58E26)
val AntiqueGold = Color(0xFF8C6B18)
val GoldHairline = Color(0x55D4AF37)
val GoldGlow = Color(0x33D4AF37)

val IvoryText = Color(0xFFF6F1E4)
val WarmSandText = Color(0xFFC4B99E)
val MutedBronzeText = Color(0xFF8E836B)

val SacredEmerald = Color(0xFF2F8F6E)
val EmeraldTint = Color(0x282F8F6E)
val CrimsonAlert = Color(0xFFD05252)
val CrimsonTint = Color(0x28D05252)

// Alternate Theme Variant 2: Midnight Kaaba (Deepest Black + Rose Champagne Gold)
val MidnightBlack = Color(0xFF030304)
val MidnightCard = Color(0xFF0D0C10)
val RoseChampagne = Color(0xFFE0BA6E)
val RoseGoldDeep = Color(0xFFA98131)

// Alternate Theme Variant 3: Haram Emerald Obsidian (Deep Emerald-Black + Bright Gold)
val EmeraldObsidian = Color(0xFF050B09)
val EmeraldCard = Color(0xFF0C1613)
val BrightHaramGold = Color(0xFFE6C45A)

// Metallic Gold Gradients
fun goldLinearBrush(): Brush = Brush.linearGradient(
    colors = listOf(BurnishedGold, ChampagneGold, RoyalGold, BurnishedGold)
)

fun goldBorderBrush(alpha: Float = 0.72f): Brush = Brush.linearGradient(
    colors = listOf(
        ChampagneGold.copy(alpha = alpha),
        RoyalGold.copy(alpha = alpha * 0.55f),
        AntiqueGold.copy(alpha = alpha * 0.4f),
        RoyalGold.copy(alpha = alpha * 0.85f)
    )
)

fun goldVerticalBrush(): Brush = Brush.verticalGradient(
    colors = listOf(ChampagneGold, RoyalGold, AntiqueGold)
)

fun cardSurfaceBrush(): Brush = Brush.verticalGradient(
    colors = listOf(
        RoyalElevated.copy(alpha = 0.94f),
        VelvetCharcoal.copy(alpha = 0.96f)
    )
)
