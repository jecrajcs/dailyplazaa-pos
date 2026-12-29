package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

enum class PosFilterChipTone {
    NEUTRAL,
    PRIMARY,
    INFO,
    SUCCESS,
    WARNING,
    ERROR,
}

/**
 * Shared colorful semantic filter chip used across Bill Book, Customers, and future filter bars.
 * Pass [count] to show a compact inline badge pill when `count > 0` (leave null for "All").
 */
@Composable
fun PosFilterChip(
    label: String,
    active: Boolean,
    tone: PosFilterChipTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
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
        PosFilterChipTone.INFO -> {
            activeBg = ext.info
            inactiveBg = ext.infoContainer
            inactiveBorder = ext.info.copy(alpha = 0.35f)
            inactiveText = ext.info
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

    val textColor = if (active) Color.White else inactiveText
    val badgeBg = if (active) Color.White.copy(alpha = 0.24f) else inactiveText.copy(alpha = 0.14f)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = if (active) activeBg else inactiveBg,
        border = BorderStroke(1.dp, if (active) activeBg else inactiveBorder),
        modifier = modifier.defaultMinSize(minHeight = 40.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = textColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            if (count != null && count > 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 18.dp)
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 13.sp,
                        ),
                        color = textColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}
