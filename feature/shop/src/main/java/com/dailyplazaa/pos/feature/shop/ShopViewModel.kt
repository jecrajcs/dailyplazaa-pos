package com.dailyplazaa.pos.feature.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.ports.LocationLookupStatus
import com.dailyplazaa.pos.core.domain.model.ProfitMode
import com.dailyplazaa.pos.core.domain.model.ProfitSummary
import com.dailyplazaa.pos.core.domain.model.Shop
import com.dailyplazaa.pos.core.domain.model.TopSellingItem
import com.dailyplazaa.pos.core.domain.model.UncataloguedSoldItem
import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.LocationLookupPort
import com.dailyplazaa.pos.core.domain.ports.MediaPickerPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import com.dailyplazaa.pos.core.domain.rules.PricingRules
import com.dailyplazaa.pos.core.domain.rules.ValidationRules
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
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

data class ShopUiState(
    val shop: Shop = Shop(),
    val editingProfile: Boolean = false,
    val catalog: List<CatalogItem> = emptyList(),
    val uncataloguedItems: List<UncataloguedSoldItem> = emptyList(),
    val topSelling: List<TopSellingItem> = emptyList(),
    val todaySales: Int = 0,
    val todayOrders: Int = 0,
    val monthOrders: Int = 0,
    val allTimeOrders: Int = 0,
    val pendingUdhaar: Int = 0,
    val collectionRatePct: Int = 100,
    val avgBill: Int = 0,
    val totalDiscount: Int = 0,
    val profit: ProfitSummary = ProfitSummary(ProfitMode.APPROX, 0, 0, 0, 0, 0, 0, 0, 0, 0),
    val showCatalogSheet: Boolean = false,
    val showPurchasePriceSheet: Boolean = false,
    val draftCityState: String = "",
    val draftPincode: String = "",
    val draftPhotoPath: String? = null,
)

sealed interface ShopIntent {
    data class SetEditingProfile(val editing: Boolean) : ShopIntent
    data class SaveShopProfile(
        val name: String,
        val phone: String,
        val colony: String,
        val cityState: String,
        val pincode: String,
    ) : ShopIntent
    data object LookupLocation : ShopIntent
    data class SavePhotoUri(val uriString: String) : ShopIntent
    data class OpenCatalogSheet(val open: Boolean) : ShopIntent
    data class OpenPurchasePriceSheet(val open: Boolean) : ShopIntent
    data class UpsertCatalogItem(val item: CatalogItem) : ShopIntent
    data class SavePurchaseRates(val rates: Map<String, Int>) : ShopIntent
}

