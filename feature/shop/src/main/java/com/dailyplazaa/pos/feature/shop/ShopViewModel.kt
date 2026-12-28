package com.dailyplazaa.pos.feature.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.ports.LocationLookupStatus
import com.dailyplazaa.pos.core.domain.model.ProfitMode
import com.dailyplazaa.pos.core.domain.model.ProfitSummary
import com.dailyplazaa.pos.core.domain.model.PartyAddress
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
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
    val totalCatalogSoldUnits: Int = 0,
    val todaySales: Int = 0,
    val todayOrders: Int = 0,
    val monthOrders: Int = 0,
    val allTimeOrders: Int = 0,
    val collectedSales: Int = 0,
    val pendingUdhaar: Int = 0,
    val collectionRatePct: Int = 100,
    val avgBill: Int = 0,
    val totalDiscount: Int = 0,
    val profit: ProfitSummary = ProfitSummary(ProfitMode.APPROX, 0, 0, 0, 0, 0, 0, 0, 0, 0),
    val showCatalogSheet: Boolean = false,
    val showPurchasePriceSheet: Boolean = false,
    val showTopSellingSheet: Boolean = false,
    val draftCity: String = "",
    val draftState: String = "",
    val draftPincode: String = "",
    val draftLatitude: Double? = null,
    val draftLongitude: Double? = null,
    val isLocationLoading: Boolean = false,
    val locationClearedTick: Int = 0,
    val draftPhotoPath: String? = null,
)

sealed interface ShopIntent {
    data class SetEditingProfile(val editing: Boolean) : ShopIntent
    data class SaveShopProfile(
        val name: String,
        val phone: String,
        val address: PartyAddress,
    ) : ShopIntent
    data object LookupLocation : ShopIntent
    data object ClearLocation : ShopIntent
    data class SavePhotoUri(val uriString: String) : ShopIntent
    data object ResetUnsavedDraft : ShopIntent
    data class OpenCatalogSheet(val open: Boolean) : ShopIntent
    data class OpenPurchasePriceSheet(val open: Boolean) : ShopIntent
    data class OpenTopSellingSheet(val open: Boolean) : ShopIntent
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

    private var isReadOnly: Boolean = false

    fun setReadOnly(readOnly: Boolean) {
        isReadOnly = readOnly
    }

    private val _effects = MutableSharedFlow<ShopEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<ShopEffect> = _effects.asSharedFlow()

    private data class ShopComputedSnapshot(
        val shop: Shop,
        val catalog: List<CatalogItem>,
        val uncataloguedItems: List<UncataloguedSoldItem>,
        val topSelling: List<TopSellingItem>,
        val totalCatalogSoldUnits: Int,
        val todaySales: Int,
        val todayOrders: Int,
        val monthOrders: Int,
        val allTimeOrders: Int,
        val collectedSales: Int,
        val pendingUdhaar: Int,
        val collectionRatePct: Int,
        val avgBill: Int,
        val totalDiscount: Int,
        val profit: ProfitSummary,
    )

