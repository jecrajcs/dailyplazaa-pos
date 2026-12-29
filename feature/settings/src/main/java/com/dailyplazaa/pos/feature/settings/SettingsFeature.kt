package com.dailyplazaa.pos.feature.settings

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import com.dailyplazaa.pos.core.designsystem.components.PosDialog
import androidx.compose.ui.window.DialogProperties
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHeaderIcon
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetQuietCloseButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetScaffold
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.AppSettingsState
import com.dailyplazaa.pos.core.domain.model.FinancialSummary
import com.dailyplazaa.pos.core.domain.model.TableRowCounts
import com.dailyplazaa.pos.core.domain.ports.CrashReporterPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import com.dailyplazaa.pos.core.domain.ports.ShareExportPort
import com.dailyplazaa.pos.core.domain.usecase.WipeAllDataUseCase
import com.dailyplazaa.pos.core.platform.locale.LocaleHelper
import com.dailyplazaa.pos.core.platform.permissions.PosPermission
import com.dailyplazaa.pos.core.platform.permissions.PosPermissionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: AppSettingsState = AppSettingsState(),
    val summary: FinancialSummary = FinancialSummary(),
    val counts: TableRowCounts = TableRowCounts(),
)

sealed interface SettingsEffect {
    data object DemoDbReset : SettingsEffect
    data object DataWiped : SettingsEffect
    data class LanguageChanged(val languageCode: String) : SettingsEffect
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: PosRepositoryPort,
    private val crashReporter: CrashReporterPort,
    private val shareExport: ShareExportPort,
) : ViewModel() {

    private val wipeAllData = WipeAllDataUseCase(repository)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<SettingsEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<SettingsEffect> = _effects.asSharedFlow()

    private val _debugSummaryActive = MutableStateFlow(false)

    fun setDebugSummaryActive(active: Boolean) {
        _debugSummaryActive.value = active
    }

    init {
        viewModelScope.launch {
            repository.observeSettings()
                .flowOn(Dispatchers.Default)
                .collect { settings ->
                    crashReporter.setEnabled(settings.crashDiagnosticsEnabled)
                    _uiState.update { it.copy(settings = settings) }
                }
        }

        if (BuildConfig.DEBUG) {
            viewModelScope.launch {
                _debugSummaryActive
                    .flatMapLatest { active ->
                        if (!active) {
                            emptyFlow()
                        } else {
                            combine(
                                repository.observeFinancialSummary(System.currentTimeMillis()),
                                repository.observeTableRowCounts(),
                            ) { summary, counts -> summary to counts }
                        }
                    }
                    .flowOn(Dispatchers.Default)
                    .collect { (summary, counts) ->
                        _uiState.update { it.copy(summary = summary, counts = counts) }
                    }
            }
        }
    }

    fun setUnblockPct(pct: Int) {
        viewModelScope.launch { repository.setSetting("min_unblock_pct", pct.toString()) }
    }

    fun setIncludeSmsLink(enabled: Boolean) {
        viewModelScope.launch { repository.setSetting("include_sms_link", enabled.toString()) }
    }

    fun setCrashDiagnostics(enabled: Boolean) {
        crashReporter.setEnabled(enabled)
        viewModelScope.launch { repository.setSetting("crash_diagnostics_enabled", enabled.toString()) }
    }

    fun setLanguage(languageCode: String) {
        val code = if (languageCode == LocaleHelper.LANG_HINDI) LocaleHelper.LANG_HINDI else LocaleHelper.LANG_ENGLISH
        crashReporter.setCustomKey("language", code)
        viewModelScope.launch {
            repository.setSetting("language_code", code)
            _effects.emit(SettingsEffect.LanguageChanged(code))
        }
    }

    fun resetDemoDatabase() {
        viewModelScope.launch {
            repository.resetDemoDatabase()
            _effects.emit(SettingsEffect.DemoDbReset)
        }
    }

    fun wipeAll() {
        viewModelScope.launch {
            wipeAllData()
            _effects.emit(SettingsEffect.DataWiped)
        }
    }

    fun openSupportEmail() {
        shareExport.openEmailSupport("support@dailyplaza.in", "Daily Plazaa POS Support")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onSetLanguage: (String) -> Unit,
    onSetUnblockPct: (Int) -> Unit,
    onSetIncludeSmsLink: (Boolean) -> Unit,
    onSetCrashDiagnostics: (Boolean) -> Unit,
    onRequestPermission: (PosPermission) -> Unit,
    onResetDemoDb: () -> Unit,
    onWipeAll: () -> Unit,
    onOpenSupport: () -> Unit,
    modifier: Modifier = Modifier,
    helpGuidesEnabled: Boolean = true,
    onSetHelpGuidesEnabled: ((Boolean) -> Unit)? = null,
    onOpenTutorials: (() -> Unit)? = null,
    onOpenOverdueTour: (() -> Unit)? = null,
    onOpenPermissionsVoiceTour: (() -> Unit)? = null,
    promoValidityDateLabel: String? = null,
    promoValidityIsActive: Boolean = true,
    promoStatusLabel: String? = null,
    promoStatusTone: String? = null,
    promoCardTone: String = "primary",
    promoActionLabel: String? = null,
    promoActionType: String = "add",
    isPromoRefreshing: Boolean = false,
    onRefreshPromoStatus: (() -> Unit)? = null,
    onOpenPromoExtension: (() -> Unit)? = null,
    catalogCount: Int = 0,
    onOpenCatalog: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val ext = MaterialTheme.extendedColors
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showWipeConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag(PosTestTags.SETTINGS_SCREEN),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (onOpenPromoExtension != null) {
            item {
                val statusColor = when (promoStatusTone) {
                    "error" -> ext.errorDark
                    "warning" -> ext.warningDark
                    "success" -> ext.successDark
                    else -> ext.onSurfaceSecondary
                }
                val cardBg = when (promoCardTone) {
                    "error" -> MaterialTheme.colorScheme.errorContainer
                    "warning" -> ext.warningContainer
                    "success" -> ext.successContainer
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
                val cardBorder = when (promoCardTone) {
                    "error" -> ext.errorBorder
                    "warning" -> ext.warningBorder
                    "success" -> ext.successBorder
                    else -> ext.primaryBorder
                }
                val accentColor = when (promoCardTone) {
                    "error" -> ext.errorDark
                    "warning" -> ext.warningDark
                    "success" -> ext.successDark
                    else -> MaterialTheme.colorScheme.primary
                }
                val actionIcon = when (promoActionType) {
                    "retry", "status" -> PosIcons.RotateCcw
                    "support" -> Icons.Outlined.Email
                    "active" -> PosIcons.CircleCheck
                    else -> Icons.Rounded.Add
                }
                val isCalmBadge = promoActionType == "active" 
                Surface(
                    onClick = onOpenPromoExtension,
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .spotlightTarget(PosSpotlightIds.SETTINGS_FREE_USAGE_CARD),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.lg),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.CardGiftcard,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.promo_settings_title),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!promoValidityDateLabel.isNullOrBlank()) {
                                Text(
                                    text = stringResource(
                                        if (promoValidityIsActive) DesignR.string.promo_settings_free_till else DesignR.string.promo_settings_ended_on,
                                        promoValidityDateLabel,
                                    ),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = when {
                                        !promoValidityIsActive -> ext.errorDark
                                        promoCardTone == "warning" -> ext.onSurfaceSecondary
                                        else -> ext.successDark
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (!promoStatusLabel.isNullOrBlank()) {
                                Text(
                                    text = promoStatusLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = statusColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        val isInPlaceRefresh = promoActionType == "status" && onRefreshPromoStatus != null
                        val spinAngle = if (isInPlaceRefresh && isPromoRefreshing) {
                            val infinite = rememberInfiniteTransition(label = "promoRefreshSpin")
                            val angle by infinite.animateFloat(
                                initialValue = 0f,
                                targetValue = -360f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 850, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart,
                                ),
                                label = "promoRefreshAngle",
                            )
                            angle
                        } else {
                            0f
                        }
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (isCalmBadge) MaterialTheme.colorScheme.surface else accentColor,
                            border = if (isCalmBadge) BorderStroke(1.dp, ext.successBorder) else null,
                            modifier = if (isInPlaceRefresh) {
                                Modifier.clickable(enabled = !isPromoRefreshing) { onRefreshPromoStatus?.invoke() }
                            } else {
                                Modifier
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = actionIcon,
                                    contentDescription = null,
                                    tint = if (isCalmBadge) ext.successDark else Color.White,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .graphicsLayer { rotationZ = spinAngle },
                                )
                                Text(
                                    text = promoActionLabel ?: stringResource(DesignR.string.promo_settings_open),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isCalmBadge) ext.successDark else Color.White,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (onOpenCatalog != null) {
            item {
                Surface(
                    onClick = onOpenCatalog,
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.primaryBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(DailyPlazaRadii.xl))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = PosIcons.Package,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.settings_catalog_title, catalogCount),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(DesignR.string.settings_catalog_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
        // Section 1 — Preferences (first & most important, header outside card)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionHeader(
                    title = stringResource(DesignR.string.settings_preferences_title),
                )
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // App Language Switcher (English / हिंदी)
                        val activeLang = remember(state.settings.languageCode) {
                            LocaleHelper.getSavedLanguage(context)
                        }
                        Column(
                            modifier = Modifier.spotlightTarget(PosSpotlightIds.SETTINGS_LANGUAGE_ROW),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(stringResource(DesignR.string.settings_language_title), style = MaterialTheme.typography.labelLarge)
                            Text(stringResource(DesignR.string.settings_language_desc), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    Triple(LocaleHelper.LANG_ENGLISH, DesignR.string.lang_english, PosTestTags.SETTINGS_LANG_EN),
                                    Triple(LocaleHelper.LANG_HINDI, DesignR.string.lang_hindi, PosTestTags.SETTINGS_LANG_HI),
                                ).forEach { (code, labelRes, tag) ->
                                    val selected = activeLang == code
                                    Surface(
                                        onClick = { if (!selected) onSetLanguage(code) },
                                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 44.dp)
                                            .testTag(tag),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = stringResource(labelRes),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(
                            modifier = Modifier.spotlightTarget(PosSpotlightIds.SETTINGS_UDHAAR_RULES),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    stringResource(DesignR.string.settings_unblock_limit),
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.weight(1f),
                                )
                                if (onOpenOverdueTour != null) {
                                    PosSheetHelpButton(
                                        expanded = false,
                                        onToggle = onOpenOverdueTour,
                                    )
                                }
                            }
                            Text(stringResource(DesignR.string.settings_unblock_desc), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(20, 30, 50, 75, 100).forEach { pct ->
                                    val active = state.settings.minUnblockPct == pct
                                    Surface(
                                        onClick = { onSetUnblockPct(pct) },
                                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 44.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("$pct%", style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow(
                            title = stringResource(DesignR.string.settings_sms_link),
                            subtitle = stringResource(DesignR.string.settings_sms_link_desc),
                            checked = state.settings.includeSmsLink,
                            onCheckedChange = onSetIncludeSmsLink,
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow(
                            title = stringResource(DesignR.string.settings_crash_diag),
                            subtitle = stringResource(DesignR.string.settings_crash_diag_desc),
                            checked = state.settings.crashDiagnosticsEnabled,
                            onCheckedChange = onSetCrashDiagnostics,
                        )
                    }
                }
            }
        }

        // Section 2 — Permissions (outside header + runtime permissions card)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionHeader(
                    title = stringResource(DesignR.string.settings_permissions_title),
                    trailing = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (onOpenPermissionsVoiceTour != null) {
                                PosSheetHelpButton(
                                    expanded = false,
                                    onToggle = onOpenPermissionsVoiceTour,
                                )
                            }
                            Surface(
                                onClick = {
                                    PosPermissionManager.resetAllTracking(context)
                                    PosPermissionManager.openAppSettings(context)
                                },
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, ext.primaryBorder),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(
                                        text = stringResource(DesignR.string.reset_all),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    },
                )
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .spotlightTarget(PosSpotlightIds.SETTINGS_PERMISSIONS_CARD),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        PosPermission.entries.forEachIndexed { idx, perm ->
                            val granted = PosPermissionManager.isGranted(context, perm)
                            val (iconBg, iconTint) = when (perm) {
                                PosPermission.CAMERA -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
                                PosPermission.MICROPHONE -> ext.secondaryContainer to MaterialTheme.colorScheme.secondary
                                PosPermission.LOCATION -> ext.warningContainer to ext.warning
                                PosPermission.NOTIFICATIONS -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
                            }
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(DailyPlazaRadii.xl))
                                        .background(iconBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = perm.icon,
                                        contentDescription = null,
                                        tint = iconTint,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = stringResource(perm.titleRes),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = stringResource(perm.reasonRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = granted,
                                    onCheckedChange = {
                                        if (!granted) onRequestPermission(perm) else PosPermissionManager.openAppSettings(context)
                                    },
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(DailyPlazaRadii.xl))
                                    .background(ext.successContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.Wifi, contentDescription = null, tint = ext.success, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    stringResource(DesignR.string.perm_internet_title),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    stringResource(DesignR.string.perm_internet_reason),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = true, onCheckedChange = null, enabled = false)
                        }
                    }
                }
            }
        }

        // Section 3 — Help & Tutorials (outside header + toggle/link card)
        if (onSetHelpGuidesEnabled != null || onOpenTutorials != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsSectionHeader(
                        title = stringResource(DesignR.string.settings_help_section_title),
                    )
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (onSetHelpGuidesEnabled != null) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                    ToggleRow(
                                        title = stringResource(DesignR.string.settings_help_toggle_title),
                                        subtitle = stringResource(DesignR.string.settings_help_toggle_desc),
                                        checked = helpGuidesEnabled,
                                        onCheckedChange = onSetHelpGuidesEnabled,
                                    )
                                }
                            }
                            if (onSetHelpGuidesEnabled != null && onOpenTutorials != null) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            if (onOpenTutorials != null) {
                                LegalRow(
                                    icon = Icons.AutoMirrored.Outlined.HelpOutline,
                                    title = stringResource(DesignR.string.settings_tutorials_label),
                                    tint = MaterialTheme.colorScheme.primary,
                                    onClick = onOpenTutorials,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 4 — Legal, Privacy & Support (outside header + links card)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionHeader(
                    title = stringResource(DesignR.string.settings_legal_title),
                    trailing = {
                        Text("v1.0.0", style = MaterialTheme.typography.labelMedium, color = ext.onSurfaceMuted)
                    },
                )
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .spotlightTarget(PosSpotlightIds.SETTINGS_LEGAL_CARD),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LegalRow(Icons.Outlined.Shield, stringResource(DesignR.string.settings_privacy_policy)) { showPrivacyDialog = true }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        LegalRow(Icons.Outlined.Description, stringResource(DesignR.string.settings_terms_of_use)) { showTermsDialog = true }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        LegalRow(Icons.Outlined.Email, stringResource(DesignR.string.settings_support_label), onClick = onOpenSupport)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        LegalRow(
                            icon = Icons.Outlined.DeleteOutline,
                            title = stringResource(DesignR.string.settings_wipe_all),
                            tint = ext.errorDark,
                            modifier = Modifier.testTag(PosTestTags.SETTINGS_WIPE_BTN),
                        ) { showWipeConfirm = true }
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(DesignR.string.settings_open_food_facts_attribution),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }

        // Section 5 — Debug-Only Live Data Summary Card (hidden in Release Play Store builds)
        if (BuildConfig.DEBUG) {
            item {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = MaterialTheme.colorScheme.inverseSurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(DesignR.string.settings_data_summary), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                            Surface(
                                onClick = onResetDemoDb,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(stringResource(DesignR.string.settings_db_reset), style = MaterialTheme.typography.labelMedium, color = ext.errorBorderStrong)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DebugMetric(stringResource(DesignR.string.settings_cash_in_hand), "₹${state.summary.cashInHand}", ext.successLight, Modifier.weight(1f))
                            DebugMetric(stringResource(DesignR.string.settings_upi_received), "₹${state.summary.upiReceived}", ext.primaryBorder, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DebugMetric(stringResource(DesignR.string.settings_total_orders), "${state.summary.totalOrders} (₹${state.summary.totalOrderValue})", Color.White, Modifier.weight(1f))
                            DebugMetric(stringResource(DesignR.string.settings_pending_overdue), "${state.summary.pendingOrders}/${state.summary.overdueOrders} (₹${state.summary.pendingValue})", ext.errorBorderStrong, Modifier.weight(1f))
                        }

                        val c = state.counts
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("shops: ${c.shops}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("catalog_items: ${c.catalogItems}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("customers: ${c.customers}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("bills: ${c.bills}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("bill_items: ${c.billItems}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("payment_txns: ${c.paymentTransactions}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("reminder_logs: ${c.reminderLogs}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("bill_returns: ${c.billReturns}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("app_settings: ${c.appSettings}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        PosModalBottomSheet(onDismissRequest = { showPrivacyDialog = false }) {
            PosSheetScaffold(
                title = stringResource(DesignR.string.settings_privacy_policy),
                leading = { PosSheetHeaderIcon(icon = PosIcons.ShieldCheck) },
                trailing = { PosSheetQuietCloseButton(onClick = { showPrivacyDialog = false }) },
            ) {
                Text(stringResource(DesignR.string.privacy_policy_body), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = { showPrivacyDialog = false },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) { Text(stringResource(DesignR.string.close)) }
            }
        }
    }
    if (showTermsDialog) {
        PosModalBottomSheet(onDismissRequest = { showTermsDialog = false }) {
            PosSheetScaffold(
                title = stringResource(DesignR.string.settings_terms_of_use),
                leading = { PosSheetHeaderIcon(icon = PosIcons.BookOpen) },
                trailing = { PosSheetQuietCloseButton(onClick = { showTermsDialog = false }) },
            ) {
                Text(stringResource(DesignR.string.terms_of_use_body), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = { showTermsDialog = false },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) { Text(stringResource(DesignR.string.close)) }
            }
        }
    }
    if (showWipeConfirm) {
        PosDialog(
            onDismissRequest = { showWipeConfirm = false },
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
                    Text(stringResource(DesignR.string.wipe_confirm_title), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(DesignR.string.wipe_confirm_body), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showWipeConfirm = false },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                        ) { Text(stringResource(DesignR.string.cancel), style = MaterialTheme.typography.labelLarge) }
                        Button(
                            onClick = {
                                showWipeConfirm = false
                                onWipeAll()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                        ) { Text(stringResource(DesignR.string.wipe_confirm_cta), style = MaterialTheme.typography.labelLarge, maxLines = 1) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun DebugMetric(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.extendedColors.inverseSurfaceElevated,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
            Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor)
        }
    }
}

@Composable
private fun LegalRow(
    icon: ImageVector,
    title: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, color = tint)
    }
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            trailing()
        }
    }
}
