package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

/**
 * Common Quantity Stepper shared across Daily Plazaa POS
 * (Billing CartItemCard, Quick Add/Edit & Voice Verify sheets, BillBook ReturnSheet).
 * Matches the signature Billing Item Card pill styling 1:1 while allowing optional
 * dimension overrides if a specific surface needs a different size.
 */
@Composable
fun PosQuantityStepper(
    qty: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    decrementEnabled: Boolean = true,
    incrementEnabled: Boolean = true,
    buttonWidth: Dp = 36.dp,
    buttonHeight: Dp = 40.dp,
    countMinWidth: Dp = 26.dp,
) {
    val ext = MaterialTheme.extendedColors
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onDecrement,
                enabled = decrementEnabled,
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                color = MaterialTheme.colorScheme.surface.copy(alpha = if (decrementEnabled) 1f else 0.55f),
                modifier = Modifier.size(width = buttonWidth, height = buttonHeight),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "−",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.onSurfaceStrong.copy(alpha = if (decrementEnabled) 1f else 0.4f),
                    )
                }
            }
            Box(
                modifier = Modifier.widthIn(min = countMinWidth),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = qty.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            Surface(
                onClick = onIncrement,
                enabled = incrementEnabled,
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                color = MaterialTheme.colorScheme.primary.copy(alpha = if (incrementEnabled) 1f else 0.45f),
                modifier = Modifier.size(width = buttonWidth, height = buttonHeight),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "+",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}
