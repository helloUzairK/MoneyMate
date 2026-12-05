package com.moneymate.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.moneymate.app.domain.ThemeMode

data class SemanticColors(
    val income: Color,
    val expense: Color,
    val warning: Color,
    val transfer: Color
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        income = IncomeLight,
        expense = ExpenseLight,
        warning = WarningLight,
        transfer = TransferLight
    )
}

private val LightColors = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = OnIndigoPrimary,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = OnIndigoContainer,
    secondary = VioletSecondary,
    onSecondary = OnVioletSecondary,
    secondaryContainer = VioletContainer,
    onSecondaryContainer = OnVioletContainer,
    tertiary = CyanTertiary,
    tertiaryContainer = CyanContainer,
    onTertiaryContainer = OnCyanContainer,
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkMuted,
    outline = LightOutline,
    error = ExpenseLight,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337)
)

private val DarkColors = darkColorScheme(
    primary = DarkIndigoPrimary,
    onPrimary = DarkOnIndigoPrimary,
    primaryContainer = DarkIndigoContainer,
    onPrimaryContainer = DarkOnIndigoContainer,
    secondary = DarkVioletSecondary,
    onSecondary = DarkOnIndigoPrimary,
    secondaryContainer = DarkVioletContainer,
    onSecondaryContainer = DarkOnVioletContainer,
    tertiary = Color(0xFF22D3EE),
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    error = ExpenseDark,
    errorContainer = Color(0xFF4C0519),
    onErrorContainer = Color(0xFFFFE4E6)
)

@Composable
fun MoneyMateTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val semantics = if (darkTheme) {
        SemanticColors(
            income = IncomeDark,
            expense = ExpenseDark,
            warning = WarningDark,
            transfer = TransferDark
        )
    } else {
        SemanticColors(
            income = IncomeLight,
            expense = ExpenseLight,
            warning = WarningLight,
            transfer = TransferLight
        )
    }
    CompositionLocalProvider(LocalSemanticColors provides semantics) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography,
            content = content
        )
    }
}
