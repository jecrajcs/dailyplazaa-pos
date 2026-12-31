package com.dailyplazaa.pos.core.domain.ports

import com.dailyplazaa.pos.core.domain.config.AppConfig
import com.dailyplazaa.pos.core.domain.config.AppConfigEvaluator

import com.dailyplazaa.pos.core.domain.model.AppSettingsState
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillItem
import com.dailyplazaa.pos.core.domain.model.BillReturn
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.FinancialSummary
import com.dailyplazaa.pos.core.domain.model.PaymentTransaction
import com.dailyplazaa.pos.core.domain.model.ReminderChannel
import com.dailyplazaa.pos.core.domain.model.Shop
import com.dailyplazaa.pos.core.domain.model.TableRowCounts
import com.dailyplazaa.pos.core.domain.model.TopSellingItem
import com.dailyplazaa.pos.core.domain.model.UncataloguedSoldItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

interface PosRepositoryPort {
    fun observeShop(): Flow<Shop>
    suspend fun saveShop(shop: Shop)

    fun observeCatalog(): Flow<List<CatalogItem>>
    suspend fun findCatalogItemByBarcode(barcode: String): CatalogItem?
    suspend fun upsertCatalogItem(item: CatalogItem)
    suspend fun updatePurchaseRate(itemId: String, buyRate: Int)

    fun observeCustomers(): Flow<List<Customer>>
    suspend fun upsertCustomer(customer: Customer)
    suspend fun getCustomerOverdueReminderCount(customerId: String): Int

    fun observeBills(): Flow<List<Bill>>
    fun observePaymentsForBill(billId: String): Flow<List<PaymentTransaction>> = emptyFlow()
    fun observeFinancialSummary(nowEpoch: Long): Flow<FinancialSummary>
    fun observeTableRowCounts(): Flow<TableRowCounts>
    fun observeTopSellingItems(limit: Int = 3): Flow<List<TopSellingItem>>
    fun observeUncataloguedSoldItems(): Flow<List<UncataloguedSoldItem>>

    suspend fun saveBillTransaction(
        bill: Bill,
        items: List<BillItem>,
        payments: List<PaymentTransaction>,
    ): Bill

    suspend fun settleDueTransaction(
        billId: String,
        customerId: String?,
        mode: String,
        amount: Int,
        nowEpoch: Long,
        unblockCustomerReminders: Boolean,
    ): Bill

    suspend fun voidBill(billId: String): Bill
    suspend fun undoBillToDraft(billId: String): Boolean

    suspend fun recordReturnTransaction(
        billReturn: BillReturn,
        returnedQtyByLine: Map<String, Int>,
        nowEpoch: Long,
    ): Bill

    suspend fun logReminder(billId: String, customerId: String?, channel: ReminderChannel, nowEpoch: Long)

    fun observeSettings(): Flow<AppSettingsState>
    suspend fun getSetting(key: String): String? = null
    suspend fun setSetting(key: String, value: String)
    suspend fun deleteSetting(key: String) {}

    suspend fun wipeAllData()
    suspend fun seedDemoDataIfEmpty()
    suspend fun resetDemoDatabase()
}

interface EntitlementPort {
    fun isProActive(): Flow<Boolean>
    fun currentPlanName(): String
}

interface CrashReporterPort {
    fun setEnabled(enabled: Boolean)
    fun setCustomKey(key: String, value: String)
    fun recordNonFatal(throwable: Throwable, context: Map<String, String> = emptyMap())
    fun log(message: String)
}

interface AnalyticsPort {
    fun logBillSaved(mode: String)
    fun logDueSettled(isPartial: Boolean)
    fun logBillVoided()
    fun logShopRegistered()
    fun logBarcodeScanned(found: Boolean)
    fun logBarcodeLookupResult(barcode: String, hit: Boolean, reason: String)
}

interface PerformanceMonitorPort {
    suspend fun <T> trace(name: String, block: suspend () -> T): T
}

interface RemoteConfigPort {
    fun isReturnsV11Enabled(): Boolean
    fun isVoiceAiEnabled(): Boolean
    fun minSupportedVersionCode(): Long
    fun isAppForceLocked(): Boolean = false
    fun expiryAnchorEpochDay(): Long = 0L
    fun expiryWarningWindowDays(): Long = 5L
    fun appConfig(): AppConfig = AppConfig.DEFAULT
    fun isFeatureEnabled(
        featureKey: String,
        versionCode: Int,
        defaultValue: Boolean = false,
    ): Boolean = AppConfigEvaluator.isFeatureEnabled(appConfig(), featureKey, versionCode, defaultValue)
    suspend fun fetchAndActivate(): Boolean
    fun lastFetchSucceeded(): Boolean = true
}

interface AppIntegrityPort {
    suspend fun checkIntegrityNonBlocking(): String?
}

interface ShareExportPort {
    fun dialPhone(phone: String): Boolean
    fun sendSms(phone: String, message: String): Boolean
    fun sendWhatsApp(phone: String, message: String): Boolean
    fun shareText(title: String, body: String): Boolean
    fun openEmailSupport(email: String, subject: String): Boolean
}

interface MediaPickerPort {
    fun saveImageFromUri(uriString: String): String?
}

interface BarcodeScannerPort {
    fun playScanBeep()
}

data class ResolvedLocation(
    val cityState: String,
    val pincode: String,
    val status: LocationLookupStatus,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

enum class LocationLookupStatus {
    CAPTURED,
    GPS_DISABLED,
    PERMISSION_DENIED,
    TIMEOUT,
}

interface LocationLookupPort {
    suspend fun lookupCurrentArea(): ResolvedLocation
}