sealed interface ShopEffect {
    data object ShopSaved : ShopEffect
    data class LocationCaptured(val summary: String) : ShopEffect
    data object LocationUnavailable : ShopEffect
    data object PhotoSaved : ShopEffect
    data object CatalogUpdated : ShopEffect
    data object PurchaseRatesSaved : ShopEffect
}

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val repository: PosRepositoryPort,
    private val analytics: AnalyticsPort,
    private val locationLookup: LocationLookupPort,
    private val mediaPicker: MediaPickerPort,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<ShopEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<ShopEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.observeShop(),
                repository.observeCatalog(),
                repository.observeBills(),
                repository.observeTopSellingItems(3),
                repository.observeUncataloguedSoldItems(),
            ) { shop, catalog, bills, top, uncatalogued ->
                val cal = Calendar.getInstance()
                val startOfDay = (cal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val startOfMonth = (cal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                val active = bills.filter { it.status == BillStatus.ACTIVE }
                val todayBills = active.filter { it.createdAt >= startOfDay }
                val monthBills = active.filter { it.createdAt >= startOfMonth }
                val totalNet = active.sumOf { it.netTotal }
                val pending = active.sumOf { it.udhaarAmt }
                val collected = (totalNet - pending).coerceAtLeast(0)
                val collectionPct = if (totalNet > 0) ((collected.toDouble() / totalNet) * 100.0).toInt().coerceIn(0, 100) else 100
                val avg = if (active.isNotEmpty()) totalNet / active.size else 0
                val totalDisc = active.sumOf { it.discount }
                val profit = PricingRules.computeProfitSummary(active, catalog, startOfMonth)

                _uiState.value.copy(
                    shop = shop,
                    catalog = catalog,
                    uncataloguedItems = uncatalogued,
                    topSelling = top,
                    todaySales = todayBills.sumOf { it.netTotal },
                    todayOrders = todayBills.size,
                    monthOrders = monthBills.size,
                    allTimeOrders = active.size,
                    pendingUdhaar = pending,
                    collectionRatePct = collectionPct,
                    avgBill = avg,
                    totalDiscount = totalDisc,
                    profit = profit,
                    draftCityState = _uiState.value.draftCityState.ifBlank { shop.cityState },
                    draftPincode = _uiState.value.draftPincode.ifBlank { shop.pincode },
                    draftPhotoPath = _uiState.value.draftPhotoPath ?: shop.photoPath,
                )
            }.collect { _uiState.value = it }
        }
    }

    fun onIntent(intent: ShopIntent) {
        when (intent) {
            is ShopIntent.SetEditingProfile -> _uiState.update { it.copy(editingProfile = intent.editing) }
            is ShopIntent.SaveShopProfile -> {
                if (intent.name.isBlank()) return
                val wasRegistered = _uiState.value.shop.isRegistered
                val updated = _uiState.value.shop.copy(
                    nameEn = intent.name.trim(),
                    nameHi = _uiState.value.shop.nameHi.ifBlank { intent.name.trim() },
                    phone = ValidationRules.normalizePhone(intent.phone),
                    colony = intent.colony.trim(),
                    cityState = intent.cityState.trim(),
                    pincode = intent.pincode.filter { it.isDigit() }.take(6),
                    photoPath = _uiState.value.draftPhotoPath ?: _uiState.value.shop.photoPath,
                    isRegistered = true,
                    pendingEditApproval = wasRegistered,
                )
                viewModelScope.launch {
                    repository.saveShop(updated)
                    if (!wasRegistered) analytics.logShopRegistered()
                    _uiState.update { it.copy(editingProfile = false) }
                    _effects.emit(ShopEffect.ShopSaved)
                }
            }
            ShopIntent.LookupLocation -> {
                viewModelScope.launch {
                    val res = locationLookup.lookupCurrentArea()
                    if (res.status == LocationLookupStatus.CAPTURED) {
                        _uiState.update {
                            it.copy(draftCityState = res.cityState, draftPincode = res.pincode)
                        }
                        _effects.emit(ShopEffect.LocationCaptured("${res.cityState} • ${res.pincode}"))
                    } else {
                        _effects.emit(ShopEffect.LocationUnavailable)
                    }
                }
            }
            is ShopIntent.SavePhotoUri -> {
                val savedPath = mediaPicker.saveImageFromUri(intent.uriString)
                if (savedPath != null) {
                    _uiState.update { it.copy(draftPhotoPath = savedPath) }
                    viewModelScope.launch {
                        repository.saveShop(_uiState.value.shop.copy(photoPath = savedPath))
                        _effects.emit(ShopEffect.PhotoSaved)
                    }
                }
            }
            is ShopIntent.OpenCatalogSheet -> _uiState.update { it.copy(showCatalogSheet = intent.open) }
            is ShopIntent.OpenPurchasePriceSheet -> _uiState.update { it.copy(showPurchasePriceSheet = intent.open) }
            is ShopIntent.UpsertCatalogItem -> {
                viewModelScope.launch {
                    repository.upsertCatalogItem(
                        intent.item.copy(itemId = intent.item.itemId.ifBlank { UUID.randomUUID().toString() }),
                    )
                    _effects.emit(ShopEffect.CatalogUpdated)
                }
            }
            is ShopIntent.SavePurchaseRates -> {
                viewModelScope.launch {
                    intent.rates.forEach { (id, buyRate) ->
                        val item = _uiState.value.catalog.firstOrNull { it.itemId == id }
                        if (item != null && ValidationRules.isValidPurchaseRate(buyRate, item.rate)) {
                            repository.updatePurchaseRate(id, buyRate)
                        }
                    }
                    _uiState.update { it.copy(showPurchasePriceSheet = false) }
                    _effects.emit(ShopEffect.PurchaseRatesSaved)
                }
            }
        }
    }
}
