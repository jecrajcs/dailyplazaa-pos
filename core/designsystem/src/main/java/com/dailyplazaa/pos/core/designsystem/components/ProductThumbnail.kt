package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.ElectricalServices
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Plumbing
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.ToggleOn
import androidx.compose.material.icons.outlined.WbSunny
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
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

@Composable
fun ProductThumbnail(
    iconKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = DailyPlazaRadii.xl,
) {
    val ext = MaterialTheme.extendedColors
    val (icon, tint, bg) = when (iconKey.lowercase()) {
        "bulb", "led" -> Triple(Icons.Outlined.Lightbulb, ext.warningDark, ext.warningContainer)
        "tube", "light" -> Triple(Icons.Outlined.WbSunny, ext.info, ext.infoContainer)
        "switch" -> Triple(Icons.Outlined.ToggleOn, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
        "socket", "plug" -> Triple(Icons.Outlined.Power, MaterialTheme.colorScheme.secondary, ext.secondaryContainer)
        "wire", "cable" -> Triple(Icons.Outlined.Cable, ext.errorDark, MaterialTheme.colorScheme.errorContainer)
        "mcb", "bolt" -> Triple(Icons.Outlined.Bolt, ext.warningDark, ext.warningContainer)
        "fan", "motor" -> Triple(Icons.Outlined.SettingsInputComponent, ext.info, ext.infoContainer)
        "tape", "tool", "hardware" -> Triple(Icons.Outlined.Build, ext.onSurfaceStrong, MaterialTheme.colorScheme.surfaceVariant)
        "pipe", "plumbing" -> Triple(Icons.Outlined.Plumbing, ext.successDark, ext.successContainer)
        "stationery", "book" -> Triple(Icons.Outlined.Print, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
        "drill", "construction" -> Triple(Icons.Outlined.Construction, ext.warningDark, ext.warningContainer)
        "electrical" -> Triple(Icons.Outlined.ElectricalServices, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
        else -> Triple(Icons.Outlined.Inventory2, ext.onSurfaceSecondary, MaterialTheme.colorScheme.surfaceVariant)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

fun catalogIconFor(key: String): ImageVector = when (key.lowercase()) {
    "bulb", "led" -> Icons.Outlined.Lightbulb
    "switch" -> Icons.Outlined.ToggleOn
    "socket", "plug" -> Icons.Outlined.Power
    "wire", "cable" -> Icons.Outlined.Cable
    "mcb", "bolt" -> Icons.Outlined.Bolt
    "tape", "tool" -> Icons.Outlined.Build
    "pipe" -> Icons.Outlined.Plumbing
    "electrical" -> Icons.Outlined.ElectricalServices
    else -> Icons.Outlined.Inventory2
}

fun resolveProductTint(iconKey: String): Color = when (iconKey.lowercase()) {
    "bulb", "led" -> Color(0xFF92400E)
    "switch" -> Color(0xFF4F46E5)
    "wire", "cable" -> Color(0xFFBE123C)
    "pipe" -> Color(0xFF047857)
    else -> Color(0xFF475569)
}
