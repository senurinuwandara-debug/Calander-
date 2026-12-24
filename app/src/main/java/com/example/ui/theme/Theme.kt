package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode

@Immutable
data class MathraExtendedColors(
    val gradientStart: Color,
    val gradientEnd: Color,
    val cardGlass: Color,
    val cardBorder: Color,
    val accentGlow: Color,
    val poyaHighlight: Color,
    val holidayHighlight: Color,
    val successTint: Color,
    val isDark: Boolean
)

val LocalMathraColors = staticCompositionLocalOf {
    MathraExtendedColors(
        gradientStart = ObsidianBg,
        gradientEnd = Color(0xFF171E36),
        cardGlass = Color(0xB8181F33),
        cardBorder = Color(0x38E6B84C),
        accentGlow = GoldTemple,
        poyaHighlight = GoldTemple,
        holidayHighlight = CrimsonPerahera,
        successTint = EmeraldKandy,
        isDark = true
    )
}

private val PremiumColorScheme = darkColorScheme(
    primary = GoldTemple,
    onPrimary = Color(0xFF1B1404),
    primaryContainer = Color(0xFF3A2E12),
    onPrimaryContainer = GoldBright,
    secondary = SaffronLotus,
    onSecondary = Color(0xFF230F00),
    secondaryContainer = Color(0xFF42220B),
    onSecondaryContainer = SaffronSoft,
    tertiary = TealCeylon,
    onTertiary = Color(0xFF00201D),
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = SilverMuted,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF232B42),
    error = CrimsonPerahera,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5D9),
    onPrimaryContainer = Color(0xFF4B1A08),
    secondary = BrassGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6E6BE),
    onSecondaryContainer = Color(0xFF3E2900),
    tertiary = TealCeylon,
    onTertiary = Color.White,
    background = IvoryBg,
    onBackground = EspressoText,
    surface = IvorySurface,
    onSurface = EspressoText,
    surfaceVariant = IvorySurfaceVar,
    onSurfaceVariant = UmberMuted,
    outline = IvoryBorder,
    outlineVariant = Color(0xFFEBE2D5),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoMoon,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF222D59),
    onPrimaryContainer = Color(0xFFD6DEFF),
    secondary = TealCeylon,
    onSecondary = Color(0xFF001F1C),
    tertiary = GoldTemple,
    background = MidnightBg,
    onBackground = IvoryText,
    surface = MidnightSurface,
    onSurface = IvoryText,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = SilverMuted,
    outline = Color(0xFF2A3447),
    error = CrimsonPerahera
)

private val ColorfulColorScheme = darkColorScheme(
    primary = ColorfulPrimary,
    onPrimary = Color(0xFF241700),
    primaryContainer = Color(0xFF3D3008),
    onPrimaryContainer = Color(0xFFFFDF80),
    secondary = ColorfulSecondary,
    onSecondary = Color(0xFF00201D),
    tertiary = SaffronLotus,
    background = ColorfulBg,
    onBackground = Color(0xFFF2FAF9),
    surface = ColorfulSurface,
    onSurface = Color(0xFFF2FAF9),
    surfaceVariant = Color(0xFF144E5A),
    onSurfaceVariant = Color(0xFFBEE1E6),
    outline = Color(0xFF286975),
    error = Color(0xFFFF6B6B)
)

private val GlassColorScheme = darkColorScheme(
    primary = GlassPrimary,
    onPrimary = Color(0xFF051C36),
    primaryContainer = Color(0xFF1C3559),
    onPrimaryContainer = Color(0xFFD5E9FF),
    secondary = GlassSecondary,
    onSecondary = Color(0xFF2B1040),
    tertiary = GoldTemple,
    background = GlassBg,
    onBackground = Color(0xFFF5F7FF),
    surface = GlassSurface,
    onSurface = Color(0xFFF5F7FF),
    surfaceVariant = Color(0xFF252D58),
    onSurfaceVariant = Color(0xFFC3CBE8),
    outline = Color(0x458EC5FC),
    error = CrimsonPerahera
)

private val NatureColorScheme = darkColorScheme(
    primary = NaturePrimary,
    onPrimary = Color(0xFF072818),
    primaryContainer = Color(0xFF1B4332),
    onPrimaryContainer = Color(0xFFB7E4C7),
    secondary = NatureSecondary,
    onSecondary = Color(0xFF2B1F00),
    tertiary = SaffronLotus,
    background = NatureBg,
    onBackground = Color(0xFFF1F8F4),
    surface = NatureSurface,
    onSurface = Color(0xFFF1F8F4),
    surfaceVariant = Color(0xFF1E4234),
    onSurfaceVariant = Color(0xFFB7CFC2),
    outline = Color(0xFF2E5C49),
    error = CrimsonPerahera
)

