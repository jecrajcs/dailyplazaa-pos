package com.dailyplazaa.pos.feature.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.PaymentTransaction
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.ReminderChannel
import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import com.dailyplazaa.pos.core.domain.ports.ShareExportPort
import com.dailyplazaa.pos.core.domain.rules.ValidationRules
import com.dailyplazaa.pos.core.domain.usecase.SettleDueUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.SecureRandom
import java.util.UUID
import javax.inject.Inject

enum class CustomerFilter {
    ALL,
    DUE,
    OVERDUE,
    CLEAR,
}

data class CustomerWithStats(
    val customer: Customer,
    val allBills: List<Bill>,
    val activeBills: List<Bill>,
    val dueBills: List<Bill>,
    val overdueBills: List<Bill>,
    val totalUdhaar: Int,
    val totalSpend: Int,
    val maxReminders: Int,
    val isCreditBlocked: Boolean,
    val primaryDueBill: Bill?,
)

data class SettleRequest(
    val primaryBill: Bill,
    val orderedBills: List<Bill>,
    val initialAmount: Int,
    val isCustomerVerified: Boolean = false,
    val fromBillDetail: Boolean = false,
)

data class CustomersUiState(
    val items: List<CustomerWithStats> = emptyList(),
    val filter: CustomerFilter = CustomerFilter.ALL,
    val searchQuery: String = "",
    val shopName: String = "Daily Plazaa POS",
    val minUnblockPct: Int = 30,
    val detailCustomerId: String? = null,
    val reminderCustomerId: String? = null,
    val otpCustomerId: String? = null,
    val otpDispatchedChannel: ReminderChannel? = null,
    val otpErrorKey: OtpErrorKey? = null,
    val settleTarget: SettleRequest? = null,
    val editorCustomer: Customer? = null,
    val showEditorSheet: Boolean = false,
    val editorRequireMobile: Boolean = false,
) {
    val totalCustomers: Int get() = items.size
    val dueCount: Int get() = items.count { it.totalUdhaar > 0 }
    val overdueCount: Int get() = items.count { it.overdueBills.isNotEmpty() }
    val clearCount: Int get() = items.count { it.totalUdhaar == 0 }
    val totalPendingUdhaar: Int get() = items.sumOf { it.totalUdhaar }

    val detailItem: CustomerWithStats?
        get() = detailCustomerId?.let { id -> items.firstOrNull { it.customer.customerId == id } }

    val reminderItem: CustomerWithStats?
        get() = reminderCustomerId?.let { id -> items.firstOrNull { it.customer.customerId == id } }

    val otpItem: CustomerWithStats?
        get() = otpCustomerId?.let { id -> items.firstOrNull { it.customer.customerId == id } }

    val filteredItems: List<CustomerWithStats>
        get() {
            val q = searchQuery.trim().lowercase()
            return items.filter { entry ->
                val matchesFilter = when (filter) {
                    CustomerFilter.ALL -> true
                    CustomerFilter.DUE -> entry.totalUdhaar > 0
                    CustomerFilter.OVERDUE -> entry.overdueBills.isNotEmpty()
                    CustomerFilter.CLEAR -> entry.totalUdhaar == 0
                }
                val matchesQuery = q.isEmpty() ||
                    entry.customer.name.lowercase().contains(q) ||
                    entry.customer.phone.contains(q)
                matchesFilter && matchesQuery
            }
        }
}

enum class OtpErrorKey {
    SEND_FIRST,
    INVALID_OTP,
}

