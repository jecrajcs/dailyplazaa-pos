package com.dailyplazaa.pos.feature.customers

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosEmptyState
import com.dailyplazaa.pos.core.designsystem.components.PosFilterChip
import com.dailyplazaa.pos.core.designsystem.components.PosFilterChipTone
import com.dailyplazaa.pos.core.designsystem.components.PosDateFormat
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosSearchTextField
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosSheetActionIcon
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetInlineHelpCard
import com.dailyplazaa.pos.core.designsystem.components.PosSheetTourId
import com.dailyplazaa.pos.core.designsystem.components.buildSheetSpotlightSteps
import com.dailyplazaa.pos.core.designsystem.components.PosSheetQuietCloseButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHeaderIcon
import com.dailyplazaa.pos.core.designsystem.components.PosSheetScaffold
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.components.PosVerifiedBadge
import com.dailyplazaa.pos.core.designsystem.components.ProductThumbnail
import com.dailyplazaa.pos.core.designsystem.components.PosCustomerName
import com.dailyplazaa.pos.core.designsystem.components.WhatsAppVectorIcon
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.PaymentTransaction
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.ReminderChannel
import com.dailyplazaa.pos.core.domain.rules.ValidationRules
import com.dailyplazaa.pos.feature.billbook.SettleDueDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun CustomersKpiStrip(
    state: CustomersUiState,
    modifier: Modifier = Modifier,
) {
    val ext = MaterialTheme.extendedColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .spotlightTarget(PosSpotlightIds.CUSTOMERS_KPI_ROW),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CustomerKpiTile(
            label = stringResource(DesignR.string.customers_kpi_total),
            value = state.totalCustomers.toString(),
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            valueColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        val hasDue = state.totalPendingUdhaar > 0
        CustomerKpiTile(
            label = stringResource(DesignR.string.customers_kpi_due),
            value = "₹${state.totalPendingUdhaar}",
            containerColor = if (hasDue) ext.warningContainer else MaterialTheme.colorScheme.surface,
            borderColor = if (hasDue) ext.warningBorder else MaterialTheme.colorScheme.outlineVariant,
            labelColor = if (hasDue) ext.warningDark else MaterialTheme.colorScheme.onSurfaceVariant,
            valueColor = if (hasDue) ext.warningDark else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        CustomerKpiTile(
            label = stringResource(DesignR.string.customers_kpi_overdue),
            value = state.overdueCount.toString(),
            containerColor = if (state.overdueCount > 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface,
            borderColor = if (state.overdueCount > 0) ext.errorBorder else MaterialTheme.colorScheme.outlineVariant,
            labelColor = if (state.overdueCount > 0) ext.errorDark else MaterialTheme.colorScheme.onSurfaceVariant,
            valueColor = if (state.overdueCount > 0) ext.errorDark else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun CustomersTopHeader(
    state: CustomersUiState,
    onIntent: (CustomersIntent) -> Unit,
    onOpenTutorials: (() -> Unit)? = null,
    isReadOnly: Boolean = false,
    onReadOnlyBlocked: (String) -> Unit = {},
    observeBillPayments: (String) -> Flow<List<PaymentTransaction>> = { emptyFlow() },
    modifier: Modifier = Modifier,
) {
    val actionAddCustomer = stringResource(DesignR.string.read_only_action_add_customer)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .spotlightTarget(PosSpotlightIds.CUSTOMERS_SEARCH_ADD_ROW),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PosSearchTextField(
                value = state.searchQuery,
                onValueChange = { onIntent(CustomersIntent.SetSearch(it)) },
                label = stringResource(DesignR.string.customers_search_hint),
                compactHeight = 48.dp,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { if (isReadOnly) onReadOnlyBlocked(actionAddCustomer) else onIntent(CustomersIntent.OpenEditor(null)) },
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(48.dp)
                    .alpha(if (isReadOnly) 0.45f else 1f)
                    .spotlightTarget(PosSpotlightIds.CUSTOMERS_ADD_BTN),
            ) {
                Icon(
                    imageVector = PosIcons.UserPlus,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(16.dp),
                )
                Text(
                    text = stringResource(DesignR.string.customers_add_short),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .spotlightTarget(PosSpotlightIds.CUSTOMERS_FILTER_ROW),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PosFilterChip(
                        label = stringResource(DesignR.string.customers_filter_all, 0).substringBefore(" (").trim(),
                        active = state.filter == CustomerFilter.ALL,
                        tone = PosFilterChipTone.NEUTRAL,
                        onClick = { onIntent(CustomersIntent.SetFilter(CustomerFilter.ALL)) },
                    )
                    PosFilterChip(
                        label = stringResource(DesignR.string.customers_filter_due, 0).substringBefore(" (").trim(),
                        count = state.dueCount,
                        active = state.filter == CustomerFilter.DUE,
                        tone = PosFilterChipTone.WARNING,
                        onClick = { onIntent(CustomersIntent.SetFilter(CustomerFilter.DUE)) },
                    )
                    PosFilterChip(
                        label = stringResource(DesignR.string.customers_filter_overdue, 0).substringBefore(" (").trim(),
                        count = state.overdueCount,
                        active = state.filter == CustomerFilter.OVERDUE,
                        tone = PosFilterChipTone.ERROR,
                        onClick = { onIntent(CustomersIntent.SetFilter(CustomerFilter.OVERDUE)) },
                    )
                    PosFilterChip(
                        label = stringResource(DesignR.string.customers_filter_clear, 0).substringBefore(" (").trim(),
                        count = state.clearCount,
                        active = state.filter == CustomerFilter.CLEAR,
                        tone = PosFilterChipTone.SUCCESS,
                        onClick = { onIntent(CustomersIntent.SetFilter(CustomerFilter.CLEAR)) },
                    )
                }
            }
            if (onOpenTutorials != null) {
                Surface(
                    onClick = onOpenTutorials,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag(PosTestTags.CUSTOMERS_TUTORIAL_BTN),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = stringResource(DesignR.string.tutorial_menu_title),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomersScreen(
    state: CustomersUiState,
    onIntent: (CustomersIntent) -> Unit,
    onStartBillForCustomer: (Customer) -> Unit,
    modifier: Modifier = Modifier,
    onOpenTutorials: (() -> Unit)? = null,
    showTopHeader: Boolean = true,
    isReadOnly: Boolean = false,
    onReadOnlyBlocked: (String) -> Unit = {},
    observeBillPayments: (String) -> Flow<List<PaymentTransaction>> = { emptyFlow() },
) {
    val actionAddCustomer = stringResource(DesignR.string.read_only_action_add_customer)
    val actionEditCustomer = stringResource(DesignR.string.read_only_action_edit_customer)
    val actionVerifyCustomer = stringResource(DesignR.string.read_only_action_verify_customer)
    val actionSettleDue = stringResource(DesignR.string.read_only_action_settle_due)
    val actionNewBill = stringResource(DesignR.string.read_only_action_new_bill)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag(PosTestTags.CUSTOMERS_SCREEN),
    ) {
        if (showTopHeader) {
            // Top Header: Search + Add + Filter Chips
            CustomersTopHeader(
                state = state,
                onIntent = onIntent,
                onOpenTutorials = onOpenTutorials,
                isReadOnly = isReadOnly,
                onReadOnlyBlocked = onReadOnlyBlocked,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        if (state.filteredItems.isEmpty()) {
            if (state.totalCustomers > 0) {
                CustomersKpiStrip(
                    state = state,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp),
                )
            }
            CustomersEmptyState(
                query = state.searchQuery,
                isReadOnly = isReadOnly,
                hasFilteredOut = state.totalCustomers > 0 && (state.filter != CustomerFilter.ALL || state.searchQuery.isNotBlank()),
                onClearFilters = {
                    onIntent(CustomersIntent.SetFilter(CustomerFilter.ALL))
                    onIntent(CustomersIntent.SetSearch(""))
                },
                onAddCustomer = { if (isReadOnly) onReadOnlyBlocked(actionAddCustomer) else onIntent(CustomersIntent.OpenEditor(null)) },
                onOpenTutorials = onOpenTutorials,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "customers_kpi_strip") {
                    CustomersKpiStrip(state = state)
                }
                itemsIndexed(state.filteredItems, key = { _, it -> it.customer.customerId }) { index, entry ->
                    CustomerListCard(
                        entry = entry,
                        shopName = state.shopName,
                        isReadOnly = isReadOnly,
                        onOpenDetail = { onIntent(CustomersIntent.OpenDetail(entry.customer.customerId)) },
                        onRemind = { onIntent(CustomersIntent.OpenReminder(entry.customer.customerId)) },
                        onSettle = {
                            if (isReadOnly) onReadOnlyBlocked(actionSettleDue)
                            else entry.primaryDueBill?.let { primary ->
                                val ordered = entry.dueBills.sortedBy { it.createdAt }
                                onIntent(
                                    CustomersIntent.OpenSettle(
                                        SettleRequest(
                                            primaryBill = ordered.firstOrNull() ?: primary,
                                            orderedBills = ordered.ifEmpty { listOf(primary) },
                                            initialAmount = entry.totalUdhaar.coerceAtLeast(primary.udhaarAmt),
                                            isCustomerVerified = entry.customer.isVerified,
                                            fromBillDetail = false,
                                        ),
                                    ),
                                )
                            }
                        },
                        onNewBill = { if (isReadOnly) onReadOnlyBlocked(actionNewBill) else onStartBillForCustomer(entry.customer) },
                        onEdit = { if (isReadOnly) onReadOnlyBlocked(actionEditCustomer) else onIntent(CustomersIntent.OpenEditor(entry.customer)) },
                        modifier = if (index == 0) {
                            Modifier.spotlightTarget(PosSpotlightIds.CUSTOMERS_FIRST_CARD)
                        } else {
                            Modifier
                        },
                    )
                }
                if (state.filteredItems.size >= 50) {
                    item(key = "customers_end_footer") {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                        ) {
                            Text(
                                text = "— ${state.filteredItems.size} —",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    // Customer Detail & Ledger Sheet
    state.detailItem?.let { entry ->
        CustomerDetailSheet(
            entry = entry,
            shopName = state.shopName,
            isReadOnly = isReadOnly,
            onDismiss = { onIntent(CustomersIntent.OpenDetail(null)) },
            onRemind = { onIntent(CustomersIntent.OpenReminder(entry.customer.customerId)) },
            onVerifyOtp = { if (isReadOnly) onReadOnlyBlocked(actionVerifyCustomer) else onIntent(CustomersIntent.OpenOtpVerify(entry.customer.customerId)) },
            observeBillPayments = observeBillPayments,
            onSettleBill = { bill ->
                if (isReadOnly) {
                    onReadOnlyBlocked(actionSettleDue)
                } else {
                    val ordered = entry.dueBills.sortedBy { it.createdAt }
                    onIntent(
                        CustomersIntent.OpenSettle(
                            SettleRequest(
                                primaryBill = ordered.firstOrNull() ?: bill,
                                orderedBills = ordered.ifEmpty { listOf(bill) },
                                initialAmount = entry.totalUdhaar.coerceAtLeast(bill.udhaarAmt),
                                isCustomerVerified = entry.customer.isVerified,
                                fromBillDetail = true,
                            ),
                        ),
                    )
                }
            },
            onSettleFromBillDetail = { bill ->
                if (isReadOnly) {
                    onReadOnlyBlocked(actionSettleDue)
                } else {
                    val ordered = entry.dueBills.sortedBy { if (it.billId == bill.billId) 0L else it.createdAt }
                    onIntent(
                        CustomersIntent.OpenSettle(
                            SettleRequest(
                                primaryBill = bill,
                                orderedBills = ordered.ifEmpty { listOf(bill) },
                                initialAmount = bill.udhaarAmt,
                                isCustomerVerified = entry.customer.isVerified,
                                fromBillDetail = true,
                            ),
                        ),
                    )
                }
            },
            onNewBill = {
                if (isReadOnly) {
                    onReadOnlyBlocked(actionNewBill)
                } else {
                    onIntent(CustomersIntent.OpenDetail(null))
                    onStartBillForCustomer(entry.customer)
                }
            },
            onEdit = { if (isReadOnly) onReadOnlyBlocked(actionEditCustomer) else onIntent(CustomersIntent.OpenEditor(entry.customer)) },
            onSendSingleBillReminder = { bill, channel, msg ->
                onIntent(CustomersIntent.SendReminder(entry.customer, listOf(bill), channel, msg))
            },
            onSendCombinedReminder = { channel, msg ->
                onIntent(CustomersIntent.SendReminder(entry.customer, entry.dueBills, channel, msg))
            },
        )
    }

    // Consolidated / Single Reminder Sheet
    state.reminderItem?.let { entry ->
        CustomerReminderSheet(
            entry = entry,
            shopName = state.shopName,
            isReadOnly = isReadOnly,
            onDismiss = { onIntent(CustomersIntent.OpenReminder(null)) },
            onAddMobile = {
                if (isReadOnly) {
                    onReadOnlyBlocked(actionEditCustomer)
                } else {
                    onIntent(CustomersIntent.OpenReminder(null))
                    onIntent(CustomersIntent.OpenEditor(entry.customer, requireMobile = true))
                }
            },
            onSendReminder = { channel, message ->
                onIntent(CustomersIntent.SendReminder(entry.customer, entry.dueBills, channel, message))
            },
        )
    }

    // Mobile OTP Verification Sheet (OTP is NEVER displayed inside this app screen)
    state.otpItem?.let { entry ->
        CustomerOtpVerifySheet(
            customer = entry.customer,
            shopName = state.shopName,
            dispatchedChannel = state.otpDispatchedChannel,
            errorKey = state.otpErrorKey,
            onDismiss = { onIntent(CustomersIntent.OpenOtpVerify(null)) },
            onAddMobile = {
                onIntent(CustomersIntent.OpenOtpVerify(null))
                onIntent(CustomersIntent.OpenEditor(entry.customer, requireMobile = true))
            },
            onSendOtp = { channel, messageBuilder ->
                onIntent(CustomersIntent.SendVerificationOtp(entry.customer, channel, messageBuilder))
            },
            onVerifyOtp = { entered ->
                onIntent(CustomersIntent.VerifyOtp(entry.customer, entered))
            },
        )
    }

    // Reused Settle Due Dialog from :feature:billbook
    state.settleTarget?.let { req ->
        SettleDueDialog(
            bill = req.primaryBill,
            dueBills = req.orderedBills,
            initialAmount = req.initialAmount,
            isCustomerVerified = req.isCustomerVerified,
            showBackLeading = req.fromBillDetail,
            minUnblockPct = state.minUnblockPct,
            onConfirm = { mode, amount -> onIntent(CustomersIntent.ConfirmSettle(req.orderedBills, mode, amount)) },
            onDismiss = { onIntent(CustomersIntent.OpenSettle(null)) },
        )
    }

    // Reused Customer Editor Sheet
    if (state.showEditorSheet) {
        CustomerEditorSheet(
            existingCustomer = state.editorCustomer,
            initialName = if (state.editorCustomer == null) state.searchQuery else state.editorCustomer.name,
            initialPhone = state.editorCustomer?.phone.orEmpty(),
            forCredit = state.editorRequireMobile,
            onSaveNew = { n, p, r, a -> onIntent(CustomersIntent.AddCustomer(n, p, r, a)) },
            onSaveEdit = { updated -> onIntent(CustomersIntent.UpdateCustomer(updated)) },
            onDismiss = { onIntent(CustomersIntent.CloseEditor) },
        )
    }
}

@Composable
private fun CustomerKpiTile(
    label: String,
    value: String,
    containerColor: Color,
    borderColor: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CustomerListCard(
    entry: CustomerWithStats,
    shopName: String,
    isReadOnly: Boolean = false,
    onOpenDetail: () -> Unit,
    onRemind: () -> Unit,
    onSettle: () -> Unit,
    onNewBill: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = MaterialTheme.extendedColors
    val context = LocalContext.current
    val cust = entry.customer
    val hasMobile = ValidationRules.isValidIndianMobile(cust.phone)
    val initials = remember(cust.name) {
        cust.name.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "?" }
    }
    val isAlertCard = entry.isCreditBlocked || entry.overdueBills.isNotEmpty()
    val isWarnCard = !isAlertCard && entry.totalUdhaar > 0 && entry.maxReminders >= 7
    val cardBorder = when {
        isAlertCard -> ext.errorBorderStrong
        isWarnCard -> ext.warningBorder
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDetail),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = when {
                            entry.isCreditBlocked -> MaterialTheme.colorScheme.errorContainer
                            entry.totalUdhaar > 0 -> ext.warningContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        },
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = when {
                                    entry.isCreditBlocked -> ext.errorDark
                                    entry.totalUdhaar > 0 -> ext.warningDark
                                    else -> MaterialTheme.colorScheme.primary
                                },
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = cust.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (cust.isVerified) {
                                Icon(
                                    imageVector = PosIcons.BadgeCheck,
                                    contentDescription = stringResource(DesignR.string.customer_verified_badge),
                                    tint = ext.info,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (hasMobile) {
                                Text(
                                    text = cust.phone,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(DailyPlazaRadii.sm),
                                    color = ext.warningContainer,
                                    border = BorderStroke(1.dp, ext.warningBorder),
                                ) {
                                    Text(
                                        text = stringResource(DesignR.string.customers_no_mobile_tag),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = ext.warningDark,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                            Text(
                                text = if (entry.activeBills.size == 1) {
                                    stringResource(DesignR.string.customers_bill_singular)
                                } else {
                                    stringResource(DesignR.string.customers_bills_count, entry.activeBills.size)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PosIcons.Clock,
                                contentDescription = null,
                                tint = ext.onSurfaceMuted,
                                modifier = Modifier.size(11.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.customers_last_visit, formatLastVisitText(cust.lastVisitAt)),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = ext.onSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (entry.totalUdhaar > 0) {
                        Text(
                            text = "₹${entry.totalUdhaar}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = ext.errorDark,
                        )
                        val remBg = when {
                            entry.maxReminders >= Bill.MAX_REMINDERS -> MaterialTheme.colorScheme.errorContainer
                            entry.maxReminders >= 7 -> ext.warningContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val remTint = when {
                            entry.maxReminders >= Bill.MAX_REMINDERS -> ext.errorDark
                            entry.maxReminders >= 7 -> ext.warningDark
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (entry.isCreditBlocked) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.errorContainer,
                                ) {
                                    Text(
                                        text = stringResource(DesignR.string.customers_blocked_badge),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.errorDark,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = remBg,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = PosIcons.Bell,
                                        contentDescription = null,
                                        tint = remTint,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Text(
                                        text = "${entry.maxReminders}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = remTint,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.md),
                            color = ext.successContainer,
                            border = BorderStroke(1.dp, ext.successBorder),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.customers_no_due_badge),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.successDark,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val writeAlpha = if (isReadOnly) 0.45f else 1f
                if (entry.totalUdhaar > 0 && entry.primaryDueBill != null) {
                    Surface(
                        onClick = onSettle,
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .alpha(writeAlpha),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PosIcons.CircleCheck,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.customers_action_settle),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = onNewBill,
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .alpha(writeAlpha),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PosIcons.ReceiptIndianRupee,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.customers_action_new_bill),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (entry.totalUdhaar > 0) {
                    Surface(
                        onClick = onRemind,
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.warningDark.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PosIcons.Bell,
                                contentDescription = null,
                                tint = ext.warningDark,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.customers_action_remind),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.warningDark,
                                maxLines = 1,
                            )
                        }
                    }
                } else if (hasMobile) {
                    Surface(
                        onClick = {
                            val offerMsg = context.getString(
                                DesignR.string.customers_offer_message_wa,
                                cust.name,
                                shopName.ifBlank { "Daily Plazaa" },
                            )
                            val digits = cust.phone.filter { it.isDigit() }.takeLast(10)
                            val waIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://wa.me/91$digits?text=${Uri.encode(offerMsg)}"),
                            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                            val fallbackIntent = Intent(
                                Intent.ACTION_SENDTO,
                                Uri.parse("smsto:+91$digits"),
                            ).apply {
                                putExtra("sms_body", offerMsg)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(waIntent) }
                                .onFailure { runCatching { context.startActivity(fallbackIntent) } }
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.success.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = WhatsAppVectorIcon,
                                contentDescription = null,
                                tint = ext.success,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.customers_action_offer),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.successDark,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Surface(
                    onClick = onEdit,
                    shape = RoundedCornerShape(DailyPlazaRadii.lg),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(40.dp)
                        .alpha(writeAlpha),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = PosIcons.Pencil,
                            contentDescription = stringResource(DesignR.string.customers_action_edit_profile),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomersEmptyState(
    query: String,
    isReadOnly: Boolean = false,
    hasFilteredOut: Boolean = false,
    onClearFilters: () -> Unit = {},
    onAddCustomer: () -> Unit,
    onOpenTutorials: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        PosEmptyState(
            icon = if (query.isNotBlank()) PosIcons.Search else PosIcons.Users,
            title = stringResource(
                when {
                    query.isNotBlank() -> DesignR.string.customers_no_match_title
                    hasFilteredOut -> DesignR.string.customers_filter_empty_title
                    else -> DesignR.string.customers_empty_title
                },
            ),
            subtitle = when {
                query.isNotBlank() -> stringResource(DesignR.string.customers_no_match_subtitle, query)
                hasFilteredOut -> stringResource(DesignR.string.customers_filter_empty_subtitle)
                else -> stringResource(DesignR.string.customers_empty_subtitle)
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            if (hasFilteredOut) {
                OutlinedButton(
                    onClick = onClearFilters,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .defaultMinSize(minHeight = 42.dp),
                ) {
                    Icon(
                        imageVector = PosIcons.X,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(DesignR.string.clear_filter_cta),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            } else {
                Button(
                    onClick = onAddCustomer,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .defaultMinSize(minHeight = 44.dp)
                        .alpha(if (isReadOnly) 0.45f else 1f)
                        .spotlightTarget(PosSpotlightIds.CUSTOMERS_EMPTY_ADD_BTN),
                ) {
                    Icon(
                        imageVector = PosIcons.UserPlus,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(DesignR.string.customer_add_sheet_title),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            }
        }
        if (onOpenTutorials != null && query.isBlank()) {
            Surface(
                onClick = onOpenTutorials,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp, top = 8.dp)
                    .defaultMinSize(minHeight = 36.dp)
                    .testTag(PosTestTags.CUSTOMERS_TUTORIAL_BTN),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(DesignR.string.tutorial_customers_empty_cta),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerDetailSheet(
    entry: CustomerWithStats,
    shopName: String,
    isReadOnly: Boolean = false,
    onDismiss: () -> Unit,
    onRemind: () -> Unit,
    onVerifyOtp: () -> Unit,
    observeBillPayments: (String) -> Flow<List<PaymentTransaction>> = { emptyFlow() },
    onSettleBill: (Bill) -> Unit,
    onSettleFromBillDetail: (Bill) -> Unit = onSettleBill,
    onNewBill: () -> Unit,
    onEdit: () -> Unit,
    onSendSingleBillReminder: (Bill, ReminderChannel, String) -> Unit,
    onSendCombinedReminder: (ReminderChannel, String) -> Unit = { _, _ -> },
) {
    val ext = MaterialTheme.extendedColors
    val context = LocalContext.current
    val cust = entry.customer
    val hasMobile = ValidationRules.isValidIndianMobile(cust.phone)
    val now = remember { System.currentTimeMillis() }
    val isCompact = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 400
    val waGreen = Color(0xFF16A34A)
    val callBlue = Color(0xFF2563EB)
    val smsSky = Color(0xFF0284C7)

    fun buildCombinedMessage(channel: ReminderChannel): String {
        val isMulti = entry.dueBills.size > 1
        return when {
            isMulti && channel == ReminderChannel.WHATSAPP -> {
                val lines = entry.dueBills.joinToString("\n") { "• Bill #${it.billNo}: ₹${it.udhaarAmt}" }
                context.getString(
                    DesignR.string.customers_reminder_combined_wa,
                    cust.name,
                    shopName,
                    entry.dueBills.size,
                    lines,
                    entry.totalUdhaar,
                )
            }
            isMulti && channel == ReminderChannel.SMS -> {
                val nums = entry.dueBills.joinToString(", ") { "#${it.billNo}" }
                context.getString(
                    DesignR.string.customers_reminder_combined_sms,
                    cust.name,
                    shopName,
                    entry.dueBills.size,
                    nums,
                    entry.totalUdhaar,
                )
            }
            entry.primaryDueBill != null && channel == ReminderChannel.WHATSAPP -> {
                context.getString(
                    DesignR.string.customers_reminder_single_wa,
                    cust.name,
                    shopName,
                    entry.primaryDueBill.billNo,
                    entry.primaryDueBill.udhaarAmt,
                )
            }
            entry.primaryDueBill != null && channel == ReminderChannel.SMS -> {
                context.getString(
                    DesignR.string.customers_reminder_single_sms,
                    cust.name,
                    shopName,
                    entry.primaryDueBill.billNo,
                    entry.primaryDueBill.udhaarAmt,
                )
            }
            else -> ""
        }
    }

    var showSheetHelp by remember { mutableStateOf(false) }
    var selectedBill by remember { mutableStateOf<Bill?>(null) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        PosSheetScaffold(
            title = cust.name,
            titleContent = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = cust.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (cust.isVerified) {
                        Icon(
                            imageVector = PosIcons.BadgeCheck,
                            contentDescription = stringResource(DesignR.string.customer_verified_badge),
                            tint = ext.info,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            },
            subtitleContent = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (hasMobile) {
                        Text(
                            text = cust.phone,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = PosIcons.Clock,
                            contentDescription = null,
                            tint = ext.onSurfaceMuted,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = formatLastVisitText(cust.lastVisitAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.onSurfaceMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            leading = { PosSheetHeaderIcon(icon = PosIcons.UserRound) },
            trailing = {
                PosSheetActionIcon(
                    icon = PosIcons.Pencil,
                    contentDescription = stringResource(DesignR.string.customers_action_edit_profile
                ),
                    onClick = onEdit,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    containerColor = Color.Transparent,
                    modifier = Modifier.alpha(if (isReadOnly) 0.45f else 1f),
                    iconSize = 16.dp,
                )
                PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                PosSheetQuietCloseButton(onClick = onDismiss)
            },
        ) {
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_cs_step2_title),
                description = stringResource(DesignR.string.tutorial_cs_step2_desc),
                tip = stringResource(DesignR.string.tutorial_cs_step2_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.CUSTOMER_DETAIL),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_cust_detail),
                onDismiss = { showSheetHelp = false },
            )

            if (!cust.isVerified) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = ext.infoContainer,
                    border = BorderStroke(1.dp, ext.info.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PosIcons.ShieldCheck,
                                contentDescription = null,
                                tint = ext.info,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(
                                    if (hasMobile) DesignR.string.customers_unverified_banner
                                    else DesignR.string.customers_unverified_no_mobile,
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Button(
                            onClick = if (hasMobile) onVerifyOtp else onEdit,
                            shape = RoundedCornerShape(DailyPlazaRadii.lg),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.info),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .alpha(if (isReadOnly) 0.45f else 1f),
                        ) {
                            Text(
                                text = stringResource(
                                    if (hasMobile) DesignR.string.customers_verify_otp_cta
                                    else DesignR.string.customers_add_mobile_cta,
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_CUST_DETAIL_BODY),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CustomerKpiTile(
                    label = stringResource(DesignR.string.customers_detail_total_bills),
                    value = entry.activeBills.size.toString(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                CustomerKpiTile(
                    label = stringResource(DesignR.string.customers_detail_total_spend),
                    value = "₹${entry.totalSpend}",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                CustomerKpiTile(
                    label = stringResource(DesignR.string.customers_pending_due_label),
                    value = "₹${entry.totalUdhaar}",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    valueColor = if (entry.totalUdhaar > 0) ext.errorDark else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }

            val detailWriteAlpha = if (isReadOnly) 0.45f else 1f
            if (entry.totalUdhaar > 0 && entry.primaryDueBill != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { onSettleBill(entry.primaryDueBill) },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .alpha(detailWriteAlpha),
                    ) {
                        Icon(
                            imageVector = PosIcons.CircleCheck,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp).size(16.dp),
                        )
                        Text(
                            text = stringResource(DesignR.string.customers_action_settle),
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                    val iconAlpha = if (hasMobile) 1f else 0.4f
                    Surface(
                        onClick = {
                            if (hasMobile) onSendCombinedReminder(ReminderChannel.WHATSAPP, buildCombinedMessage(ReminderChannel.WHATSAPP))
                            else onRemind()
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = Color.White,
                        border = BorderStroke(1.dp, waGreen.copy(alpha = 0.32f)),
                        modifier = Modifier.size(44.dp).alpha(iconAlpha),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = WhatsAppVectorIcon, contentDescription = "WhatsApp", tint = waGreen, modifier = Modifier.size(19.dp))
                        }
                    }
                    Surface(
                        onClick = {
                            if (hasMobile) onSendCombinedReminder(ReminderChannel.CALL, "")
                            else onRemind()
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = Color.White,
                        border = BorderStroke(1.dp, callBlue.copy(alpha = 0.32f)),
                        modifier = Modifier.size(44.dp).alpha(iconAlpha),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = PosIcons.PhoneCall, contentDescription = "Call", tint = callBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(
                        onClick = {
                            if (hasMobile) onSendCombinedReminder(ReminderChannel.SMS, buildCombinedMessage(ReminderChannel.SMS))
                            else onRemind()
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = Color.White,
                        border = BorderStroke(1.dp, smsSky.copy(alpha = 0.32f)),
                        modifier = Modifier.size(44.dp).alpha(iconAlpha),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = PosIcons.MessageSquareText, contentDescription = "SMS", tint = smsSky, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (entry.isCreditBlocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = PosIcons.Ban,
                            contentDescription = null,
                            tint = ext.warningDark,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "पुराना बकाया बाकी होने से नया उधार बंद है (केवल Cash / UPI)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ext.warningDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                OutlinedButton(
                    onClick = onNewBill,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .alpha(detailWriteAlpha),
                ) {
                    Icon(
                        imageVector = PosIcons.ReceiptIndianRupee,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp).size(15.dp),
                    )
                    Text(
                        text = stringResource(DesignR.string.customers_action_new_bill),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onNewBill,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .alpha(detailWriteAlpha),
                    ) {
                        Icon(
                            imageVector = PosIcons.ReceiptIndianRupee,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp).size(16.dp),
                        )
                        Text(
                            text = stringResource(DesignR.string.customers_action_new_bill),
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (hasMobile) onSendCombinedReminder(ReminderChannel.WHATSAPP, buildCombinedMessage(ReminderChannel.WHATSAPP))
                            else onRemind()
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        border = BorderStroke(1.dp, waGreen.copy(alpha = 0.32f)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = waGreen),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(44.dp),
                    ) {
                        Icon(
                            imageVector = WhatsAppVectorIcon,
                            contentDescription = null,
                            tint = waGreen,
                            modifier = Modifier.padding(end = 6.dp).size(16.dp),
                        )
                        Text(
                            text = stringResource(DesignR.string.customers_action_send_offer),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (entry.allBills.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(DesignR.string.customers_detail_ledger_title),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = entry.allBills.size.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (entry.allBills.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.customers_detail_no_bills_title),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Text(
                            text = stringResource(DesignR.string.customers_detail_no_bills_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                entry.allBills.forEach { bill ->
                    val isVoid = bill.status == BillStatus.CANCELLED
                    val isDue = !isVoid && bill.udhaarAmt > 0
                    val isOverdue = bill.isOverdue(now)
                    val isRedBill = isDue && (isOverdue || bill.reminderCount >= Bill.MAX_REMINDERS)
                    val isAmberBill = isDue && !isRedBill && bill.reminderCount >= 7
                    val firstItemName = bill.items.firstOrNull()?.itemName.orEmpty()
                    val extraCount = (bill.items.size - 1).coerceAtLeast(0)
                    val itemSummary = when {
                        bill.items.isEmpty() -> "${when {
                                        bill.udhaarAmt > 0 && (bill.cashAmt + bill.upiAmt) > 0 -> "${context.getString(DesignR.string.bill_paid_label)} ₹${bill.cashAmt + bill.upiAmt} • ${context.getString(DesignR.string.bill_due_status_only)} ₹${bill.udhaarAmt}"
                                        bill.udhaarAmt > 0 -> context.getString(DesignR.string.bill_due_status_only)
                                        bill.cashAmt > 0 && bill.upiAmt > 0 -> context.getString(DesignR.string.bill_paid_mode_mixed)
                                        bill.upiAmt > 0 -> context.getString(DesignR.string.bill_paid_mode_upi)
                                        else -> context.getString(DesignR.string.bill_paid_mode_cash)
                                    }}"
                        extraCount > 0 -> "${bill.items.size} आइटम • $firstItemName +$extraCount"
                        else -> "1 आइटम • $firstItemName"
                    }

                    Surface(
                        onClick = { selectedBill = bill },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isRedBill -> ext.errorBorder
                                isAmberBill -> ext.warningBorder
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp),
                    ) {
                        val rowVoid = bill.status == BillStatus.CANCELLED
                        val rowDue = !rowVoid && bill.udhaarAmt > 0
                        val rowOverdue = rowDue && (bill.isOverdue(now) || bill.reminderCount >= Bill.MAX_REMINDERS)
                        val rowAmber = rowDue && !rowOverdue && bill.reminderCount >= 7
                        val firstItem = bill.items.firstOrNull()?.itemName.orEmpty()
                        val itemTitle = when {
                            firstItem.isBlank() -> "Bill #${bill.billNo}"
                            bill.items.size > 1 -> "$firstItem +${bill.items.size - 1}"
                            else -> firstItem
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                    ) {
                                        Text(
                                            text = "#${bill.billNo}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    Text(
                                        text = itemTitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = formatShortDate(bill.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.onSurfaceMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = "₹${if (rowDue) bill.udhaarAmt else bill.netTotal}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            textDecoration = if (rowVoid) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                        color = when {
                                            rowVoid -> MaterialTheme.colorScheme.outline
                                            rowDue -> ext.errorDark
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                    )
                                    if (rowDue) {
                                        val pillBg = when {
                                            rowOverdue -> MaterialTheme.colorScheme.errorContainer
                                            rowAmber -> ext.warningContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                        val pillFg = when {
                                            rowOverdue -> ext.errorDark
                                            rowAmber -> ext.warningDark
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = pillBg,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(
                                                    imageVector = PosIcons.Bell,
                                                    contentDescription = null,
                                                    tint = pillFg,
                                                    modifier = Modifier.size(10.dp),
                                                )
                                                Text(
                                                    text = bill.reminderCount.toString(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = pillFg,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    } else if (!rowVoid) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = ext.successContainer,
                                        ) {
                                            Text(
                                                text = "Paid",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ext.successDark,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = PosIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedBill?.let { bill ->
        val bVoid = bill.status == BillStatus.CANCELLED
        val bDue = !bVoid && bill.udhaarAmt > 0
        val bOverdue = bDue && (bill.isOverdue(now) || bill.reminderCount >= Bill.MAX_REMINDERS)
        val bAmber = bDue && !bOverdue && bill.reminderCount >= 7
        val totalMrp = bill.items.sumOf { (it.mrp ?: it.rate).coerceAtLeast(it.rate) * it.qty }
        val mrpSavings = bill.items.sumOf { item ->
            val m = item.mrp ?: item.rate
            if (m > item.rate) (m - item.rate) * item.qty else 0
        }
        val totalSavings = mrpSavings + bill.discount
        val shareItems = bill.items.joinToString("\n") { "• ${it.itemName} ×${it.qty} = ₹${it.lineTotal}" }
        val shareText = stringResource(
            DesignR.string.share_bill_template,
            bill.billNo,
            shopName,
            shareItems,
            bill.netTotal,
            when {
                                        bill.udhaarAmt > 0 && (bill.cashAmt + bill.upiAmt) > 0 -> "${context.getString(DesignR.string.bill_paid_label)} ₹${bill.cashAmt + bill.upiAmt} • ${context.getString(DesignR.string.bill_due_status_only)} ₹${bill.udhaarAmt}"
                                        bill.udhaarAmt > 0 -> context.getString(DesignR.string.bill_due_status_only)
                                        bill.cashAmt > 0 && bill.upiAmt > 0 -> context.getString(DesignR.string.bill_paid_mode_mixed)
                                        bill.upiAmt > 0 -> context.getString(DesignR.string.bill_paid_mode_upi)
                                        else -> context.getString(DesignR.string.bill_paid_mode_cash)
                                    },
        )
        PosModalBottomSheet(onDismissRequest = { selectedBill = null }) {
            PosSheetScaffold(
                title = stringResource(DesignR.string.bill_detail_title, bill.billNo),
                titleContent = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.bill_detail_title, bill.billNo),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = "• ${formatShortDate(bill.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.onSurfaceMuted,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                subtitleContent = {
                    PosCustomerName(
                        name = cust.name,
                        isVerified = cust.isVerified,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconSize = 13.dp,
                    )
                },
                leading = {
                    PosSheetActionIcon(
                        icon = PosIcons.ArrowLeft,
                        contentDescription = stringResource(DesignR.string.close),
                        onClick = { selectedBill = null },
                    )
                },
                trailing = {
                    PosSheetActionIcon(
                        icon = PosIcons.Share2,
                        contentDescription = stringResource(DesignR.string.action_share),
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, null))
                        },
                        iconSize = 18.dp,
                    )
                },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val isUpiPaid = !bDue && !bVoid && bill.mode == PaymentMode.UPI
                    val statusBg = when {
                        bVoid -> MaterialTheme.colorScheme.surfaceVariant
                        bDue -> MaterialTheme.colorScheme.errorContainer
                        isUpiPaid -> ext.infoContainer
                        else -> ext.successContainer
                    }
                    val statusFg = when {
                        bVoid -> MaterialTheme.colorScheme.onSurfaceVariant
                        bDue -> ext.errorDark
                        isUpiPaid -> ext.info
                        else -> ext.successDark
                    }
                    Surface(shape = CircleShape, color = statusBg) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!bDue && !bVoid) {
                                Icon(
                                    imageVector = PosIcons.CircleCheck,
                                    contentDescription = null,
                                    tint = statusFg,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                            Text(
                                text = when {
                                    bVoid -> "Cancelled"
                                    bDue -> stringResource(DesignR.string.bill_due_status_only)
                                (!bDue && bill.cashAmt > 0 && bill.upiAmt > 0) -> stringResource(DesignR.string.bill_paid_mode_mixed)
                                    isUpiPaid -> stringResource(DesignR.string.pay_upi)
                                    else -> stringResource(DesignR.string.bill_paid_mode_cash)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = statusFg,
                            )
                        }
                    }
                    if (bDue) {
                        val bellBg = when {
                            bOverdue -> MaterialTheme.colorScheme.errorContainer
                            bAmber -> ext.warningContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val bellFg = when {
                            bOverdue -> ext.errorDark
                            bAmber -> ext.warningDark
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(shape = CircleShape, color = bellBg) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = PosIcons.Bell,
                                    contentDescription = null,
                                    tint = bellFg,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = bill.reminderCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = bellFg,
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    bill.items.forEachIndexed { idx, item ->
                        val itemMrp = item.mrp
                        val hasMrpSave = itemMrp != null && itemMrp > item.rate
                        val itemSave = if (hasMrpSave) (itemMrp!! - item.rate) * item.qty else 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProductThumbnail(
                                iconKey = item.iconKey ?: "box",
                                contentDescription = item.itemName,
                                size = 38.dp,
                                cornerRadius = DailyPlazaRadii.lg,
                                localImagePath = item.localImagePath,
                                imageUrl = item.imageUrl,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = item.itemName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${item.qty} ×",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.onSurfaceMuted,
                                    )
                                    if (hasMrpSave) {
                                        Text(
                                            text = "₹$itemMrp",
                                            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                            color = ext.onSurfaceMuted,
                                        )
                                    }
                                    Text(
                                        text = "₹${item.rate}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${item.lineTotal}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (itemSave > 0) {
                                    Text(
                                        text = stringResource(DesignR.string.bill_saved_inline, itemSave),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.successDark,
                                    )
                                }
                            }
                        }
                        if (idx < bill.items.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (totalSavings > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = stringResource(DesignR.string.bill_total_mrp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "₹$totalMrp",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = stringResource(DesignR.string.bill_total_savings),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.successDark,
                            )
                            Text(
                                text = "-₹$totalSavings",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.successDark,
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = stringResource(DesignR.string.total_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "₹${bill.netTotal}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    val paidAmt = bill.cashAmt + bill.upiAmt
                    val billPayments by remember(bill.billId) { observeBillPayments(bill.billId) }.collectAsState(initial = emptyList())
                    if (paidAmt > 0 && (bDue || billPayments.size >= 2)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(DesignR.string.bill_paid_label), style = MaterialTheme.typography.bodySmall, color = ext.successDark)
                            Text("₹$paidAmt", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = ext.successDark)
                        }
                        if (billPayments.size >= 2) {
                            billPayments.forEach { p ->
                                val dateText = formatShortDate(p.createdAt)
                                val modeText = if (p.mode == "CASH") stringResource(DesignR.string.pay_cash) else "UPI"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "$dateText • $modeText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "₹${p.amount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    if (bDue && paidAmt > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = stringResource(DesignR.string.customers_pending_due_label),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.errorDark,
                            )
                            Text(
                                text = "₹${bill.udhaarAmt}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.errorDark,
                            )
                        }
                    }
                }

                if (bDue) {
                    Button(
                        onClick = {
                            selectedBill = null
                            onSettleFromBillDetail(bill)
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .alpha(if (isReadOnly) 0.45f else 1f),
                    ) {
                        Icon(
                            imageVector = PosIcons.CircleCheck,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = stringResource(DesignR.string.customers_action_settle),
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CustomerReminderSheet(
    entry: CustomerWithStats,
    shopName: String,
    isReadOnly: Boolean = false,
    onDismiss: () -> Unit,
    onAddMobile: () -> Unit,
    onSendReminder: (ReminderChannel, String) -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val context = LocalContext.current
    val cust = entry.customer
    val hasMobile = ValidationRules.isValidIndianMobile(cust.phone)
    val isMulti = entry.dueBills.size > 1

    fun buildMessage(channel: ReminderChannel): String {
        return when {
            isMulti && channel == ReminderChannel.WHATSAPP -> {
                val lines = entry.dueBills.joinToString("\n") { "• Bill #${it.billNo}: ₹${it.udhaarAmt}" }
                context.getString(
                    DesignR.string.customers_reminder_combined_wa,
                    cust.name,
                    shopName,
                    entry.dueBills.size,
                    lines,
                    entry.totalUdhaar,
                )
            }
            isMulti && channel == ReminderChannel.SMS -> {
                val nums = entry.dueBills.joinToString(", ") { "#${it.billNo}" }
                context.getString(
                    DesignR.string.customers_reminder_combined_sms,
                    cust.name,
                    shopName,
                    entry.dueBills.size,
                    nums,
                    entry.totalUdhaar,
                )
            }
            entry.primaryDueBill != null && channel == ReminderChannel.WHATSAPP -> {
                context.getString(
                    DesignR.string.customers_reminder_single_wa,
                    cust.name,
                    shopName,
                    entry.primaryDueBill.billNo,
                    entry.primaryDueBill.udhaarAmt,
                )
            }
            entry.primaryDueBill != null && channel == ReminderChannel.SMS -> {
                context.getString(
                    DesignR.string.customers_reminder_single_sms,
                    cust.name,
                    shopName,
                    entry.primaryDueBill.billNo,
                    entry.primaryDueBill.udhaarAmt,
                )
            }
            else -> context.getString(DesignR.string.customers_reminder_greeting, cust.name, shopName)
        }
    }

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        PosSheetScaffold(
            title = stringResource(DesignR.string.customers_reminder_title),
            subtitle = listOf(cust.name, cust.phone).filter { it.isNotBlank() }.joinToString(" • "),
            leading = { PosSheetHeaderIcon(icon = PosIcons.Bell) },
            trailing = {
                PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                PosSheetQuietCloseButton(onClick = onDismiss)
            },
        ) {
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_cs_step3_title),
                description = stringResource(DesignR.string.tutorial_cs_step3_desc),
                tip = stringResource(DesignR.string.tutorial_cs_step3_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.CUSTOMER_REMINDER),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_reminder),
                onDismiss = { showSheetHelp = false },
            )

            if (entry.totalUdhaar > 0) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = if (entry.isCreditBlocked) MaterialTheme.colorScheme.errorContainer else ext.warningContainer,
                    border = BorderStroke(1.dp, if (entry.isCreditBlocked) ext.errorBorder else ext.warningBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .spotlightTarget(PosSpotlightIds.SHEET_REMINDER_BODY),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isMulti) {
                                stringResource(DesignR.string.customers_reminder_combined_title, entry.dueBills.size)
                            } else {
                                stringResource(DesignR.string.customers_pending_due_label)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (entry.isCreditBlocked) ext.errorDark else ext.warningDark,
                        )
                        Text(
                            text = "₹${entry.totalUdhaar}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (entry.isCreditBlocked) ext.errorDark else ext.warningDark,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            entry.dueBills.forEach { b ->
                                Surface(
                                    shape = RoundedCornerShape(DailyPlazaRadii.md),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.warningBorder),
                                ) {
                                    Text(
                                        text = "#${b.billNo} (₹${b.udhaarAmt})",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                        if (isMulti) {
                            Text(
                                text = stringResource(DesignR.string.customers_reminder_combined_note),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ext.warningDark,
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = ext.successContainer,
                    border = BorderStroke(1.dp, ext.successBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(DesignR.string.customers_reminder_no_due_note),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ext.successDark,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            if (!hasMobile) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, ext.errorBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.customers_reminder_no_mobile_note),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.errorDark,
                        )
                        Button(
                            onClick = onAddMobile,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp)
                                .alpha(if (isReadOnly) 0.45f else 1f),
                        ) {
                            Text(stringResource(DesignR.string.customers_add_mobile_cta), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { onSendReminder(ReminderChannel.WHATSAPP, buildMessage(ReminderChannel.WHATSAPP)) },
                        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                        color = ext.successContainer,
                        border = BorderStroke(1.dp, ext.successBorder),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 72.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                            modifier = Modifier.padding(10.dp),
                        ) {
                            Icon(imageVector = WhatsAppVectorIcon, contentDescription = null, tint = ext.success, modifier = Modifier.size(24.dp))
                            Text("WhatsApp", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ext.successDark)
                        }
                    }
                    Surface(
                        onClick = { onSendReminder(ReminderChannel.SMS, buildMessage(ReminderChannel.SMS)) },
                        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                        color = ext.infoContainer,
                        border = BorderStroke(1.dp, ext.info.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 72.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                            modifier = Modifier.padding(10.dp),
                        ) {
                            Icon(PosIcons.MessageSquareText, contentDescription = null, tint = ext.info, modifier = Modifier.size(22.dp))
                            Text("SMS", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ext.info)
                        }
                    }
                    Surface(
                        onClick = { onSendReminder(ReminderChannel.CALL, "") },
                        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, ext.primaryBorder),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 72.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                            modifier = Modifier.padding(10.dp),
                        ) {
                            Icon(PosIcons.PhoneCall, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                            Text(stringResource(DesignR.string.action_call), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerOtpVerifySheet(
    customer: Customer,
    shopName: String,
    dispatchedChannel: ReminderChannel?,
    errorKey: OtpErrorKey?,
    onDismiss: () -> Unit,
    onAddMobile: () -> Unit,
    onSendOtp: (ReminderChannel, (otp: String) -> String) -> Unit,
    onVerifyOtp: (String) -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val context = LocalContext.current
    val digits = customer.phone.filter { it.isDigit() }.takeLast(10)
    val hasMobile = ValidationRules.isValidIndianMobile(digits)
    val maskedPhone = if (digits.length == 10) "${digits.take(2)}XXXXXX${digits.takeLast(2)}" else customer.phone
    var enteredOtp by remember(customer.customerId) { mutableStateOf("") }

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        PosSheetScaffold(
            title = stringResource(DesignR.string.customers_otp_sheet_title),
            subtitle = "${customer.name} • $maskedPhone",
            leading = {
                PosSheetHeaderIcon(
                    icon = PosIcons.ShieldCheck,
                    containerColor = ext.infoContainer,
                    contentColor = ext.info,
                )
            },
            trailing = {
                PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                PosSheetQuietCloseButton(onClick = onDismiss)
            },
        ) {
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_cs_step4_title),
                description = stringResource(DesignR.string.tutorial_cs_step4_desc),
                tip = stringResource(DesignR.string.tutorial_cs_step4_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.CUSTOMER_OTP),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_otp),
                onDismiss = { showSheetHelp = false },
            )

            if (!hasMobile) {
                Button(
                    onClick = onAddMobile,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 46.dp)
                        .spotlightTarget(PosSpotlightIds.SHEET_OTP_BODY),
                ) {
                    Text(stringResource(DesignR.string.customers_add_mobile_cta), fontWeight = FontWeight.ExtraBold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(DesignR.string.customers_otp_security_note, maskedPhone),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                // Step 1: Send OTP directly to WhatsApp / SMS app (never shown on POS screen)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .spotlightTarget(PosSpotlightIds.SHEET_OTP_BODY),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = {
                            onSendOtp(ReminderChannel.WHATSAPP) { otp ->
                                context.getString(DesignR.string.customers_otp_message, shopName, otp)
                            }
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = ext.successContainer,
                        border = BorderStroke(1.dp, ext.successBorder),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        ) {
                            Icon(imageVector = WhatsAppVectorIcon, contentDescription = null, tint = ext.success, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(
                                    if (dispatchedChannel == ReminderChannel.WHATSAPP) DesignR.string.customers_otp_resend_wa
                                    else DesignR.string.customers_otp_send_wa,
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.successDark,
                                maxLines = 1,
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            onSendOtp(ReminderChannel.SMS) { otp ->
                                context.getString(DesignR.string.customers_otp_message, shopName, otp)
                            }
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = ext.infoContainer,
                        border = BorderStroke(1.dp, ext.info.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        ) {
                            Icon(PosIcons.MessageSquareText, contentDescription = null, tint = ext.info, modifier = Modifier.size(17.dp))
                            Text(
                                text = stringResource(
                                    if (dispatchedChannel == ReminderChannel.SMS) DesignR.string.customers_otp_resend_sms
                                    else DesignR.string.customers_otp_send_sms,
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.info,
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (dispatchedChannel != null) {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = ext.successContainer,
                        border = BorderStroke(1.dp, ext.successBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(
                                DesignR.string.customers_otp_dispatched_note,
                                if (dispatchedChannel == ReminderChannel.WHATSAPP) "WhatsApp" else "SMS",
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.successDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                // Step 2: Enter 6-digit OTP
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(DesignR.string.customers_otp_input_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = enteredOtp,
                        onValueChange = { enteredOtp = it.filter { c -> c.isDigit() }.take(6) },
                        placeholder = {
                            Text(
                                text = "• • • • • •",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                            )
                        },
                        isError = errorKey != null,
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            letterSpacing = 6.sp,
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    errorKey?.let { key ->
                        Text(
                            text = stringResource(
                                when (key) {
                                    OtpErrorKey.SEND_FIRST -> DesignR.string.customers_otp_send_first_err
                                    OtpErrorKey.INVALID_OTP -> DesignR.string.customers_otp_invalid_err
                                },
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.errorDark,
                        )
                    }
                }

                Button(
                    onClick = { onVerifyOtp(enteredOtp) },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Icon(PosIcons.BadgeCheck, contentDescription = null, modifier = Modifier.padding(end = 6.dp).size(18.dp))
                    Text(
                        text = stringResource(DesignR.string.customers_otp_verify_btn),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            }
        }
    }
}

@Composable
private fun formatLastVisitText(epochMs: Long?): String {
    if (epochMs == null || epochMs <= 0L) return stringResource(DesignR.string.customers_no_visits)
    val activeLocale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    val diffMs = (System.currentTimeMillis() - epochMs).coerceAtLeast(0L)
    val days = (diffMs / 86_400_000L).toInt()
    return when {
        days <= 0 -> {
            val timeStr = SimpleDateFormat("hh:mm a", activeLocale).format(Date(epochMs))
            stringResource(DesignR.string.customers_visit_today, timeStr)
        }
        days == 1 -> stringResource(DesignR.string.customers_visit_yesterday)
        days < 30 -> stringResource(DesignR.string.customers_visit_days_ago, days)
        else -> PosDateFormat.formatTransactionDate(
            epochMs = epochMs,
            locale = activeLocale,
            includeTime = false,
        )
    }
}

@Composable
private fun formatShortDate(epochMs: Long): String {
    val activeLocale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    return PosDateFormat.formatTransactionDate(
        epochMs = epochMs,
        locale = activeLocale,
        includeTime = true,
    )
}
