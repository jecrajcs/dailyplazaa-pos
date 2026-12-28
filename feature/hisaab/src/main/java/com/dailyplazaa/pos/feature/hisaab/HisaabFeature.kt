package com.dailyplazaa.pos.feature.hisaab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetInlineHelpCard
import com.dailyplazaa.pos.core.designsystem.components.PosSheetTourId
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.buildSheetSpotlightSteps
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.UncataloguedSoldItem
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

data class PendingDueRow(
    val billNo: Int,
    val customerName: String?,
    val dueAmount: Int,
    val isOverdue: Boolean,
)

data class HisaabUiState(
    val todayCash: Int = 0,
    val todayUpi: Int = 0,
    val todayCredit: Int = 0,
    val pendingToday: Int = 0,
    val pendingOlder: Int = 0,
    val totalPendingBillCount: Int = 0,
    val overdueCount: Int = 0,
    val dueRows: List<PendingDueRow> = emptyList(),
    val uncataloguedItems: List<UncataloguedSoldItem> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HisaabViewModel @Inject constructor(
    private val repository: PosRepositoryPort,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HisaabUiState())
    val uiState: StateFlow<HisaabUiState> = _uiState.asStateFlow()

    private val _isActive = MutableStateFlow(false)

    fun setActive(active: Boolean) {
        _isActive.value = active
    }

    init {
        viewModelScope.launch {
            _isActive
                .flatMapLatest { active ->
                    if (!active) {
                        emptyFlow()
                    } else {
                        combine(
                            repository.observeBills(),
                            repository.observeUncataloguedSoldItems(),
                        ) { bills, uncatalogued ->
                val startOfDay = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val now = System.currentTimeMillis()
                val active = bills.filter { it.status == BillStatus.ACTIVE }
                val todayBills = active.filter { it.createdAt >= startOfDay }
                val pending = active.filter { it.udhaarAmt > 0 }

                HisaabUiState(
                    todayCash = todayBills.sumOf { it.cashAmt },
                    todayUpi = todayBills.sumOf { it.upiAmt },
                    todayCredit = todayBills.sumOf { it.udhaarAmt },
                    pendingToday = pending.filter { it.createdAt >= startOfDay }.sumOf { it.udhaarAmt },
                    pendingOlder = pending.filter { it.createdAt < startOfDay }.sumOf { it.udhaarAmt },
                    totalPendingBillCount = pending.size,
                    overdueCount = pending.count { it.isOverdue(now) },
                    dueRows = pending.map { bill ->
                        PendingDueRow(
                            billNo = bill.billNo,
                            customerName = bill.customerName,
                            dueAmount = bill.udhaarAmt,
                            isOverdue = bill.isOverdue(now),
                        )
                    },
                    uncataloguedItems = uncatalogued,
                )
                        }
                    }
                }
                .flowOn(Dispatchers.Default)
                .collect { _uiState.value = it }
        }
    }

    private var isReadOnly: Boolean = false

    fun setReadOnly(readOnly: Boolean) {
        isReadOnly = readOnly
    }

    fun saveUncataloguedToCatalog() {
        if (isReadOnly) return
        viewModelScope.launch {
            _uiState.value.uncataloguedItems.forEach { item ->
                repository.upsertCatalogItem(
                    CatalogItem(
                        itemId = UUID.randomUUID().toString(),
                        name = item.itemName,
                        rate = item.rate,
                        iconKey = "box",
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HisaabSheet(
    state: HisaabUiState,
    onSaveUncatalogued: () -> Unit,
    onRemindOverdue: () -> Unit,
    onDismiss: () -> Unit,
    isReadOnly: Boolean = false,
    onReadOnlyBlocked: (String) -> Unit = {},
) {
    val ext = MaterialTheme.extendedColors
    val actionSaveCatalog = stringResource(DesignR.string.read_only_action_save_catalog)
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.82f).dp

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .heightIn(max = maxHeight)
            .testTag(PosTestTags.HISAAB_SHEET),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
                    Text(
                        text = stringResource(DesignR.string.hisaab_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(DesignR.string.hisaab_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.close_short),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_hisaab_step2_title),
                description = stringResource(DesignR.string.tutorial_hisaab_step2_desc),
                tip = stringResource(DesignR.string.tutorial_hisaab_step2_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.HISAAB),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_hisaab),
                onDismiss = { showSheetHelp = false },
            )

            // 1. Uncatalogued Sold Items Amber Card
            if (state.uncataloguedItems.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = ext.warningContainer,
                    border = BorderStroke(1.dp, ext.warningBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 60.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.hisaab_uncatalogued_title, state.uncataloguedItems.size),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.warningDark,
                            )
                            Text(
                                text = stringResource(DesignR.string.hisaab_uncatalogued_desc),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = ext.warningDark.copy(alpha = 0.85f),
                            )
                        }
                        Button(
                            onClick = { if (isReadOnly) onReadOnlyBlocked(actionSaveCatalog) else onSaveUncatalogued() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .alpha(if (isReadOnly) 0.45f else 1f),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.hisaab_save_one_tap),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            )
                        }
                    }
                }
            }

            // 2. Today Sale Card
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = ext.successContainer,
                border = BorderStroke(1.dp, ext.successBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .spotlightTarget(PosSpotlightIds.SHEET_HISAAB_BODY),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.hisaab_today_sale),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ext.successDark,
                        )
                        Text(
                            text = "₹${state.todayCash + state.todayUpi + state.todayCredit}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = ext.successDark,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HisaabTile(
                            label = stringResource(DesignR.string.pay_cash),
                            value = "₹${state.todayCash}",
                            valueColor = ext.successDark,
                            borderColor = ext.successBorder,
                            modifier = Modifier
                                .weight(1f)
                                .spotlightTarget(PosSpotlightIds.SHEET_HISAAB_CASH),
                        )
                        HisaabTile(
                            label = stringResource(DesignR.string.pay_upi),
                            value = "₹${state.todayUpi}",
                            valueColor = MaterialTheme.colorScheme.primary,
                            borderColor = ext.primaryBorder,
                            modifier = Modifier
                                .weight(1f)
                                .spotlightTarget(PosSpotlightIds.SHEET_HISAAB_UPI),
                        )
                        HisaabTile(
                            label = stringResource(DesignR.string.hisaab_today_credit),
                            value = "₹${state.todayCredit}",
                            valueColor = ext.errorDark,
                            borderColor = ext.errorBorder,
                            modifier = Modifier
                                .weight(1f)
                                .spotlightTarget(PosSpotlightIds.SHEET_HISAAB_CREDIT),
                        )
                    }
                }
            }

            // 3. Pending Udhaar Card
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, ext.errorBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .spotlightTarget(PosSpotlightIds.SHEET_HISAAB_PENDING_UDHAAR),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(DesignR.string.hisaab_pending_udhaar_count, state.totalPendingBillCount),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ext.errorOnContainer,
                            )
                            Text(
                                text = "₹${state.pendingToday + state.pendingOlder}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.errorDark,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HisaabInlinePill(
                                label = stringResource(DesignR.string.hisaab_today_label),
                                value = "₹${state.pendingToday}",
                                valueColor = ext.errorDark,
                                border = ext.errorBorder,
                                modifier = Modifier.weight(1f),
                            )
                            HisaabInlinePill(
                                label = stringResource(DesignR.string.hisaab_older_label),
                                value = "₹${state.pendingOlder}",
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                border = ext.errorBorder,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    if (state.dueRows.isNotEmpty()) {
                        Text(
                            text = stringResource(DesignR.string.hisaab_who_owes),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.errorOnContainer.copy(alpha = 0.85f),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.dueRows.forEach { row ->
                                Surface(
                                    onClick = onRemindOverdue,
                                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (row.isOverdue) ext.errorBorderStrong else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = row.customerName ?: stringResource(DesignR.string.walk_in_customer),
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "#${row.billNo}" + if (row.isOverdue) " • " + stringResource(DesignR.string.due_overdue_days, 1) else "",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (row.isOverdue) FontWeight.Bold else FontWeight.Normal,
                                                ),
                                                color = if (row.isOverdue) ext.errorDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Text(
                                            text = "₹${row.dueAmount}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (row.isOverdue) ext.errorDark else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Button(
                        onClick = onRemindOverdue,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .spotlightTarget(PosSpotlightIds.SHEET_HISAAB_VIEW_ALL_CREDIT),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (state.overdueCount > 0) {
                                Text(
                                    text = "🔔",
                                    fontSize = 15.sp,
                                )
                            }
                            Text(
                                text = if (state.overdueCount > 0) {
                                    stringResource(DesignR.string.hisaab_remind_overdue_count, state.overdueCount)
                                } else {
                                    stringResource(DesignR.string.hisaab_view_all_credit)
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Icon(
                                imageVector = PosIcons.ArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HisaabInlinePill(
    label: String,
    value: String,
    valueColor: Color,
    border: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, border),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = valueColor,
            )
        }
    }
}

@Composable
private fun HisaabTile(
    label: String,
    value: String,
    valueColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = valueColor,
                maxLines = 1,
            )
        }
    }
}