    init {
        viewModelScope.launch {
            combine(
                repository.observeShop(),
                repository.observeCatalog(),
                repository.observeBills(),
            ) { shop, catalog, bills ->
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

                // Live Top 100 catalog-only bestsellers sorted highest-to-lowest (qty DESC, revenue DESC)
                val catalogById = catalog.associateBy { it.itemId }
                val catalogByName = catalog.associateBy { it.name.trim().lowercase() }
                val catalogNames = catalogByName.keys
                val genericNames = setOf("general item", "सामान्य आइटम")

                val topAcc = linkedMapOf<String, Pair<Int, Int>>()
                val uncatAcc = linkedMapOf<Pair<String, Int>, Pair<String, Int>>()

                for (bill in active) {
                    for (line in bill.items) {
                        val netQty = line.netQty
                        if (netQty <= 0) continue
                        val trimmed = line.itemName.trim()
                        if (trimmed.isEmpty()) continue
                        val lower = trimmed.lowercase()

                        val isGenericUncat = line.itemId == null && lower in genericNames
                        if (isGenericUncat || lower !in catalogNames) {
                            val key = lower to line.rate
                            val prev = uncatAcc[key]
                            uncatAcc[key] = (prev?.first ?: trimmed) to ((prev?.second ?: 0) + netQty)
                        }

                        val matchedCatalog = line.itemId?.let { catalogById[it] } ?: catalogByName[lower]
                        if (matchedCatalog != null && !isGenericUncat) {
                            val prev = topAcc[matchedCatalog.name]
                            topAcc[matchedCatalog.name] = ((prev?.first ?: 0) + netQty) to ((prev?.second ?: 0) + netQty * line.rate)
                        }
                    }
                }

                val allCatalogSold = topAcc.entries
                    .map { (name, pair) -> TopSellingItem(name = name, qty = pair.first, revenue = pair.second) }
                    .sortedWith(compareByDescending<TopSellingItem> { it.qty }.thenByDescending { it.revenue })
                val totalCatalogSoldUnits = allCatalogSold.sumOf { it.qty }
                val topCatalog100 = allCatalogSold.take(100)

                val liveUncatalogued = uncatAcc.entries
                    .map { (key, pair) -> UncataloguedSoldItem(itemName = pair.first, rate = key.second, soldCount = pair.second) }
                    .sortedByDescending { it.soldCount }

                ShopComputedSnapshot(
                    shop = shop,
                    catalog = catalog,
                    uncataloguedItems = liveUncatalogued,
                    topSelling = topCatalog100,
                    totalCatalogSoldUnits = totalCatalogSoldUnits,
                    todaySales = todayBills.sumOf { it.netTotal },
                    todayOrders = todayBills.size,
                    monthOrders = monthBills.size,
                    allTimeOrders = active.size,
                    collectedSales = collected,
                    pendingUdhaar = pending,
                    collectionRatePct = collectionPct,
                    avgBill = avg,
                    totalDiscount = totalDisc,
                    profit = profit,
                )
            }
                .flowOn(Dispatchers.Default)
                .collect { snap ->
                    _uiState.update { state ->
                        val wasWiped = state.shop.isRegistered && !snap.shop.isRegistered
                        if (wasWiped) {
                            listOfNotNull(state.shop.photoPath, state.draftPhotoPath)
                                .distinct()
                                .forEach { path -> runCatching { java.io.File(path).delete() } }
                        }
                        state.copy(
                            shop = snap.shop,
                            catalog = snap.catalog,
                            uncataloguedItems = snap.uncataloguedItems,
                            topSelling = snap.topSelling,
                            totalCatalogSoldUnits = snap.totalCatalogSoldUnits,
                            todaySales = snap.todaySales,
                            todayOrders = snap.todayOrders,
                            monthOrders = snap.monthOrders,
                            allTimeOrders = snap.allTimeOrders,
                            collectedSales = snap.collectedSales,
                            pendingUdhaar = snap.pendingUdhaar,
                            collectionRatePct = snap.collectionRatePct,
                            avgBill = snap.avgBill,
                            totalDiscount = snap.totalDiscount,
                            profit = snap.profit,
                            editingProfile = if (wasWiped) false else state.editingProfile,
                            locationClearedTick = if (wasWiped) 0 else state.locationClearedTick,
                            draftCity = when {
                                wasWiped -> ""
                                state.locationClearedTick > 0 -> state.draftCity
                                else -> state.draftCity.ifBlank { snap.shop.address.city }
                            },
                            draftState = when {
                                wasWiped -> ""
                                state.locationClearedTick > 0 -> state.draftState
                                else -> state.draftState.ifBlank { snap.shop.address.state }
                            },
                            draftPincode = when {
                                wasWiped -> ""
                                state.locationClearedTick > 0 -> state.draftPincode
                                else -> state.draftPincode.ifBlank { snap.shop.address.pincode }
                            },
                            draftLatitude = when {
                                wasWiped -> null
                                state.locationClearedTick > 0 -> state.draftLatitude
                                else -> state.draftLatitude ?: snap.shop.latitude
                            },
                            draftLongitude = when {
                                wasWiped -> null
                                state.locationClearedTick > 0 -> state.draftLongitude
                                else -> state.draftLongitude ?: snap.shop.longitude
                            },
                            draftPhotoPath = if (wasWiped) {
                                null
                            } else {
                                state.draftPhotoPath ?: if (snap.shop.isRegistered) snap.shop.photoPath else null
                            },
                        )
                    }
                }
        }
    }

