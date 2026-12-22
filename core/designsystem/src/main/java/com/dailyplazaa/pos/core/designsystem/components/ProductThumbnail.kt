package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii

@Composable
fun ProductThumbnail(
    iconKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    cornerRadius: Dp = DailyPlazaRadii.xl,
) {
    val (icon, tint, bg) = when (iconKey.lowercase()) {
        "bulb", "led" -> Triple(PosIcons.Lightbulb, Color(0xFFD97706), Color(0xFFFEF3C7))
        "tube", "light", "concealed", "panel" -> Triple(PosIcons.Sun, Color(0xFF0891B2), Color(0xFFCFFAFE))
        "switch" -> Triple(PosIcons.ToggleRight, Color(0xFF4F46E5), Color(0xFFE0E7FF))
        "socket", "plug" -> Triple(PosIcons.Plug, Color(0xFF7C3AED), Color(0xFFEDE9FE))
        "wire", "cable" -> Triple(PosIcons.Cable, Color(0xFFE11D48), Color(0xFFFFE4E6))
        "mcb", "bolt" -> Triple(PosIcons.Zap, Color(0xFFD97706), Color(0xFFFEF3C7))
        "fan", "motor" -> Triple(PosIcons.Fan, Color(0xFF0284C7), Color(0xFFE0F2FE))
        "tape" -> Triple(PosIcons.Disc, Color(0xFF1E293B), Color(0xFFE2E8F0))
        "tool", "hardware" -> Triple(PosIcons.Wrench, Color(0xFF334155), Color(0xFFE2E8F0))
        "pipe", "plumbing" -> Triple(PosIcons.Wrench, Color(0xFF059669), Color(0xFFD1FAE5))
        "stationery", "book" -> Triple(PosIcons.Printer, Color(0xFF4F46E5), Color(0xFFE0E7FF))
        "drill", "construction" -> Triple(PosIcons.Hammer, Color(0xFFD97706), Color(0xFFFEF3C7))
        "electrical" -> Triple(PosIcons.Zap, Color(0xFF4F46E5), Color(0xFFE0E7FF))
        else -> Triple(PosIcons.Package, Color(0xFF475569), Color(0xFFF1F5F9))
    }

    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .size(size)
        .clip(shape)
        .background(bg)
    val finalModifier = if (cornerRadius > 0.dp) {
        baseModifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
    } else {
        baseModifier
    }

    Box(
        modifier = finalModifier,
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.50f),
        )
    }
}

fun catalogIconFor(key: String): ImageVector = when (key.lowercase()) {
    "bulb", "led" -> PosIcons.Lightbulb
    "tube", "light", "concealed", "panel" -> PosIcons.Sun
    "switch" -> PosIcons.ToggleRight
    "socket", "plug" -> PosIcons.Plug
    "wire", "cable" -> PosIcons.Cable
    "mcb", "bolt", "electrical" -> PosIcons.Zap
    "fan", "motor" -> PosIcons.Fan
    "tape" -> PosIcons.Disc
    "tool", "hardware", "pipe", "plumbing" -> PosIcons.Wrench
    else -> PosIcons.Package
}

fun resolveProductTint(iconKey: String): Color = when (iconKey.lowercase()) {
    "bulb", "led", "mcb", "bolt" -> Color(0xFFD97706)
    "tube", "light", "concealed", "panel" -> Color(0xFF0891B2)
    "switch", "electrical" -> Color(0xFF4F46E5)
    "socket", "plug" -> Color(0xFF7C3AED)
    "wire", "cable" -> Color(0xFFE11D48)
    "pipe", "plumbing" -> Color(0xFF059669)
    "tape" -> Color(0xFF1E293B)
    else -> Color(0xFF475569)
}
