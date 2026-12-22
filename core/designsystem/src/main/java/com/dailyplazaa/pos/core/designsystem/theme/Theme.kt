package com.dailyplazaa.pos.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class DailyPlazaExtendedColors(
    val success: Color = Success,
    val successDark: Color = SuccessDark,
    val successContainer: Color = SuccessContainer,
    val successBorder: Color = SuccessBorder,
    val successContainerBorder: Color = SuccessContainerBorder,
    val successLight: Color = SuccessLight,
    val successAccent: Color = SuccessAccent,
    val warning: Color = Warning,
    val warningDark: Color = WarningDark,
    val warningContainer: Color = WarningContainer,
    val warningBorder: Color = WarningBorder,
    val warningContainerBorder: Color = WarningContainerBorder,
    val info: Color = Info,
    val infoContainer: Color = InfoContainer,
    val errorDark: Color = ErrorDark,
    val errorBorder: Color = ErrorBorder,
    val errorBorderStrong: Color = ErrorBorderStrong,
    val errorLight: Color = ErrorLight,
    val errorOnContainer: Color = ErrorOnContainer,
    val primaryBorder: Color = PrimaryBorder,
    val primaryContainerSoft: Color = PrimaryContainerSoft,
    val primaryActionLight: Color = PrimaryActionLight,
    val secondaryContainer: Color = SecondaryContainer,
    val onSurfaceStrong: Color = OnSurfaceStrong,
    val onSurfaceSecondary: Color = OnSurfaceSecondary,
    val onSurfaceMuted: Color = OnSurfaceMuted,
    val inverseSurfaceElevated: Color = InverseSurfaceElevated,
    val inverseBorder: Color = InverseBorder,
    val heroGradientMid: Color = HeroGradientMid,
    val heroBorder: Color = HeroBorder,
    val sheetScrim: Color = SheetScrim,
)

val LocalDailyPlazaExtendedColors = staticCompositionLocalOf { DailyPlazaExtendedColors() }

object DailyPlazaSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 6.dp
    val md = 8.dp
    val mdPlus = 10.dp
    val lg = 12.dp
    val lgPlus = 14.dp
    val xl = 16.dp
    val xxl = 20.dp
    val xxxl = 24.dp
}

object DailyPlazaRadii {
    val sm = 4.dp
    val md = 6.dp
    val lg = 8.dp
    val xl = 12.dp
    val xxl = 16.dp
    val sheetTop = 24.dp
}

private val DailyPlazaLightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = Primary,
    secondary = Secondary,
    onSecondary = Color.White,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = Secondary,
    tertiary = Info,
    onTertiary = Color.White,
    background = Background,
    onBackground = OnSurface,
    surface = SurfaceWhite,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariantSlate,
    onSurfaceVariant = OnSurfaceVariant,
    inverseSurface = InverseSurface,
    inverseOnSurface = Color.White,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = Error,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorDark,
)

@Composable
fun DailyPlazaTheme(
    content: @Composable () -> Unit,
) {
    val config = LocalConfiguration.current
    val screenWidthDp = config.screenWidthDp
    val isDevanagari = remember(config) {
        val lang = if (!config.locales.isEmpty) config.locales[0]?.language else null
        lang.equals("hi", ignoreCase = true)
    }
    val baseDensity = LocalDensity.current
    // Adapt compact (<360dp) and large (400dp+) screens smoothly, and apply an optical
    // +10% fontScale compensation for Devanagari (Hindi) so system NotoSansDevanagari
    // matches Inter's visual height across all labels, bottom nav tabs, and payment buttons.
    val adaptedDensity = remember(baseDensity, screenWidthDp, isDevanagari) {
        val uiScale = when {
            screenWidthDp < 360 -> (screenWidthDp / 375f).coerceIn(0.92f, 0.98f)
            screenWidthDp > 375 -> (screenWidthDp / 375f).coerceIn(1.0f, 1.10f)
            else -> 1.0f
        }
        val scriptFontBoost = if (isDevanagari) 1.04f else 1.0f
        Density(
            density = baseDensity.density * uiScale,
            fontScale = (baseDensity.fontScale * scriptFontBoost).coerceAtMost(1.35f),
        )
    }
    val adaptiveTypography = remember(screenWidthDp, isDevanagari) {
        createAdaptiveTypography(screenWidthDp = screenWidthDp, isDevanagari = isDevanagari)
    }

    CompositionLocalProvider(
        LocalDensity provides adaptedDensity,
        LocalDailyPlazaExtendedColors provides DailyPlazaExtendedColors(),
    ) {
        MaterialTheme(
            colorScheme = DailyPlazaLightColorScheme,
            typography = adaptiveTypography,
            content = content,
        )
    }
}

val MaterialTheme.extendedColors: DailyPlazaExtendedColors
    @Composable
    get() = LocalDailyPlazaExtendedColors.current
