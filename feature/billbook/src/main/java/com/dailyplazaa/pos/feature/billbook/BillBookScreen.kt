package com.dailyplazaa.pos.feature.billbook

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.window.Dialog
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.Bill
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
fun BillBookScreen(
    state: BillBookUiState,
    onIntent: (BillBookIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = MaterialTheme.extendedColors
    val nowEpoch = remember(state.allBills) { System.currentTimeMillis() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Region 3A — Fixed Filter Header (Outside LazyColumn, never scrolls)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChipButton(
                        label = stringResource(DesignR.string.filter_all, state.allCount),
                        active = state.filter == BillFilter.ALL,
                        activeBg = MaterialTheme.colorScheme.inverseSurface,
                        inactiveBg = MaterialTheme.colorScheme.surface,
                        inactiveText = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = { onIntent(BillBookIntent.SetFilter(BillFilter.ALL)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag(PosTestTags.BILLBOOK_FILTER_ALL),
                    )
                    FilterChipButton(
                        label = stringResource(DesignR.string.filter_credit, state.creditCount),
                        active = state.filter == BillFilter.CREDIT,
                        activeBg = MaterialTheme.colorScheme.error,
                        inactiveBg = MaterialTheme.colorScheme.errorContainer,
                        inactiveText = ext.errorDark,
                        onClick = { onIntent(BillBookIntent.SetFilter(BillFilter.CREDIT)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag(PosTestTags.BILLBOOK_FILTER_CREDIT),
                    )
                    FilterChipButton(
                        label = stringResource(DesignR.string.filter_cash, state.cashCount),
                        active = state.filter == BillFilter.CASH,
                        activeBg = ext.success,
                        inactiveBg = ext.successContainer,
                        inactiveText = ext.successDark,
                        onClick = { onIntent(BillBookIntent.SetFilter(BillFilter.CASH)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag(PosTestTags.BILLBOOK_FILTER_CASH),
                    )
                    FilterChipButton(
                        label = stringResource(DesignR.string.filter_upi, state.upiCount),
                        active = state.filter == BillFilter.UPI,
                        activeBg = MaterialTheme.colorScheme.primary,
                        inactiveBg = MaterialTheme.colorScheme.primaryContainer,
                        inactiveText = MaterialTheme.colorScheme.primary,
                        onClick = { onIntent(BillBookIntent.SetFilter(BillFilter.UPI)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag(PosTestTags.BILLBOOK_FILTER_UPI),
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        // Region 3B — Scrollable Bill List
        if (state.filteredBills.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            ) {
                Text(
                    text = stringResource(DesignR.string.empty_bills_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(DesignR.string.empty_bills_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
                items(state.filteredBills, key = { it.billId }) { bill ->
                    BillCard(
                        bill = bill,
                        expanded = state.expandedBillId == bill.billId,
                        nowEpoch = nowEpoch,
                        minUnblockPct = state.minUnblockPct,
                        shopName = state.shopName,
                        returnsEnabled = state.returnsEnabled,
                        onToggleExpand = { onIntent(BillBookIntent.ToggleExpand(bill.billId)) },
                        onMarkPaid = { onIntent(BillBookIntent.OpenSettle(bill)) },
                        onSendReminder = { ch, msg -> onIntent(BillBookIntent.SendReminder(bill, ch, msg)) },
                        onShare = { text -> onIntent(BillBookIntent.ShareBill(bill, text)) },
                        onReturn = { onIntent(BillBookIntent.OpenReturn(bill)) },
                        onVoid = { onIntent(BillBookIntent.OpenVoid(bill)) },
                    )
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
private fun FilterChipButton(
    label: String,
    active: Boolean,
    activeBg: Color,
    inactiveBg: Color,
    inactiveText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = if (active) activeBg else inactiveBg,
        border = BorderStroke(1.dp, if (active) activeBg else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (active) Color.White else inactiveText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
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
    onToggleExpand: () -> Unit,
    onMarkPaid: () -> Unit,
    onSendReminder: (ReminderChannel, String) -> Unit,
    onShare: (String) -> Unit,
    onReturn: () -> Unit,
    onVoid: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val isCancelled = bill.status == BillStatus.CANCELLED
    val isOverdue = bill.isOverdue(nowEpoch)
    val timeLabel = remember(bill.createdAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(bill.createdAt))
    }
    val customerLabel = bill.customerName ?: stringResource(DesignR.string.walk_in_customer)
    val reminderMsg = stringResource(DesignR.string.reminder_message_template, customerLabel, bill.billNo, bill.udhaarAmt, shopName)
    val shareItems = bill.items.joinToString("\n") { "- ${it.itemName} ×${it.qty} = ₹${it.lineTotal}" }
    val shareText = stringResource(DesignR.string.share_bill_template, bill.billNo, shopName, shareItems, bill.netTotal, bill.mode.name)

    val (modeBg, modeFg, modeLabel) = when (bill.mode) {
        PaymentMode.CASH -> Triple(ext.successContainer, ext.successDark, stringResource(DesignR.string.pay_cash))
        PaymentMode.UPI -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, stringResource(DesignR.string.pay_upi))
        PaymentMode.CREDIT -> Triple(MaterialTheme.colorScheme.errorContainer, ext.errorDark, stringResource(DesignR.string.pay_credit))
        PaymentMode.SPLIT -> Triple(ext.warningContainer, ext.warningDark, stringResource(DesignR.string.pay_split))
    }

    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isOverdue) ext.errorBorderStrong else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(DailyPlazaRadii.md))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "#${bill.billNo}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = customerLabel,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        if (bill.discount > 0) {
                            Text(
                                text = "₹${bill.subtotal}",
                                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = ext.onSurfaceMuted,
                            )
                        }
                        Text(
                            text = "₹${bill.netTotal}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                textDecoration = if (isCancelled) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DailyPlazaRadii.md))
                            .background(modeBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = if (isCancelled) stringResource(DesignR.string.bill_status_cancelled) else modeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = modeFg,
                        )
                    }
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.onSurfaceMuted,
                    )
                }

                if (bill.udhaarAmt > 0 && !isCancelled) {
                    val daysDiff = bill.dueDateEpoch?.let {
                        ((it - nowEpoch) / (24L * 60L * 60L * 1000L)).toInt()
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val badgeText = when {
                            isOverdue && daysDiff != null -> stringResource(DesignR.string.due_overdue_days, kotlin.math.abs(daysDiff).coerceAtLeast(1))
                            daysDiff == 0 -> stringResource(DesignR.string.due_today)
                            daysDiff != null -> stringResource(DesignR.string.due_in_days, daysDiff)
                            else -> stringResource(DesignR.string.due_today)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isOverdue) MaterialTheme.colorScheme.errorContainer else ext.warningContainer)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isOverdue) ext.errorDark else ext.warningDark,
                            )
                        }
                        Text(
                            text = stringResource(DesignR.string.remaining_due, bill.udhaarAmt),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.errorDark,
                        )
                    }
                }
            }

            // 2. Overdue / Due Action Strip
            if (bill.udhaarAmt > 0 && !isCancelled && (isOverdue || expanded)) {
                HorizontalDivider(thickness = 1.dp, color = ext.errorBorder)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (bill.isReminderBlocked) {
                                stringResource(DesignR.string.reminders_blocked, bill.reminderCount)
                            } else {
                                stringResource(DesignR.string.reminders_sent, bill.reminderCount)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.errorOnContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            onClick = onMarkPaid,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag(PosTestTags.BILLBOOK_MARK_PAID),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.mark_paid),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    if (bill.isReminderBlocked) {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, ext.errorBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.blocked_banner_desc, minUnblockPct),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.errorDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReminderButton(
                            label = stringResource(DesignR.string.action_call),
                            icon = Icons.Outlined.Call,
                            bg = MaterialTheme.colorScheme.primary,
                            onClick = { onSendReminder(ReminderChannel.CALL, reminderMsg) },
                            modifier = Modifier.weight(1f),
                        )
                        ReminderButton(
                            label = stringResource(DesignR.string.action_whatsapp),
                            icon = Icons.Outlined.ChatBubbleOutline,
                            bg = ext.success,
                            onClick = { onSendReminder(ReminderChannel.WHATSAPP, reminderMsg) },
                            modifier = Modifier.weight(1f),
                        )
                        ReminderButton(
                            label = stringResource(DesignR.string.action_sms),
                            icon = Icons.Outlined.Sms,
                            bg = ext.info,
                            onClick = { onSendReminder(ReminderChannel.SMS, reminderMsg) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 3. Expanded Detail Body
            if (expanded) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    bill.items.forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = line.itemName, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = "₹${line.rate} × ${line.qty}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "₹${line.lineTotal}", style = MaterialTheme.typography.labelLarge)
                                if (line.returnedQty > 0) {
                                    Text(
                                        text = stringResource(DesignR.string.returned_qty_badge, line.returnedQty),
                                        style = MaterialTheme.typography.labelSmall,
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
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(stringResource(DesignR.string.action_share), modifier = Modifier.padding(start = 4.dp), maxLines = 1)
                        }
                        if (returnsEnabled && !isCancelled) {
                            OutlinedButton(
                                onClick = onReturn,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp),
                            ) {
                                Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(stringResource(DesignR.string.action_return), modifier = Modifier.padding(start = 4.dp), maxLines = 1)
                            }
                        }
                        if (!isCancelled) {
                            OutlinedButton(
                                onClick = onVoid,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                border = BorderStroke(1.dp, ext.errorBorderStrong),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.errorDark),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp),
                            ) {
                                Icon(Icons.Outlined.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(stringResource(DesignR.string.action_void), modifier = Modifier.padding(start = 4.dp), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderButton(
    label: String,
    icon: ImageVector,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = bg,
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = Color.White, maxLines = 1)
        }
    }
}

@Composable
private fun SettleDueDialog(
    bill: Bill,
    minUnblockPct: Int,
    onConfirm: (PaymentMode, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    var mode by remember { mutableStateOf(PaymentMode.CASH) }
    var amountInput by remember { mutableStateOf(bill.udhaarAmt.toString()) }
    val amount = (amountInput.toIntOrNull() ?: 0).coerceIn(0, bill.udhaarAmt)
    val minRequired = PricingRules.minUnblockAmount(bill.udhaarAmt, minUnblockPct)
    val unlocks = amount >= minRequired

    Dialog(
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
                .padding(horizontal = 20.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(DesignR.string.settle_due_title), style = MaterialTheme.typography.titleLarge)
                    Text("#${bill.billNo} • ₹${bill.udhaarAmt}", style = MaterialTheme.typography.labelLarge, color = ext.errorDark)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(PaymentMode.CASH, PaymentMode.UPI).forEach { opt ->
                        val active = mode == opt
                        val color = if (opt == PaymentMode.CASH) ext.success else MaterialTheme.colorScheme.primary
                        Surface(
                            onClick = { mode = opt },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (active) color else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(if (opt == PaymentMode.CASH) DesignR.string.pay_cash else DesignR.string.pay_upi),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter { c -> c.isDigit() } },
                    label = { Text(stringResource(DesignR.string.settle_amount_hint)) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(20, 30, 50, 100).forEach { pct ->
                        val valAmt = if (pct == 100) bill.udhaarAmt else ceil(bill.udhaarAmt * pct / 100.0).toInt()
                        Surface(
                            onClick = { amountInput = valAmt.toString() },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (pct == 100) stringResource(DesignR.string.settle_full) else "$pct%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = if (unlocks) ext.successContainer else ext.warningContainer,
                    border = BorderStroke(1.dp, if (unlocks) ext.successBorder else ext.warningBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (unlocks) {
                            stringResource(DesignR.string.settle_unblock_ok, minRequired)
                        } else {
                            stringResource(DesignR.string.settle_unblock_needed, minRequired, minUnblockPct)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (unlocks) ext.successDark else ext.warningDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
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
                        onClick = { if (amount > 0) onConfirm(mode, amount) },
                        enabled = amount > 0,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(DesignR.string.settle_confirm), style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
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
    val qtyMap = remember(bill.billId) { mutableStateMapOf<String, Int>() }
    var refundMode by remember { mutableStateOf(if (bill.udhaarAmt > 0) RefundMode.UDHAAR_ADJUST else RefundMode.CASH) }
    val totalRefund = bill.items.sumOf { (qtyMap[it.billItemId] ?: 0) * it.rate }

    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(DesignR.string.return_sheet_title), style = MaterialTheme.typography.titleLarge)
            bill.items.forEach { line ->
                val cur = qtyMap[line.billItemId] ?: 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = { if (cur > 0) qtyMap[line.billItemId] = cur - 1 },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(44.dp),
                        ) { Box(contentAlignment = Alignment.Center) { Text("−", fontWeight = FontWeight.ExtraBold) } }
                        Text("$cur", style = MaterialTheme.typography.titleMedium)
                        Surface(
                            onClick = { if (cur < line.netQty) qtyMap[line.billItemId] = cur + 1 },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp),
                        ) { Box(contentAlignment = Alignment.Center) { Text("+", color = Color.White, fontWeight = FontWeight.ExtraBold) } }
                    }
                }
            }
            Text(stringResource(DesignR.string.return_refund_mode), style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    RefundMode.CASH to DesignR.string.pay_cash,
                    RefundMode.UPI to DesignR.string.pay_upi,
                    RefundMode.UDHAAR_ADJUST to DesignR.string.return_mode_udhaar,
                ).forEach { (m, labelRes) ->
                    val active = refundMode == m
                    Surface(
                        onClick = { refundMode = m },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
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
    Dialog(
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
