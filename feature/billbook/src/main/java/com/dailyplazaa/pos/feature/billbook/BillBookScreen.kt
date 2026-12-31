package com.dailyplazaa.pos.feature.billbook

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import com.dailyplazaa.pos.core.designsystem.components.PosEmptyState
import com.dailyplazaa.pos.core.designsystem.components.PosFilterChip
import com.dailyplazaa.pos.core.designsystem.components.PosFilterChipTone
import com.dailyplazaa.pos.core.designsystem.components.PosDateFormat
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.ProductThumbnail
import com.dailyplazaa.pos.core.designsystem.components.PosOutlinedTextField
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.components.WhatsAppVectorIcon
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.dailyplazaa.pos.core.designsystem.components.PosDialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosSearchTextField
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetInlineHelpCard
import com.dailyplazaa.pos.core.designsystem.components.PosSheetTourId
import com.dailyplazaa.pos.core.designsystem.components.buildSheetSpotlightSteps
import com.dailyplazaa.pos.core.designsystem.components.PosSheetQuietCloseButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHeaderIcon
import com.dailyplazaa.pos.core.designsystem.components.PosSheetScaffold
import com.dailyplazaa.pos.core.designsystem.components.PosSheetActionIcon
import com.dailyplazaa.pos.core.designsystem.components.PosCustomerName
import androidx.compose.ui.text.style.TextAlign
import com.dailyplazaa.pos.core.designsystem.components.PosQuantityStepper
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.RefundMode
import com.dailyplazaa.pos.core.domain.model.ReminderChannel
import com.dailyplazaa.pos.core.domain.rules.PricingRules
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

@Composable
fun BillBookTopFilterHeader(
    state: BillBookUiState,
    onIntent: (BillBookIntent) -> Unit,
    onOpenReceiptReturnTour: (() -> Unit)? = null,
    onNewBill: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PosSearchTextField(
                value = state.searchQuery,
                onValueChange = { onIntent(BillBookIntent.SetSearch(it)) },
                label = stringResource(DesignR.string.billbook_search_hint),
                compactHeight = 48.dp,
                modifier = Modifier.weight(1f),
            )
            if (onNewBill != null) {
                Button(
                    onClick = onNewBill,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(DesignR.string.billbook_new_bill_short),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .spotlightTarget(PosSpotlightIds.BILLBOOK_FILTER_ROW),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
            PosFilterChip(
                label = stringResource(DesignR.string.filter_all, 0).substringBefore(" (").trim(),
                active = state.filter == BillFilter.ALL,
                tone = PosFilterChipTone.NEUTRAL,
                onClick = { onIntent(BillBookIntent.SetFilter(BillFilter.ALL)) },
                modifier = Modifier.testTag(PosTestTags.BILLBOOK_FILTER_ALL),
            )
            PosFilterChip(
                label = stringResource(DesignR.string.filter_credit, 0).substringBefore(" (").trim(),
                count = state.creditCount,
                active = state.filter == BillFilter.CREDIT,
                tone = PosFilterChipTone.ERROR,
                onClick = { onIntent(BillBookIntent.SetFilter(BillFilter.CREDIT)) },
                modifier = Modifier.testTag(PosTestTags.BILLBOOK_FILTER_CREDIT),
            )
            PosFilterChip(
                label = stringResource(DesignR.string.filter_cash, 0).substringBefore(" (").trim(),
                count = state.cashCount,
                active = state.filter == BillFilter.CASH,
                tone = PosFilterChipTone.SUCCESS,
                onClick = { onIntent(BillBookIntent.SetFilter(BillFilter.CASH)) },
                modifier = Modifier.testTag(PosTestTags.BILLBOOK_FILTER_CASH),
            )
            PosFilterChip(
                label = stringResource(DesignR.string.filter_upi, 0).substringBefore(" (").trim(),
                count = state.upiCount,
                active = state.filter == BillFilter.UPI,
                tone = PosFilterChipTone.INFO,
                onClick = { onIntent(BillBookIntent.SetFilter(BillFilter.UPI)) },
                modifier = Modifier.testTag(PosTestTags.BILLBOOK_FILTER_UPI),
            )
            }
        }
        if (onOpenReceiptReturnTour != null) {
            PosSheetHelpButton(
                expanded = false,
                onToggle = onOpenReceiptReturnTour,
            )
        }
        }
    }
}

