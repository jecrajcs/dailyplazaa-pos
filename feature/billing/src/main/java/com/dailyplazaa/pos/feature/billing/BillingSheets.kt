package com.dailyplazaa.pos.feature.billing

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscountSheet(
    cart: List<CartItem>,
    subtotal: Int,
    currentDiscount: Int,
    onApply: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var discountInput by remember(currentDiscount) { mutableStateOf(if (currentDiscount > 0) currentDiscount.toString() else "") }
    val discValue = (discountInput.toIntOrNull() ?: 0).coerceIn(0, subtotal)
    val finalTotal = PricingRules.netTotal(subtotal, discValue)
    val proRata = remember(cart, discValue) { PricingRules.computeProRataDiscount(cart, discValue) }
    val ext = MaterialTheme.extendedColors

    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(DesignR.string.discount_sheet_title),
                style = MaterialTheme.typography.titleLarge,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(0, 5, 10, 20, 50, 100).forEach { flat ->
                    Surface(
                        onClick = { discountInput = if (flat == 0) "" else flat.coerceAtMost(subtotal).toString() },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = if (discValue == flat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(
                                text = if (flat == 0) "₹0" else "-₹$flat",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (discValue == flat) Color.White else MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                listOf(5, 10).forEach { pct ->
                    val amt = (subtotal * pct) / 100
                    Surface(
                        onClick = { discountInput = amt.toString() },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(text = "$pct%", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Surface(
                    onClick = {
                        val round = PricingRules.roundOffDiscount(subtotal)
                        discountInput = round.toString()
                    },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = ext.warningContainer,
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = stringResource(DesignR.string.discount_round_off),
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.warningDark,
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = discountInput,
                    onValueChange = { raw -> discountInput = raw.filter { it.isDigit() } },
                    label = { Text(stringResource(DesignR.string.discount_amount_label)) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = finalTotal.toString(),
                    onValueChange = { raw ->
                        val f = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
                        discountInput = (subtotal - f.coerceIn(0, subtotal)).coerceAtLeast(0).toString()
                    },
                    label = { Text(stringResource(DesignR.string.final_total_label)) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier.weight(1f),
                )
            }

            if (proRata.isNotEmpty()) {
                Text(
                    text = stringResource(DesignR.string.discount_prorata_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    proRata.take(4).forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = line.itemName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "₹${line.originalTotal} - ₹${line.discountShare} = ₹${line.finalTotal}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.successDark,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onApply(discValue) },
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(DesignR.string.apply_discount),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomerPickerSheet(
    customers: List<Customer>,
    blockedCustomerIds: Set<String>,
    forCredit: Boolean,
    selectedCustomer: Customer?,
    onSelect: (Customer?) -> Unit,
    onAddCustomer: (name: String, phone: String, role: String, ageGroup: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.82f).dp
    var search by remember { mutableStateOf("") }
    var showAddForm by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf("Regular") }
    var newAge by remember { mutableStateOf("Adult") }
    var formError by remember { mutableStateOf<String?>(null) }

    val phoneRequiredError = stringResource(DesignR.string.customer_phone_required_udhaar)
    val filtered = remember(customers, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) customers else customers.filter {
            it.name.lowercase().contains(q) || it.phone.contains(q)
        }
    }
    val ext = MaterialTheme.extendedColors

    PosModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.heightIn(max = maxHeight),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(DesignR.string.customer_picker_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Surface(
                    onClick = { showAddForm = !showAddForm },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = stringResource(DesignR.string.add_new_customer),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            if (showAddForm) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text(stringResource(DesignR.string.customer_name_hint)) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = newPhone,
                            onValueChange = { newPhone = it.filter { c -> c.isDigit() }.take(10) },
                            label = { Text(stringResource(DesignR.string.customer_phone_hint)) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "Regular" to DesignR.string.customer_role_regular,
                                "Electrician" to DesignR.string.customer_role_electrician,
                                "Contractor" to DesignR.string.customer_role_contractor,
                            ).forEach { (role, labelRes) ->
                                FilterChip(
                                    selected = newRole == role,
                                    onClick = { newRole = role },
                                    label = { Text(stringResource(labelRes)) },
                                )
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "Adult" to DesignR.string.customer_age_adult,
                                "Senior" to DesignR.string.customer_age_senior,
                                "Youth" to DesignR.string.customer_age_youth,
                            ).forEach { (age, labelRes) ->
                                FilterChip(
                                    selected = newAge == age,
                                    onClick = { newAge = age },
                                    label = { Text(stringResource(labelRes)) },
                                )
                            }
                        }
                        formError?.let {
                            Text(text = it, color = ext.errorDark, style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = {
                                if (forCredit && !ValidationRules.isValidIndianMobile(newPhone)) {
                                    formError = phoneRequiredError
                                    return@Button
                                }
                                if (newName.isNotBlank()) {
                                    onAddCustomer(newName, newPhone, newRole, newAge)
                                }
                            },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Text(text = stringResource(DesignR.string.save))
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(stringResource(DesignR.string.customer_search_hint)) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(filtered, key = { it.customerId }) { customer ->
                    val isBlocked = blockedCustomerIds.contains(customer.customerId)
                    val isSelected = selectedCustomer?.customerId == customer.customerId
                    Surface(
                        onClick = { if (!isBlocked || !forCredit) onSelect(customer) },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = when {
                            isBlocked -> MaterialTheme.colorScheme.errorContainer
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isBlocked -> ext.errorBorderStrong
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonOutline,
                                contentDescription = null,
                                tint = if (isBlocked) ext.errorDark else MaterialTheme.colorScheme.primary,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = customer.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${customer.phone.ifBlank { "-" }} • ${customer.role}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isBlocked) {
                                Surface(
                                    shape = RoundedCornerShape(DailyPlazaRadii.md),
                                    color = MaterialTheme.colorScheme.error,
                                ) {
                                    Text(
                                        text = stringResource(DesignR.string.customer_blocked_badge, Bill.MAX_REMINDERS),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedCustomer != null) {
                OutlinedButton(
                    onClick = { onSelect(null) },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp),
                ) {
                    Text(text = stringResource(DesignR.string.clear_customer))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitPaymentSheet(
    netTotal: Int,
    initialDraft: SplitPaymentDraft,
    selectedCustomer: Customer?,
    onSave: (SplitPaymentDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    var paidNowMode by remember { mutableStateOf(initialDraft.paidNowMode) }
    var paidNowInput by remember { mutableStateOf(initialDraft.paidNowAmount.coerceIn(0, netTotal).toString()) }
    var remainingMode by remember { mutableStateOf(initialDraft.remainingMode) }
    var dueDays by remember { mutableIntStateOf(initialDraft.dueDays) }

    val paidNowAmt = (paidNowInput.toIntOrNull() ?: 0).coerceIn(0, netTotal)
    val remainingAmt = (netTotal - paidNowAmt).coerceAtLeast(0)

    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(DesignR.string.split_sheet_title),
                style = MaterialTheme.typography.titleLarge,
            )

            // Paid now card
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = ext.successContainer,
                border = BorderStroke(1.dp, ext.successBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(DesignR.string.split_paid_now),
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.successDark,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(PaymentMode.CASH, PaymentMode.UPI).forEach { mode ->
                            val active = paidNowMode == mode
                            Surface(
                                onClick = { paidNowMode = mode },
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                color = if (active) ext.success else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.successBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(if (mode == PaymentMode.CASH) DesignR.string.pay_cash else DesignR.string.pay_upi),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else ext.successDark,
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = paidNowInput,
                        onValueChange = { paidNowInput = it.filter { c -> c.isDigit() } },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Remaining card
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, ext.errorBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.split_remaining),
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.errorDark,
                        )
                        Text(
                            text = "₹$remainingAmt",
                            style = MaterialTheme.typography.titleLarge,
                            color = ext.errorDark,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(PaymentMode.UPI, PaymentMode.CREDIT).forEach { mode ->
                            val active = remainingMode == mode
                            Surface(
                                onClick = { remainingMode = mode },
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(if (mode == PaymentMode.UPI) DesignR.string.pay_upi else DesignR.string.pay_credit),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                    if (remainingMode == PaymentMode.CREDIT) {
                        if (selectedCustomer == null) {
                            Text(
                                text = stringResource(DesignR.string.split_customer_required),
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.errorDark,
                            )
                        }
                        Text(
                            text = stringResource(DesignR.string.split_due_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1, 3, 7, 15, 30).forEach { days ->
                                val active = dueDays == days
                                Surface(
                                    onClick = { dueDays = days },
                                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = stringResource(DesignR.string.split_due_days, days),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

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
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(DesignR.string.split_save_bill),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GlobalVoiceSheet(
    activeRoute: AppRoute,
    onRunCommand: (String) -> Unit,
    onRequestMicPermission: () -> Unit,
    hasMicPermission: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var listening by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("") }
    var voiceError by remember { mutableStateOf<String?>(null) }
    var commandText by remember { mutableStateOf("") }
    val unavailableMsg = stringResource(DesignR.string.voice_unavailable)

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { listening = true; voiceError = null }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }
            override fun onError(error: Int) { listening = false }
            override fun onResults(results: Bundle?) {
                listening = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (text.isNotBlank()) {
                    transcript = text
                    commandText = text
                    onRunCommand(text)
                    onDismiss()
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) transcript = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    val pulse by rememberInfiniteTransition(label = "micPulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "scale",
    )

    val contextLabel = when (activeRoute) {
        AppRoute.BILLING -> stringResource(DesignR.string.voice_context_billing)
        AppRoute.BILL_BOOK -> stringResource(DesignR.string.voice_context_billbook)
        AppRoute.SETTINGS -> stringResource(DesignR.string.voice_context_settings)
        AppRoute.SHOP_PROFILE -> stringResource(DesignR.string.voice_context_shop)
    }

    val quickChips = when (activeRoute) {
        AppRoute.BILLING -> listOf("2 LED Bulb", "1 Tape", "150", "Cash")
        AppRoute.BILL_BOOK -> listOf("Credit", "Cash", "UPI", "All")
        AppRoute.SETTINGS -> listOf("Privacy", "Permissions")
        AppRoute.SHOP_PROFILE -> listOf("Catalog", "Profit")
    }

    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = stringResource(DesignR.string.voice_context_pill, contextLabel),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .scale(if (listening) pulse else 1f)
                    .clip(CircleShape)
                    .background(if (listening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    .clickable {
                        if (!hasMicPermission) {
                            onRequestMicPermission()
                        } else if (speechRecognizer == null) {
                            voiceError = unavailableMsg
                        } else if (listening) {
                            runCatching { speechRecognizer.stopListening() }
                            listening = false
                        } else {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, java.util.Locale.getDefault().toLanguageTag())
                            }
                            runCatching {
                                speechRecognizer.startListening(intent)
                                listening = true
                            }.onFailure {
                                voiceError = unavailableMsg
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = stringResource(DesignR.string.speak),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }

            Text(
                text = voiceError ?: stringResource(
                    if (listening) DesignR.string.voice_listening else DesignR.string.voice_tap_to_speak,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = if (voiceError != null) MaterialTheme.extendedColors.errorDark else MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Live Transcript Box
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = transcript.ifBlank { stringResource(DesignR.string.voice_transcript_placeholder) },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (transcript.isBlank()) MaterialTheme.extendedColors.onSurfaceMuted else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = commandText,
                    onValueChange = { commandText = it },
                    placeholder = { Text(stringResource(DesignR.string.voice_manual_hint)) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        if (commandText.isNotBlank()) {
                            onRunCommand(commandText)
                            commandText = ""
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(DesignR.string.add))
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = stringResource(DesignR.string.voice_quick_commands),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start),
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickChips.forEach { chip ->
                    Surface(
                        onClick = {
                            onRunCommand(chip)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.surfaceVariant,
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
}
