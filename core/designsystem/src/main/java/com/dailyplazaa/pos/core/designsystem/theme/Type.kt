package com.dailyplazaa.pos.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R

// Bundled offline-first Inter font (400-800) matching the HTML prototype for English
val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
)

// Bundled offline-first Google Fonts Noto Sans Devanagari (400-800) matching the HTML prototype for Hindi
val NotoDevanagariFontFamily = FontFamily(
    Font(R.font.noto_sans_devanagari_regular, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari_medium, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari_bold, FontWeight.Bold),
    Font(R.font.noto_sans_devanagari_extrabold, FontWeight.ExtraBold),
)

/**
 * Screen-adaptive and script-adaptive typography using the exact same bundled Google Fonts
 * (Inter + Noto Sans Devanagari 400..800) as the HTML prototype.
 */
fun createAdaptiveTypography(
    screenWidthDp: Int,
    isDevanagari: Boolean = false,
): Typography {
    val activeFontFamily = if (isDevanagari) NotoDevanagariFontFamily else InterFontFamily
    val scale = when {
        screenWidthDp < 360 -> 0.94f
        screenWidthDp < 400 -> 1.00f
        screenWidthDp < 600 -> 1.04f
        else -> 1.10f
    }
    val lineBoost = 1.0f
    val isCompact = screenWidthDp < 360
    val isLargeOrUp = screenWidthDp >= 400

    val displayWeight = if (isCompact) FontWeight.Bold else FontWeight.ExtraBold
    val titleWeight = if (isCompact) FontWeight.Bold else FontWeight.ExtraBold
    val labelStrongWeight = if (isLargeOrUp) FontWeight.ExtraBold else FontWeight.Bold
    val labelMidWeight = if (isCompact) FontWeight.SemiBold else FontWeight.Bold
    val labelSoftWeight = if (isCompact) FontWeight.Medium else FontWeight.SemiBold

    fun s(base: Float) = (base * scale).sp
    fun lh(base: Float) = (base * scale * lineBoost).sp
    val alignedPlatformStyle = PlatformTextStyle(includeFontPadding = false)
    val centeredLineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    )

    return Typography(
        headlineSmall = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = displayWeight,
            fontSize = s(22f),
            lineHeight = lh(26f),
            letterSpacing = if (isDevanagari) 0.sp else (-0.25).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = titleWeight,
            fontSize = s(18f),
            lineHeight = lh(24f),
            letterSpacing = if (isDevanagari) 0.sp else (-0.15).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = titleWeight,
            fontSize = s(15.5f),
            lineHeight = lh(21f),
        ),
        titleSmall = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = titleWeight,
            fontSize = s(14.5f),
            lineHeight = lh(20f),
        ),
        bodyLarge = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = FontWeight.Normal,
            fontSize = s(16f),
            lineHeight = lh(22f),
        ),
        bodyMedium = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = FontWeight.Normal,
            fontSize = s(14f),
            lineHeight = lh(20f),
        ),
        bodySmall = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = FontWeight.Normal,
            fontSize = s(12f),
            lineHeight = lh(16f),
        ),
        labelLarge = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = labelStrongWeight,
            fontSize = s(13.5f),
            lineHeight = lh(18f),
        ),
        labelMedium = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = labelMidWeight,
            fontSize = s(12.5f),
            lineHeight = lh(17f),
        ),
        labelSmall = TextStyle(
            fontFamily = activeFontFamily,
            platformStyle = alignedPlatformStyle,
            lineHeightStyle = centeredLineHeightStyle,
            fontWeight = labelSoftWeight,
            fontSize = s(11.5f),
            lineHeight = lh(15f),
        ),
    )
}

// Default standard typography reference
val DailyPlazaTypography: Typography = createAdaptiveTypography(375)