sealed interface CustomersIntent {
    data class SetFilter(val filter: CustomerFilter) : CustomersIntent
    data class SetSearch(val query: String) : CustomersIntent
    data class OpenDetail(val customerId: String?) : CustomersIntent
    data class OpenReminder(val customerId: String?) : CustomersIntent
    data class OpenOtpVerify(val customerId: String?) : CustomersIntent
    data class OpenSettle(val request: SettleRequest?) : CustomersIntent
    data class OpenEditor(val customer: Customer?, val requireMobile: Boolean = false) : CustomersIntent
    data object CloseEditor : CustomersIntent
    data class AddCustomer(val name: String, val phone: String, val role: String, val ageGroup: String) : CustomersIntent
    data class UpdateCustomer(val customer: Customer) : CustomersIntent
    data class ConfirmSettle(val orderedBills: List<Bill>, val mode: PaymentMode, val amount: Int) : CustomersIntent
    data class SendReminder(
        val customer: Customer,
        val dueBills: List<Bill>,
        val channel: ReminderChannel,
        val message: String,
    ) : CustomersIntent
    data class SendVerificationOtp(
        val customer: Customer,
        val channel: ReminderChannel,
        val messageBuilder: (otp: String) -> String,
    ) : CustomersIntent
    data class VerifyOtp(val customer: Customer, val enteredOtp: String) : CustomersIntent
}

sealed interface CustomersEffect {
    data class CustomerAdded(val name: String) : CustomersEffect
    data class CustomerUpdated(val name: String) : CustomersEffect
    data class CustomerVerified(val name: String) : CustomersEffect
    data class DueSettled(val amount: Int) : CustomersEffect
    data class ReminderSent(val customerName: String) : CustomersEffect
    data object NoPhone : CustomersEffect
    data object AppUnavailable : CustomersEffect
}

