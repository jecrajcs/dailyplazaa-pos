package com.dailyplazaa.pos.feature.billbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.RefundMode
import com.dailyplazaa.pos.core.domain.model.ReminderChannel
import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import com.dailyplazaa.pos.core.domain.ports.RemoteConfigPort
import com.dailyplazaa.pos.core.domain.ports.ShareExportPort
import com.dailyplazaa.pos.core.domain.usecase.RecordReturnUseCase
import com.dailyplazaa.pos.core.domain.usecase.SettleDueUseCase
import com.dailyplazaa.pos.core.domain.usecase.VoidBillUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class BillFilter {
    ALL,
    CREDIT,
    CASH,
    UPI,
}

data class BillBookUiState(
    val allBills: List<Bill> = emptyList(),
    val filter: BillFilter = BillFilter.ALL,
    val searchQuery: String = "",
    val expandedBillId: String? = null,
    val settleTarget: Bill? = null,
    val returnTarget: Bill? = null,
    val voidTarget: Bill? = null,
    val minUnblockPct: Int = 30,
    val includeSmsLink: Boolean = true,
    val shopName: String = "Daily Plazaa POS",
    val returnsEnabled: Boolean = true,
    val catalogById: Map<String, CatalogItem> = emptyMap(),
) {
    val allCount: Int get() = allBills.size
    val creditCount: Int get() = allBills.count { it.udhaarAmt > 0 && it.status.name == "ACTIVE" }
    val cashCount: Int get() = allBills.count { it.mode == PaymentMode.CASH }
    val upiCount: Int get() = allBills.count { it.mode == PaymentMode.UPI }

    val filteredBills: List<Bill>
        get() {
            val byFilter = when (filter) {
                BillFilter.ALL -> allBills
                BillFilter.CREDIT -> allBills.filter { it.udhaarAmt > 0 || it.mode == PaymentMode.CREDIT }
                BillFilter.CASH -> allBills.filter { it.mode == PaymentMode.CASH || (it.mode == PaymentMode.SPLIT && it.cashAmt > 0) }
                BillFilter.UPI -> allBills.filter { it.mode == PaymentMode.UPI || (it.mode == PaymentMode.SPLIT && it.upiAmt > 0) }
            }
            val q = searchQuery.trim().lowercase().removePrefix("#")
            if (q.isEmpty()) return byFilter
            return byFilter.filter { bill ->
                bill.billNo.toString().contains(q) ||
                    (bill.customerName?.lowercase()?.contains(q) == true) ||
                    (bill.customerPhone?.contains(q) == true) ||
                    bill.items.any { it.itemName.lowercase().contains(q) }
            }
        }
}

sealed interface BillBookIntent {
    data class SetFilter(val filter: BillFilter) : BillBookIntent
    data class SetSearch(val query: String) : BillBookIntent
    data class ToggleExpand(val billId: String) : BillBookIntent
    data class OpenSettle(val bill: Bill?) : BillBookIntent
    data class ConfirmSettle(val bill: Bill, val mode: PaymentMode, val amount: Int) : BillBookIntent
    data class OpenReturn(val bill: Bill?) : BillBookIntent
    data class ConfirmReturn(val bill: Bill, val qtyByLine: Map<String, Int>, val refundMode: RefundMode) : BillBookIntent
    data class OpenVoid(val bill: Bill?) : BillBookIntent
    data class ConfirmVoid(val bill: Bill) : BillBookIntent
    data class SendReminder(val bill: Bill, val channel: ReminderChannel, val message: String) : BillBookIntent
    data class ShareBill(val bill: Bill, val text: String) : BillBookIntent
}

sealed interface BillBookEffect {
    data class DueSettled(val amount: Int) : BillBookEffect
    data object ReturnRecorded : BillBookEffect
    data class BillVoided(val billNo: Int) : BillBookEffect
    data object NoPhone : BillBookEffect
    data object AppUnavailable : BillBookEffect
}

