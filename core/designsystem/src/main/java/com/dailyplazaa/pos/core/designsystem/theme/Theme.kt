package com.dailyplazaa.pos.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
    CompositionLocalProvider(
        LocalDailyPlazaExtendedColors provides DailyPlazaExtendedColors(),
    ) {
        MaterialTheme(
            colorScheme = DailyPlazaLightColorScheme,
            typography = DailyPlazaTypography,
            content = content,
        )
    }
}

val MaterialTheme.extendedColors: DailyPlazaExtendedColors
    @Composable
    get() = LocalDailyPlazaExtendedColors.current