    fun onIntent(intent: ShopIntent) {
        if (isReadOnly && (
                (intent is ShopIntent.SetEditingProfile && intent.editing) ||
                intent is ShopIntent.SaveShopProfile ||
                intent is ShopIntent.SavePhotoUri ||
                intent is ShopIntent.UpsertCatalogItem ||
                intent is ShopIntent.SavePurchaseRates
            )
        ) {
            return
        }
        when (intent) {
            is ShopIntent.SetEditingProfile -> _uiState.update { it.copy(editingProfile = intent.editing) }
            is ShopIntent.SaveShopProfile -> {
                if (intent.name.isBlank()) return
                val wasRegistered = _uiState.value.shop.isRegistered
                val cleanedAddress = PartyAddress(
                    line1 = intent.address.line1.trim(),
                    line2 = intent.address.line2.trim(),
                    landmark = intent.address.landmark.trim(),
                    city = intent.address.city.trim(),
                    state = intent.address.state.trim(),
                    pincode = intent.address.pincode.filter { it.isDigit() }.take(6),
                )
                val updated = _uiState.value.shop.copy(
                    nameEn = intent.name.trim(),
                    nameHi = _uiState.value.shop.nameHi.ifBlank { intent.name.trim() },
                    phone = ValidationRules.normalizePhone(intent.phone),
                    address = cleanedAddress,
                    photoPath = _uiState.value.draftPhotoPath ?: _uiState.value.shop.photoPath,
                    isRegistered = true,
                    pendingEditApproval = wasRegistered,
                    latitude = if (cleanedAddress.pincode.isBlank() && cleanedAddress.city.isBlank()) null else _uiState.value.draftLatitude,
                    longitude = if (cleanedAddress.pincode.isBlank() && cleanedAddress.city.isBlank()) null else _uiState.value.draftLongitude,
                )
                viewModelScope.launch {
                    repository.saveShop(updated)
                    if (!wasRegistered) analytics.logShopRegistered()
                    _uiState.update { it.copy(editingProfile = false) }
                    _effects.emit(ShopEffect.ShopSaved)
                }
            }
            ShopIntent.LookupLocation -> {
                if (_uiState.value.isLocationLoading) return
                viewModelScope.launch {
                    _uiState.update { it.copy(isLocationLoading = true) }
                    try {
                        val res = locationLookup.lookupCurrentArea()
                        if (res.status == LocationLookupStatus.CAPTURED) {
                            val (parsedCity, parsedState) = PartyAddress.splitCityState(res.cityState)
                            _uiState.update {
                                it.copy(
                                    draftCity = parsedCity,
                                    draftState = parsedState,
                                    draftPincode = res.pincode.filter { c -> c.isDigit() }.take(6),
                                    draftLatitude = res.latitude,
                                    draftLongitude = res.longitude,
                                    isLocationLoading = false,
                                )
                            }
                            val areaSummary = listOf(parsedCity, parsedState).filter { it.isNotBlank() }.joinToString(", ")
                            val summary = if (areaSummary.isNotBlank() && res.pincode.isNotBlank()) {
                                "$areaSummary • ${res.pincode}"
                            } else {
                                areaSummary.ifBlank { res.pincode }
                            }
                            _effects.emit(ShopEffect.LocationCaptured(summary))
                        } else {
                            _uiState.update { it.copy(isLocationLoading = false) }
                            _effects.emit(ShopEffect.LocationUnavailable)
                        }
                    } finally {
                        _uiState.update { it.copy(isLocationLoading = false) }
                    }
                }
            }
            ShopIntent.ClearLocation -> {
                _uiState.update {
                    it.copy(
                        draftCity = "",
                        draftState = "",
                        draftPincode = "",
                        draftLatitude = null,
                        draftLongitude = null,
                        locationClearedTick = it.locationClearedTick + 1,
                    )
                }
            }
            is ShopIntent.SavePhotoUri -> {
                val savedPath = mediaPicker.saveImageFromUri(intent.uriString)
                if (savedPath != null) {
                    _uiState.update { it.copy(draftPhotoPath = savedPath) }
                    val cur = _uiState.value
                    if (cur.shop.isRegistered && !cur.editingProfile) {
                        viewModelScope.launch {
                            repository.saveShop(cur.shop.copy(photoPath = savedPath))
                            _effects.emit(ShopEffect.PhotoSaved)
                        }
                    }
                }
            }
            ShopIntent.ResetUnsavedDraft -> {
                val cur = _uiState.value
                _uiState.update {
                    it.copy(
                        draftPhotoPath = if (cur.shop.isRegistered) cur.shop.photoPath else null,
                        draftCity = if (cur.shop.isRegistered) cur.shop.address.city else "",
                        draftState = if (cur.shop.isRegistered) cur.shop.address.state else "",
                        draftPincode = if (cur.shop.isRegistered) cur.shop.address.pincode else "",
                        draftLatitude = if (cur.shop.isRegistered) cur.shop.latitude else null,
                        draftLongitude = if (cur.shop.isRegistered) cur.shop.longitude else null,
                    )
                }
                // Clean up any stale photoPath previously written while unregistered
                if (!cur.shop.isRegistered && cur.shop.photoPath != null) {
                    viewModelScope.launch {
                        repository.saveShop(cur.shop.copy(photoPath = null))
                    }
                }
            }
            is ShopIntent.OpenCatalogSheet -> _uiState.update { it.copy(showCatalogSheet = intent.open) }
            is ShopIntent.OpenPurchasePriceSheet -> _uiState.update { it.copy(showPurchasePriceSheet = intent.open) }
            is ShopIntent.OpenTopSellingSheet -> _uiState.update { it.copy(showTopSellingSheet = intent.open) }
            is ShopIntent.UpsertCatalogItem -> {
                viewModelScope.launch {
                    repository.upsertCatalogItem(
                        intent.item.copy(
                            itemId = intent.item.itemId.ifBlank { UUID.randomUUID().toString() },
                            variant = ValidationRules.formatVariantSpec(intent.item.variant),
                        ),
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