@Composable
fun BillBookScreen(
    state: BillBookUiState,
    onIntent: (BillBookIntent) -> Unit,
    modifier: Modifier = Modifier,
    onOpenTutorials: (() -> Unit)? = null,
    onOpenReceiptReturnTour: (() -> Unit)? = null,
    onNewBill: (() -> Unit)? = null,
    showTopFilterHeader: Boolean = true,
    isReadOnly: Boolean = false,
    onReadOnlyBlocked: (String) -> Unit = {},
    verifiedCustomerIds: Set<String> = emptySet(),
) {
    val ext = MaterialTheme.extendedColors
    val actionSettleDue = stringResource(DesignR.string.read_only_action_settle_due)
    val actionRecordReturn = stringResource(DesignR.string.read_only_action_record_return)
    val actionVoidBill = stringResource(DesignR.string.read_only_action_void_bill)
    val nowEpoch = remember(state.allBills) { System.currentTimeMillis() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (showTopFilterHeader) {
            // Region 3A — Fixed Filter Header (Outside LazyColumn, never scrolls)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp),
            ) {
                Column {
                    BillBookTopFilterHeader(
                        state = state,
                        onIntent = onIntent,
                        onOpenReceiptReturnTour = onOpenReceiptReturnTour,
                        onNewBill = onNewBill,
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        // Region 3B — Scrollable Bill List
        if (state.filteredBills.isEmpty()) {
            val emptyIcon = when (state.filter) {
                BillFilter.ALL -> PosIcons.BookText
                BillFilter.CREDIT -> PosIcons.Clock
                BillFilter.CASH -> PosIcons.Banknote
                BillFilter.UPI -> PosIcons.QrCode
            }
            val emptyTint = when (state.filter) {
                BillFilter.ALL -> MaterialTheme.colorScheme.onSurfaceVariant
                BillFilter.UPI -> ext.info
                BillFilter.CREDIT -> ext.errorDark
                BillFilter.CASH -> ext.successDark
            }
            val emptyContainer = when (state.filter) {
                BillFilter.ALL -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                BillFilter.UPI -> ext.infoContainer
                BillFilter.CREDIT -> MaterialTheme.colorScheme.errorContainer
                BillFilter.CASH -> ext.successContainer
            }
            val emptyBorder = when (state.filter) {
                BillFilter.ALL -> Color.Transparent
                BillFilter.UPI -> Color.Transparent
                BillFilter.CREDIT -> Color.Transparent
                BillFilter.CASH -> Color.Transparent
            }
            val isFilteredEmpty = state.allBills.isNotEmpty() && (state.filter != BillFilter.ALL || state.searchQuery.isNotBlank())
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                PosEmptyState(
                    icon = emptyIcon,
                    title = stringResource(
                        if (isFilteredEmpty) DesignR.string.bills_filter_empty_title
                        else DesignR.string.empty_bills_title,
                    ),
                    subtitle = stringResource(
                        if (isFilteredEmpty) DesignR.string.bills_filter_empty_subtitle
                        else DesignR.string.empty_bills_subtitle,
                    ),
                    iconTint = emptyTint,
                    iconContainerColor = emptyContainer,
                    iconBorderColor = emptyBorder,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (!isFilteredEmpty) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                listOf(
                                    Triple(PosIcons.Banknote, ext.successDark, ext.successContainer),
                                    Triple(PosIcons.QrCode, ext.info, ext.infoContainer),
                                    Triple(PosIcons.ReceiptIndianRupee, ext.warningDark, ext.warningContainer),
                                ).forEach { (ic, tint, bg) ->
                                    Surface(
                                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                        color = bg,
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = ic,
                                                contentDescription = null,
                                                tint = tint,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (isFilteredEmpty) {
                            OutlinedButton(
                                onClick = {
                                    onIntent(BillBookIntent.SetFilter(BillFilter.ALL))
                                    onIntent(BillBookIntent.SetSearch(""))
                                },
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 42.dp),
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
                        } else if (onNewBill != null && state.allBills.isEmpty()) {
                            Button(
                                onClick = onNewBill,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .spotlightTarget(PosSpotlightIds.BILLBOOK_EMPTY_CTA),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(18.dp),
                                )
                                Text(
                                    text = stringResource(DesignR.string.billbook_new_bill_cta),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                )
                            }
                        }
                    }
                }
                if (onOpenTutorials != null) {
                    Surface(
                        onClick = onOpenTutorials,
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 12.dp, top = 8.dp)
                            .defaultMinSize(minHeight = 36.dp)
                            .testTag(PosTestTags.BILLBOOK_TUTORIAL_BTN),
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
                                text = stringResource(DesignR.string.tutorial_billbook_empty_cta),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag(PosTestTags.BILLBOOK_LIST),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val firstUdhaarBillId = state.filteredBills.firstOrNull {
                    it.udhaarAmt > 0 && it.status != BillStatus.CANCELLED
                }?.billId
                itemsIndexed(state.filteredBills, key = { _, it -> it.billId }) { index, bill ->
                    BillCard(
                        bill = bill,
                        isCustomerVerified = bill.customerId != null && bill.customerId in verifiedCustomerIds,

                        expanded = state.expandedBillId == bill.billId,
                        nowEpoch = nowEpoch,
                        minUnblockPct = state.minUnblockPct,
                        shopName = state.shopName,
                        returnsEnabled = state.returnsEnabled,
                        catalogById = state.catalogById,
                        isReadOnly = isReadOnly,
                        isFirstPendingUdhaar = bill.billId == firstUdhaarBillId,
                        onToggleExpand = { onIntent(BillBookIntent.ToggleExpand(bill.billId)) },
                        onMarkPaid = { if (isReadOnly) onReadOnlyBlocked(actionSettleDue) else onIntent(BillBookIntent.OpenSettle(bill)) },
                        onSendReminder = { ch, msg -> onIntent(BillBookIntent.SendReminder(bill, ch, msg)) },
                        onShare = { text -> onIntent(BillBookIntent.ShareBill(bill, text)) },
                        onReturn = { if (isReadOnly) onReadOnlyBlocked(actionRecordReturn) else onIntent(BillBookIntent.OpenReturn(bill)) },
                        onVoid = { if (isReadOnly) onReadOnlyBlocked(actionVoidBill) else onIntent(BillBookIntent.OpenVoid(bill)) },
                        modifier = Modifier
                            .then(if (index == 0) Modifier.spotlightTarget(PosSpotlightIds.BILLBOOK_FIRST_CARD) else Modifier)
                            .then(if (bill.billId == firstUdhaarBillId) Modifier.spotlightTarget(PosSpotlightIds.BILLBOOK_UDHAAR_CARD) else Modifier),
                    )
                }
                if (state.filteredBills.size >= 50) {
                    item(key = "billbook_end_footer") {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                        ) {
                            Text(
                                text = "— ${state.filteredBills.size} —",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    state.settleTarget?.let { target ->
        SettleDueDialog(
            bill = target,
            minUnblockPct = state.minUnblockPct,
            onConfirm = { mode, amount -> onIntent(BillBookIntent.ConfirmSettle(target, mode, amount)) },
            onDismiss = { onIntent(BillBookIntent.OpenSettle(null)) },
        )
    }

    state.returnTarget?.let { target ->
        ReturnSheet(
            bill = target,
            onConfirm = { qtyMap, refundMode -> onIntent(BillBookIntent.ConfirmReturn(target, qtyMap, refundMode)) },
            onDismiss = { onIntent(BillBookIntent.OpenReturn(null)) },
        )
    }

    state.voidTarget?.let { target ->
        VoidConfirmAlert(
            billNo = target.billNo,
            onConfirm = { onIntent(BillBookIntent.ConfirmVoid(target)) },
            onDismiss = { onIntent(BillBookIntent.OpenVoid(null)) },
        )
    }
}

@Composable
private fun BillCard(
    bill: Bill,
    expanded: Boolean,
    nowEpoch: Long,
    minUnblockPct: Int,
    shopName: String,
    returnsEnabled: Boolean,
    catalogById: Map<String, CatalogItem> = emptyMap(),
    isReadOnly: Boolean = false,
    isFirstPendingUdhaar: Boolean = false,
    onToggleExpand: () -> Unit,
    onMarkPaid: () -> Unit,
    onSendReminder: (ReminderChannel, String) -> Unit,
    onShare: (String) -> Unit,
    onReturn: () -> Unit,
    onVoid: () -> Unit,
    isCustomerVerified: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val ext = MaterialTheme.extendedColors
    val isCancelled = bill.status == BillStatus.CANCELLED
    val isOverdue = bill.isOverdue(nowEpoch)
    val activeLocale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    val timeLabel = remember(bill.createdAt, activeLocale) {
        PosDateFormat.formatTransactionDate(
            epochMs = bill.createdAt,
            locale = activeLocale,
            includeTime = true,
            lowercaseMeridiem = true,
        )
    }
    val customerLabel = bill.customerName ?: stringResource(DesignR.string.walk_in_customer)
    val reminderMsg = stringResource(DesignR.string.reminder_message_template, customerLabel, bill.billNo, bill.udhaarAmt, shopName)
    val shareItems = bill.items.joinToString("\n") { "${it.itemName} ×${it.qty} ₹${it.lineTotal}" }
    val sharePaidAmt = bill.cashAmt + bill.upiAmt
    val shareStatus = when {
        bill.udhaarAmt > 0 && sharePaidAmt > 0 -> "${stringResource(DesignR.string.bill_paid_label)} ₹$sharePaidAmt • ${stringResource(DesignR.string.bill_due_status_only)} ₹${bill.udhaarAmt}"
        bill.udhaarAmt > 0 -> stringResource(DesignR.string.bill_due_status_only)
        bill.cashAmt > 0 && bill.upiAmt > 0 -> stringResource(DesignR.string.bill_paid_mode_mixed)
        bill.upiAmt > 0 -> stringResource(DesignR.string.bill_paid_mode_upi)
        else -> stringResource(DesignR.string.bill_paid_mode_cash)
    }
    val shareText = stringResource(DesignR.string.share_bill_template, bill.billNo, shopName, shareItems, bill.netTotal, shareStatus)

    val cashWord = stringResource(DesignR.string.pay_cash)
    val upiWord = stringResource(DesignR.string.pay_upi)
    val creditWord = stringResource(DesignR.string.pay_credit)
    val splitBreakdown = buildList {
        if (bill.cashAmt > 0) add("$cashWord ₹${bill.cashAmt}")
        if (bill.upiAmt > 0) add("$upiWord ₹${bill.upiAmt}")
        if (bill.udhaarAmt > 0) add("$creditWord ₹${bill.udhaarAmt}")
    }.joinToString(" + ").ifBlank { stringResource(DesignR.string.pay_split) }

    val isLivePaidCashOnly = bill.udhaarAmt == 0 && bill.cashAmt > 0 && bill.upiAmt == 0
    val isLivePaidUpiOnly = bill.udhaarAmt == 0 && bill.upiAmt > 0 && bill.cashAmt == 0
    val isLivePaidMixed = bill.udhaarAmt == 0 && bill.cashAmt > 0 && bill.upiAmt > 0
    val isLivePureCredit = bill.udhaarAmt > 0 && bill.cashAmt == 0 && bill.upiAmt == 0
    val (modeBg, modeBorder, modeFg) = when {
        isLivePureCredit -> Triple(MaterialTheme.colorScheme.errorContainer, ext.errorBorder, ext.errorDark)
        bill.udhaarAmt > 0 -> Triple(ext.warningContainer, ext.warningBorder, ext.warningDark)
        isLivePaidUpiOnly -> Triple(ext.infoContainer, ext.info.copy(alpha = 0.35f), ext.info)
        else -> Triple(ext.successContainer, ext.successBorder, ext.successDark)
    }
    val modeLabel = when {
        isLivePureCredit -> creditWord
        isLivePaidCashOnly -> cashWord
        isLivePaidUpiOnly -> upiWord
        else -> splitBreakdown
    }
    val totalPieces = bill.items.sumOf { it.qty }

    val hasPendingUdhaarCard = bill.udhaarAmt > 0 && !isCancelled
    val isWarnReminders = !isOverdue && !bill.isReminderBlocked && hasPendingUdhaarCard && bill.reminderCount >= 7

    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            when {
                isOverdue || bill.isReminderBlocked -> ext.errorBorderStrong
                isWarnReminders -> ext.warningBorder
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isCancelled) 0.6f else 1f),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Summary Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(DailyPlazaRadii.sm),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = "#${bill.billNo}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
                                    ),
                                    color = ext.onSurfaceStrong,
                                    maxLines = 1,
                                    modifier = Modifier.padding(start = 7.dp, end = 7.dp, top = 4.dp, bottom = 2.dp),
                                )
                            }
                            Text(
                                text = "• $timeLabel",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        PosCustomerName(
                            name = customerLabel,
                            isVerified = isCustomerVerified,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            iconSize = 15.dp,
                        )
                    }
                    val hasPendingUdhaar = bill.udhaarAmt > 0 && !isCancelled
                    val isPartialUdhaar = hasPendingUdhaar && bill.udhaarAmt < bill.netTotal
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        if (!hasPendingUdhaar && bill.discount > 0) {
                            Text(
                                text = "₹${bill.subtotal}",
                                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = ext.onSurfaceMuted,
                            )
                        }
                        Text(
                            text = "₹${if (hasPendingUdhaar) bill.udhaarAmt else bill.netTotal}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                textDecoration = if (isCancelled) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            color = if (hasPendingUdhaar) ext.errorDark else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        if (isPartialUdhaar) {
                            Text(
                                text = "/ ₹${bill.netTotal}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }

                val hasPendingUdhaar = bill.udhaarAmt > 0 && !isCancelled
                val daysDiff = if (hasPendingUdhaar) {
                    bill.dueDateEpoch?.let {
                        ((it - nowEpoch) / (24L * 60L * 60L * 1000L)).toInt()
                    }
                } else null
                val dueBadgeText = if (hasPendingUdhaar) {
                    when {
                        isOverdue && daysDiff != null -> stringResource(DesignR.string.due_overdue_days, kotlin.math.abs(daysDiff).coerceAtLeast(1))
                        daysDiff == 0 -> stringResource(DesignR.string.due_today)
                        daysDiff != null -> stringResource(DesignR.string.due_in_days, daysDiff)
                        else -> stringResource(DesignR.string.due_today)
                    }
                } else null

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
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.md),
                            color = modeBg,
                            border = BorderStroke(1.dp, modeBorder),
                        ) {
                            Text(
                                text = if (isCancelled) stringResource(DesignR.string.bill_status_cancelled) else modeLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = modeFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        if (hasPendingUdhaar && dueBadgeText != null) {
                            Text(
                                text = dueBadgeText,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isOverdue) ext.errorDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (hasPendingUdhaar) {
                        val remBg = when {
                            bill.reminderCount >= Bill.MAX_REMINDERS -> MaterialTheme.colorScheme.errorContainer
                            bill.reminderCount >= 7 -> ext.warningContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val remTint = when {
                            bill.reminderCount >= Bill.MAX_REMINDERS -> ext.errorDark
                            bill.reminderCount >= 7 -> ext.warningDark
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(
                            shape = CircleShape,
                            color = remBg,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = PosIcons.Bell,
                                    contentDescription = null,
                                    tint = remTint,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "${bill.reminderCount}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = remTint,
                                    maxLines = 1,
                                )
                            }
                        }
                    } else if (bill.discount > 0 && !isCancelled) {
                        Text(
                            text = stringResource(DesignR.string.bill_discount_pill, bill.discount),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.successDark,
                            maxLines = 1,
                        )
                    }
                }

                if (hasPendingUdhaar) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = onMarkPaid,
                            shape = RoundedCornerShape(DailyPlazaRadii.lg),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .alpha(if (isReadOnly) 0.45f else 1f)
                                .testTag(PosTestTags.BILLBOOK_MARK_PAID)
                                .then(
                                    if (isFirstPendingUdhaar) Modifier.spotlightTarget(PosSpotlightIds.BILLBOOK_UDHAAR_SETTLE_BTN)
                                    else Modifier,
                                ),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.mark_paid),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = if (isFirstPendingUdhaar) {
                                Modifier.spotlightTarget(PosSpotlightIds.BILLBOOK_UDHAAR_REMIND_ROW)
                            } else {
                                Modifier
                            },
                        ) {
                            CompactReminderIconButton(
                                icon = WhatsAppVectorIcon,
                                contentDescription = stringResource(DesignR.string.action_whatsapp),
                                tint = ext.success,
                                onClick = { onSendReminder(ReminderChannel.WHATSAPP, reminderMsg) },
                            )
                            CompactReminderIconButton(
                                icon = PosIcons.PhoneCall,
                                contentDescription = stringResource(DesignR.string.action_call),
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = { onSendReminder(ReminderChannel.CALL, reminderMsg) },
                            )
                            CompactReminderIconButton(
                                icon = PosIcons.MessageSquareText,
                                contentDescription = stringResource(DesignR.string.action_sms),
                                tint = ext.info,
                                onClick = { onSendReminder(ReminderChannel.SMS, reminderMsg) },
                            )
                        }
                    }
                }
            }

            // 1B. Card Footer Summary + Expand Toggle Strip (high-contrast slate tint)
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (expanded) Color(0xFFE2E8F0) else Color(0xFFF1F5F9))
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = PosIcons.Package,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(DesignR.string.items_pieces_summary, bill.items.size, totalPieces),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = ext.onSurfaceStrong,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(if (expanded) DesignR.string.hide_details else DesignR.string.view_details),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = if (expanded) PosIcons.ChevronUp else PosIcons.ChevronDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // 3. Expanded Detail Body
            if (expanded) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    bill.items.forEach { line ->
                        val catalogItem = line.itemId?.let { catalogById[it] }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProductThumbnail(
                                iconKey = line.iconKey ?: catalogItem?.iconKey ?: "box",
                                contentDescription = line.itemName,
                                size = 38.dp,
                                cornerRadius = DailyPlazaRadii.lg,
                                localImagePath = line.localImagePath ?: catalogItem?.localImagePath,
                                imageUrl = line.imageUrl ?: catalogItem?.imageUrl,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = line.itemName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "₹${line.rate} × ${line.qty}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${line.lineTotal}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (line.returnedQty > 0) {
                                    Text(
                                        text = stringResource(DesignR.string.returned_qty_badge, line.returnedQty),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = ext.errorDark,
                                    )
                                }
                            }
                        }
                    }

                    if (bill.discount > 0 || bill.returnedTotal > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        if (bill.discount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(stringResource(DesignR.string.bill_discount_line), style = MaterialTheme.typography.labelMedium)
                                Text("-₹${bill.discount}", style = MaterialTheme.typography.labelMedium, color = ext.successDark)
                            }
                        }
                        if (bill.returnedTotal > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(stringResource(DesignR.string.bill_returned_line), style = MaterialTheme.typography.labelMedium)
                                Text("-₹${bill.returnedTotal}", style = MaterialTheme.typography.labelMedium, color = ext.errorDark)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onShare(shareText) },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = ext.onSurfaceStrong,
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Icon(PosIcons.Share2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = stringResource(DesignR.string.action_share),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(start = 4.dp),
                                maxLines = 1,
                            )
                        }
                        if (returnsEnabled && !isCancelled) {
                            OutlinedButton(
                                onClick = onReturn,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                border = BorderStroke(1.dp, ext.warningBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ext.warningContainer,
                                    contentColor = ext.warningDark,
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .alpha(if (isReadOnly) 0.45f else 1f),
                            ) {
                                Icon(PosIcons.RotateCcw, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = stringResource(DesignR.string.action_return),
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(start = 4.dp),
                                    maxLines = 1,
                                )
                            }
                        }
                        if (!isCancelled) {
                            OutlinedButton(
                                onClick = onVoid,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                border = BorderStroke(1.dp, ext.errorBorderStrong),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = ext.errorDark,
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .alpha(if (isReadOnly) 0.45f else 1f),
                            ) {
                                Icon(PosIcons.Ban, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = stringResource(DesignR.string.action_void),
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(start = 4.dp),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactReminderIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.lg),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.32f)),
        modifier = modifier.size(42.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettleDueDialog(
    bill: Bill,
    minUnblockPct: Int,
    onConfirm: (PaymentMode, Int) -> Unit,
    onDismiss: () -> Unit,
    dueBills: List<Bill> = listOf(bill),
    initialAmount: Int = bill.udhaarAmt,
    isCustomerVerified: Boolean = false,
    showBackLeading: Boolean = false,
) {
    val ext = MaterialTheme.extendedColors
    var mode by rememberSaveable(bill.billId) { mutableStateOf(PaymentMode.CASH) }
    val effectiveBills = if (dueBills.isEmpty()) listOf(bill) else dueBills
    val maxDue = effectiveBills.sumOf { it.udhaarAmt }.coerceAtLeast(bill.udhaarAmt)
    val isMulti = effectiveBills.size > 1
    var amountInput by rememberSaveable(bill.billId, initialAmount, maxDue) { mutableStateOf(initialAmount.coerceIn(1, maxDue).toString()) }
    val rawAmount = amountInput.toIntOrNull() ?: 0
    val validAmt = rawAmount in 1..maxDue
    val isFull = rawAmount == maxDue
    val pctNow = if (maxDue > 0) ((rawAmount.toDouble() / maxDue) * 100.0).toInt().coerceIn(0, 100) else 0
    val remAfter = (maxDue - rawAmount).coerceAtLeast(0)
    val minRequired = PricingRules.minUnblockAmount(maxDue, minUnblockPct)
    val unlocks = validAmt && rawAmount >= minRequired
    val customerLabel = bill.customerName ?: stringResource(DesignR.string.walk_in_customer)

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        PosSheetScaffold(
            title = stringResource(DesignR.string.settle_due_title),
            subtitleContent = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosCustomerName(
                        name = customerLabel,
                        isVerified = isCustomerVerified,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconSize = 13.dp,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = if (isMulti) stringResource(DesignR.string.settle_total_due_prefix) else "• #${bill.billNo} •",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        softWrap = false,
                    )
                    Text(
                        text = "₹$maxDue",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = ext.errorDark,
                        softWrap = false,
                    )
                }
            },
            leading = {
                if (showBackLeading) {
                    PosSheetActionIcon(
                        icon = PosIcons.ArrowLeft,
                        contentDescription = stringResource(DesignR.string.close),
                        onClick = onDismiss,
                    )
                } else {
                    PosSheetHeaderIcon(icon = PosIcons.ReceiptIndianRupee)
                }
            },
            trailing = {
                PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                if (!showBackLeading) {
                    PosSheetQuietCloseButton(onClick = onDismiss)
                }
            },
            contentSpacing = 14.dp,
        ) {
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_bbs_step1_title),
                description = stringResource(DesignR.string.tutorial_bbs_step1_desc),
                tip = stringResource(DesignR.string.tutorial_bbs_step1_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.SETTLE_DUE),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_settle),
                onDismiss = { showSheetHelp = false },
            )

            // Payment Mode Row (Cash / UPI with Lucide icons)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.spotlightTarget(PosSpotlightIds.SHEET_SETTLE_MODE),
            ) {
                listOf(PaymentMode.CASH, PaymentMode.UPI).forEach { opt ->
                    val active = mode == opt
                    val activeColor = if (opt == PaymentMode.CASH) ext.success else ext.info
                    Surface(
                        onClick = { mode = opt },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = if (active) activeColor else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            width = if (active) 2.dp else 1.5.dp,
                            color = if (active) activeColor else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                imageVector = if (opt == PaymentMode.CASH) PosIcons.Banknote else PosIcons.QrCode,
                                contentDescription = null,
                                tint = if (active) Color.White else ext.onSurfaceStrong,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(if (opt == PaymentMode.CASH) DesignR.string.pay_cash else DesignR.string.pay_upi),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (active) Color.White else ext.onSurfaceStrong,
                            )
                        }
                    }
                }
            }

            // Amount Received Header + ₹ Input + Quick % Chips
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.spotlightTarget(PosSpotlightIds.SHEET_SETTLE_AMOUNT),
            ) {
                val pctLabel = when {
                    !validAmt -> ""
                    isFull -> stringResource(DesignR.string.settle_full_tag, pctNow)
                    else -> stringResource(DesignR.string.settle_partial_tag, pctNow)
                }
                PosOutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter { c -> c.isDigit() } },
                    label = stringResource(DesignR.string.settle_amount_hint),
                    placeholder = "≤₹$maxDue",
                    prefix = {
                        Text(
                            text = "₹ ",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = if (pctLabel.isNotEmpty()) {
                        {
                            Text(
                                text = pctLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.padding(end = 12.dp),
                            )
                        }
                    } else null,
                    isError = amountInput.isNotEmpty() && !validAmt,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                val quickOptions: List<Pair<Int, String>> = if (isMulti && initialAmount < maxDue) {
                    val halfBill = ceil(initialAmount * 0.5).toInt().coerceAtLeast(1)
                    buildList {
                        if (halfBill < initialAmount) add(halfBill to "₹$halfBill")
                        add(initialAmount to "#${bill.billNo}")
                        add(maxDue to stringResource(DesignR.string.settle_full))
                    }
                } else {
                    val step = when {
                        maxDue >= 1000 -> 250
                        maxDue >= 500 -> 100
                        maxDue >= 100 -> 50
                        else -> 10
                    }
                    buildList {
                        val c1 = step
                        val c2 = step * 2
                        if (c1 in 1 until maxDue) add(c1 to "₹$c1")
                        if (c2 in (c1 + 1) until maxDue) add(c2 to "₹$c2")
                        if (isEmpty() && maxDue > 1) {
                            val mid = ((maxDue / 2) / 5) * 5
                            if (mid in 1 until maxDue) add(mid to "₹$mid")
                        }
                        add(maxDue to stringResource(DesignR.string.settle_full))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickOptions.forEach { (valAmt, label) ->
                        val isSelected = rawAmount == valAmt
                        Surface(
                            onClick = { amountInput = valAmt.toString() },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else ext.onSurfaceStrong,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Dynamic Status Banner
            when {
                !validAmt -> {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, ext.errorBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.settle_invalid_amount, maxDue),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.errorDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }
                effectiveBills.any { it.isReminderBlocked } -> {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        color = if (unlocks) ext.successContainer.copy(alpha = 0.6f) else ext.warningContainer.copy(alpha = 0.75f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (unlocks) {
                                stringResource(DesignR.string.settle_unblock_ok, minRequired)
                            } else {
                                stringResource(DesignR.string.settle_unblock_needed, minRequired, minUnblockPct)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (unlocks) ext.successDark else ext.warningDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                false -> {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, ext.primaryBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.settle_remaining_info, remAfter),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            if (validAmt) {
                val allocations = buildList {
                    var rem = rawAmount
                    for (b in effectiveBills) {
                        if (rem <= 0) break
                        val applied = minOf(rem, b.udhaarAmt)
                        if (applied > 0) {
                            add(Triple(b.billNo, applied, (b.udhaarAmt - applied).coerceAtLeast(0)))
                            rem -= applied
                        }
                    }
                }
                if (allocations.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 2.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.settle_col_bill),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.onSurfaceMuted,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = stringResource(DesignR.string.settle_col_applied),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.onSurfaceMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = stringResource(DesignR.string.settle_col_left),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.onSurfaceMuted,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        allocations.forEach { (billNo, applied, left) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#$billNo",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "₹$applied",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "₹$left",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (left == 0) ext.successDark else ext.warningDark,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons: Rose Cancel (with X icon) + Confirm ₹Amount (with leading CircleCheck icon)
            Button(
                onClick = { if (validAmt) onConfirm(mode, rawAmount) },
                enabled = validAmt,
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mode == PaymentMode.CASH) ext.success else ext.info,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(top = 2.dp),
            ) {
                Icon(
                    imageVector = PosIcons.CircleCheck,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(18.dp),
                )
                Text(
                    text = if (validAmt) {
                        stringResource(DesignR.string.settle_confirm_amount, rawAmount)
                    } else {
                        stringResource(DesignR.string.settle_confirm)
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReturnSheet(
    bill: Bill,
    onConfirm: (Map<String, Int>, RefundMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val qtyMap = remember(bill.billId) { mutableStateMapOf<String, Int>() }
    var refundMode by rememberSaveable(bill.billId) { mutableStateOf(if (bill.udhaarAmt > 0) RefundMode.UDHAAR_ADJUST else RefundMode.CASH) }
    val totalRefund = bill.items.sumOf { (qtyMap[it.billItemId] ?: 0) * it.rate }

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        PosSheetScaffold(
            title = stringResource(DesignR.string.return_sheet_title),
            leading = { PosSheetHeaderIcon(icon = PosIcons.RotateCcw) },
            trailing = {
                PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                PosSheetQuietCloseButton(onClick = onDismiss)
            },
        ) {
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_bbs_step2_title),
                description = stringResource(DesignR.string.tutorial_bbs_step2_desc),
                tip = stringResource(DesignR.string.tutorial_bbs_step2_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.RETURN_ITEMS),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_return),
                onDismiss = { showSheetHelp = false },
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
            bill.items.forEachIndexed { idx, line ->
                val cur = qtyMap[line.billItemId] ?: 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (idx == 0) {
                                Modifier.spotlightTarget(PosSpotlightIds.SHEET_RETURN_ITEMS)
                            } else {
                                Modifier
                            },
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(line.itemName, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = stringResource(DesignR.string.return_max_qty, line.rate, line.netQty),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    PosQuantityStepper(
                        qty = cur,
                        onDecrement = { if (cur > 0) qtyMap[line.billItemId] = cur - 1 },
                        onIncrement = { if (cur < line.netQty) qtyMap[line.billItemId] = cur + 1 },
                        decrementEnabled = cur > 0,
                        incrementEnabled = cur < line.netQty,
                    )
                }
            }
            }
            Text(
                stringResource(DesignR.string.return_refund_mode),
                style = MaterialTheme.typography.labelMedium,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_RETURN_REFUND),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    RefundMode.CASH to DesignR.string.pay_cash,
                    RefundMode.UPI to DesignR.string.pay_upi,
                    RefundMode.UDHAAR_ADJUST to DesignR.string.return_mode_udhaar,
                ).forEach { (m, labelRes) ->
                    val active = refundMode == m
                    val activeColor = when (m) {
                        RefundMode.CASH -> ext.success
                        RefundMode.UPI -> ext.info
                        RefundMode.UDHAAR_ADJUST -> ext.warning
                    }
                    Surface(
                        onClick = { refundMode = m },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = if (active) activeColor else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            Button(
                onClick = { onConfirm(qtyMap.toMap(), refundMode) },
                enabled = totalRefund > 0,
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(stringResource(DesignR.string.return_confirm_cta, totalRefund))
            }
        }
    }
}

@Composable
private fun VoidConfirmAlert(
    billNo: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    PosDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = RoundedCornerShape(DailyPlazaRadii.sheetTop),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = stringResource(DesignR.string.void_confirm_title, billNo),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(DesignR.string.void_confirm_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(DesignR.string.cancel), style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(DesignR.string.void_confirm_cta), style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        }
    }
}
