package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

enum class PosFilterChipTone {
    NEUTRAL,
    PRIMARY,
    SUCCESS,
    WARNING,
    ERROR,
}

/**
 * Shared colorful semantic filter chip used across Bill Book, Customers, and future filter bars.
 */
@Composable
fun PosFilterChip(
    label: String,
    active: Boolean,
    tone: PosFilterChipTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = MaterialTheme.extendedColors
    val activeBg: Color
    val inactiveBg: Color
    val inactiveBorder: Color
    val inactiveText: Color

    when (tone) {
        PosFilterChipTone.NEUTRAL -> {
            activeBg = MaterialTheme.colorScheme.inverseSurface
            inactiveBg = MaterialTheme.colorScheme.surface
            inactiveBorder = MaterialTheme.colorScheme.outlineVariant
            inactiveText = MaterialTheme.colorScheme.onSurfaceVariant
        }
        PosFilterChipTone.PRIMARY -> {
            activeBg = MaterialTheme.colorScheme.primary
            inactiveBg = MaterialTheme.colorScheme.primaryContainer
            inactiveBorder = ext.primaryBorder
            inactiveText = MaterialTheme.colorScheme.primary
        }
        PosFilterChipTone.SUCCESS -> {
            activeBg = ext.success
            inactiveBg = ext.successContainer
            inactiveBorder = ext.successBorder
            inactiveText = ext.successDark
        }
        PosFilterChipTone.WARNING -> {
            activeBg = ext.warning
            inactiveBg = ext.warningContainer
            inactiveBorder = ext.warningBorder
            inactiveText = ext.warningDark
        }
        PosFilterChipTone.ERROR -> {
            activeBg = MaterialTheme.colorScheme.error
            inactiveBg = MaterialTheme.colorScheme.errorContainer
            inactiveBorder = ext.errorBorder
            inactiveText = ext.errorDark
        }
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = if (active) activeBg else inactiveBg,
        border = BorderStroke(1.dp, if (active) activeBg else inactiveBorder),
        modifier = modifier.defaultMinSize(minHeight = 42.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (active) Color.White else inactiveText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
