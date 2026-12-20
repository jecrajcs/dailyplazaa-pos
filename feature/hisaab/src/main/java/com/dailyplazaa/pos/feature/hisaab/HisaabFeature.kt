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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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
    val overdueCount: Int = 0,
    val dueRows: List<PendingDueRow> = emptyList(),
    val uncataloguedItems: List<UncataloguedSoldItem> = emptyList(),
)

@HiltViewModel
class HisaabViewModel @Inject constructor(
    private val repository: PosRepositoryPort,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HisaabUiState())
    val uiState: StateFlow<HisaabUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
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
                    overdueCount = pending.count { it.isOverdue(now) },
                    dueRows = pending.take(3).map { bill ->
                        PendingDueRow(
                            billNo = bill.billNo,
                            customerName = bill.customerName,
                            dueAmount = bill.udhaarAmt,
                            isOverdue = bill.isOverdue(now),
                        )
                    },
                    uncataloguedItems = uncatalogued,
                )
            }.collect { _uiState.value = it }
        }
    }

    fun saveUncataloguedToCatalog() {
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
) {
    val ext = MaterialTheme.extendedColors
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.82f).dp

    PosModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .heightIn(max = maxHeight)
            .testTag(PosTestTags.HISAAB_SHEET),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(DesignR.string.hisaab_title),
                style = MaterialTheme.typography.titleLarge,
            )

            // 1. Uncatalogued Sold Items Card
            if (state.uncataloguedItems.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = ext.warningContainer,
                    border = BorderStroke(1.dp, ext.warningBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(DesignR.string.hisaab_uncatalogued_title, state.uncataloguedItems.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.warningDark,
                            )
                            Text(
                                text = stringResource(DesignR.string.hisaab_uncatalogued_desc),
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.warningDark.copy(alpha = 0.8f),
                            )
                        }
                        Button(
                            onClick = onSaveUncatalogued,
                            colors = ButtonDefaults.buttonColors(containerColor = ext.warning),
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                        ) {
                            Text(stringResource(DesignR.string.hisaab_save_one_tap), style = MaterialTheme.typography.labelMedium)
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
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.hisaab_today_sale),
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.successDark,
                        )
                        Text(
                            text = "₹${state.todayCash + state.todayUpi + state.todayCredit}",
                            style = MaterialTheme.typography.titleLarge,
                            color = ext.successDark,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HisaabTile(stringResource(DesignR.string.pay_cash), "₹${state.todayCash}", ext.successDark, Modifier.weight(1f))
                        HisaabTile(stringResource(DesignR.string.pay_upi), "₹${state.todayUpi}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        HisaabTile(stringResource(DesignR.string.hisaab_today_credit), "₹${state.todayCredit}", ext.errorDark, Modifier.weight(1f))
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
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.hisaab_pending_udhaar),
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.errorOnContainer,
                        )
                        Text(
                            text = "₹${state.pendingToday + state.pendingOlder}",
                            style = MaterialTheme.typography.titleLarge,
                            color = ext.errorDark,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HisaabTile(stringResource(DesignR.string.hisaab_today_label), "₹${state.pendingToday}", ext.errorDark, Modifier.weight(1f))
                        HisaabTile(stringResource(DesignR.string.hisaab_older_label), "₹${state.pendingOlder}", ext.errorOnContainer, Modifier.weight(1f))
                    }
                    if (state.dueRows.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            state.dueRows.forEach { row ->
                                Surface(
                                    onClick = onRemindOverdue,
                                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (row.isOverdue) ext.errorBorderStrong else ext.errorBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "#${row.billNo} • ${row.customerName ?: stringResource(DesignR.string.walk_in_customer)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = "₹${row.dueAmount}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (row.isOverdue) ext.errorDark else ext.warningDark,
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
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.hisaab_remind_overdue),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HisaabTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(modifier = Modifier.padding(top = 2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = valueColor,
                )
            }
        }
    }
}