@HiltViewModel
class CustomersViewModel @Inject constructor(
    private val repository: PosRepositoryPort,
    private val analytics: AnalyticsPort,
    private val shareExport: ShareExportPort,
) : ViewModel() {

    private val settleDue = SettleDueUseCase(repository, analytics)
    private val secureRandom = SecureRandom()

    /**
     * In-memory OTP store keyed by customerId.
     * Deliberately kept private to the ViewModel and NEVER exposed in [CustomersUiState]
     * so the OTP can never be rendered inside the POS app screen.
     */
    private val pendingOtps = mutableMapOf<String, String>()

    private val _uiState = MutableStateFlow(CustomersUiState())
    val uiState: StateFlow<CustomersUiState> = _uiState.asStateFlow()

    private var isReadOnly: Boolean = false

    fun setReadOnly(readOnly: Boolean) {
        isReadOnly = readOnly
    }

    private val _effects = MutableSharedFlow<CustomersEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<CustomersEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.observeCustomers(),
                repository.observeBills(),
                repository.observeSettings(),
                repository.observeShop(),
            ) { customers, bills, settings, shop ->
                val now = System.currentTimeMillis()
                val enriched = customers.map { cust ->
                    val custPhone = cust.phone.filter { it.isDigit() }.takeLast(10)
                    val custName = cust.name.trim().lowercase()
                    val allCustBills = bills.filter { b ->
                        val sameId = b.customerId != null && b.customerId == cust.customerId
                        val bPhone = b.customerPhone.orEmpty().filter { it.isDigit() }.takeLast(10)
                        val samePhone = custPhone.isNotEmpty() && bPhone == custPhone
                        val sameName = custName.isNotEmpty() && b.customerName.orEmpty().trim().lowercase() == custName
                        sameId || samePhone || sameName
                    }
                    val active = allCustBills.filter { it.status == BillStatus.ACTIVE }
                    val due = active.filter { it.udhaarAmt > 0 }
                    val overdue = due.filter { it.isOverdue(now) }
                    val totalUdhaar = due.sumOf { it.udhaarAmt }
                    val totalSpend = active.sumOf { it.netTotal }
                    val maxReminders = due.maxOfOrNull { it.reminderCount } ?: 0
                    val primaryDue = due.sortedWith(
                        compareByDescending<Bill> { it.isOverdue(now) }
                            .thenByDescending { it.udhaarAmt },
                    ).firstOrNull()
                    CustomerWithStats(
                        customer = cust,
                        allBills = allCustBills,
                        activeBills = active,
                        dueBills = due,
                        overdueBills = overdue,
                        totalUdhaar = totalUdhaar,
                        totalSpend = totalSpend,
                        maxReminders = maxReminders,
                        isCreditBlocked = due.isNotEmpty() && maxReminders >= Bill.MAX_REMINDERS,
                        primaryDueBill = primaryDue,
                    )
                }
                Triple(enriched, settings.minUnblockPct, shop.displayName.ifBlank { "Daily Plazaa POS" })
            }.flowOn(Dispatchers.Default).collect { (enriched, minUnblockPct, shopName) ->
                _uiState.update { state ->
                    state.copy(
                        items = enriched,
                        minUnblockPct = minUnblockPct,
                        shopName = shopName,
                    )
                }
            }
        }
    }

    fun observePaymentsForBill(billId: String): Flow<List<PaymentTransaction>> =
        repository.observePaymentsForBill(billId)

    fun onIntent(intent: CustomersIntent) {
        if (isReadOnly && (
                intent is CustomersIntent.OpenEditor ||
                intent is CustomersIntent.AddCustomer ||
                intent is CustomersIntent.UpdateCustomer ||
                (intent is CustomersIntent.OpenSettle && intent.request != null) ||
                intent is CustomersIntent.ConfirmSettle ||
                (intent is CustomersIntent.OpenOtpVerify && intent.customerId != null) ||
                intent is CustomersIntent.SendVerificationOtp ||
                intent is CustomersIntent.VerifyOtp
            )
        ) {
            return
        }
        when (intent) {
            is CustomersIntent.SetFilter -> _uiState.update { it.copy(filter = intent.filter) }
            is CustomersIntent.SetSearch -> _uiState.update { it.copy(searchQuery = intent.query) }
            is CustomersIntent.OpenDetail -> _uiState.update { it.copy(detailCustomerId = intent.customerId) }
            is CustomersIntent.OpenReminder -> _uiState.update { it.copy(reminderCustomerId = intent.customerId) }
            is CustomersIntent.OpenOtpVerify -> _uiState.update {
                if (intent.customerId == null) {
                    it.copy(otpCustomerId = null, otpDispatchedChannel = null, otpErrorKey = null)
                } else {
                    it.copy(otpCustomerId = intent.customerId, otpDispatchedChannel = null, otpErrorKey = null)
                }
            }
            is CustomersIntent.OpenSettle -> _uiState.update { it.copy(settleTarget = intent.request) }
            is CustomersIntent.OpenEditor -> _uiState.update {
                it.copy(
                    editorCustomer = intent.customer,
                    showEditorSheet = true,
                    editorRequireMobile = intent.requireMobile,
                )
            }
            CustomersIntent.CloseEditor -> _uiState.update {
                it.copy(showEditorSheet = false, editorCustomer = null, editorRequireMobile = false)
            }
            is CustomersIntent.AddCustomer -> {
                viewModelScope.launch {
                    val customer = Customer(
                        customerId = UUID.randomUUID().toString(),
                        name = intent.name.trim(),
                        phone = intent.phone.filter { it.isDigit() }.take(10),
                        role = intent.role,
                        ageGroup = intent.ageGroup,
                        createdAt = System.currentTimeMillis(),
                    )
                    repository.upsertCustomer(customer)
                    _uiState.update { it.copy(showEditorSheet = false, editorCustomer = null, editorRequireMobile = false) }
                    _effects.emit(CustomersEffect.CustomerAdded(customer.name))
                }
            }
            is CustomersIntent.UpdateCustomer -> {
                viewModelScope.launch {
                    repository.upsertCustomer(intent.customer)
                    _uiState.update { it.copy(showEditorSheet = false, editorCustomer = null, editorRequireMobile = false) }
                    _effects.emit(CustomersEffect.CustomerUpdated(intent.customer.name))
                }
            }
            is CustomersIntent.ConfirmSettle -> {
                viewModelScope.launch {
                    var remaining = intent.amount
                    for (b in intent.orderedBills) {
                        if (remaining <= 0) break
                        val payNow = minOf(remaining, b.udhaarAmt)
                        if (payNow > 0) {
                            settleDue(
                                bill = b,
                                paymentMode = intent.mode,
                                paidAmount = payNow,
                                minUnblockPct = _uiState.value.minUnblockPct,
                            )
                            remaining -= payNow
                        }
                    }
                    _uiState.update { it.copy(settleTarget = null) }
                    _effects.emit(CustomersEffect.DueSettled(intent.amount))
                }
            }
            is CustomersIntent.SendReminder -> {
                val digits = intent.customer.phone.filter { it.isDigit() }.takeLast(10)
                if (!ValidationRules.isValidIndianMobile(digits)) {
                    viewModelScope.launch { _effects.emit(CustomersEffect.NoPhone) }
                    return
                }
                val launched = when (intent.channel) {
                    ReminderChannel.CALL -> shareExport.dialPhone(digits)
                    ReminderChannel.SMS -> shareExport.sendSms(digits, intent.message)
                    ReminderChannel.WHATSAPP -> shareExport.sendWhatsApp(digits, intent.message)
                }
                viewModelScope.launch {
                    if (launched) {
                        val now = System.currentTimeMillis()
                        intent.dueBills
                            .forEach { bill ->
                                repository.logReminder(
                                    billId = bill.billId,
                                    customerId = intent.customer.customerId,
                                    channel = intent.channel,
                                    nowEpoch = now,
                                )
                            }
                        _uiState.update { it.copy(reminderCustomerId = null) }
                        _effects.emit(CustomersEffect.ReminderSent(intent.customer.name))
                    } else {
                        _effects.emit(CustomersEffect.AppUnavailable)
                    }
                }
            }
            is CustomersIntent.SendVerificationOtp -> {
                val digits = intent.customer.phone.filter { it.isDigit() }.takeLast(10)
                if (!ValidationRules.isValidIndianMobile(digits)) {
                    viewModelScope.launch { _effects.emit(CustomersEffect.NoPhone) }
                    return
                }
                val otp = (100000 + secureRandom.nextInt(900000)).toString()
                pendingOtps[intent.customer.customerId] = otp
                val message = intent.messageBuilder(otp)
                val launched = when (intent.channel) {
                    ReminderChannel.WHATSAPP -> shareExport.sendWhatsApp(digits, message)
                    ReminderChannel.SMS -> shareExport.sendSms(digits, message)
                    ReminderChannel.CALL -> false
                }
                if (launched) {
                    _uiState.update {
                        it.copy(
                            otpDispatchedChannel = intent.channel,
                            otpErrorKey = null,
                        )
                    }
                } else {
                    viewModelScope.launch { _effects.emit(CustomersEffect.AppUnavailable) }
                }
            }
            is CustomersIntent.VerifyOtp -> {
                val expected = pendingOtps[intent.customer.customerId]
                if (expected == null) {
                    _uiState.update { it.copy(otpErrorKey = OtpErrorKey.SEND_FIRST) }
                    return
                }
                if (intent.enteredOtp.trim() != expected) {
                    _uiState.update { it.copy(otpErrorKey = OtpErrorKey.INVALID_OTP) }
                    return
                }
                pendingOtps.remove(intent.customer.customerId)
                viewModelScope.launch {
                    val verifiedCustomer = intent.customer.copy(
                        isVerified = true,
                        verifiedAt = System.currentTimeMillis(),
                    )
                    repository.upsertCustomer(verifiedCustomer)
                    _uiState.update {
                        it.copy(
                            otpCustomerId = null,
                            otpDispatchedChannel = null,
                            otpErrorKey = null,
                        )
                    }
                    _effects.emit(CustomersEffect.CustomerVerified(verifiedCustomer.name))
                }
            }
        }
    }
}
