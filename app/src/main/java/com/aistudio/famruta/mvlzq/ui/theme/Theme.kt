package com.aistudio.famruta.mvlzq.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode {
    OSCURO_CIAN,
    CLARO,
    AMOLED,
    CIAN
}

object FamRutaColors {
    val CarbonBg = Color(0xFF0D151D)
    val CardSurface = Color(0xFF13202C)
    val CyanPrimary = Color(0xFF00E5C3)
    val AlertRed = Color(0xFFFF5A5F)
    val AmoledBg = Color(0xFF000000)
}

private val OscuroCianScheme = darkColorScheme(
    primary = FamRutaColors.CyanPrimary,
    background = FamRutaColors.CarbonBg,
    surface = FamRutaColors.CardSurface,
    error = FamRutaColors.AlertRed,
    onPrimary = Color(0xFF00201B),
    onBackground = Color(0xFFEAF6F5),
    onSurface = Color(0xFFEAF6F5)
)

private val AmoledScheme = darkColorScheme(
    primary = FamRutaColors.CyanPrimary,
    background = FamRutaColors.AmoledBg,
    surface = Color(0xFF0B1218),
    error = FamRutaColors.AlertRed,
    onPrimary = Color(0xFF00201B),
    onBackground = Color(0xFFFFFFFF),
    onSurface = Color(0xFFEAF6F5)
)

private val CianScheme = darkColorScheme(
    primary = Color(0xFF5CF6E2),
    background = Color(0xFF082229),
    surface = Color(0xFF0E333D),
    error = FamRutaColors.AlertRed,
    onPrimary = Color(0xFF002226),
    onBackground = Color(0xFFE6FFFC),
    onSurface = Color(0xFFE6FFFC)
)

private val ClaroScheme = lightColorScheme(
    primary = Color(0xFF00897B),
    background = Color(0xFFF3F8F8),
    surface = Color(0xFFFFFFFF),
    error = FamRutaColors.AlertRed,
    onPrimary = Color.White,
    onBackground = Color(0xFF0D151D),
    onSurface = Color(0xFF0D151D)
)

@Composable
fun FamRutaTheme(
    mode: AppThemeMode = AppThemeMode.OSCURO_CIAN,
    content: @Composable () -> Unit
) {
    val scheme: ColorScheme = when (mode) {
        AppThemeMode.OSCURO_CIAN -> OscuroCianScheme
        AppThemeMode.CLARO -> ClaroScheme
        AppThemeMode.AMOLED -> AmoledScheme
        AppThemeMode.CIAN -> CianScheme
    }

    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}
