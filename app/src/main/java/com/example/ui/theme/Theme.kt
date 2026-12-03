package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.AppLanguage
import com.example.data.model.ThemePreference

@Immutable
data class FinanceExtendedColors(
    val income: Color,
    val expense: Color,
    val warning: Color,
    val accent: Color,
    val accentText: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val cardBorder: Color
)

val LocalFinanceColors = staticCompositionLocalOf {
    FinanceExtendedColors(
        income = IncomeMintLight,
        expense = ExpenseCoralLight,
        warning = WarningAmberLight,
        accent = MintAccentLight,
        accentText = MintDark,
        heroStart = NavyDeep,
        heroEnd = NavySlateHeroEnd,
        cardBorder = SlateOutline
    )
}

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = NavyContainerLight,
    onPrimaryContainer = OnNavyContainerLight,
    secondary = MintAccentLight,
    onSecondary = Color.White,
    secondaryContainer = MintContainerLight,
    onSecondaryContainer = OnMintContainerLight,
    tertiary = MintDark,
    onTertiary = Color.White,
    background = SlateBackground,
    onBackground = SlateInkDark,
    surface = CrispWhiteSurface,
    onSurface = SlateInkDark,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = SlateInkMuted,
    outline = SlateOutline,
    error = ExpenseCoralLight,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = MintBright,
    onPrimary = Color(0xFF032D1F),
    primaryContainer = Color(0xFF143C38),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF93C5FD),
    onSecondary = Color(0xFF0B2545),
    secondaryContainer = Color(0xFF1B3A5C),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = MintBright,
    onTertiary = Color(0xFF032D1F),
    background = MidnightNavyBackground,
    onBackground = IceInkLight,
    surface = SlateNavySurface,
    onSurface = IceInkLight,
    surfaceVariant = SlateNavySurfaceElevated,
    onSurfaceVariant = MutedSlateInkLight,
    outline = SlateNavyOutline,
    error = ExpenseCoralDark,
    onError = Color(0xFF3F0712)
)

@Composable
fun RupiyalSathaTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        FinanceExtendedColors(
            income = IncomeMintDark,
            expense = ExpenseCoralDark,
            warning = WarningAmberDark,
            accent = MintBright,
            accentText = MintBright,
            heroStart = Color(0xFF0E2239),
            heroEnd = Color(0xFF1A3A5C),
            cardBorder = SlateNavyOutline
        )
    } else {
        FinanceExtendedColors(
            income = IncomeMintLight,
            expense = ExpenseCoralLight,
            warning = WarningAmberLight,
            accent = MintAccentLight,
            accentText = MintDark,
            heroStart = NavyDeep,
            heroEnd = NavySlateHeroEnd,
            cardBorder = SlateOutline
        )
    }

    CompositionLocalProvider(LocalFinanceColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = rupiyalSathaTypography(language),
            content = content
        )
    }
}
