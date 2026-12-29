package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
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
 * (Billing CartItemCard, CatalogItemForm / Quick Add & Edit / Voice Verify sheets, BillBook ReturnSheet).
 * Pass [outlinedField] = true (with optional [label]) when placed beside OutlinedTextFields
 * so border color, container fill, and 56dp height match sibling inputs seamlessly.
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
    outlinedField: Boolean = false,
    label: String? = null,
) {
    val ext = MaterialTheme.extendedColors
    val containerColor = if (outlinedField) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
    val borderColor = if (outlinedField) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant
    val minusBg = if (outlinedField) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
    val resolvedButtonWidth = if (outlinedField) 40.dp else buttonWidth
    val resolvedButtonHeight = if (outlinedField) 40.dp else buttonHeight

    val pill: @Composable () -> Unit = {
        Surface(
            shape = RoundedCornerShape(DailyPlazaRadii.xl),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = if (outlinedField) Modifier.height(56.dp) else Modifier,
        ) {
            Row(
                modifier = if (outlinedField) {
                    Modifier.padding(horizontal = 6.dp)
                } else {
                    Modifier.padding(4.dp)
                },
                horizontalArrangement = if (outlinedField) Arrangement.spacedBy(4.dp) else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onDecrement,
                    enabled = decrementEnabled,
                    shape = RoundedCornerShape(if (outlinedField) DailyPlazaRadii.lg else DailyPlazaRadii.xl),
                    color = minusBg.copy(alpha = if (decrementEnabled) 1f else 0.55f),
                    modifier = Modifier.size(width = resolvedButtonWidth, height = resolvedButtonHeight),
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
                        modifier = Modifier.padding(horizontal = if (outlinedField) 8.dp else 4.dp),
                    )
                }
                Surface(
                    onClick = onIncrement,
                    enabled = incrementEnabled,
                    shape = RoundedCornerShape(if (outlinedField) DailyPlazaRadii.lg else DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (incrementEnabled) 1f else 0.45f),
                    modifier = Modifier.size(width = resolvedButtonWidth, height = resolvedButtonHeight),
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

    if (!label.isNullOrBlank()) {
        Box(modifier = modifier) {
            Box(modifier = Modifier.padding(top = 8.dp)) {
                pill()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 4.dp),
            )
        }
    } else {
        Box(modifier = modifier) {
            pill()
        }
    }
}
