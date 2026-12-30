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
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosSearchTextField
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetInlineHelpCard
import com.dailyplazaa.pos.core.designsystem.components.PosSheetTourId
import com.dailyplazaa.pos.core.designsystem.components.buildSheetSpotlightSteps
import com.dailyplazaa.pos.core.designsystem.components.PosSheetQuietCloseButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHeaderIcon
import com.dailyplazaa.pos.core.designsystem.components.PosSheetScaffold
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.components.PosVerifiedBadge
import com.dailyplazaa.pos.core.designsystem.components.WhatsAppVectorIcon
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillStatus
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
                            else entry.primaryDueBill?.let { onIntent(CustomersIntent.OpenSettle(it)) }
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
            onSettleBill = { bill -> if (isReadOnly) onReadOnlyBlocked(actionSettleDue) else onIntent(CustomersIntent.OpenSettle(bill)) },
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
    state.settleTarget?.let { bill ->
        SettleDueDialog(
            bill = bill,
            minUnblockPct = state.minUnblockPct,
            onConfirm = { mode, amount -> onIntent(CustomersIntent.ConfirmSettle(bill, mode, amount)) },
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
                                PosVerifiedBadge(compact = true)
                            }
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
    onSettleBill: (Bill) -> Unit,
    onNewBill: () -> Unit,
    onEdit: () -> Unit,
    onSendSingleBillReminder: (Bill, ReminderChannel, String) -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val context = LocalContext.current
    val cust = entry.customer
    val hasMobile = ValidationRules.isValidIndianMobile(cust.phone)
    val now = remember { System.currentTimeMillis() }

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        PosSheetScaffold(
            title = cust.name,
            subtitleContent = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (cust.isVerified) {
                        PosVerifiedBadge()
                    }
                    Icon(
                        imageVector = PosIcons.Clock,
                        contentDescription = null,
                        tint = ext.onSurfaceMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = stringResource(DesignR.string.customers_last_visit, formatLastVisitText(cust.lastVisitAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.onSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (hasMobile) {
                    Text(
                        text = cust.phone,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            leading = { PosSheetHeaderIcon(icon = PosIcons.UserRound) },
            trailing = {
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

            // 3 KPI tiles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_CUST_DETAIL_BODY),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CustomerKpiTile(
                    label = stringResource(DesignR.string.customers_detail_total_bills),
                    value = entry.activeBills.size.toString(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                CustomerKpiTile(
                    label = stringResource(DesignR.string.customers_detail_total_spend),
                    value = "₹${entry.totalSpend}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = ext.primaryBorder,
                    labelColor = MaterialTheme.colorScheme.primary,
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                CustomerKpiTile(
                    label = stringResource(DesignR.string.customers_pending_due_label),
                    value = "₹${entry.totalUdhaar}",
                    containerColor = if (entry.totalUdhaar > 0) ext.warningContainer else ext.successContainer,
                    borderColor = if (entry.totalUdhaar > 0) ext.warningBorder else ext.successBorder,
                    labelColor = if (entry.totalUdhaar > 0) ext.warningDark else ext.successDark,
                    valueColor = if (entry.totalUdhaar > 0) ext.warningDark else ext.successDark,
                    modifier = Modifier.weight(1f),
                )
            }

            // Primary Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onRemind,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (entry.totalUdhaar > 0) ext.success else ext.successContainer,
                        contentColor = if (entry.totalUdhaar > 0) Color.White else ext.successDark,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp),
                ) {
                    Icon(PosIcons.Bell, contentDescription = null, modifier = Modifier.padding(end = 6.dp).size(16.dp))
                    Text(stringResource(DesignR.string.customers_action_remind), fontWeight = FontWeight.ExtraBold)
                }
                val detailWriteAlpha = if (isReadOnly) 0.45f else 1f
                if (entry.totalUdhaar > 0 && entry.primaryDueBill != null) {
                    Button(
                        onClick = { onSettleBill(entry.primaryDueBill) },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.warning, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .alpha(detailWriteAlpha),
                    ) {
                        Icon(PosIcons.Banknote, contentDescription = null, modifier = Modifier.padding(end = 6.dp).size(16.dp))
                        Text(stringResource(DesignR.string.customers_action_settle), fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Button(
                        onClick = onNewBill,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .alpha(detailWriteAlpha),
                    ) {
                        Icon(PosIcons.ReceiptIndianRupee, contentDescription = null, modifier = Modifier.padding(end = 6.dp).size(16.dp))
                        Text(stringResource(DesignR.string.customers_action_new_bill), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val secondaryWriteAlpha = if (isReadOnly) 0.45f else 1f
                if (entry.totalUdhaar > 0) {
                    OutlinedButton(
                        onClick = onNewBill,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .alpha(secondaryWriteAlpha),
                    ) {
                        Icon(PosIcons.ReceiptIndianRupee, contentDescription = null, modifier = Modifier.padding(end = 6.dp).size(15.dp))
                        Text(stringResource(DesignR.string.customers_action_new_bill), fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .alpha(secondaryWriteAlpha),
                ) {
                    Icon(PosIcons.Pencil, contentDescription = null, modifier = Modifier.padding(end = 6.dp).size(15.dp))
                    Text(stringResource(DesignR.string.customers_action_edit_profile), fontWeight = FontWeight.Bold)
                }
            }

            // Ledger History (show heading only when bills exist)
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
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = when {
                            isOverdue -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                            isDue -> ext.warningContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isOverdue -> ext.errorBorder
                                isDue -> ext.warningBorder
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${bill.billNo} • ${formatShortDate(bill.createdAt)}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = bill.items.joinToString(", ") { "${it.itemName} ×${it.qty}" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "₹${bill.netTotal}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            textDecoration = if (isVoid) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                        color = if (isVoid) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = if (isDue) "Due ₹${bill.udhaarAmt}" else bill.mode.name,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isOverdue) ext.errorDark else if (isDue) ext.warningDark else ext.successDark,
                                    )
                                }
                            }
                            if (isDue) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        onClick = { onSettleBill(bill) },
                                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                                        color = ext.warning,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp)
                                            .alpha(if (isReadOnly) 0.45f else 1f),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = stringResource(DesignR.string.customers_action_settle),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = Color.White,
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            val msg = context.getString(
                                                DesignR.string.customers_reminder_single_wa,
                                                cust.name,
                                                shopName,
                                                bill.billNo,
                                                bill.udhaarAmt,
                                            )
                                            onSendSingleBillReminder(bill, ReminderChannel.WHATSAPP, msg)
                                        },
                                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                                        color = ext.successContainer,
                                        border = BorderStroke(1.dp, ext.successBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "WhatsApp",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = ext.successDark,
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            val msg = context.getString(
                                                DesignR.string.customers_reminder_single_sms,
                                                cust.name,
                                                shopName,
                                                bill.billNo,
                                                bill.udhaarAmt,
                                            )
                                            onSendSingleBillReminder(bill, ReminderChannel.SMS, msg)
                                        },
                                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                                        color = ext.infoContainer,
                                        border = BorderStroke(1.dp, ext.info.copy(alpha = 0.35f)),
                                        modifier = Modifier.height(36.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = "SMS",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = ext.info,
                                            )
                                        }
                                    }
                                }
                            }
                        }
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
        else -> {
            val pattern = if (activeLocale.language.equals("hi", ignoreCase = true)) "dd MMMM" else "dd MMM"
            SimpleDateFormat(pattern, activeLocale).format(Date(epochMs))
        }
    }
}

@Composable
private fun formatShortDate(epochMs: Long): String {
    val activeLocale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    val pattern = if (activeLocale.language.equals("hi", ignoreCase = true)) "dd MMMM, hh:mm a" else "dd MMM, hh:mm a"
    return SimpleDateFormat(pattern, activeLocale).format(Date(epochMs))
}