private val FestivalColorScheme = darkColorScheme(
    primary = FestivalPrimary,
    onPrimary = Color(0xFF2A1C00),
    primaryContainer = Color(0xFF472D09),
    onPrimaryContainer = Color(0xFFFFE599),
    secondary = FestivalSecondary,
    onSecondary = Color.White,
    tertiary = CrimsonPerahera,
    background = FestivalBg,
    onBackground = Color(0xFFFFF6F0),
    surface = FestivalSurface,
    onSurface = Color(0xFFFFF6F0),
    surfaceVariant = Color(0xFF3B1928),
    onSurfaceVariant = Color(0xFFE4C5CE),
    outline = Color(0xFF5D2940),
    error = Color(0xFFFF7A7A)
)

private val MathraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MathraTheme(
    themeMode: AppThemeMode = AppThemeMode.PREMIUM,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.PREMIUM -> PremiumColorScheme
        AppThemeMode.LIGHT -> LightColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.COLORFUL -> ColorfulColorScheme
        AppThemeMode.GLASS -> GlassColorScheme
        AppThemeMode.NATURE -> NatureColorScheme
        AppThemeMode.FESTIVAL -> FestivalColorScheme
    }

    val extended = when (themeMode) {
        AppThemeMode.PREMIUM -> MathraExtendedColors(
            gradientStart = Color(0xFF0C101B),
            gradientEnd = Color(0xFF1E223B),
            cardGlass = Color(0xCC161C2E),
            cardBorder = Color(0x3DE6B84C),
            accentGlow = GoldTemple,
            poyaHighlight = GoldTemple,
            holidayHighlight = CrimsonPerahera,
            successTint = EmeraldKandy,
            isDark = true
        )
        AppThemeMode.LIGHT -> MathraExtendedColors(
            gradientStart = Color(0xFFFDF8F1),
            gradientEnd = Color(0xFFF1E6D6),
            cardGlass = Color(0xEEFFFFFF),
            cardBorder = Color(0x35B8522A),
            accentGlow = TerracottaPrimary,
            poyaHighlight = BrassGold,
            holidayHighlight = Color(0xFFC23B3B),
            successTint = Color(0xFF217A4B),
            isDark = false
        )
        AppThemeMode.DARK -> MathraExtendedColors(
            gradientStart = Color(0xFF070A10),
            gradientEnd = Color(0xFF141B29),
            cardGlass = Color(0xCC121722),
            cardBorder = Color(0x2E5D76E8),
            accentGlow = IndigoMoon,
            poyaHighlight = GoldTemple,
            holidayHighlight = CrimsonPerahera,
            successTint = EmeraldKandy,
            isDark = true
        )
        AppThemeMode.COLORFUL -> MathraExtendedColors(
            gradientStart = Color(0xFF062730),
            gradientEnd = Color(0xFF145561),
            cardGlass = Color(0xC20E3E48),
            cardBorder = Color(0x45FFB703),
            accentGlow = ColorfulPrimary,
            poyaHighlight = ColorfulPrimary,
            holidayHighlight = Color(0xFFFF758F),
            successTint = ColorfulSecondary,
            isDark = true
        )
        AppThemeMode.GLASS -> MathraExtendedColors(
            gradientStart = Color(0xFF12122D),
            gradientEnd = Color(0xFF241B4A),
            cardGlass = Color(0x991E2650),
            cardBorder = Color(0x558EC5FC),
            accentGlow = GlassPrimary,
            poyaHighlight = GoldBright,
            holidayHighlight = GlassSecondary,
            successTint = TealCeylon,
            isDark = true
        )
        AppThemeMode.NATURE -> MathraExtendedColors(
            gradientStart = Color(0xFF0A1C15),
            gradientEnd = Color(0xFF1B3B2E),
            cardGlass = Color(0xCC153026),
            cardBorder = Color(0x4074C69D),
            accentGlow = NaturePrimary,
            poyaHighlight = NatureSecondary,
            holidayHighlight = SaffronLotus,
            successTint = NaturePrimary,
            isDark = true
        )
        AppThemeMode.FESTIVAL -> MathraExtendedColors(
            gradientStart = Color(0xFF1E0B13),
            gradientEnd = Color(0xFF3E1622),
            cardGlass = Color(0xCC2C131F),
            cardBorder = Color(0x48F4C542),
            accentGlow = FestivalPrimary,
            poyaHighlight = FestivalPrimary,
            holidayHighlight = FestivalSecondary,
            successTint = EmeraldKandy,
            isDark = true
        )
    }

    CompositionLocalProvider(LocalMathraColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildMathraTypography(language),
            shapes = MathraShapes,
            content = content
        )
    }
}
