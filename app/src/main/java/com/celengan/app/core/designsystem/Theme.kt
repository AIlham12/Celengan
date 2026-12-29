package com.celengan.app.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CelenganSemanticColors(
    val income: Color = IncomeGreen,
    val onIncome: Color = OnIncomeGreen,
    val incomeContainer: Color = IncomeContainer,
    val onIncomeContainer: Color = OnIncomeContainer,
    val warning: Color = WarningAmber,
    val onWarning: Color = OnWarningAmber,
    val warningContainer: Color = WarningContainer,
    val onWarningContainer: Color = OnWarningContainer,
    val accent: Color = WarmGoldAccent,
    val onAccent: Color = OnWarmGoldAccent,
)

private val LocalSemanticColors = staticCompositionLocalOf { CelenganSemanticColors() }

private val CelenganLightColorScheme = lightColorScheme(
    primary = MaroonPrimary,
    onPrimary = OnMaroonPrimary,
    primaryContainer = SoftMaroonContainer,
    onPrimaryContainer = OnSoftMaroonContainer,
    secondary = WarmGoldAccent,
    onSecondary = OnWarmGoldAccent,
    secondaryContainer = WarningContainer,
    onSecondaryContainer = OnWarningContainer,
    background = CreamSurface,
    onBackground = EspressoOnSurface,
    surface = CreamSurface,
    onSurface = EspressoOnSurface,
    surfaceVariant = CreamSurfaceLow,
    onSurfaceVariant = MutedOnSurfaceVariant,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = CreamSurfaceLow,
    surfaceContainer = CardWhite,
    surfaceContainerHigh = CreamSurfaceLow,
    outlineVariant = SoftOutlineVariant,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
)

/** Tema Celengan: hanya mendukung mode terang sesuai keputusan produk. */
@Composable
fun CelenganTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalSemanticColors provides CelenganSemanticColors(),
    ) {
        MaterialTheme(
            colorScheme = CelenganLightColorScheme,
            typography = CelenganTypography,
            shapes = CelenganShapes,
            content = content,
        )
    }
}

object CelenganColors {
    val semantic: CelenganSemanticColors
        @Composable get() = LocalSemanticColors.current
}