@HiltViewModel
class BillBookViewModel @Inject constructor(
    private val repository: PosRepositoryPort,
    private val analytics: AnalyticsPort,
    private val shareExport: ShareExportPort,
    remoteConfig: RemoteConfigPort,
) : ViewModel() {

    private val settleDue = SettleDueUseCase(repository, analytics)
    private val voidBill = VoidBillUseCase(repository, analytics)
    private val recordReturn = RecordReturnUseCase(repository)

    private val _uiState = MutableStateFlow(
        BillBookUiState(returnsEnabled = true || remoteConfig.isReturnsV11Enabled()),
    )
    val uiState: StateFlow<BillBookUiState> = _uiState.asStateFlow()

    private var isReadOnly: Boolean = false

    fun setReadOnly(readOnly: Boolean) {
        isReadOnly = readOnly
    }

    private val _effects = MutableSharedFlow<BillBookEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<BillBookEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                combine(
                    repository.observeBills(),
                    repository.observeSettings(),
                    repository.observeShop(),
                ) { bills, settings, shop -> Triple(bills, settings, shop) },
                repository.observeCatalog(),
            ) { (bills, settings, shop), catalog ->
                Pair(Triple(bills, settings, shop), catalog.associateBy { it.itemId })
            }.collect { (triple, byId) ->
                val (bills, settings, shop) = triple
                _uiState.update { state ->
                    state.copy(
                        allBills = bills,
                        minUnblockPct = settings.minUnblockPct,
                        includeSmsLink = settings.includeSmsLink,
                        shopName = shop.displayName.ifBlank { "Daily Plazaa POS" },
                        catalogById = byId,
                    )
                }
            }
        }
    }

    fun onIntent(intent: BillBookIntent) {
        if (isReadOnly && (
                (intent is BillBookIntent.OpenSettle && intent.bill != null) ||
                intent is BillBookIntent.ConfirmSettle ||
                (intent is BillBookIntent.OpenReturn && intent.bill != null) ||
                intent is BillBookIntent.ConfirmReturn ||
                (intent is BillBookIntent.OpenVoid && intent.bill != null) ||
                intent is BillBookIntent.ConfirmVoid
            )
        ) {
            return
        }
        when (intent) {
            is BillBookIntent.SetFilter -> _uiState.update { it.copy(filter = intent.filter) }
            is BillBookIntent.SetSearch -> _uiState.update { it.copy(searchQuery = intent.query) }
            is BillBookIntent.ToggleExpand -> _uiState.update {
                it.copy(expandedBillId = if (it.expandedBillId == intent.billId) null else intent.billId)
            }
            is BillBookIntent.OpenSettle -> _uiState.update { it.copy(settleTarget = intent.bill) }
            is BillBookIntent.ConfirmSettle -> {
                viewModelScope.launch {
                    settleDue(
                        bill = intent.bill,
                        paymentMode = intent.mode,
                        paidAmount = intent.amount,
                        minUnblockPct = _uiState.value.minUnblockPct,
                    )
                    _uiState.update { it.copy(settleTarget = null) }
                    _effects.emit(BillBookEffect.DueSettled(intent.amount))
                }
            }
            is BillBookIntent.OpenReturn -> _uiState.update { it.copy(returnTarget = intent.bill) }
            is BillBookIntent.ConfirmReturn -> {
                viewModelScope.launch {
                    recordReturn(intent.bill, intent.qtyByLine, intent.refundMode)
                    _uiState.update { it.copy(returnTarget = null) }
                    _effects.emit(BillBookEffect.ReturnRecorded)
                }
            }
            is BillBookIntent.OpenVoid -> _uiState.update { it.copy(voidTarget = intent.bill) }
            is BillBookIntent.ConfirmVoid -> {
                viewModelScope.launch {
                    voidBill(intent.bill.billId)
                    _uiState.update { it.copy(voidTarget = null) }
                    _effects.emit(BillBookEffect.BillVoided(intent.bill.billNo))
                }
            }
            is BillBookIntent.SendReminder -> {
                val phone = intent.bill.customerPhone.orEmpty()
                if (phone.isBlank()) {
                    viewModelScope.launch { _effects.emit(BillBookEffect.NoPhone) }
                    return
                }
                val finalMessage = if (intent.channel == ReminderChannel.SMS && _uiState.value.includeSmsLink) {
                    "${intent.message} (Daily Plazaa POS)"
                } else {
                    intent.message
                }
                val launched = when (intent.channel) {
                    ReminderChannel.CALL -> shareExport.dialPhone(phone)
                    ReminderChannel.WHATSAPP -> shareExport.sendWhatsApp(phone, finalMessage)
                    ReminderChannel.SMS -> shareExport.sendSms(phone, finalMessage)
                }
                if (launched) {
                    viewModelScope.launch {
                        repository.logReminder(
                            billId = intent.bill.billId,
                            customerId = intent.bill.customerId,
                            channel = intent.channel,
                            nowEpoch = System.currentTimeMillis(),
                        )
                    }
                } else {
                    viewModelScope.launch { _effects.emit(BillBookEffect.AppUnavailable) }
                }
            }
            is BillBookIntent.ShareBill -> {
                shareExport.shareText("Bill #${intent.bill.billNo}", intent.text)
            }
        }
    }
}
