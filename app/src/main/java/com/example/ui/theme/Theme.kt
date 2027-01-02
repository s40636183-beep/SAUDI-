package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class RoyalThemeVariant(val id: String) {
    ROYAL_BLACK_GOLD("royal_black_gold"),
    MIDNIGHT_CHAMPAGNE("midnight_champagne"),
    HARAM_EMERALD_GOLD("haram_emerald_gold");

    companion object {
        fun fromId(id: String): RoyalThemeVariant =
            entries.find { it.id == id } ?: ROYAL_BLACK_GOLD
    }
}

data class RoyalExtraColors(
    val goldBright: Color,
    val goldDeep: Color,
    val goldHairline: Color,
    val cardElevated: Color,
    val success: Color,
    val successTint: Color,
    val danger: Color,
    val mutedText: Color,
    val bgTop: Color,
    val bgBottom: Color
)

val LocalRoyalColors = staticCompositionLocalOf {
    RoyalExtraColors(
        goldBright = ChampagneGold,
        goldDeep = BurnishedGold,
        goldHairline = GoldHairline,
        cardElevated = RoyalElevated,
        success = SacredEmerald,
        successTint = EmeraldTint,
        danger = CrimsonAlert,
        mutedText = MutedBronzeText,
        bgTop = ObsidianBlack,
        bgBottom = DeepNight
    )
}

val LocalAppLanguageIsArabic = staticCompositionLocalOf { true }
val LocalFontScale = staticCompositionLocalOf { 1.0f }

private val RoyalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SaudiIslamikTheme(
    variant: RoyalThemeVariant = RoyalThemeVariant.ROYAL_BLACK_GOLD,
    isArabic: Boolean = true,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = when (variant) {
        RoyalThemeVariant.ROYAL_BLACK_GOLD -> darkColorScheme(
            primary = RoyalGold,
            onPrimary = ObsidianBlack,
            primaryContainer = Color(0xFF2B230E),
            onPrimaryContainer = ChampagneGold,
            secondary = ChampagneGold,
            onSecondary = ObsidianBlack,
            secondaryContainer = RoyalElevated,
            onSecondaryContainer = WarmSandText,
            tertiary = SacredEmerald,
            onTertiary = IvoryText,
            background = ObsidianBlack,
            onBackground = IvoryText,
            surface = VelvetCharcoal,
            onSurface = IvoryText,
            surfaceVariant = RoyalElevated,
            onSurfaceVariant = WarmSandText,
            outline = BurnishedGold.copy(alpha = 0.55f),
            outlineVariant = GoldHairline,
            error = CrimsonAlert,
            onError = IvoryText
        )
        RoyalThemeVariant.MIDNIGHT_CHAMPAGNE -> darkColorScheme(
            primary = RoseChampagne,
            onPrimary = MidnightBlack,
            primaryContainer = Color(0xFF261E0D),
            onPrimaryContainer = ChampagneGold,
            secondary = ChampagneGold,
            onSecondary = MidnightBlack,
            secondaryContainer = MidnightCard,
            onSecondaryContainer = WarmSandText,
            tertiary = SacredEmerald,
            onTertiary = IvoryText,
            background = MidnightBlack,
            onBackground = IvoryText,
            surface = MidnightCard,
            onSurface = IvoryText,
            surfaceVariant = Color(0xFF151319),
            onSurfaceVariant = WarmSandText,
            outline = RoseGoldDeep.copy(alpha = 0.6f),
            outlineVariant = RoseChampagne.copy(alpha = 0.28f),
            error = CrimsonAlert,
            onError = IvoryText
        )
        RoyalThemeVariant.HARAM_EMERALD_GOLD -> darkColorScheme(
            primary = BrightHaramGold,
            onPrimary = EmeraldObsidian,
            primaryContainer = Color(0xFF152921),
            onPrimaryContainer = ChampagneGold,
            secondary = ChampagneGold,
            onSecondary = EmeraldObsidian,
            secondaryContainer = EmeraldCard,
            onSecondaryContainer = WarmSandText,
            tertiary = SacredEmerald,
            onTertiary = IvoryText,
            background = EmeraldObsidian,
            onBackground = IvoryText,
            surface = EmeraldCard,
            onSurface = IvoryText,
            surfaceVariant = Color(0xFF12211C),
            onSurfaceVariant = WarmSandText,
            outline = BrightHaramGold.copy(alpha = 0.55f),
            outlineVariant = BrightHaramGold.copy(alpha = 0.25f),
            error = CrimsonAlert,
            onError = IvoryText
        )
    }

    val extraColors = when (variant) {
        RoyalThemeVariant.ROYAL_BLACK_GOLD -> RoyalExtraColors(
            goldBright = ChampagneGold,
            goldDeep = BurnishedGold,
            goldHairline = GoldHairline,
            cardElevated = RoyalElevated,
            success = SacredEmerald,
            successTint = EmeraldTint,
            danger = CrimsonAlert,
            mutedText = MutedBronzeText,
            bgTop = ObsidianBlack,
            bgBottom = Color(0xFF0C0A08)
        )
        RoyalThemeVariant.MIDNIGHT_CHAMPAGNE -> RoyalExtraColors(
            goldBright = ChampagneGold,
            goldDeep = RoseGoldDeep,
            goldHairline = RoseChampagne.copy(alpha = 0.30f),
            cardElevated = Color(0xFF151319),
            success = SacredEmerald,
            successTint = EmeraldTint,
            danger = CrimsonAlert,
            mutedText = MutedBronzeText,
            bgTop = MidnightBlack,
            bgBottom = Color(0xFF08060B)
        )
        RoyalThemeVariant.HARAM_EMERALD_GOLD -> RoyalExtraColors(
            goldBright = ChampagneGold,
            goldDeep = BurnishedGold,
            goldHairline = BrightHaramGold.copy(alpha = 0.28f),
            cardElevated = Color(0xFF12211C),
            success = SacredEmerald,
            successTint = EmeraldTint,
            danger = CrimsonAlert,
            mutedText = Color(0xFF8EA197),
            bgTop = EmeraldObsidian,
            bgBottom = Color(0xFF081410)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildSaudiIslamikTypography(isArabic = isArabic, scale = fontScale)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalRoyalColors provides extraColors,
        LocalAppLanguageIsArabic provides isArabic,
        LocalFontScale provides fontScale
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = RoyalShapes,
            content = content
        )
    }
}
