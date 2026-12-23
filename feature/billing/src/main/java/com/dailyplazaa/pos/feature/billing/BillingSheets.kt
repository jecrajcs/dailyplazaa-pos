package com.dailyplazaa.pos.feature.billing

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.app.Activity
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosOutlinedTextField
import com.dailyplazaa.pos.core.designsystem.components.PosSearchTextField
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetInlineHelpCard
import com.dailyplazaa.pos.core.designsystem.components.PosSheetTourId
import com.dailyplazaa.pos.core.designsystem.components.LocalSheetSpotlightLauncher
import com.dailyplazaa.pos.core.designsystem.components.LocalSpotlightRegistry
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightOverlay
import com.dailyplazaa.pos.core.designsystem.components.SpotlightRegistry
import com.dailyplazaa.pos.core.designsystem.components.SpotlightStep
import com.dailyplazaa.pos.core.designsystem.components.buildSheetSpotlightSteps
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.components.PosSheetCloseButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHeaderIconButton
import com.dailyplazaa.pos.core.designsystem.components.showPosToast
import com.dailyplazaa.pos.core.designsystem.components.PosQuantityStepper
import com.dailyplazaa.pos.core.designsystem.components.TypeAheadSelectField
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.AppRoute
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.SplitPaymentDraft
import com.dailyplazaa.pos.core.domain.rules.PricingRules
import com.dailyplazaa.pos.core.domain.rules.ValidationRules
import com.dailyplazaa.pos.feature.customers.CustomerEditorSheet

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscountSheet(
    cart: List<CartItem>,
    subtotal: Int,
    currentDiscount: Int,
    onApply: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var discountInput by remember(currentDiscount) {
        mutableStateOf(if (currentDiscount > 0) currentDiscount.toString() else "")
    }
    val discValue = (discountInput.toIntOrNull() ?: 0).coerceIn(0, subtotal)
    val finalTotal = PricingRules.netTotal(subtotal, discValue)
    val pct = if (subtotal > 0) (discValue.toDouble() / subtotal) * 100.0 else 0.0
    val ratio = if (subtotal > 0) finalTotal.toDouble() / subtotal else 1.0
    val pct5 = ((subtotal * 5) + 50) / 100
    val pct10 = ((subtotal * 10) + 50) / 100
    val roundVal = PricingRules.roundOffDiscount(subtotal)
    val ext = MaterialTheme.extendedColors

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header: Title + Subtotal/Pct subtitle + Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(DesignR.string.discount_sheet_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val subtotalLabel = stringResource(DesignR.string.subtotal_label)
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = ext.onSurfaceMuted, fontWeight = FontWeight.Normal)) {
                                append("$subtotalLabel: ")
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                append("₹$subtotal")
                            }
                            if (discValue > 0) {
                                withStyle(SpanStyle(color = ext.onSurfaceMuted)) {
                                    append(" • ")
                                }
                                withStyle(SpanStyle(color = ext.successDark, fontWeight = FontWeight.Bold)) {
                                    append(String.format("%.1f%%", pct))
                                }
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                    Surface(
                        onClick = onDismiss,
                        color = Color.Transparent,
                        modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                text = stringResource(DesignR.string.close_short),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_bs_step4_title),
                description = stringResource(DesignR.string.tutorial_bs_step4_desc),
                tip = stringResource(DesignR.string.tutorial_bs_step4_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.DISCOUNT),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_discount),
                onDismiss = { showSheetHelp = false },
            )

            // 2-Column Tinted Input Cards with centered OR separator (exact prototype match)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_DISCOUNT_INPUTS),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = Color(0xFFECFDF5).copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.discount_amount_label),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFF064E3B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFF6EE7B7)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "₹",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color(0xFF047857),
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (discountInput.isEmpty()) {
                                        Text(
                                            text = "0",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                            ),
                                            color = Color(0xFF0F172A),
                                        )
                                    }
                                    BasicTextField(
                                        value = discountInput,
                                        onValueChange = { raw ->
                                            val cleaned = raw.filter { it.isDigit() }
                                            val clamped = cleaned.toIntOrNull()?.coerceAtMost(subtotal)
                                            discountInput = if (cleaned.isEmpty()) "" else (clamped ?: 0).toString()
                                        },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF0F172A),
                                        ),
                                        cursorBrush = SolidColor(Color(0xFF059669)),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }

                // Centered OR separator pill
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                ) {
                    Text(
                        text = stringResource(DesignR.string.discount_or_sep),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold,
                        ),
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = Color(0xFFEEF2FF).copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.final_total_label),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFF312E81),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFA5B4FC)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "₹",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color(0xFF4338CA),
                                )
                                BasicTextField(
                                    value = finalTotal.toString(),
                                    onValueChange = { raw ->
                                        val f = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
                                        val computedDisc = (subtotal - f.coerceIn(0, subtotal)).coerceAtLeast(0)
                                        discountInput = if (computedDisc == 0) "" else computedDisc.toString()
                                    },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF0F172A),
                                    ),
                                    cursorBrush = SolidColor(Color(0xFF4F46E5)),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Full Quick-Tap Chips (No Discount, -₹5/-₹10/-₹20/-₹50/-₹100, 5%, 10%, Round-off)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_DISCOUNT_QUICK),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // No Discount chip
                val isClearActive = discValue == 0
                Surface(
                    onClick = { discountInput = "" },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = if (isClearActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        1.dp,
                        if (isClearActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.height(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = stringResource(DesignR.string.discount_clear_chip),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (isClearActive) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Flat rupee chips
                listOf(5, 10, 20, 50, 100).forEach { flat ->
                    val enabled = flat <= subtotal
                    val active = enabled && discValue == flat
                    Surface(
                        onClick = { if (enabled) discountInput = flat.toString() },
                        enabled = enabled,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = when {
                            !enabled -> MaterialTheme.colorScheme.background.copy(alpha = 0.6f)
                            active -> ext.success
                            else -> MaterialTheme.colorScheme.background
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                !enabled -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                active -> ext.success
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier.height(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = "-₹$flat",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    !enabled -> ext.onSurfaceMuted.copy(alpha = 0.45f)
                                    active -> Color.White
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }

                // 5% and 10% chips
                listOf(5 to pct5, 10 to pct10).forEach { (pctNum, amt) ->
                    if (amt > 0) {
                        val active = discValue == amt
                        Surface(
                            onClick = { discountInput = amt.toString() },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else ext.primaryBorder,
                            ),
                            modifier = Modifier.height(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    text = "$pctNum% (-₹$amt)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                // Round-off chip
                if (roundVal > 0 && roundVal < subtotal) {
                    val active = discValue == roundVal
                    Surface(
                        onClick = { discountInput = roundVal.toString() },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = if (active) ext.warning else ext.warningContainer,
                        border = BorderStroke(
                            1.dp,
                            if (active) ext.warning else ext.warningBorder,
                        ),
                        modifier = Modifier.height(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = stringResource(DesignR.string.discount_round_off_amt, roundVal),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color.White else ext.warningDark,
                            )
                        }
                    }
                }
            }

            // Pro-rata Auto Item-wise Discount Split Card
            if (cart.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.discount_prorata_title),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFF475569),
                        )
                        cart.forEach { it ->
                            val discountedUnit = it.rate * ratio
                            val formattedUnit = if (discountedUnit % 1.0 == 0.0) {
                                "₹${discountedUnit.toInt()}"
                            } else {
                                "₹${String.format("%.1f", discountedUnit)}"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${it.name} (×${it.qty})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal,
                                    ),
                                    color = Color(0xFF334155),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (discValue > 0) {
                                        Text(
                                            text = "₹${it.rate}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                textDecoration = TextDecoration.LineThrough,
                                            ),
                                            color = ext.onSurfaceMuted,
                                        )
                                        Text(
                                            text = formattedUnit,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ext.successDark,
                                        )
                                    } else {
                                        Text(
                                            text = "₹${it.rate}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Primary CTA Button with Icon ("Continue Checkout with Discount")
            Button(
                onClick = { onApply(discValue) },
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = PosIcons.CircleCheck,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (discValue > 0) {
                            stringResource(DesignR.string.discount_continue_with, discValue, finalTotal)
                        } else {
                            stringResource(DesignR.string.discount_continue_checkout, finalTotal)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomerPickerSheet(
    customers: List<Customer>,
    customerStats: Map<String, CustomerCreditStats> = emptyMap(),
    blockedCustomerIds: Set<String>,
    forCredit: Boolean,
    selectedCustomer: Customer?,
    onSelect: (Customer?) -> Unit,
    onAddCustomer: (name: String, phone: String, role: String, ageGroup: String) -> Unit,
    onUpdateCustomer: (Customer) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.88f).dp
    var search by remember { mutableStateOf("") }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<Customer?>(null) }
    var prefillName by remember { mutableStateOf("") }
    var prefillPhone by remember { mutableStateOf("") }

    val filtered = remember(customers, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) customers else customers.filter {
            it.name.lowercase().contains(q) || it.phone.contains(q)
        }
    }
    val ext = MaterialTheme.extendedColors

    fun openAddCustomerSheet() {
        val q = search.trim()
        editingCustomer = null
        if (q.isNotEmpty()) {
            val digits = q.filter { it.isDigit() }
            if (digits.length >= 6 && digits.length == q.length) {
                prefillName = ""
                prefillPhone = digits.take(10)
            } else {
                prefillName = q
                prefillPhone = ""
            }
        } else {
            prefillName = ""
            prefillPhone = ""
        }
        showEditorSheet = true
    }

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.heightIn(max = maxHeight),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header: Clean Customer Selection Title + Subtitle + Standard 44dp Rounded Close Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(DesignR.string.customer_picker_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (selectedCustomer != null) {
                            stringResource(DesignR.string.customer_selected_now, selectedCustomer.name)
                        } else {
                            stringResource(DesignR.string.customer_picker_subtitle)
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                    PosSheetCloseButton(onClick = onDismiss)
                }
            }
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.sheet_help_customer_picker_title),
                description = stringResource(DesignR.string.sheet_help_customer_picker_desc),
                tip = stringResource(DesignR.string.sheet_help_customer_picker_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.CUSTOMER_PICKER),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_picker),
                onDismiss = { showSheetHelp = false },
            )

            // Quick Search + "+ New" button pinned above the customer list at exact 48.dp height
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PosSearchTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = stringResource(DesignR.string.customer_search_hint),
                    compactHeight = 48.dp,
                    modifier = Modifier
                        .weight(1f)
                        .spotlightTarget(PosSpotlightIds.SHEET_PICKER_SEARCH),
                )
                Surface(
                    onClick = { openAddCustomerSheet() },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.25.dp, ext.primaryBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .defaultMinSize(minWidth = 48.dp)
                        .spotlightTarget(PosSpotlightIds.SHEET_PICKER_NEW_BTN),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = stringResource(DesignR.string.customer_new_toggle),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .then(if (filtered.isNotEmpty()) Modifier.spotlightTarget(PosSpotlightIds.SHEET_PICKER_LIST) else Modifier)
                    .imePadding(),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {

                if (filtered.isNotEmpty()) {
                    item(key = "customer_saved_label") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PosIcons.UserRound,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.customer_saved_contacts),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.onSurfaceSecondary,
                            )
                        }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = filtered.size.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item(key = "customer_saved_empty") {
                        val isSearchEmpty = search.trim().isNotEmpty()
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(1.dp, ext.primaryBorder),
                                    modifier = Modifier.size(52.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isSearchEmpty) PosIcons.Search else PosIcons.UserRound,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(
                                        if (isSearchEmpty) DesignR.string.customer_search_empty_title
                                        else DesignR.string.customer_saved_empty_title,
                                    ),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = stringResource(
                                        if (isSearchEmpty) DesignR.string.customer_search_empty_subtitle
                                        else DesignR.string.customer_saved_empty_subtitle,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Surface(
                                    onClick = { openAddCustomerSheet() },
                                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(1.25.dp, ext.primaryBorder),
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .defaultMinSize(minHeight = 44.dp)
                                        .spotlightTarget(PosSpotlightIds.SHEET_PICKER_EMPTY_ADD_BTN),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = stringResource(DesignR.string.customer_add_sheet_title),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(filtered, key = { it.customerId }) { customer ->
                    val stats = customerStats[customer.customerId] ?: CustomerCreditStats()
                    val isCreditBlocked = stats.isCreditBlocked || blockedCustomerIds.contains(customer.customerId)
                    val isDisabledBlocked = forCredit && isCreditBlocked
                    val missingCreditMobile = forCredit && !ValidationRules.isValidIndianMobile(customer.phone)
                    val isSelected = selectedCustomer?.customerId == customer.customerId
                    val badgeText = listOf(customer.role, customer.ageGroup).filter { it.isNotBlank() }.joinToString(" • ")

                    val hasRoseTint = isDisabledBlocked || isCreditBlocked || stats.isOverdue
                    Surface(
                        onClick = {
                            if (missingCreditMobile) {
                                showPosToast(
                                    context,
                                    context.getString(DesignR.string.udhaar_mobile_required_toast, customer.name),
                                )
                                editingCustomer = customer
                                prefillName = customer.name
                                prefillPhone = customer.phone
                                showEditorSheet = true
                            } else {
                                onSelect(customer)
                                showPosToast(context, context.getString(DesignR.string.customer_selected_toast, customer.name))
                            }
                        },
                        enabled = !isDisabledBlocked,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = when {
                            isDisabledBlocked -> Color(0xFFF1F5F9)
                            isSelected -> Color(0xFFEEF2FF)
                            isCreditBlocked || stats.isOverdue -> Color(0xFFFFF1F2)
                            else -> Color.White
                        },
                        border = BorderStroke(
                            if (hasRoseTint || isSelected) 1.5.dp else 1.dp,
                            when {
                                hasRoseTint -> Color(0xFFFDA4AF)
                                isSelected -> Color(0xFF818CF8)
                                else -> Color(0xFFE2E8F0)
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (isDisabledBlocked) 0.75f else 1f),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .defaultMinSize(minHeight = 60.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .align(Alignment.CenterVertically),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = customer.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold,
                                            textDecoration = if (isDisabledBlocked) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                        color = if (isDisabledBlocked) Color(0xFF64748B) else Color(0xFF0F172A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (badgeText.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFF1F5F9),
                                            border = BorderStroke(0.5.dp, Color(0xFFE2E8F0)),
                                        ) {
                                            Text(
                                                text = badgeText,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = Color(0xFF475569),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = customer.phone.ifBlank { "—" },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium,
                                    ),
                                    color = Color(0xFF64748B),
                                )
                                if (missingCreditMobile) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = ext.warningContainer,
                                        border = BorderStroke(1.dp, ext.warningBorder),
                                        modifier = Modifier.padding(top = 2.dp),
                                    ) {
                                        Text(
                                            text = stringResource(DesignR.string.customer_mobile_missing_badge),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold,
                                            ),
                                            color = ext.warningDark,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                if (isCreditBlocked) {
                                    if (stats.maxReminders > 0) {
                                        Text(
                                            text = stringResource(
                                                DesignR.string.customer_reminders_sent,
                                                stats.maxReminders,
                                                Bill.MAX_REMINDERS,
                                            ),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                                            ),
                                            color = Color(0xFFBE123C),
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFFE4E6),
                                        border = BorderStroke(1.dp, Color(0xFFFDA4AF)),
                                        modifier = Modifier.padding(top = 3.dp),
                                    ) {
                                        Text(
                                            text = stringResource(DesignR.string.customer_temporarily_blocked_msg),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold,
                                                lineHeight = 16.sp,
                                            ),
                                            color = Color(0xFFBE123C),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        )
                                    }
                                } else if (stats.isOverdue || stats.maxReminders > 0) {
                                    Text(
                                        text = stringResource(
                                            DesignR.string.customer_reminders_sent,
                                            stats.maxReminders,
                                            Bill.MAX_REMINDERS,
                                        ),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                                        ),
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(top = 2.dp),
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.fillMaxHeight(),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                if (stats.totalUdhaar > 0) {
                                    val showAlertStyle = stats.isOverdue || isCreditBlocked
                                    val duePrefix = if (showAlertStyle) "🔔 " else ""
                                    Text(
                                        text = duePrefix + stringResource(DesignR.string.customer_due_amt, stats.totalUdhaar),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold,
                                        ),
                                        color = if (showAlertStyle) Color(0xFFBE123C) else Color(0xFFB45309),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                } else {
                                    Text(
                                        text = stringResource(DesignR.string.customer_no_dues),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                                        ),
                                        color = Color(0xFF047857),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val statusText = when {
                                        isDisabledBlocked || isCreditBlocked -> stringResource(DesignR.string.customer_blocked_short)
                                        isSelected -> stringResource(DesignR.string.customer_picked_label)
                                        stats.isOverdue -> stringResource(DesignR.string.customer_overdue_tag)
                                        else -> stringResource(DesignR.string.customer_pick_arrow)
                                    }
                                    val statusColor = when {
                                        isDisabledBlocked || isCreditBlocked -> Color(0xFFBE123C)
                                        isSelected -> Color(0xFF4338CA)
                                        stats.isOverdue -> Color(0xFFE11D48)
                                        else -> Color(0xFF64748B)
                                    }
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                                        ),
                                        color = statusColor,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                    Surface(
                                        onClick = {
                                            editingCustomer = customer
                                            prefillName = customer.name
                                            prefillPhone = customer.phone
                                            showEditorSheet = true
                                        },
                                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, ext.primaryBorder),
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = PosIcons.Pencil,
                                                contentDescription = stringResource(DesignR.string.customer_edit_desc),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedCustomer != null) {
                    item(key = "customer_clear_btn") {
                        Surface(
                            onClick = { onSelect(null) },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, ext.errorBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(DesignR.string.clear_customer),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = ext.errorDark,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dedicated Add / Edit Customer Sheet stacked cleanly on top of CustomerPickerSheet without closing it
    if (showEditorSheet) {
        CustomerEditorSheet(
            existingCustomer = editingCustomer,
            initialName = if (editingCustomer != null) editingCustomer!!.name else prefillName,
            initialPhone = if (editingCustomer != null) editingCustomer!!.phone else prefillPhone,
            forCredit = forCredit,
            onSaveNew = { name, phone, role, age ->
                showEditorSheet = false
                onAddCustomer(name, phone, role, age)
                showPosToast(context, context.getString(DesignR.string.customer_added_toast, name))
            },
            onSaveEdit = { updated ->
                showEditorSheet = false
                onUpdateCustomer(updated)
                if (forCredit && ValidationRules.isValidIndianMobile(updated.phone)) {
                    onSelect(updated)
                }
                showPosToast(context, context.getString(DesignR.string.customer_updated_toast, updated.name))
            },
            onDismiss = { showEditorSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitPaymentSheet(
    netTotal: Int,
    discount: Int = 0,
    initialDraft: SplitPaymentDraft,
    selectedCustomer: Customer?,
    onPickCustomer: () -> Unit = {},
    onSave: (SplitPaymentDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    var paidNowMode by remember { mutableStateOf(initialDraft.paidNowMode) }
    var paidNowInput by remember(netTotal) {
        val def = if (initialDraft.paidNowAmount > 0) initialDraft.paidNowAmount else ((netTotal / 2) / 10) * 10
        mutableStateOf(def.coerceIn(0, netTotal).toString())
    }
    var remainingMode by remember { mutableStateOf(initialDraft.remainingMode) }
    var dueDays by remember { mutableIntStateOf(if (initialDraft.dueDays in listOf(1, 3, 7, 15)) initialDraft.dueDays else 7) }

    val paidNowAmt = (paidNowInput.toIntOrNull() ?: 0).coerceIn(0, netTotal)
    val remainingAmt = (netTotal - paidNowAmt).coerceAtLeast(0)
    val hasValidCreditMobile = selectedCustomer != null && ValidationRules.isValidIndianMobile(selectedCustomer.phone)
    val needsCustomer = remainingMode == PaymentMode.CREDIT && remainingAmt > 0 && !hasValidCreditMobile

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header: Title + Final Net subtitle + Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(DesignR.string.split_sheet_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val netLabel = stringResource(DesignR.string.split_final_net_label)
                    val discTag = if (discount > 0) stringResource(DesignR.string.bill_discount_pill, discount) else ""
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = ext.onSurfaceMuted, fontWeight = FontWeight.Normal)) {
                                append("$netLabel: ")
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                append("₹$netTotal")
                            }
                            if (discount > 0) {
                                withStyle(SpanStyle(color = ext.successDark, fontWeight = FontWeight.Bold)) {
                                    append(" ($discTag)")
                                }
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                    Surface(
                        onClick = onDismiss,
                        color = Color.Transparent,
                        modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                text = stringResource(DesignR.string.close_short),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_bs_step5_title),
                description = stringResource(DesignR.string.tutorial_bs_step5_desc),
                tip = stringResource(DesignR.string.tutorial_bs_step5_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.SPLIT_PAYMENT),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_split),
                onDismiss = { showSheetHelp = false },
            )

            // Card 1: 1. Paid Now (Emerald tint + inline segmented Cash/UPI toggle + white ₹ input)
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = Color(0xFFECFDF5).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_SPLIT_PAID),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.split_paid_now_step),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFF064E3B),
                        )
                        // Segmented Cash / UPI pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                        ) {
                            Row(modifier = Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                listOf(PaymentMode.CASH, PaymentMode.UPI).forEach { mode ->
                                    val active = paidNowMode == mode
                                    val activeBg = if (mode == PaymentMode.CASH) Color(0xFF059669) else Color(0xFF4F46E5)
                                    Surface(
                                        onClick = { paidNowMode = mode },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) activeBg else Color.Transparent,
                                        modifier = Modifier.height(40.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = stringResource(if (mode == PaymentMode.CASH) DesignR.string.pay_cash else DesignR.string.pay_upi),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                                                ),
                                                color = if (active) Color.White else Color(0xFF475569),
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFF6EE7B7)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "₹",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF94A3B8),
                            )
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (paidNowInput.isEmpty()) {
                                    Text(
                                        text = "0",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                        color = Color(0xFF0F172A),
                                    )
                                }
                                BasicTextField(
                                    value = paidNowInput,
                                    onValueChange = { raw ->
                                        val cleaned = raw.filter { it.isDigit() }
                                        val clamped = cleaned.toIntOrNull()?.coerceAtMost(netTotal)
                                        paidNowInput = if (cleaned.isEmpty()) "" else (clamped ?: 0).toString()
                                    },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF0F172A),
                                    ),
                                    cursorBrush = SolidColor(Color(0xFF059669)),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }

            // Card 2: Contextual second leg ("2. Remaining:" for Credit/Udhaar, "2. Paid via UPI:" for UPI)
            val isSecondCredit = remainingMode == PaymentMode.CREDIT
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = if (isSecondCredit) Color(0xFFF8FAFC) else Color(0xFFEEF2FF).copy(alpha = 0.6f),
                border = BorderStroke(1.dp, if (isSecondCredit) Color(0xFFE2E8F0) else Color(0xFFC7D2FE)),
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_SPLIT_REMAINING),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val secondLegLabel = stringResource(
                            if (isSecondCredit) DesignR.string.split_remaining_step else DesignR.string.split_paid_upi_step,
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = if (isSecondCredit) Color(0xFF334155) else Color(0xFF312E81),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ) {
                                    append("$secondLegLabel ")
                                }
                                withStyle(
                                    SpanStyle(
                                        color = if (isSecondCredit) Color(0xFFBE123C) else Color(0xFF4338CA),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                    ),
                                ) {
                                    append("₹$remainingAmt")
                                }
                            },
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                        // Segmented UPI / Credit pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, if (isSecondCredit) Color(0xFFE2E8F0) else Color(0xFFC7D2FE)),
                        ) {
                            Row(modifier = Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                listOf(PaymentMode.UPI, PaymentMode.CREDIT).forEach { mode ->
                                    val active = remainingMode == mode
                                    val activeBg = if (mode == PaymentMode.UPI) Color(0xFF4F46E5) else Color(0xFFE11D48)
                                    Surface(
                                        onClick = { remainingMode = mode },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) activeBg else Color.Transparent,
                                        modifier = Modifier.height(40.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = stringResource(if (mode == PaymentMode.UPI) DesignR.string.pay_upi else DesignR.string.pay_credit),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                                                ),
                                                color = if (active) Color.White else Color(0xFF475569),
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (remainingMode == PaymentMode.CREDIT && remainingAmt > 0) {
                        // Customer Picker Inline Row
                        Surface(
                            onClick = onPickCustomer,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (selectedCustomer != null) {
                                        "👤 ${selectedCustomer.name}"
                                    } else {
                                        stringResource(DesignR.string.split_customer_required)
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = if (selectedCustomer != null) Color(0xFF1E293B) else Color(0xFFE11D48),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                )
                                Text(
                                    text = stringResource(
                                        if (selectedCustomer != null) DesignR.string.split_change_customer else DesignR.string.split_select_customer,
                                    ),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline,
                                    ),
                                    color = Color(0xFF4F46E5),
                                )
                            }
                        }

                        // 4-Column Due Days Grid (Tomorrow, 3 days, 7 days, 15 days)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(1, 3, 7, 15).forEach { days ->
                                val active = dueDays == days
                                Surface(
                                    onClick = { dueDays = days },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) Color(0xFFE11D48) else Color.White,
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(
                                            text = if (days == 1) {
                                                stringResource(DesignR.string.split_due_tomorrow)
                                            } else {
                                                stringResource(DesignR.string.split_due_days, days)
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold,
                                            ),
                                            color = if (active) Color.White else Color(0xFF475569),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Primary CTA Button (50dp height)
            val m1Label = stringResource(if (paidNowMode == PaymentMode.CASH) DesignR.string.pay_cash else DesignR.string.pay_upi)
            val m2Label = stringResource(if (remainingMode == PaymentMode.CREDIT) DesignR.string.pay_credit else DesignR.string.pay_upi)
            if (needsCustomer) {
                Surface(
                    onClick = onPickCustomer,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = Color(0xFFFFE4E6),
                    border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = stringResource(
                                if (selectedCustomer != null && !hasValidCreditMobile) {
                                    DesignR.string.split_customer_mobile_required
                                } else {
                                    DesignR.string.split_pick_customer_first
                                },
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFFBE123C),
                        )
                    }
                }
            } else {
                Button(
                    onClick = {
                        onSave(
                            SplitPaymentDraft(
                                paidNowMode = paidNowMode,
                                paidNowAmount = paidNowAmt,
                                remainingMode = remainingMode,
                                dueDays = dueDays,
                            ),
                        )
                    },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = PosIcons.CircleCheck,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(
                                DesignR.string.split_save_bill_summary,
                                m1Label,
                                paidNowAmt,
                                m2Label,
                                remainingAmt,
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold,
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GlobalVoiceSheet(
    activeRoute: AppRoute,
    catalog: List<com.dailyplazaa.pos.core.domain.model.CatalogItem> = emptyList(),
    externalToggleSignal: Int = 0,
    onListeningChange: (Boolean) -> Unit = {},
    onRunCommand: (String) -> Unit,
    onRequestMicPermission: () -> Unit,
    hasMicPermission: Boolean,
    onDismiss: () -> Unit,
    onPreviewBillingItems: (String) -> List<CartItem> = { emptyList() },
    onConfirmBillingItems: (List<CartItem>) -> Unit = {},
    onCheckVoiceCapability: suspend () -> VoiceParserCapability = { VoiceParserCapability.QUICK_SMART },
    onDownloadVoiceAiModel: suspend () -> VoiceParserCapability = { VoiceParserCapability.QUICK_SMART },
    onParseBillingItemsSmart: suspend (String, VoiceParserEngine) -> Pair<List<CartItem>, VoiceParserEngine> = { raw, _ ->
        onPreviewBillingItems(raw) to VoiceParserEngine.LOCAL
    },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var listening by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("") }
    var voiceError by remember { mutableStateOf<String?>(null) }
    var commandText by remember { mutableStateOf("") }
    var ttsEnabled by remember { mutableStateOf(true) }
    var ttsReady by remember { mutableStateOf(false) }
    val unavailableMsg = stringResource(DesignR.string.voice_unavailable)
    val offlineGuidanceMsg = stringResource(DesignR.string.voice_offline_guidance)
    val noMatchMsg = stringResource(DesignR.string.voice_no_match)

    // Real Android TextToSpeech for spoken confirmation of voice commands
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val activeLocale = context.resources.configuration.locales[0] ?: java.util.Locale.forLanguageTag("hi-IN")
                engine?.language = activeLocale
                ttsReady = true
            }
        }
        engine
    }

    fun speakFeedback(spokenText: String) {
        if (ttsEnabled && ttsReady && spokenText.isNotBlank()) {
            runCatching {
                tts?.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "dp_voice_confirm")
            }
        }
    }

    var commandExecuted by remember { mutableStateOf(false) }
    var previewItems by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var previewSplitAsTotal by remember { mutableStateOf(false) }
    var micRmsLevel by remember { mutableStateOf(0f) }
    var parserCapability by remember { mutableStateOf<VoiceParserCapability?>(null) }
    var activeParserEngine by remember { mutableStateOf(VoiceParserEngine.LOCAL) }
    var isParsingSmart by remember { mutableStateOf(false) }
    var showVoiceModeInfo by remember { mutableStateOf(false) }
    var showSheetHelp by remember { mutableStateOf(false) }
    var activeParseJob by remember { mutableStateOf<Job?>(null) }

    fun isDirectPaymentVoiceCmd(raw: String): Boolean {
        val low = raw.trim().lowercase()
        if (Regex("\\d").containsMatchIn(low)) return false
        if (low.split(Regex("\\s+")).size > 3) return false
        return low.contains("cash") || low.contains("नकद") || low.contains("nakad") ||
            low.contains("upi") || low.contains("यूपीआई") || low.contains("online") ||
            low.contains("credit") || low.contains("udhaar") || low.contains("उधार") ||
            low.contains("split") || low.contains("आधा")
    }

    fun buildBillingPreviewOrFallback(clean: String): List<CartItem> {
        val parsed = onPreviewBillingItems(clean)
        if (parsed.isNotEmpty()) return parsed
        return listOf(
            CartItem(
                lineId = java.util.UUID.randomUUID().toString(),
                itemId = null,
                name = clean.replaceFirstChar { it.uppercase() },
                variant = null,
                rate = 0,
                qty = 1,
                iconKey = "box",
            ),
        )
    }

    fun runSmartParseIntoPreview(clean: String, appendToExisting: Boolean = false) {
        activeParseJob?.cancel()
        val existingBase = if (appendToExisting) previewItems else emptyList()
        val fastLocal = buildBillingPreviewOrFallback(clean)
        previewItems = existingBase + fastLocal
        activeParserEngine = VoiceParserEngine.LOCAL
        previewSplitAsTotal = false

        if (parserCapability != VoiceParserCapability.AI_READY) {
            isParsingSmart = false
            return
        }

        isParsingSmart = true
        activeParseJob = scope.launch {
            val (parsed, usedEngine) = runCatching {
                onParseBillingItemsSmart(clean, VoiceParserEngine.SMART_AI)
            }.getOrElse {
                fastLocal to VoiceParserEngine.LOCAL
            }
            if (usedEngine == VoiceParserEngine.SMART_AI && parsed.isNotEmpty()) {
                previewItems = existingBase + parsed
                activeParserEngine = VoiceParserEngine.SMART_AI
            } else {
                previewItems = existingBase + fastLocal
                activeParserEngine = VoiceParserEngine.LOCAL
            }
            previewSplitAsTotal = false
            isParsingSmart = false
        }
    }

    fun updateLivePreviewFromTranscript(fullText: String, appendToExisting: Boolean = false) {
        val clean = fullText.trim()
        if (clean.isBlank()) return
        transcript = if (appendToExisting && transcript.isNotBlank()) "$transcript, $clean" else clean
        commandText = ""
        voiceError = null
        if (activeRoute == AppRoute.BILLING && !isDirectPaymentVoiceCmd(clean)) {
            runSmartParseIntoPreview(clean, appendToExisting = appendToExisting)
        }
    }

    fun executeWithFeedback(cmd: String, appendToExisting: Boolean = false) {
        val clean = cmd.trim()
        if (clean.isBlank() || commandExecuted) return
        listening = false
        micRmsLevel = 0f
        voiceError = null

        // On Billing screen, always add/append into editable Preview Card without closing the sheet
        if (activeRoute == AppRoute.BILLING && !isDirectPaymentVoiceCmd(clean)) {
            commandExecuted = true
            transcript = if (appendToExisting && transcript.isNotBlank()) "$transcript, $clean" else clean
            commandText = ""
            runSmartParseIntoPreview(clean, appendToExisting = appendToExisting)
            return
        }

        commandExecuted = true
        transcript = clean
        commandText = clean
        val spoken = context.getString(DesignR.string.voice_tts_done, clean)
        speakFeedback(spoken)
        onRunCommand(clean)
        scope.launch {
            delay(650L)
            onDismiss()
        }
    }

    fun buildSpeechIntent(): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            val currentLocale = context.resources.configuration.locales[0]
            val localeTag = if (currentLocale?.language == "hi") "hi-IN" else "en-IN"
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 4_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 3_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 5_000L)
            putExtra(RecognizerIntent.EXTRA_PROMPT, context.getString(DesignR.string.voice_listening))
        }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    // Track current utterance separately so multi-item additions append cleanly to previewItems
    var currentUtterance by remember { mutableStateOf("") }
    var appendOnNextResult by remember { mutableStateOf(false) }

    fun stopContinuousListening() {
        listening = false
        micRmsLevel = 0f
        runCatching { speechRecognizer?.stopListening() }
    }

    fun startVoiceListening(resetAll: Boolean = false) {
        if (!hasMicPermission) {
            onRequestMicPermission()
            return
        }
        commandExecuted = false
        voiceError = null
        micRmsLevel = 0f
        currentUtterance = ""
        if (resetAll) {
            activeParseJob?.cancel()
            isParsingSmart = false
            transcript = ""
            commandText = ""
            previewItems = emptyList()
            previewSplitAsTotal = false
            appendOnNextResult = false
        } else {
            appendOnNextResult = previewItems.isNotEmpty()
        }
        // Inline SpeechRecognizer ONLY — never pop up Google's default system microphone modal dialog
        if (speechRecognizer != null) {
            runCatching {
                speechRecognizer.cancel()
                speechRecognizer.startListening(buildSpeechIntent())
                listening = true
            }.onFailure {
                listening = false
                voiceError = null
            }
        } else {
            listening = false
            voiceError = null
        }
    }

    DisposableEffect(speechRecognizer, tts) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                listening = true
                voiceError = null
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                micRmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                listening = false
                micRmsLevel = 0f
            }
            override fun onError(error: Int) {
                listening = false
                micRmsLevel = 0f
                // If partial speech was heard, parse it straight into preview (never show an error)
                val heard = currentUtterance.trim()
                if (heard.isNotBlank()) {
                    voiceError = null
                    executeWithFeedback(heard, appendToExisting = appendOnNextResult)
                    return
                }
                // Not listening / silence / timeout / busy is NOT an error — simply pause cleanly
                when (error) {
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE,
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                    SpeechRecognizer.ERROR_SERVER,
                    -> {
                        if (previewItems.isEmpty() && transcript.isBlank()) {
                            voiceError = offlineGuidanceMsg
                        }
                    }
                    else -> {
                        voiceError = null
                    }
                }
            }
            override fun onResults(results: Bundle?) {
                listening = false
                micRmsLevel = 0f
                val finalChunk = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull { it.isNotBlank() }
                    .orEmpty()
                    .trim()
                val resolved = finalChunk.ifBlank { currentUtterance.trim() }
                if (resolved.isNotBlank()) {
                    executeWithFeedback(resolved, appendToExisting = appendOnNextResult)
                } else {
                    voiceError = null
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull { it.isNotBlank() }
                    ?.trim()
                if (!partial.isNullOrBlank()) {
                    currentUtterance = partial
                    voiceError = null
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            activeParseJob?.cancel()
            runCatching { speechRecognizer?.destroy() }
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
        }
    }

    LaunchedEffect(Unit) {
        val cap = runCatching { onCheckVoiceCapability() }.getOrDefault(VoiceParserCapability.QUICK_SMART)
        parserCapability = cap
        activeParserEngine = if (cap == VoiceParserCapability.AI_READY) {
            VoiceParserEngine.SMART_AI
        } else {
            VoiceParserEngine.LOCAL
        }
        val prefs = context.getSharedPreferences("dp_voice_prefs", Context.MODE_PRIVATE)
        val seenCount = prefs.getInt("voice_mode_info_seen_count", 0)
        if (seenCount < 2) {
            showVoiceModeInfo = true
            prefs.edit().putInt("voice_mode_info_seen_count", seenCount + 1).apply()
        }
    }

    LaunchedEffect(hasMicPermission) {
        if (hasMicPermission && !listening && transcript.isBlank()) {
            delay(120L)
            startVoiceListening(resetAll = true)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "voiceWave")
    val wave1 by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse),
        label = "wave1",
    )
    val wave2 by infiniteTransition.animateFloat(
        initialValue = 24f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(310), RepeatMode.Reverse),
        label = "wave2",
    )
    val wave3 by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 34f,
        animationSpec = infiniteRepeatable(tween(430), RepeatMode.Reverse),
        label = "wave3",
    )

    // Sync listening state out to MainActivity's root DraggableVoiceFab (outside bottom sheet)
    LaunchedEffect(listening) {
        onListeningChange(listening)
    }
    DisposableEffect(Unit) {
        onDispose { onListeningChange(false) }
    }
    LaunchedEffect(externalToggleSignal) {
        if (externalToggleSignal > 0) {
            if (listening) {
                stopContinuousListening()
                val heard = currentUtterance.trim()
                if (heard.isNotBlank()) {
                    updateLivePreviewFromTranscript(heard, appendToExisting = appendOnNextResult)
                }
            } else {
                // Keep existing previewItems in the sheet and APPEND the next spoken item(s)!
                startVoiceListening(resetAll = false)
            }
        }
    }

    val quickChips = remember(catalog) {
        val fromCatalog = catalog
            .filter { it.name.isNotBlank() }
            .take(5)
            .map { "1 ${it.name.trim()}" }
        if (fromCatalog.isNotEmpty()) fromCatalog else listOf("2 LED Bulb", "1 Tape", "1 Switch", "1 Wire Roll")
    }

    val variantOptions = remember(catalog, previewItems) {
        (catalog.mapNotNull { it.variant } + previewItems.mapNotNull { it.variant })
            .map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    val brandOptions = remember(catalog, previewItems) {
        (catalog.mapNotNull { it.brand } + previewItems.mapNotNull { it.brand })
            .map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    val categoryOptions = remember(catalog, previewItems) {
        (catalog.mapNotNull { it.category } + previewItems.mapNotNull { it.category })
            .map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    var expandedOptionalLineIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val ext = MaterialTheme.extendedColors
    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.88f).dp

    BackHandler(onBack = onDismiss)

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val sheetSpotlightRegistry = remember { SpotlightRegistry() }
    var activeSheetTourSteps by remember { mutableStateOf<List<SpotlightStep>?>(null) }

    // In-window overlay sheet (zIndex 50f) so MainActivity's root DraggableVoiceFab (Float.MAX_VALUE) stays OUTSIDE & ABOVE
    CompositionLocalProvider(
        LocalSpotlightRegistry provides sheetSpotlightRegistry,
        LocalSheetSpotlightLauncher provides { steps ->
            stopContinuousListening()
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            activeSheetTourSteps = steps
        },
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(50f)
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = DailyPlazaRadii.sheetTop, topEnd = DailyPlazaRadii.sheetTop),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Drag Handle Pill
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )

                // Prototype-Matched Clean Header: Brand Mic Circle + Title & Inline Status | 44dp (i) + 44dp Close ×
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary,
                                            ext.info,
                                        ),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = PosIcons.Mic,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(DesignR.string.voice_sheet_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (listening) MaterialTheme.colorScheme.error
                                            else ext.onSurfaceMuted,
                                        ),
                                )
                                Text(
                                    text = stringResource(
                                        if (listening) DesignR.string.voice_listening else DesignR.string.voice_paused,
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (listening) MaterialTheme.colorScheme.primary else ext.onSurfaceMuted,
                                )
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PosSheetHeaderIconButton(
                            icon = Icons.Outlined.Info,
                            contentDescription = stringResource(DesignR.string.voice_mode_info_desc),
                            onClick = { showVoiceModeInfo = !showVoiceModeInfo },
                            active = showVoiceModeInfo,
                            tinted = true,
                        )
                        PosSheetHelpButton(
                            expanded = showSheetHelp,
                            onToggle = {
                                val next = !showSheetHelp
                                if (next) stopContinuousListening()
                                showSheetHelp = next
                            },
                        )
                        PosSheetCloseButton(onClick = onDismiss)
                    }
                }
                PosSheetInlineHelpCard(
                    visible = showSheetHelp,
                    title = stringResource(DesignR.string.tutorial_bs_step2_title),
                    description = stringResource(DesignR.string.tutorial_bs_step2_desc),
                    tip = stringResource(DesignR.string.tutorial_bs_step2_tip),
                    spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.VOICE_AI),
                    tourCtaLabel = stringResource(DesignR.string.sheet_cta_voice_ai),
                    onBeforeStartTour = { stopContinuousListening() },
                    onDismiss = { showSheetHelp = false },
                )

                // Positive, zero-jargon Voice Mode Info Banner (with explicit user-consent AI download CTA)
                val resolvedCap = parserCapability
                if (showVoiceModeInfo && resolvedCap != null) {
                    val isAiReady = resolvedCap == VoiceParserCapability.AI_READY
                    val infoMsgRes = when (resolvedCap) {
                        VoiceParserCapability.AI_READY -> DesignR.string.voice_mode_ai_ready_msg
                        VoiceParserCapability.AI_DOWNLOADABLE -> DesignR.string.voice_mode_ai_downloadable_msg
                        VoiceParserCapability.AI_PREPARING -> DesignR.string.voice_mode_ai_preparing_msg
                        VoiceParserCapability.QUICK_SMART -> DesignR.string.voice_mode_quick_smart_msg
                    }
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = if (isAiReady) ext.successContainer else MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isAiReady) ext.successBorder else ext.primaryBorder,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = if (isAiReady) ext.successDark else MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(infoMsgRes),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = if (isAiReady) ext.successDark else MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                if (resolvedCap == VoiceParserCapability.AI_DOWNLOADABLE) {
                                    Surface(
                                        onClick = {
                                            parserCapability = VoiceParserCapability.AI_PREPARING
                                            scope.launch {
                                                val updated = runCatching { onDownloadVoiceAiModel() }
                                                    .getOrDefault(VoiceParserCapability.QUICK_SMART)
                                                parserCapability = updated
                                                if (updated == VoiceParserCapability.AI_READY) {
                                                    activeParserEngine = VoiceParserEngine.SMART_AI
                                                }
                                            }
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                    ) {
                                        Text(
                                            text = stringResource(DesignR.string.voice_mode_enable_ai_cta),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(DesignR.string.close_short),
                                tint = if (isAiReady) ext.successDark else MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { showVoiceModeInfo = false },
                            )
                        }
                    }
                }

                // Prototype-Matched State-Driven Top Area (External Floating FAB handles Speak <-> Pause!)
                when {
                    listening -> {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .spotlightTarget(PosSpotlightIds.SHEET_VOICE_AI_INPUT),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                val barColors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                    ext.info,
                                    ext.success,
                                    MaterialTheme.colorScheme.error,
                                )
                                val rmsBoost = 1f + (micRmsLevel * 0.65f)
                                val barHeights = listOf(wave1 * rmsBoost, wave2 * rmsBoost, wave3 * rmsBoost, wave2 * rmsBoost, wave1 * rmsBoost).map { it.coerceIn(8f, 36f) }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.height(36.dp),
                                ) {
                                    barHeights.forEachIndexed { idx, barHeight ->
                                        Box(
                                            modifier = Modifier
                                                .width(6.dp)
                                                .height(barHeight.dp)
                                                .clip(CircleShape)
                                                .background(barColors[idx % barColors.size]),
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.primaryBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    val liveDisplay = currentUtterance.ifBlank { transcript }
                                    Text(
                                        text = if (liveDisplay.isNotBlank()) {
                                            "\"$liveDisplay\""
                                        } else {
                                            stringResource(DesignR.string.voice_transcript_placeholder)
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 16.sp,
                                            fontWeight = if (liveDisplay.isNotBlank()) FontWeight.ExtraBold else FontWeight.Medium,
                                        ),
                                        color = if (liveDisplay.isBlank()) ext.onSurfaceMuted else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    )
                                }
                            }
                        }
                    }
                    previewItems.isNotEmpty() && transcript.isNotBlank() -> {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, ext.primaryBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .spotlightTarget(PosSpotlightIds.SHEET_VOICE_AI_INPUT),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = PosIcons.Mic,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "\"$transcript\"",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    else -> {
                        if (voiceError != null && transcript.isBlank()) {
                            Surface(
                                shape = RoundedCornerShape(DailyPlazaRadii.lg),
                                color = ext.warningContainer,
                                border = BorderStroke(1.dp, ext.warningBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = voiceError!!,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.warningDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .spotlightTarget(PosSpotlightIds.SHEET_VOICE_AI_INPUT),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PosOutlinedTextField(
                                value = commandText,
                                onValueChange = { commandText = it },
                                label = stringResource(DesignR.string.voice_type_to_test_hint),
                                compactHeight = 48.dp,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = {
                                    if (commandText.isNotBlank()) {
                                        commandExecuted = false
                                        executeWithFeedback(commandText)
                                    }
                                },
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text(stringResource(DesignR.string.voice_parse_btn))
                            }
                        }
                    }
                }

                // Editable Verify Before Adding Card (Prototype-Matched)
                if (previewItems.isNotEmpty()) {
                    val previewTotal = previewItems.sumOf { it.rate * it.qty }
                    val canConfirm = previewItems.all { it.name.trim().isNotEmpty() && it.rate > 0 && it.qty > 0 }
                    val totalUnits = previewItems.sumOf { it.qty }
                    val distinctRates = previewItems.map { it.rate }.distinct()
                    val uniformRate = if (distinctRates.size == 1) distinctRates.first() else 0
                    val canToggleTotalSplit = totalUnits >= 2 && uniformRate > 0 && (
                        (!previewSplitAsTotal && uniformRate % totalUnits == 0) || previewSplitAsTotal
                    )
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, ext.primaryBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = stringResource(DesignR.string.voice_preview_title),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (isParsingSmart) {
                                        Text(
                                            text = stringResource(DesignR.string.voice_parsing_wait),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = ext.successContainer,
                                    border = BorderStroke(1.dp, ext.successBorder),
                                ) {
                                    Text(
                                        text = stringResource(DesignR.string.voice_total_pill, previewTotal),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ext.successDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            if (canToggleTotalSplit) {
                                val toggledRate = if (previewSplitAsTotal) uniformRate * totalUnits else uniformRate / totalUnits
                                val toggledTotal = toggledRate * totalUnits
                                Surface(
                                    onClick = {
                                        previewItems = previewItems.map { it.copy(rate = toggledRate) }
                                        previewSplitAsTotal = !previewSplitAsTotal
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(1.dp, ext.primaryBorder),
                                ) {
                                    Text(
                                        text = if (!previewSplitAsTotal) {
                                            stringResource(DesignR.string.voice_preview_split_total, uniformRate, toggledRate)
                                        } else {
                                            stringResource(DesignR.string.voice_preview_make_per_unit, toggledRate, toggledTotal)
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }

                            previewItems.forEachIndexed { idx, item ->
                                val isOptExpanded = expandedOptionalLineIds.contains(item.lineId)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (idx == 0) {
                                                Modifier.spotlightTarget(PosSpotlightIds.SHEET_VOICE_AI_PREVIEW)
                                            } else {
                                                Modifier
                                            },
                                        ),
                                ) {
                                    VerifyItemEditorCard(
                                        item = item,
                                        sourceEngine = activeParserEngine,
                                        variantOptions = variantOptions,
                                        brandOptions = brandOptions,
                                        categoryOptions = categoryOptions,
                                        showOptional = isOptExpanded,
                                        onToggleOptional = {
                                            expandedOptionalLineIds = if (isOptExpanded) {
                                                expandedOptionalLineIds - item.lineId
                                            } else {
                                                expandedOptionalLineIds + item.lineId
                                            }
                                        },
                                        totalLabelRes = DesignR.string.item_total_label,
                                        onItemChange = { updated ->
                                            previewItems = previewItems.mapIndexed { i, it ->
                                                if (i == idx) updated else it
                                            }
                                        },
                                        onDelete = {
                                            previewItems = previewItems.filterIndexed { i, _ -> i != idx }
                                            if (previewItems.isEmpty()) commandExecuted = false
                                        },
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Button(
                                        onClick = {
                                            val confirmed = previewItems
                                            onConfirmBillingItems(confirmed)
                                            previewItems = emptyList()
                                            previewSplitAsTotal = false
                                            transcript = ""
                                            commandText = ""
                                            commandExecuted = false
                                            startVoiceListening(resetAll = true)
                                        },
                                        enabled = canConfirm,
                                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = Color.White,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 46.dp),
                                    ) {
                                        Icon(
                                            imageVector = PosIcons.Mic,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = stringResource(DesignR.string.voice_preview_add_next),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            stopContinuousListening()
                                            val confirmed = previewItems
                                            val summary = confirmed.joinToString(", ") { "${it.name.trim()} ×${it.qty}" }
                                            onConfirmBillingItems(confirmed)
                                            speakFeedback(context.getString(DesignR.string.voice_tts_done, summary))
                                            onDismiss()
                                        },
                                        enabled = canConfirm,
                                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ext.success,
                                            contentColor = Color.White,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 46.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = stringResource(DesignR.string.voice_preview_add_final, previewTotal),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        previewItems = emptyList()
                                        previewSplitAsTotal = false
                                        transcript = ""
                                        commandText = ""
                                        commandExecuted = false
                                        startVoiceListening(resetAll = true)
                                    },
                                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                    color = ext.infoContainer,
                                    border = BorderStroke(1.25.dp, ext.info.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 44.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = PosIcons.RotateCcw,
                                            contentDescription = null,
                                            tint = ext.info,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(DesignR.string.voice_preview_retry),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = ext.info,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Commands / Quick Examples (always accessible at bottom, prototype-matched)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = stringResource(DesignR.string.voice_quick_commands),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start),
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .spotlightTarget(PosSpotlightIds.SHEET_VOICE_AI_CHIPS),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    quickChips.forEach { chip ->
                        Surface(
                            onClick = {
                                commandExecuted = false
                                executeWithFeedback(chip, appendToExisting = previewItems.isNotEmpty())
                            },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(text = chip, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
        activeSheetTourSteps?.let { steps ->
            PosSpotlightOverlay(
                steps = steps,
                registry = sheetSpotlightRegistry,
                onComplete = { activeSheetTourSteps = null },
                onDismiss = { activeSheetTourSteps = null },
                modifier = Modifier.zIndex(900f),
            )
        }
    }
    }
}

@Composable
private fun VerifyItemEditorCard(
    item: CartItem,
    sourceEngine: VoiceParserEngine,
    variantOptions: List<String>,
    brandOptions: List<String>,
    categoryOptions: List<String>,
    showOptional: Boolean,
    onToggleOptional: () -> Unit,
    totalLabelRes: Int,
    onItemChange: (CartItem) -> Unit,
    onDelete: () -> Unit,
    enableSpotlightTargets: Boolean = false,
) {
    val ext = MaterialTheme.extendedColors
    val isSmartBadge = sourceEngine == VoiceParserEngine.SMART_AI
    val optionalFilledCount = listOfNotNull(
        item.variant?.takeIf { it.isNotBlank() },
        item.mrp?.takeIf { it > 0 }?.toString(),
        item.brand?.takeIf { it.isNotBlank() },
        item.category?.takeIf { it.isNotBlank() },
    ).size
    val lineSub = item.rate * item.qty

    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Strip: Quick Local / Smart AI chip (Top-Left) & 44dp Lucide Trash2 (Top-Right) TOP-ALIGNED on same line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSmartBadge) ext.successContainer else MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isSmartBadge) ext.successBorder else ext.primaryBorder,
                    ),
                ) {
                    Text(
                        text = stringResource(
                            if (isSmartBadge) DesignR.string.voice_engine_smart_ai else DesignR.string.voice_engine_local,
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSmartBadge) ext.successDark else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    onClick = onDelete,
                    shape = RoundedCornerShape(DailyPlazaRadii.lg),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, ext.errorBorder),
                    modifier = Modifier
                        .size(44.dp)
                        .then(if (enableSpotlightTargets) Modifier.spotlightTarget(PosSpotlightIds.SHEET_PARSED_DELETE) else Modifier),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = PosIcons.Trash2,
                            contentDescription = stringResource(DesignR.string.delete_item_desc),
                            tint = ext.errorDark,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (enableSpotlightTargets) Modifier.spotlightTarget(PosSpotlightIds.SHEET_PARSED_CORE) else Modifier),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
            // Row 1: Full-width Item Name *
            OutlinedTextField(
                value = item.name,
                onValueChange = { updatedName -> onItemChange(item.copy(name = updatedName)) },
                label = { Text(stringResource(DesignR.string.item_name_required_label)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                modifier = Modifier.fillMaxWidth(),
            )

            // Row 2: Bigger Sale Price (₹/pc) * + Signature PosQuantityStepper (same style everywhere)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                OutlinedTextField(
                    value = if (item.rate > 0) item.rate.toString() else "",
                    onValueChange = { rawRate ->
                        val digits = rawRate.filter { it.isDigit() }.take(5)
                        onItemChange(item.copy(rate = digits.toIntOrNull() ?: 0))
                    },
                    label = { Text(stringResource(DesignR.string.sale_price_per_pc_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier.weight(1f),
                )
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(DesignR.string.qty_required_label),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PosQuantityStepper(
                        qty = item.qty,
                        onDecrement = { if (item.qty > 1) onItemChange(item.copy(qty = item.qty - 1)) },
                        onIncrement = { if (item.qty < 99) onItemChange(item.copy(qty = item.qty + 1)) },
                        decrementEnabled = item.qty > 1,
                        incrementEnabled = item.qty < 99,
                    )
                }
            }

            }

            // Grouped Optional Details Card: Variant, MRP, Brand, Category
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (showOptional) ext.primaryBorder else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleOptional() }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.optional_details_label),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (optionalFilledCount > 0) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            ) {
                                Text(
                                    text = if (optionalFilledCount > 0) {
                                        "$optionalFilledCount"
                                    } else {
                                        stringResource(DesignR.string.optional_details_summary)
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (optionalFilledCount > 0) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = if (showOptional) "▲" else "▼",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    if (showOptional) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TypeAheadSelectField(
                                value = item.variant.orEmpty(),
                                onValueChange = { updatedVar ->
                                    onItemChange(item.copy(variant = updatedVar.ifBlank { null }))
                                },
                                options = variantOptions,
                                label = stringResource(DesignR.string.voice_preview_variant_label),
                                placeholder = stringResource(DesignR.string.variant_hint),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (enableSpotlightTargets) Modifier.spotlightTarget(PosSpotlightIds.SHEET_PARSED_OPT_VARIANT) else Modifier),
                            )
                            OutlinedTextField(
                                value = item.mrp?.takeIf { it > 0 }?.toString().orEmpty(),
                                onValueChange = { rawMrp ->
                                    val digits = rawMrp.filter { it.isDigit() }.take(5)
                                    val parsedMrp = digits.toIntOrNull()?.takeIf { it > 0 }
                                    onItemChange(item.copy(mrp = parsedMrp))
                                },
                                label = { Text(stringResource(DesignR.string.catalog_item_mrp)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (enableSpotlightTargets) Modifier.spotlightTarget(PosSpotlightIds.SHEET_PARSED_OPT_MRP) else Modifier),
                            )
                            TypeAheadSelectField(
                                value = item.brand.orEmpty(),
                                onValueChange = { updatedBrand ->
                                    onItemChange(item.copy(brand = updatedBrand.ifBlank { null }))
                                },
                                options = brandOptions,
                                label = stringResource(DesignR.string.brand_label),
                                placeholder = stringResource(DesignR.string.brand_hint),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (enableSpotlightTargets) Modifier.spotlightTarget(PosSpotlightIds.SHEET_PARSED_OPT_BRAND) else Modifier),
                            )
                            TypeAheadSelectField(
                                value = item.category.orEmpty(),
                                onValueChange = { updatedCat ->
                                    onItemChange(item.copy(category = updatedCat.ifBlank { null }))
                                },
                                options = categoryOptions,
                                label = stringResource(DesignR.string.category_label),
                                placeholder = stringResource(DesignR.string.category_hint),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (enableSpotlightTargets) Modifier.spotlightTarget(PosSpotlightIds.SHEET_PARSED_OPT_CATEGORY) else Modifier),
                            )
                        }
                    }
                }
            }

            // Final Emerald Total Row (slightly larger font for quick glanceability)
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.lg),
                color = ext.successContainer,
                border = BorderStroke(1.dp, ext.successBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (enableSpotlightTargets) Modifier.spotlightTarget(PosSpotlightIds.SHEET_PARSED_TOTAL) else Modifier),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(totalLabelRes),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = ext.successDark,
                    )
                    Text(
                        text = "${item.qty} × ₹${item.rate} = ₹$lineSub",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = ext.successDark,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParsedItemsPreviewSheet(
    items: List<CartItem>,
    catalog: List<com.dailyplazaa.pos.core.domain.model.CatalogItem> = emptyList(),
    isEditingExisting: Boolean = false,
    onDeleteExisting: (() -> Unit)? = null,
    onItemsChange: (List<CartItem>) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    var splitAsTotal by remember { mutableStateOf(false) }
    var showOptional by remember {
        mutableStateOf(
            items.any {
                !it.variant.isNullOrBlank() ||
                    ((it.mrp ?: 0) > 0) ||
                    !it.brand.isNullOrBlank() ||
                    !it.category.isNullOrBlank()
            },
        )
    }
    val previewTotal = items.sumOf { it.rate * it.qty }
    val canConfirm = items.isNotEmpty() && items.all { it.name.trim().isNotEmpty() && it.rate > 0 && it.qty > 0 }
    val totalUnits = items.sumOf { it.qty }
    val distinctRates = items.map { it.rate }.distinct()
    val uniformRate = if (distinctRates.size == 1) distinctRates.first() else 0
    val canToggleTotalSplit = totalUnits >= 2 && uniformRate > 0 && (
        (!splitAsTotal && uniformRate % totalUnits == 0) || splitAsTotal
    )

    val variantOptions = remember(catalog, items) {
        (catalog.mapNotNull { it.variant } + items.mapNotNull { it.variant })
            .map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    val brandOptions = remember(catalog, items) {
        (catalog.mapNotNull { it.brand } + items.mapNotNull { it.brand })
            .map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    val categoryOptions = remember(catalog, items) {
        (catalog.mapNotNull { it.category } + items.mapNotNull { it.category })
            .map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Clean Header: Title (+ Total pill only if 2+ items) | >= 44x44dp Close × (NO sub-heading/explanation)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(
                            if (isEditingExisting) DesignR.string.edit_bill_item_title
                            else DesignR.string.voice_preview_title,
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (items.size > 1) {
                        Surface(
                            shape = CircleShape,
                            color = ext.successContainer,
                            border = BorderStroke(1.dp, ext.successBorder),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.voice_total_pill, previewTotal),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.successDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosSheetHelpButton(
                        expanded = showSheetHelp,
                        onToggle = {
                            val next = !showSheetHelp
                            showSheetHelp = next
                            if (next) showOptional = true
                        },
                    )
                    PosSheetCloseButton(onClick = onDismiss)
                }
            }
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_bs_step3_title),
                description = stringResource(DesignR.string.tutorial_bs_step3_desc),
                tip = stringResource(DesignR.string.tutorial_bs_step3_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.PARSED_PREVIEW),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_parsed),
                onBeforeStartTour = { showOptional = true },
                onDismiss = { showSheetHelp = false },
            )

            if (canToggleTotalSplit) {
                val toggledRate = if (splitAsTotal) uniformRate * totalUnits else uniformRate / totalUnits
                val toggledTotal = toggledRate * totalUnits
                Surface(
                    onClick = {
                        onItemsChange(items.map { it.copy(rate = toggledRate) })
                        splitAsTotal = !splitAsTotal
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, ext.primaryBorder),
                ) {
                    Text(
                        text = if (!splitAsTotal) {
                            stringResource(DesignR.string.voice_preview_split_total, uniformRate, toggledRate)
                        } else {
                            stringResource(DesignR.string.voice_preview_make_per_unit, toggledRate, toggledTotal)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
            items.forEachIndexed { idx, item ->
                VerifyItemEditorCard(
                    item = item,
                    sourceEngine = VoiceParserEngine.LOCAL,
                    variantOptions = variantOptions,
                    brandOptions = brandOptions,
                    categoryOptions = categoryOptions,
                    showOptional = showOptional,
                    onToggleOptional = { showOptional = !showOptional },
                    totalLabelRes = DesignR.string.total_label,
                    onItemChange = { updated ->
                        onItemsChange(
                            items.mapIndexed { i, it -> if (i == idx) updated else it },
                        )
                    },
                    onDelete = {
                        if (isEditingExisting && onDeleteExisting != null) {
                            onDeleteExisting()
                        } else {
                            val next = items.filterIndexed { i, _ -> i != idx }
                            if (next.isEmpty()) onDismiss() else onItemsChange(next)
                        }
                    },
                    enableSpotlightTargets = idx == 0,
                )
            }
            }

            Button(
                onClick = onConfirm,
                enabled = canConfirm,
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .spotlightTarget(PosSpotlightIds.SHEET_PARSED_CONFIRM),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        if (isEditingExisting) DesignR.string.save_changes_total
                        else DesignR.string.voice_preview_confirm_add,
                        previewTotal,
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }
    }
}
