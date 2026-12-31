package com.dailyplazaa.pos.core.designsystem.components

import android.content.Context
import androidx.annotation.StringRes
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import com.dailyplazaa.pos.core.designsystem.R
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

object PosSpotlightIds {
    const val READ_ONLY_BANNER = "read_only_banner"
    const val BILLING_SEARCH_BAR = "billing_search_bar"
    const val BILLING_EMPTY_ACTIONS = "billing_empty_actions"
    const val BILLING_VOICE_FAB = "billing_voice_fab"
    const val BILLING_CUSTOMER_DISCOUNT = "billing_customer_discount"
    const val BILLING_CHECKOUT_TOTAL = "billing_checkout_total"
    const val BILLING_DISCOUNT_BTN = "billing_discount_btn"
    const val BILLING_CUSTOMER_BTN = "billing_customer_btn"
    const val BILLING_PAY_MODES = "billing_pay_modes"
    const val BILLING_PAY_CASH = "billing_pay_cash"
    const val BILLING_PAY_UPI = "billing_pay_upi"
    const val BILLING_PAY_CREDIT = "billing_pay_credit"
    const val BILLING_PAY_SPLIT = "billing_pay_split"
    const val BILLING_QUICK_ADD_ROW = "billing_quick_add_row"
    const val BILLING_CART_HEADER = "billing_cart_header"
    const val BILLING_NEWEST_CHIP = "billing_newest_chip"
    const val BILLING_FIRST_CART_ITEM = "billing_first_cart_item"
    const val BILLING_FIRST_ITEM_EDIT = "billing_first_item_edit"
    const val BILLING_FIRST_ITEM_DELETE = "billing_first_item_delete"
    const val BILLING_FIRST_ITEM_STEPPER = "billing_first_item_stepper"
    const val CUSTOMERS_ADD_BTN = "customers_add_btn"
    const val SHOP_CATALOG_CARD = "shop_catalog_card"
    const val SHOP_PURCHASE_CARD = "shop_purchase_card"
    const val SHOP_TOP_SELLING_CARD = "shop_top_selling_card"
    const val NAV_BILL_BOOK = "nav_bill_book"
    const val NAV_CUSTOMERS = "nav_customers"
    const val TOP_BAR_LEDGER = "top_bar_ledger"
    const val BILLBOOK_FILTER_ROW = "billbook_filter_row"
    const val BILLBOOK_FIRST_CARD = "billbook_first_card"
    const val BILLBOOK_UDHAAR_CARD = "billbook_udhaar_card"
    const val BILLBOOK_EMPTY_CTA = "billbook_empty_cta"
    const val BILLBOOK_UDHAAR_SETTLE_BTN = "billbook_udhaar_settle_btn"
    const val BILLBOOK_UDHAAR_REMIND_ROW = "billbook_udhaar_remind_row"
    const val CUSTOMERS_KPI_ROW = "customers_kpi_row"
    const val CUSTOMERS_SEARCH_ADD_ROW = "customers_search_add_row"
    const val CUSTOMERS_EMPTY_ADD_BTN = "customers_empty_add_btn"
    const val CUSTOMERS_FILTER_ROW = "customers_filter_row"
    const val CUSTOMERS_FIRST_CARD = "customers_first_card"
    const val SHOP_HERO_OR_PREVIEW = "shop_hero_or_preview"
    const val SHOP_SUMMARY_CARD = "shop_summary_card"
    const val SHOP_EDIT_OR_SAVE = "shop_edit_or_save"
    const val SETTINGS_FREE_USAGE_CARD = "settings_free_usage_card"
    const val SETTINGS_PERMISSIONS_CARD = "settings_permissions_card"
    const val SETTINGS_LANGUAGE_ROW = "settings_language_row"
    const val SETTINGS_UDHAAR_RULES = "settings_udhaar_rules"
    const val SETTINGS_LEGAL_CARD = "settings_legal_card"
    // Shop Registration Form targets
    const val SHOP_FORM_LOCATION_BTN = "shop_form_location_btn"
    // In-Sheet Spotlight targets (rendered inside PosModalBottomSheet's own DialogWindow)
    const val SHEET_DISCOUNT_INPUTS = "sheet_discount_inputs"
    const val SHEET_DISCOUNT_QUICK = "sheet_discount_quick"
    const val SHEET_SPLIT_PAID = "sheet_split_paid"
    const val SHEET_SPLIT_REMAINING = "sheet_split_remaining"
    const val SHEET_PICKER_SEARCH = "sheet_picker_search"
    const val SHEET_PICKER_NEW_BTN = "sheet_picker_new_btn"
    const val SHEET_PICKER_EMPTY_ADD_BTN = "sheet_picker_empty_add_btn"
    const val SHEET_PICKER_LIST = "sheet_picker_list"
    const val SHEET_SCANNER_CAMERA = "sheet_scanner_camera"
    const val SHEET_SCANNER_TORCH = "sheet_scanner_torch"
    const val SHEET_SCANNER_MANUAL = "sheet_scanner_manual"
    const val SHEET_VOICE_AI_INPUT = "sheet_voice_ai_input"
    const val SHEET_VOICE_AI_PREVIEW = "sheet_voice_ai_preview"
    const val SHEET_VOICE_AI_CHIPS = "sheet_voice_ai_chips"
    const val SHEET_PARSED_DELETE = "sheet_parsed_delete"
    const val SHEET_PARSED_CORE = "sheet_parsed_core"
    const val SHEET_PARSED_OPT_VARIANT = "sheet_parsed_opt_variant"
    const val SHEET_PARSED_OPT_MRP = "sheet_parsed_opt_mrp"
    const val SHEET_PARSED_OPT_BRAND = "sheet_parsed_opt_brand"
    const val SHEET_PARSED_OPT_CATEGORY = "sheet_parsed_opt_category"
    const val SHEET_PARSED_TOTAL = "sheet_parsed_total"
    const val SHEET_PARSED_CONFIRM = "sheet_parsed_confirm"
    const val SHEET_SETTLE_MODE = "sheet_settle_mode"
    const val SHEET_SETTLE_AMOUNT = "sheet_settle_amount"
    const val SHEET_RETURN_ITEMS = "sheet_return_items"
    const val SHEET_RETURN_REFUND = "sheet_return_refund"
    const val SHEET_CUST_EDIT_FIELDS = "sheet_cust_edit_fields"
    const val SHEET_CUST_EDIT_MOBILE = "sheet_cust_edit_mobile"
    const val SHEET_CUST_EDIT_PROFILE = "sheet_cust_edit_profile"
    const val SHEET_CUST_EDIT_AGE = "sheet_cust_edit_age"
    const val SHEET_CUST_EDIT_SAVE = "sheet_cust_edit_save"
    const val SHEET_CUST_DETAIL_BODY = "sheet_cust_detail_body"
    const val SHEET_REMINDER_BODY = "sheet_reminder_body"
    const val SHEET_OTP_BODY = "sheet_otp_body"
    const val SHEET_HISAAB_BODY = "sheet_hisaab_body"
    const val SHEET_HISAAB_CASH = "sheet_hisaab_cash"
    const val SHEET_HISAAB_UPI = "sheet_hisaab_upi"
    const val SHEET_HISAAB_CREDIT = "sheet_hisaab_credit"
    const val SHEET_HISAAB_PENDING_UDHAAR = "sheet_hisaab_pending_udhaar"
    const val SHEET_HISAAB_VIEW_ALL_CREDIT = "sheet_hisaab_view_all_credit"
    const val SHEET_SHOP_LIST = "sheet_shop_list"
}

enum class PosTutorialTourId(
    val prefKey: String,
    @param:StringRes val readOnlyActionRes: Int? = null,
    val version: Int = 1,
) {
    FULL_BILLING_JOURNEY("tour_full_billing", R.string.tutorial_read_only_action_billing),
    BLANK_SCREEN_ADD_BILL("tour_blank_screen_add", R.string.tutorial_read_only_action_billing),
    UDHAAR_AND_BILLBOOK("tour_udhaar_billbook", R.string.tutorial_read_only_action_billbook),
    BILLBOOK_BASIC_JOURNEY("tour_billbook_basic", R.string.tutorial_read_only_action_billbook),
    CUSTOMERS_BASIC_JOURNEY("tour_customers_basic", R.string.tutorial_read_only_action_customers),
    SHOP_BASIC_JOURNEY("tour_shop_basic", R.string.tutorial_read_only_action_shop),
    HISAAB_BASIC_JOURNEY("tour_hisaab_basic", R.string.tutorial_read_only_action_hisaab),
    SETTINGS_BASIC_JOURNEY("tour_settings_basic", null),
    BILLING_SHEETS_GUIDE("tour_billing_sheets", R.string.tutorial_read_only_action_billing),
    BILLBOOK_SHEETS_GUIDE("tour_billbook_sheets", R.string.tutorial_read_only_action_billbook),
    CUSTOMER_SHEETS_GUIDE("tour_customer_sheets", R.string.tutorial_read_only_action_customers),
    SHOP_SHEETS_GUIDE("tour_shop_sheets", R.string.tutorial_read_only_action_shop),
    CART_MANAGEMENT_JOURNEY("tour_cart_management", R.string.tutorial_read_only_action_billing),
    OVERDUE_RECOVERY_JOURNEY("tour_overdue_recovery", R.string.tutorial_read_only_action_customers),
    SHOP_REGISTRATION_JOURNEY("tour_shop_registration", R.string.tutorial_read_only_action_shop),
    PERMISSIONS_VOICE_AI_JOURNEY("tour_permissions_voice_ai", R.string.tutorial_read_only_action_billing),
    RECEIPT_RETURN_JOURNEY("tour_receipt_return", R.string.tutorial_read_only_action_billbook),
    BILLBOOK_EMPTY_GUIDE("tour_billbook_empty", R.string.tutorial_read_only_action_billbook),
    CUSTOMERS_EMPTY_GUIDE("tour_customers_empty", R.string.tutorial_read_only_action_customers),
}

enum class SpotlightVisualPreview {
    NONE,
    CUSTOMER_DISCOUNT_BAR,
    PAYMENT_MODES_BAR,
    BILLBOOK_CARD_ACTIONS,
    BILLBOOK_UDHAAR_SETTLE,
    CUSTOMERS_CARD_ACTIONS,
    CUSTOMERS_LEDGER_OTP,
    SHOP_PROFIT_SUMMARY,
    SHOP_CATALOG_RATES,
    SHOP_TOP_INSIGHTS,
    HISAAB_TODAY_SALES,
    HISAAB_PENDING_DUES,
    HISAAB_UNCATALOGUED_SAVE,
    SETTINGS_FREE_USAGE_PREVIEW,
    SETTINGS_LANG_PREVIEW,
    SETTINGS_RULES_PREVIEW,
    SETTINGS_SAFETY_PREVIEW,
}

data class SpotlightStep(
    val id: String,
    val targetKey: String?,
    val extraTargetKeys: List<String> = emptyList(),
    val badge: String,
    val title: String,
    val description: String,
    val tip: String? = null,
    val icon: ImageVector? = null,
    val iconTint: Color = Color.Unspecified,
    val iconSlot: (@Composable () -> Unit)? = null,
    val preview: SpotlightVisualPreview = SpotlightVisualPreview.NONE,
    val cornerRadiusDp: Dp = 16.dp,
    val paddingDp: Dp = 6.dp,
    val version: Int = 1,
)

@Stable
class SpotlightRegistry {
    private val targets = mutableStateMapOf<String, Rect>()

    fun update(key: String, rect: Rect) {
        if (rect.width > 0f && rect.height > 0f) {
            targets[key] = rect
        }
    }

    private val bringIntoViewActions = mutableMapOf<String, suspend () -> Unit>()

    fun registerBringIntoView(key: String, action: suspend () -> Unit) {
        bringIntoViewActions[key] = action
    }

    suspend fun bringIntoView(key: String?) {
        if (key != null) {
            runCatching { bringIntoViewActions[key]?.invoke() }
        }
    }

    fun remove(key: String) {
        targets.remove(key)
        bringIntoViewActions.remove(key)
    }

    fun get(key: String?): Rect? = if (key != null) targets[key] else null
}

val LocalSpotlightRegistry = compositionLocalOf<SpotlightRegistry?> { null }
val LocalHelpGuidesEnabled = compositionLocalOf { true }
val LocalSheetSpotlightLauncher = compositionLocalOf<((List<SpotlightStep>) -> Unit)?> { null }

enum class PosSheetTourId {
    BARCODE_SCANNER,
    VOICE_AI,
    DISCOUNT,
    CUSTOMER_PICKER,
    SPLIT_PAYMENT,
    PARSED_PREVIEW,
    SETTLE_DUE,
    RETURN_ITEMS,
    CUSTOMER_EDITOR,
    CUSTOMER_DETAIL,
    CUSTOMER_REMINDER,
    CUSTOMER_OTP,
    HISAAB,
    CATALOG_UPDATE,
    PURCHASE_RATES,
    TOP_SELLING,
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.spotlightTarget(
    key: String,
    topInsetDp: Dp = 0.dp,
): Modifier = composed {
    val registry = LocalSpotlightRegistry.current
    val density = LocalDensity.current
    val verticalMarginPx = with(density) { 24.dp.toPx() }
    val maxFocusHeightPx = with(density) { 240.dp.toPx() }
    val topInsetPx = with(density) { topInsetDp.toPx() }
    val bringIntoViewRequester = remember(key) { BringIntoViewRequester() }
    var lastSize by remember(key) { mutableStateOf(Size.Zero) }
    DisposableEffect(registry, key, bringIntoViewRequester, verticalMarginPx, maxFocusHeightPx) {
        registry?.registerBringIntoView(key) {
            val sz = lastSize
            if (sz.width > 0f && sz.height > 0f) {
                val safeBottom = minOf(sz.height, maxFocusHeightPx)
                val safeTop = if (sz.height > maxFocusHeightPx) 0f else -verticalMarginPx
                bringIntoViewRequester.bringIntoView(
                    Rect(0f, safeTop, sz.width, safeBottom),
                )
            } else {
                bringIntoViewRequester.bringIntoView()
            }
        }
        onDispose { registry?.remove(key) }
    }
    this
        .bringIntoViewRequester(bringIntoViewRequester)
        .onGloballyPositioned { coords ->
            if (registry != null && coords.isAttached) {
                val pos = coords.positionInRoot()
                val sz = coords.size.toSize()
                if (sz.width > 0f && sz.height > 0f) {
                    lastSize = sz
                    val trimmedHeight = (sz.height - topInsetPx).coerceAtLeast(1f)
                    registry.update(key, Rect(Offset(pos.x, pos.y + topInsetPx), Size(sz.width, trimmedHeight)))
                }
            }
        }
}

object PosTutorialPrefs {
    private const val PREFS_NAME = "dailyplazaa_tutorial_prefs"
    private const val KEY_AUTO_BILLING_SEEN = "auto_billing_tour_seen"
    private const val KEY_AUTO_BILLBOOK_SEEN = "auto_billbook_tour_seen"
    private const val KEY_AUTO_CUSTOMERS_SEEN = "auto_customers_tour_seen"
    private const val KEY_AUTO_SHOP_SEEN = "auto_shop_tour_seen"
    private const val KEY_AUTO_SETTINGS_SEEN = "auto_settings_tour_seen"
    private const val KEY_HELP_GUIDES_ENABLED = "help_guides_enabled"
    private const val KEY_VOICE_GUIDE_ENABLED = "voice_guide_enabled"

    fun isVoiceGuideEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_VOICE_GUIDE_ENABLED, false)

    fun setVoiceGuideEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VOICE_GUIDE_ENABLED, enabled)
            .apply()
    }

    fun isHelpGuidesEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_HELP_GUIDES_ENABLED, true)

    fun setHelpGuidesEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HELP_GUIDES_ENABLED, enabled)
            .apply()
    }

    private fun seenVersion(context: Context, legacyKey: String): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val verKey = "${legacyKey}_ver"
        return if (prefs.contains(verKey)) {
            prefs.getInt(verKey, 0)
        } else if (prefs.getBoolean(legacyKey, false)) {
            1
        } else {
            0
        }
    }

    private fun markVersionSeen(context: Context, legacyKey: String, version: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(legacyKey, true)
            .putInt("${legacyKey}_ver", version)
            .apply()
    }

    fun hasSeenAutoTour(context: Context): Boolean =
        seenVersion(context, KEY_AUTO_BILLING_SEEN) >= PosTutorialTourId.FULL_BILLING_JOURNEY.version

    fun markAutoTourSeen(context: Context) {
        markVersionSeen(context, KEY_AUTO_BILLING_SEEN, PosTutorialTourId.FULL_BILLING_JOURNEY.version)
    }

    fun hasSeenBillBookAutoTour(context: Context): Boolean =
        seenVersion(context, KEY_AUTO_BILLBOOK_SEEN) >= PosTutorialTourId.BILLBOOK_BASIC_JOURNEY.version

    fun markBillBookAutoTourSeen(context: Context) {
        markVersionSeen(context, KEY_AUTO_BILLBOOK_SEEN, PosTutorialTourId.BILLBOOK_BASIC_JOURNEY.version)
    }

    fun hasSeenCustomersAutoTour(context: Context): Boolean =
        seenVersion(context, KEY_AUTO_CUSTOMERS_SEEN) >= PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY.version

    fun markCustomersAutoTourSeen(context: Context) {
        markVersionSeen(context, KEY_AUTO_CUSTOMERS_SEEN, PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY.version)
    }

    fun hasSeenShopAutoTour(context: Context): Boolean =
        seenVersion(context, KEY_AUTO_SHOP_SEEN) >= PosTutorialTourId.SHOP_BASIC_JOURNEY.version

    fun markShopAutoTourSeen(context: Context) {
        markVersionSeen(context, KEY_AUTO_SHOP_SEEN, PosTutorialTourId.SHOP_BASIC_JOURNEY.version)
    }

    fun hasSeenSettingsAutoTour(context: Context): Boolean =
        seenVersion(context, KEY_AUTO_SETTINGS_SEEN) >= PosTutorialTourId.SETTINGS_BASIC_JOURNEY.version

    fun markSettingsAutoTourSeen(context: Context) {
        markVersionSeen(context, KEY_AUTO_SETTINGS_SEEN, PosTutorialTourId.SETTINGS_BASIC_JOURNEY.version)
    }

    private val legacyExcludedNewStepIds = setOf("set_step_free_usage")

    fun seenStepVersion(
        context: Context,
        stepId: String,
        legacyScreenSeen: Boolean = false,
    ): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = "step_ver_$stepId"
        return when {
            prefs.contains(key) -> prefs.getInt(key, 0)
            legacyScreenSeen && stepId !in legacyExcludedNewStepIds -> 1
            else -> 0
        }
    }

    fun hasSeenStep(
        context: Context,
        step: SpotlightStep,
        legacyScreenSeen: Boolean = false,
    ): Boolean = seenStepVersion(context, step.id, legacyScreenSeen) >= step.version

    fun markStepsSeen(context: Context, steps: List<SpotlightStep>) {
        if (steps.isEmpty()) return
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        steps.forEach { step ->
            editor.putInt("step_ver_${step.id}", step.version)
        }
        editor.apply()
    }

    fun hasUnseenAutoSteps(
        context: Context,
        tourId: PosTutorialTourId,
        steps: List<SpotlightStep>,
    ): Boolean {
        val legacySeen = isLegacyAutoTourSeen(context, tourId)
        return steps.any { !hasSeenStep(context, it, legacySeen) }
    }

    fun isLegacyAutoTourSeen(context: Context, tourId: PosTutorialTourId): Boolean = when (tourId) {
        PosTutorialTourId.BILLBOOK_BASIC_JOURNEY -> hasSeenBillBookAutoTour(context)
        PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY -> hasSeenCustomersAutoTour(context)
        PosTutorialTourId.SHOP_BASIC_JOURNEY -> hasSeenShopAutoTour(context)
        PosTutorialTourId.SETTINGS_BASIC_JOURNEY -> hasSeenSettingsAutoTour(context)
        else -> hasSeenAutoTour(context)
    }

    fun hasUnseenStepIds(
        context: Context,
        tourId: PosTutorialTourId,
        stepIds: List<String>,
    ): Boolean {
        val legacySeen = isLegacyAutoTourSeen(context, tourId)
        return stepIds.any { seenStepVersion(context, it, legacySeen) < 1 }
    }

    fun filterAutoSteps(
        context: Context,
        tourId: PosTutorialTourId,
        baseSteps: List<SpotlightStep>,
        registry: SpotlightRegistry? = null,
    ): List<SpotlightStep> {
        val legacySeen = isLegacyAutoTourSeen(context, tourId)
        val rendered = if (registry != null) {
            baseSteps.filter { s ->
                if (s.targetKey == null) {
                    true
                } else {
                    val hasPrimary = registry.get(s.targetKey)?.let { it.width > 1f && it.height > 1f } == true
                    val hasExtra = s.extraTargetKeys.any { key ->
                        registry.get(key)?.let { it.width > 1f && it.height > 1f } == true
                    }
                    hasPrimary || hasExtra
                }
            }
        } else {
            baseSteps
        }
        val unseen = rendered.filter { !hasSeenStep(context, it, legacySeen) }
        if (unseen.isEmpty()) return emptyList()
        val cap = if (legacySeen) 2 else 3
        return unseen.take(cap)
    }

    fun isTourCompleted(context: Context, tourId: PosTutorialTourId): Boolean =
        seenVersion(context, tourId.prefKey) >= tourId.version

    fun markTourCompleted(context: Context, tourId: PosTutorialTourId) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(tourId.prefKey, true)
            .putInt("${tourId.prefKey}_ver", tourId.version)
            .apply()
    }
}

@Composable
fun buildBillingTutorialSteps(tourId: PosTutorialTourId): List<SpotlightStep> {
    val primaryTint = MaterialTheme.colorScheme.primary
    val errorTint = MaterialTheme.colorScheme.error
    val ext = MaterialTheme.extendedColors
    val stepSearch = SpotlightStep(
        id = "step_search",
        targetKey = PosSpotlightIds.BILLING_SEARCH_BAR,
        badge = stringResource(R.string.tutorial_step_add_badge),
        title = stringResource(R.string.tutorial_step_search_title),
        description = stringResource(R.string.tutorial_step_search_desc),
        tip = stringResource(R.string.tutorial_step_search_tip),
        icon = PosIcons.Search,
        iconTint = primaryTint,
        cornerRadiusDp = 16.dp,
        paddingDp = 4.dp,
    )
    val stepBlankActions = SpotlightStep(
        id = "step_blank_actions",
        targetKey = PosSpotlightIds.BILLING_EMPTY_ACTIONS,
        badge = stringResource(R.string.tutorial_step_blank_badge),
        title = stringResource(R.string.tutorial_step_blank_title),
        description = stringResource(R.string.tutorial_step_blank_desc),
        tip = stringResource(R.string.tutorial_step_blank_tip),
        icon = PosIcons.ScanBarcode,
        iconTint = primaryTint,
        cornerRadiusDp = 18.dp,
    )
    val stepVoice = SpotlightStep(
        id = "step_voice",
        targetKey = PosSpotlightIds.BILLING_VOICE_FAB,
        badge = stringResource(R.string.tutorial_step_voice_badge),
        title = stringResource(R.string.tutorial_step_voice_title),
        description = stringResource(R.string.tutorial_step_voice_desc),
        tip = stringResource(R.string.tutorial_step_voice_tip),
        icon = PosIcons.Mic,
        iconTint = primaryTint,
        cornerRadiusDp = 32.dp,
        paddingDp = 8.dp,
    )
    val stepCustomerDiscount = SpotlightStep(
        id = "step_customer_discount",
        targetKey = PosSpotlightIds.BILLING_CUSTOMER_DISCOUNT,
        badge = stringResource(R.string.tutorial_step_customer_badge),
        title = stringResource(R.string.tutorial_step_customer_title),
        description = stringResource(R.string.tutorial_step_customer_desc),
        tip = stringResource(R.string.tutorial_step_customer_tip),
        icon = PosIcons.UserRound,
        iconTint = ext.info,
        preview = SpotlightVisualPreview.CUSTOMER_DISCOUNT_BAR,
        cornerRadiusDp = 16.dp,
    )
    val stepPayUdhaar = SpotlightStep(
        id = "step_pay_udhaar",
        targetKey = PosSpotlightIds.BILLING_PAY_MODES,
        badge = stringResource(R.string.tutorial_step_udhaar_badge),
        title = stringResource(R.string.tutorial_step_udhaar_title),
        description = stringResource(R.string.tutorial_step_udhaar_desc),
        tip = stringResource(R.string.tutorial_step_udhaar_tip),
        icon = PosIcons.BookOpen,
        iconTint = ext.info,
        preview = SpotlightVisualPreview.PAYMENT_MODES_BAR,
        cornerRadiusDp = 16.dp,
    )
    val stepBillBook = SpotlightStep(
        id = "step_bill_book",
        targetKey = PosSpotlightIds.NAV_BILL_BOOK,
        badge = stringResource(R.string.tutorial_step_billbook_badge),
        title = stringResource(R.string.tutorial_step_billbook_title),
        description = stringResource(R.string.tutorial_step_billbook_desc),
        tip = stringResource(R.string.tutorial_step_billbook_tip),
        icon = PosIcons.BookText,
        iconTint = ext.info,
        cornerRadiusDp = 14.dp,
        paddingDp = 4.dp,
    )
    val stepLedger = SpotlightStep(
        id = "step_ledger",
        targetKey = PosSpotlightIds.TOP_BAR_LEDGER,
        badge = stringResource(R.string.tutorial_step_ledger_badge),
        title = stringResource(R.string.tutorial_step_ledger_title),
        description = stringResource(R.string.tutorial_step_ledger_desc),
        tip = stringResource(R.string.tutorial_step_ledger_tip),
        icon = PosIcons.PieChart,
        iconTint = ext.success,
        cornerRadiusDp = 16.dp,
    )

    val stepCartItemEdit = SpotlightStep(
        id = "step_cart_item_edit",
        targetKey = PosSpotlightIds.BILLING_FIRST_CART_ITEM,
        badge = stringResource(R.string.tutorial_cart_step3_badge),
        title = stringResource(R.string.tutorial_cart_step3_title),
        description = stringResource(R.string.tutorial_cart_step3_desc),
        tip = stringResource(R.string.tutorial_cart_step3_tip),
        icon = PosIcons.Pencil,
        iconTint = primaryTint,
        cornerRadiusDp = 16.dp,
    )

    return when (tourId) {
        PosTutorialTourId.FULL_BILLING_JOURNEY -> listOf(
            stepSearch,
            stepBlankActions,
            stepVoice,
            stepCartItemEdit,
            stepCustomerDiscount,
            stepPayUdhaar,
        )
        PosTutorialTourId.BLANK_SCREEN_ADD_BILL -> listOf(
            stepSearch,
            stepBlankActions,
            stepVoice,
        )
        PosTutorialTourId.UDHAAR_AND_BILLBOOK -> listOf(
            stepCustomerDiscount,
            stepPayUdhaar,
            stepBillBook,
            stepLedger,
        )
        PosTutorialTourId.BILLBOOK_BASIC_JOURNEY -> listOf(
            SpotlightStep(
                id = "bb_step_filters",
                targetKey = PosSpotlightIds.BILLBOOK_FILTER_ROW,
                badge = stringResource(R.string.tutorial_bb_step1_badge),
                title = stringResource(R.string.tutorial_bb_step1_title),
                description = stringResource(R.string.tutorial_bb_step1_desc),
                tip = stringResource(R.string.tutorial_bb_step1_tip),
                icon = PosIcons.BookText,
                iconTint = ext.info,
                cornerRadiusDp = 14.dp,
                paddingDp = 4.dp,
            ),
            SpotlightStep(
                id = "bb_step_card_details",
                targetKey = PosSpotlightIds.BILLBOOK_FIRST_CARD,
                badge = stringResource(R.string.tutorial_bb_step2_badge),
                title = stringResource(R.string.tutorial_bb_step2_title),
                description = stringResource(R.string.tutorial_bb_step2_desc),
                tip = stringResource(R.string.tutorial_bb_step2_tip),
                icon = PosIcons.ReceiptIndianRupee,
                iconTint = primaryTint,
                preview = SpotlightVisualPreview.BILLBOOK_CARD_ACTIONS,
                cornerRadiusDp = 18.dp,
            ),
            SpotlightStep(
                id = "bb_step_settle_remind",
                targetKey = PosSpotlightIds.BILLBOOK_UDHAAR_SETTLE_BTN,
                badge = stringResource(R.string.tutorial_bb_step3_badge),
                title = stringResource(R.string.tutorial_bb_step3_title),
                description = stringResource(R.string.tutorial_bb_step3_desc),
                tip = stringResource(R.string.tutorial_bb_step3_tip),
                icon = PosIcons.Banknote,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.BILLBOOK_UDHAAR_SETTLE,
                cornerRadiusDp = 14.dp,
                paddingDp = 4.dp,
            ),
            SpotlightStep(
                id = "bb_step_udhaar_remind",
                targetKey = PosSpotlightIds.BILLBOOK_UDHAAR_REMIND_ROW,
                badge = stringResource(R.string.sheet_badge_reminder),
                title = stringResource(R.string.tutorial_bb_remind_title),
                description = stringResource(R.string.tutorial_bb_remind_desc),
                tip = stringResource(R.string.tutorial_cs_step3_tip),
                icon = PosIcons.Bell,
                iconTint = ext.warningDark,
                cornerRadiusDp = 14.dp,
                paddingDp = 4.dp,
            ),
            SpotlightStep(
                id = "bb_step_customers_tab",
                targetKey = PosSpotlightIds.NAV_CUSTOMERS,
                badge = stringResource(R.string.tutorial_bb_step5_badge),
                title = stringResource(R.string.tutorial_bb_step5_title),
                description = stringResource(R.string.tutorial_bb_step5_desc),
                tip = stringResource(R.string.tutorial_bb_step5_tip),
                icon = PosIcons.Users,
                iconTint = ext.info,
                cornerRadiusDp = 14.dp,
                paddingDp = 4.dp,
            ),
        )
        PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY -> listOf(
            SpotlightStep(
                id = "cust_step_search_add",
                targetKey = PosSpotlightIds.CUSTOMERS_SEARCH_ADD_ROW,
                extraTargetKeys = listOf(PosSpotlightIds.CUSTOMERS_EMPTY_ADD_BTN),
                badge = stringResource(R.string.tutorial_cust_step2_badge),
                title = stringResource(R.string.tutorial_cust_step2_title),
                description = stringResource(R.string.tutorial_cust_step2_desc),
                tip = stringResource(R.string.tutorial_cust_step2_tip),
                icon = PosIcons.UserPlus,
                iconTint = ext.info,
                cornerRadiusDp = 16.dp,
                paddingDp = 4.dp,
            ),
            SpotlightStep(
                id = "cust_step_filters",
                targetKey = PosSpotlightIds.CUSTOMERS_FILTER_ROW,
                badge = stringResource(R.string.tutorial_cust_step3_badge),
                title = stringResource(R.string.tutorial_cust_step3_title),
                description = stringResource(R.string.tutorial_cust_step3_desc),
                tip = stringResource(R.string.tutorial_cust_step3_tip),
                icon = PosIcons.Clock,
                iconTint = ext.warningDark,
                cornerRadiusDp = 14.dp,
                paddingDp = 4.dp,
            ),
            SpotlightStep(
                id = "cust_step_kpi",
                targetKey = PosSpotlightIds.CUSTOMERS_KPI_ROW,
                badge = stringResource(R.string.tutorial_cust_step1_badge),
                title = stringResource(R.string.tutorial_cust_step1_title),
                description = stringResource(R.string.tutorial_cust_step1_desc),
                tip = stringResource(R.string.tutorial_cust_step1_tip),
                icon = PosIcons.Users,
                iconTint = ext.info,
                cornerRadiusDp = 16.dp,
                paddingDp = 4.dp,
            ),
            SpotlightStep(
                id = "cust_step_card",
                targetKey = PosSpotlightIds.CUSTOMERS_FIRST_CARD,
                badge = stringResource(R.string.tutorial_cust_step4_badge),
                title = stringResource(R.string.tutorial_cust_step4_title),
                description = stringResource(R.string.tutorial_cust_step4_desc),
                tip = stringResource(R.string.tutorial_cust_step4_tip),
                icon = PosIcons.UserRound,
                iconTint = ext.info,
                preview = SpotlightVisualPreview.CUSTOMERS_CARD_ACTIONS,
                cornerRadiusDp = 18.dp,
            ),
        )
        PosTutorialTourId.SHOP_BASIC_JOURNEY -> listOf(
            SpotlightStep(
                id = "shop_step_identity",
                targetKey = PosSpotlightIds.SHOP_HERO_OR_PREVIEW,
                badge = stringResource(R.string.tutorial_shop_step1_badge),
                title = stringResource(R.string.tutorial_shop_step1_title),
                description = stringResource(R.string.tutorial_shop_step1_desc),
                tip = stringResource(R.string.tutorial_shop_step1_tip),
                icon = PosIcons.Store,
                iconTint = ext.info,
                cornerRadiusDp = 20.dp,
            ),
            SpotlightStep(
                id = "shop_step_profit",
                targetKey = PosSpotlightIds.SHOP_SUMMARY_CARD,
                badge = stringResource(R.string.tutorial_shop_step2_badge),
                title = stringResource(R.string.tutorial_shop_step2_title),
                description = stringResource(R.string.tutorial_shop_step2_desc),
                tip = stringResource(R.string.tutorial_shop_step2_tip),
                icon = PosIcons.PieChart,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.SHOP_PROFIT_SUMMARY,
                cornerRadiusDp = 18.dp,
            ),
            SpotlightStep(
                id = "shop_step_catalog",
                targetKey = PosSpotlightIds.SHOP_CATALOG_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.SHOP_SUMMARY_CARD),
                badge = stringResource(R.string.tutorial_shop_step3_badge),
                title = stringResource(R.string.tutorial_shop_step3_title),
                description = stringResource(R.string.tutorial_shop_step3_desc),
                tip = stringResource(R.string.tutorial_shop_step3_tip),
                icon = PosIcons.Package,
                iconTint = ext.info,
                preview = SpotlightVisualPreview.SHOP_CATALOG_RATES,
            ),
            SpotlightStep(
                id = "shop_step_insights",
                targetKey = PosSpotlightIds.SHOP_TOP_SELLING_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.SHOP_SUMMARY_CARD),
                badge = stringResource(R.string.tutorial_shop_step4_badge),
                title = stringResource(R.string.tutorial_shop_step4_title),
                description = stringResource(R.string.tutorial_shop_step4_desc),
                tip = stringResource(R.string.tutorial_shop_step4_tip),
                icon = PosIcons.ReceiptIndianRupee,
                iconTint = primaryTint,
                preview = SpotlightVisualPreview.SHOP_TOP_INSIGHTS,
            ),
            SpotlightStep(
                id = "shop_step_edit_save",
                targetKey = PosSpotlightIds.SHOP_EDIT_OR_SAVE,
                badge = stringResource(R.string.tutorial_shop_step5_badge),
                title = stringResource(R.string.tutorial_shop_step5_title),
                description = stringResource(R.string.tutorial_shop_step5_desc),
                tip = stringResource(R.string.tutorial_shop_step5_tip),
                icon = PosIcons.Pencil,
                iconTint = primaryTint,
                cornerRadiusDp = 16.dp,
                paddingDp = 6.dp,
            ),
        )
        PosTutorialTourId.HISAAB_BASIC_JOURNEY -> listOf(
            SpotlightStep(
                id = "hisaab_step_open",
                targetKey = PosSpotlightIds.TOP_BAR_LEDGER,
                badge = stringResource(R.string.tutorial_hisaab_step1_badge),
                title = stringResource(R.string.tutorial_hisaab_step1_title),
                description = stringResource(R.string.tutorial_hisaab_step1_desc),
                tip = stringResource(R.string.tutorial_hisaab_step1_tip),
                icon = PosIcons.PieChart,
                iconTint = ext.success,
                cornerRadiusDp = 16.dp,
            ),
            SpotlightStep(
                id = "hisaab_step_today",
                targetKey = PosSpotlightIds.TOP_BAR_LEDGER,
                badge = stringResource(R.string.tutorial_hisaab_step2_badge),
                title = stringResource(R.string.tutorial_hisaab_step2_title),
                description = stringResource(R.string.tutorial_hisaab_step2_desc),
                tip = stringResource(R.string.tutorial_hisaab_step2_tip),
                icon = PosIcons.Banknote,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.HISAAB_TODAY_SALES,
            ),
            SpotlightStep(
                id = "hisaab_step_dues",
                targetKey = PosSpotlightIds.TOP_BAR_LEDGER,
                badge = stringResource(R.string.tutorial_hisaab_step3_badge),
                title = stringResource(R.string.tutorial_hisaab_step3_title),
                description = stringResource(R.string.tutorial_hisaab_step3_desc),
                tip = stringResource(R.string.tutorial_hisaab_step3_tip),
                icon = PosIcons.Clock,
                iconTint = ext.warningDark,
                preview = SpotlightVisualPreview.HISAAB_PENDING_DUES,
            ),
            SpotlightStep(
                id = "hisaab_step_uncat",
                targetKey = PosSpotlightIds.TOP_BAR_LEDGER,
                badge = stringResource(R.string.tutorial_hisaab_step4_badge),
                title = stringResource(R.string.tutorial_hisaab_step4_title),
                description = stringResource(R.string.tutorial_hisaab_step4_desc),
                tip = stringResource(R.string.tutorial_hisaab_step4_tip),
                icon = PosIcons.Package,
                iconTint = ext.info,
                preview = SpotlightVisualPreview.HISAAB_UNCATALOGUED_SAVE,
            ),
        )
        PosTutorialTourId.SETTINGS_BASIC_JOURNEY -> listOf(
            SpotlightStep(
                id = "set_step_free_usage",
                targetKey = PosSpotlightIds.SETTINGS_FREE_USAGE_CARD,
                badge = stringResource(R.string.tutorial_set_free_badge),
                title = stringResource(R.string.tutorial_set_free_title),
                description = stringResource(R.string.tutorial_set_free_desc),
                tip = stringResource(R.string.tutorial_set_free_tip),
                icon = PosIcons.BadgeCheck,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.SETTINGS_FREE_USAGE_PREVIEW,
                cornerRadiusDp = 20.dp,
            ),
            SpotlightStep(
                id = "set_step_perms",
                targetKey = PosSpotlightIds.SETTINGS_PERMISSIONS_CARD,
                badge = stringResource(R.string.tutorial_set_step1_badge),
                title = stringResource(R.string.tutorial_set_step1_title),
                description = stringResource(R.string.tutorial_set_step1_desc),
                tip = stringResource(R.string.tutorial_set_step1_tip),
                icon = PosIcons.ShieldCheck,
                iconTint = ext.success,
                cornerRadiusDp = 18.dp,
            ),
            SpotlightStep(
                id = "set_step_lang",
                targetKey = PosSpotlightIds.SETTINGS_LANGUAGE_ROW,
                badge = stringResource(R.string.tutorial_set_step2_badge),
                title = stringResource(R.string.tutorial_set_step2_title),
                description = stringResource(R.string.tutorial_set_step2_desc),
                tip = stringResource(R.string.tutorial_set_step2_tip),
                icon = PosIcons.Settings,
                preview = SpotlightVisualPreview.SETTINGS_LANG_PREVIEW,
                cornerRadiusDp = 16.dp,
            ),
            SpotlightStep(
                id = "set_step_rules",
                targetKey = PosSpotlightIds.SETTINGS_UDHAAR_RULES,
                badge = stringResource(R.string.tutorial_set_step3_badge),
                title = stringResource(R.string.tutorial_set_step3_title),
                description = stringResource(R.string.tutorial_set_step3_desc),
                tip = stringResource(R.string.tutorial_set_step3_tip),
                icon = PosIcons.ToggleRight,
                preview = SpotlightVisualPreview.SETTINGS_RULES_PREVIEW,
                cornerRadiusDp = 16.dp,
            ),
            SpotlightStep(
                id = "set_step_legal",
                targetKey = PosSpotlightIds.SETTINGS_LEGAL_CARD,
                badge = stringResource(R.string.tutorial_set_step4_badge),
                title = stringResource(R.string.tutorial_set_step4_title),
                description = stringResource(R.string.tutorial_set_step4_desc),
                tip = stringResource(R.string.tutorial_set_step4_tip),
                icon = PosIcons.Lightbulb,
                iconTint = ext.warningDark,
                preview = SpotlightVisualPreview.SETTINGS_SAFETY_PREVIEW,
                cornerRadiusDp = 18.dp,
            ),
        )
        PosTutorialTourId.BILLING_SHEETS_GUIDE -> listOf(
            SpotlightStep(
                id = "bs_scanner",
                targetKey = PosSpotlightIds.BILLING_SEARCH_BAR,
                badge = stringResource(R.string.tutorial_bs_step1_badge),
                title = stringResource(R.string.tutorial_bs_step1_title),
                description = stringResource(R.string.tutorial_bs_step1_desc),
                tip = stringResource(R.string.tutorial_bs_step1_tip),
                icon = PosIcons.ScanBarcode,
                iconTint = primaryTint,
                cornerRadiusDp = 18.dp,
            ),
            SpotlightStep(
                id = "bs_voice",
                targetKey = PosSpotlightIds.BILLING_VOICE_FAB,
                badge = stringResource(R.string.tutorial_bs_step2_badge),
                title = stringResource(R.string.tutorial_bs_step2_title),
                description = stringResource(R.string.tutorial_bs_step2_desc),
                tip = stringResource(R.string.tutorial_bs_step2_tip),
                icon = PosIcons.Mic,
                iconTint = primaryTint,
                cornerRadiusDp = 32.dp,
                paddingDp = 8.dp,
            ),
            SpotlightStep(
                id = "bs_parsed_edit",
                targetKey = PosSpotlightIds.BILLING_FIRST_ITEM_EDIT,
                extraTargetKeys = listOf(PosSpotlightIds.BILLING_SEARCH_BAR),
                badge = stringResource(R.string.tutorial_bs_step3_badge),
                title = stringResource(R.string.tutorial_bs_step3_title),
                description = stringResource(R.string.tutorial_bs_step3_desc),
                tip = stringResource(R.string.tutorial_bs_step3_tip),
                icon = PosIcons.Pencil,
                iconTint = primaryTint,
            ),
            SpotlightStep(
                id = "bs_discount",
                targetKey = PosSpotlightIds.BILLING_DISCOUNT_BTN,
                badge = stringResource(R.string.tutorial_bs_step4_badge),
                title = stringResource(R.string.tutorial_bs_step4_title),
                description = stringResource(R.string.tutorial_bs_step4_desc),
                tip = stringResource(R.string.tutorial_bs_step4_tip),
                icon = PosIcons.ReceiptIndianRupee,
                iconTint = primaryTint,
                preview = SpotlightVisualPreview.CUSTOMER_DISCOUNT_BAR,
            ),
            SpotlightStep(
                id = "bs_split_picker",
                targetKey = PosSpotlightIds.BILLING_PAY_MODES,
                extraTargetKeys = listOf(PosSpotlightIds.BILLING_CUSTOMER_BTN),
                badge = stringResource(R.string.tutorial_bs_step5_badge),
                title = stringResource(R.string.tutorial_bs_step5_title),
                description = stringResource(R.string.tutorial_bs_step5_desc),
                tip = stringResource(R.string.tutorial_bs_step5_tip),
                icon = PosIcons.Split,
                iconTint = primaryTint,
                preview = SpotlightVisualPreview.PAYMENT_MODES_BAR,
            ),
        )
        PosTutorialTourId.BILLBOOK_SHEETS_GUIDE -> listOf(
            SpotlightStep(
                id = "bbs_settle",
                targetKey = PosSpotlightIds.BILLBOOK_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.BILLBOOK_FILTER_ROW),
                badge = stringResource(R.string.tutorial_bbs_step1_badge),
                title = stringResource(R.string.tutorial_bbs_step1_title),
                description = stringResource(R.string.tutorial_bbs_step1_desc),
                tip = stringResource(R.string.tutorial_bbs_step1_tip),
                icon = PosIcons.Banknote,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.BILLBOOK_UDHAAR_SETTLE,
            ),
            SpotlightStep(
                id = "bbs_return",
                targetKey = PosSpotlightIds.BILLBOOK_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.BILLBOOK_FILTER_ROW),
                badge = stringResource(R.string.tutorial_bbs_step2_badge),
                title = stringResource(R.string.tutorial_bbs_step2_title),
                description = stringResource(R.string.tutorial_bbs_step2_desc),
                tip = stringResource(R.string.tutorial_bbs_step2_tip),
                icon = PosIcons.RotateCcw,
                iconTint = ext.warningDark,
                preview = SpotlightVisualPreview.BILLBOOK_CARD_ACTIONS,
            ),
            SpotlightStep(
                id = "bbs_void",
                targetKey = PosSpotlightIds.BILLBOOK_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.BILLBOOK_FILTER_ROW),
                badge = stringResource(R.string.tutorial_bbs_step3_badge),
                title = stringResource(R.string.tutorial_bbs_step3_title),
                description = stringResource(R.string.tutorial_bbs_step3_desc),
                tip = stringResource(R.string.tutorial_bbs_step3_tip),
                icon = PosIcons.Ban,
                iconTint = errorTint,
            ),
        )
        PosTutorialTourId.CUSTOMER_SHEETS_GUIDE -> listOf(
            SpotlightStep(
                id = "cs_editor",
                targetKey = PosSpotlightIds.CUSTOMERS_ADD_BTN,
                extraTargetKeys = listOf(PosSpotlightIds.CUSTOMERS_EMPTY_ADD_BTN),
                badge = stringResource(R.string.tutorial_cs_step1_badge),
                title = stringResource(R.string.tutorial_cs_step1_title),
                description = stringResource(R.string.tutorial_cs_step1_desc),
                tip = stringResource(R.string.tutorial_cs_step1_tip),
                icon = PosIcons.UserPlus,
                iconTint = ext.info,
                cornerRadiusDp = 16.dp,
            ),
            SpotlightStep(
                id = "cs_detail",
                targetKey = PosSpotlightIds.CUSTOMERS_FIRST_CARD,
                badge = stringResource(R.string.tutorial_cs_step2_badge),
                title = stringResource(R.string.tutorial_cs_step2_title),
                description = stringResource(R.string.tutorial_cs_step2_desc),
                tip = stringResource(R.string.tutorial_cs_step2_tip),
                icon = PosIcons.BookOpen,
                iconTint = ext.info,
                preview = SpotlightVisualPreview.CUSTOMERS_CARD_ACTIONS,
            ),
            SpotlightStep(
                id = "cs_reminder",
                targetKey = PosSpotlightIds.CUSTOMERS_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.CUSTOMERS_FILTER_ROW),
                badge = stringResource(R.string.tutorial_cs_step3_badge),
                title = stringResource(R.string.tutorial_cs_step3_title),
                description = stringResource(R.string.tutorial_cs_step3_desc),
                tip = stringResource(R.string.tutorial_cs_step3_tip),
                icon = PosIcons.MessageSquareText,
                iconTint = ext.info,
                preview = SpotlightVisualPreview.BILLBOOK_UDHAAR_SETTLE,
            ),
            SpotlightStep(
                id = "cs_otp",
                targetKey = PosSpotlightIds.CUSTOMERS_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.CUSTOMERS_FILTER_ROW),
                badge = stringResource(R.string.tutorial_cs_step4_badge),
                title = stringResource(R.string.tutorial_cs_step4_title),
                description = stringResource(R.string.tutorial_cs_step4_desc),
                tip = stringResource(R.string.tutorial_cs_step4_tip),
                icon = PosIcons.ShieldCheck,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.CUSTOMERS_LEDGER_OTP,
            ),
        )
        PosTutorialTourId.SHOP_SHEETS_GUIDE -> listOf(
            SpotlightStep(
                id = "ss_reg_form",
                targetKey = PosSpotlightIds.SHOP_HERO_OR_PREVIEW,
                badge = stringResource(R.string.tutorial_ss_step1_badge),
                title = stringResource(R.string.tutorial_ss_step1_title),
                description = stringResource(R.string.tutorial_ss_step1_desc),
                tip = stringResource(R.string.tutorial_ss_step1_tip),
                icon = PosIcons.Store,
                iconTint = ext.info,
                cornerRadiusDp = 20.dp,
            ),
            SpotlightStep(
                id = "ss_catalog",
                targetKey = PosSpotlightIds.SHOP_CATALOG_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.SHOP_SUMMARY_CARD),
                badge = stringResource(R.string.tutorial_ss_step2_badge),
                title = stringResource(R.string.tutorial_ss_step2_title),
                description = stringResource(R.string.tutorial_ss_step2_desc),
                tip = stringResource(R.string.tutorial_ss_step2_tip),
                icon = PosIcons.Package,
                iconTint = ext.info,
                preview = SpotlightVisualPreview.SHOP_CATALOG_RATES,
            ),
            SpotlightStep(
                id = "ss_purchase",
                targetKey = PosSpotlightIds.SHOP_PURCHASE_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.SHOP_SUMMARY_CARD),
                badge = stringResource(R.string.tutorial_ss_step3_badge),
                title = stringResource(R.string.tutorial_ss_step3_title),
                description = stringResource(R.string.tutorial_ss_step3_desc),
                tip = stringResource(R.string.tutorial_ss_step3_tip),
                icon = PosIcons.PieChart,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.SHOP_PROFIT_SUMMARY,
            ),
            SpotlightStep(
                id = "ss_top_selling",
                targetKey = PosSpotlightIds.SHOP_TOP_SELLING_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.SHOP_SUMMARY_CARD),
                badge = stringResource(R.string.tutorial_ss_step4_badge),
                title = stringResource(R.string.tutorial_ss_step4_title),
                description = stringResource(R.string.tutorial_ss_step4_desc),
                tip = stringResource(R.string.tutorial_ss_step4_tip),
                icon = PosIcons.ReceiptIndianRupee,
                iconTint = primaryTint,
                preview = SpotlightVisualPreview.SHOP_TOP_INSIGHTS,
            ),
        )
        PosTutorialTourId.CART_MANAGEMENT_JOURNEY -> listOf(
            SpotlightStep(
                id = "cart_quick_add",
                targetKey = PosSpotlightIds.BILLING_QUICK_ADD_ROW,
                badge = stringResource(R.string.tutorial_cart_step1_badge),
                title = stringResource(R.string.tutorial_cart_step1_title),
                description = stringResource(R.string.tutorial_cart_step1_desc),
                tip = stringResource(R.string.tutorial_cart_step1_tip),
                icon = PosIcons.Package,
                iconTint = ext.info,
                cornerRadiusDp = 16.dp,
            ),
            SpotlightStep(
                id = "cart_newest_top",
                targetKey = PosSpotlightIds.BILLING_NEWEST_CHIP,
                extraTargetKeys = listOf(PosSpotlightIds.BILLING_FIRST_CART_ITEM),
                badge = stringResource(R.string.tutorial_cart_step2_badge),
                title = stringResource(R.string.tutorial_cart_step2_title),
                description = stringResource(R.string.tutorial_cart_step2_desc),
                tip = stringResource(R.string.tutorial_cart_step2_tip),
                icon = PosIcons.Zap,
                iconTint = primaryTint,
                cornerRadiusDp = 14.dp,
            ),
            SpotlightStep(
                id = "cart_qty_edit",
                targetKey = PosSpotlightIds.BILLING_FIRST_ITEM_STEPPER,
                extraTargetKeys = listOf(PosSpotlightIds.BILLING_FIRST_ITEM_EDIT, PosSpotlightIds.BILLING_FIRST_ITEM_DELETE),
                badge = stringResource(R.string.tutorial_cart_step3_badge),
                title = stringResource(R.string.tutorial_cart_step3_title),
                description = stringResource(R.string.tutorial_cart_step3_desc),
                tip = stringResource(R.string.tutorial_cart_step3_tip),
                icon = PosIcons.Pencil,
                iconTint = primaryTint,
                cornerRadiusDp = 18.dp,
            ),
            SpotlightStep(
                id = "cart_checkout",
                targetKey = PosSpotlightIds.BILLING_CHECKOUT_TOTAL,
                extraTargetKeys = listOf(PosSpotlightIds.BILLING_DISCOUNT_BTN),
                badge = stringResource(R.string.tutorial_cart_step4_badge),
                title = stringResource(R.string.tutorial_cart_step4_title),
                description = stringResource(R.string.tutorial_cart_step4_desc),
                tip = stringResource(R.string.tutorial_cart_step4_tip),
                icon = PosIcons.ReceiptIndianRupee,
                iconTint = primaryTint,
                preview = SpotlightVisualPreview.CUSTOMER_DISCOUNT_BAR,
            ),
            SpotlightStep(
                id = "cart_customer",
                targetKey = PosSpotlightIds.BILLING_CUSTOMER_BTN,
                badge = stringResource(R.string.tutorial_cart_step5_badge),
                title = stringResource(R.string.tutorial_cart_step5_title),
                description = stringResource(R.string.tutorial_cart_step5_desc),
                icon = PosIcons.UserRound,
                iconTint = ext.info,
                cornerRadiusDp = 14.dp,
            ),
            SpotlightStep(
                id = "cart_pay_cash",
                targetKey = PosSpotlightIds.BILLING_PAY_CASH,
                badge = stringResource(R.string.tutorial_cart_step6_badge),
                title = stringResource(R.string.tutorial_cart_step6_title),
                description = stringResource(R.string.tutorial_cart_step6_desc),
                icon = PosIcons.Banknote,
                iconTint = ext.success,
                cornerRadiusDp = 14.dp,
            ),
            SpotlightStep(
                id = "cart_pay_upi",
                targetKey = PosSpotlightIds.BILLING_PAY_UPI,
                badge = stringResource(R.string.tutorial_cart_step7_badge),
                title = stringResource(R.string.tutorial_cart_step7_title),
                description = stringResource(R.string.tutorial_cart_step7_desc),
                icon = PosIcons.QrCode,
                iconTint = ext.info,
                cornerRadiusDp = 14.dp,
            ),
            SpotlightStep(
                id = "cart_pay_credit",
                targetKey = PosSpotlightIds.BILLING_PAY_CREDIT,
                badge = stringResource(R.string.tutorial_cart_step8_badge),
                title = stringResource(R.string.tutorial_cart_step8_title),
                description = stringResource(R.string.tutorial_cart_step8_desc),
                icon = PosIcons.BookOpen,
                iconTint = ext.info,
                cornerRadiusDp = 14.dp,
            ),
            SpotlightStep(
                id = "cart_pay_split",
                targetKey = PosSpotlightIds.BILLING_PAY_SPLIT,
                badge = stringResource(R.string.tutorial_cart_step9_badge),
                title = stringResource(R.string.tutorial_cart_step9_title),
                description = stringResource(R.string.tutorial_cart_step9_desc),
                icon = PosIcons.Split,
                iconTint = primaryTint,
                cornerRadiusDp = 14.dp,
            ),
        )
        PosTutorialTourId.OVERDUE_RECOVERY_JOURNEY -> listOf(
            SpotlightStep(
                id = "overdue_filter",
                targetKey = PosSpotlightIds.CUSTOMERS_FILTER_ROW,
                badge = stringResource(R.string.tutorial_overdue_step1_badge),
                title = stringResource(R.string.tutorial_overdue_step1_title),
                description = stringResource(R.string.tutorial_overdue_step1_desc),
                tip = stringResource(R.string.tutorial_overdue_step1_tip),
                icon = PosIcons.MessageSquareText,
                iconTint = ext.info,
                cornerRadiusDp = 16.dp,
            ),
            SpotlightStep(
                id = "overdue_block",
                targetKey = PosSpotlightIds.CUSTOMERS_FIRST_CARD,
                badge = stringResource(R.string.tutorial_overdue_step2_badge),
                title = stringResource(R.string.tutorial_overdue_step2_title),
                description = stringResource(R.string.tutorial_overdue_step2_desc),
                tip = stringResource(R.string.tutorial_overdue_step2_tip),
                icon = PosIcons.Ban,
                iconTint = errorTint,
                preview = SpotlightVisualPreview.CUSTOMERS_CARD_ACTIONS,
            ),
            SpotlightStep(
                id = "overdue_billing_warn",
                targetKey = PosSpotlightIds.CUSTOMERS_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.CUSTOMERS_FILTER_ROW),
                badge = stringResource(R.string.tutorial_overdue_step3_badge),
                title = stringResource(R.string.tutorial_overdue_step3_title),
                description = stringResource(R.string.tutorial_overdue_step3_desc),
                tip = stringResource(R.string.tutorial_overdue_step3_tip),
                icon = PosIcons.ShieldCheck,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.CUSTOMER_DISCOUNT_BAR,
            ),
            SpotlightStep(
                id = "overdue_auto_unblock",
                targetKey = PosSpotlightIds.CUSTOMERS_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.CUSTOMERS_FILTER_ROW),
                badge = stringResource(R.string.tutorial_overdue_step4_badge),
                title = stringResource(R.string.tutorial_overdue_step4_title),
                description = stringResource(R.string.tutorial_overdue_step4_desc),
                tip = stringResource(R.string.tutorial_overdue_step4_tip),
                icon = PosIcons.Banknote,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.BILLBOOK_UDHAAR_SETTLE,
            ),
        )
        PosTutorialTourId.SHOP_REGISTRATION_JOURNEY -> listOf(
            SpotlightStep(
                id = "shopreg_preview",
                targetKey = PosSpotlightIds.SHOP_HERO_OR_PREVIEW,
                badge = stringResource(R.string.tutorial_shopreg_step1_badge),
                title = stringResource(R.string.tutorial_shopreg_step1_title),
                description = stringResource(R.string.tutorial_shopreg_step1_desc),
                tip = stringResource(R.string.tutorial_shopreg_step1_tip),
                icon = PosIcons.Store,
                iconTint = ext.info,
                cornerRadiusDp = 20.dp,
            ),
            SpotlightStep(
                id = "shopreg_validation",
                targetKey = PosSpotlightIds.SHOP_EDIT_OR_SAVE,
                badge = stringResource(R.string.tutorial_shopreg_step2_badge),
                title = stringResource(R.string.tutorial_shopreg_step2_title),
                description = stringResource(R.string.tutorial_shopreg_step2_desc),
                tip = stringResource(R.string.tutorial_shopreg_step2_tip),
                icon = PosIcons.CircleCheck,
                iconTint = ext.success,
            ),
            SpotlightStep(
                id = "shopreg_location",
                targetKey = PosSpotlightIds.SHOP_FORM_LOCATION_BTN,
                badge = stringResource(R.string.tutorial_shopreg_step3_badge),
                title = stringResource(R.string.tutorial_shopreg_step3_title),
                description = stringResource(R.string.tutorial_shopreg_step3_desc),
                tip = stringResource(R.string.tutorial_shopreg_step3_tip),
                icon = PosIcons.MapPin,
                iconTint = ext.info,
            ),
            SpotlightStep(
                id = "shopreg_save",
                targetKey = PosSpotlightIds.SHOP_EDIT_OR_SAVE,
                badge = stringResource(R.string.tutorial_shopreg_step4_badge),
                title = stringResource(R.string.tutorial_shopreg_step4_title),
                description = stringResource(R.string.tutorial_shopreg_step4_desc),
                tip = stringResource(R.string.tutorial_shopreg_step4_tip),
                icon = PosIcons.BadgeCheck,
                iconTint = ext.success,
                cornerRadiusDp = 16.dp,
            ),
        )
        PosTutorialTourId.PERMISSIONS_VOICE_AI_JOURNEY -> listOf(
            SpotlightStep(
                id = "pv_permissions",
                targetKey = PosSpotlightIds.SETTINGS_PERMISSIONS_CARD,
                badge = stringResource(R.string.tutorial_permvoice_step1_badge),
                title = stringResource(R.string.tutorial_permvoice_step1_title),
                description = stringResource(R.string.tutorial_permvoice_step1_desc),
                tip = stringResource(R.string.tutorial_permvoice_step1_tip),
                icon = PosIcons.ShieldCheck,
                iconTint = ext.success,
                cornerRadiusDp = 20.dp,
            ),
            SpotlightStep(
                id = "pv_reset",
                targetKey = PosSpotlightIds.SETTINGS_PERMISSIONS_CARD,
                badge = stringResource(R.string.tutorial_permvoice_step2_badge),
                title = stringResource(R.string.tutorial_permvoice_step2_title),
                description = stringResource(R.string.tutorial_permvoice_step2_desc),
                tip = stringResource(R.string.tutorial_permvoice_step2_tip),
                icon = PosIcons.Settings,
                cornerRadiusDp = 20.dp,
            ),
            SpotlightStep(
                id = "pv_voice_pack",
                targetKey = PosSpotlightIds.SETTINGS_PERMISSIONS_CARD,
                badge = stringResource(R.string.tutorial_permvoice_step3_badge),
                title = stringResource(R.string.tutorial_permvoice_step3_title),
                description = stringResource(R.string.tutorial_permvoice_step3_desc),
                tip = stringResource(R.string.tutorial_permvoice_step3_tip),
                icon = PosIcons.Mic,
                iconTint = primaryTint,
            ),
            SpotlightStep(
                id = "pv_voice_speak",
                targetKey = PosSpotlightIds.BILLING_VOICE_FAB,
                badge = stringResource(R.string.tutorial_permvoice_step4_badge),
                title = stringResource(R.string.tutorial_permvoice_step4_title),
                description = stringResource(R.string.tutorial_permvoice_step4_desc),
                tip = stringResource(R.string.tutorial_permvoice_step4_tip),
                icon = PosIcons.Zap,
                iconTint = primaryTint,
            ),
        )
        PosTutorialTourId.RECEIPT_RETURN_JOURNEY -> listOf(
            SpotlightStep(
                id = "rr_header",
                targetKey = PosSpotlightIds.BILLBOOK_FIRST_CARD,
                badge = stringResource(R.string.tutorial_receipt_step1_badge),
                title = stringResource(R.string.tutorial_receipt_step1_title),
                description = stringResource(R.string.tutorial_receipt_step1_desc),
                tip = stringResource(R.string.tutorial_receipt_step1_tip),
                icon = PosIcons.ReceiptIndianRupee,
                iconTint = primaryTint,
                preview = SpotlightVisualPreview.BILLBOOK_CARD_ACTIONS,
            ),
            SpotlightStep(
                id = "rr_whatsapp",
                targetKey = PosSpotlightIds.BILLBOOK_FIRST_CARD,
                badge = stringResource(R.string.tutorial_receipt_step2_badge),
                title = stringResource(R.string.tutorial_receipt_step2_title),
                description = stringResource(R.string.tutorial_receipt_step2_desc),
                tip = stringResource(R.string.tutorial_receipt_step2_tip),
                icon = PosIcons.Share2,
                iconTint = primaryTint,
                preview = SpotlightVisualPreview.BILLBOOK_CARD_ACTIONS,
            ),
            SpotlightStep(
                id = "rr_return",
                targetKey = PosSpotlightIds.BILLBOOK_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.BILLBOOK_FILTER_ROW),
                badge = stringResource(R.string.tutorial_receipt_step3_badge),
                title = stringResource(R.string.tutorial_receipt_step3_title),
                description = stringResource(R.string.tutorial_receipt_step3_desc),
                tip = stringResource(R.string.tutorial_receipt_step3_tip),
                icon = PosIcons.RotateCcw,
                iconTint = ext.warningDark,
                preview = SpotlightVisualPreview.BILLBOOK_CARD_ACTIONS,
            ),
            SpotlightStep(
                id = "rr_refund",
                targetKey = PosSpotlightIds.BILLBOOK_FIRST_CARD,
                extraTargetKeys = listOf(PosSpotlightIds.BILLBOOK_FILTER_ROW),
                badge = stringResource(R.string.tutorial_receipt_step4_badge),
                title = stringResource(R.string.tutorial_receipt_step4_title),
                description = stringResource(R.string.tutorial_receipt_step4_desc),
                tip = stringResource(R.string.tutorial_receipt_step4_tip),
                icon = PosIcons.Banknote,
                iconTint = ext.success,
                preview = SpotlightVisualPreview.BILLBOOK_UDHAAR_SETTLE,
            ),
        )
        PosTutorialTourId.BILLBOOK_EMPTY_GUIDE -> listOf(
            SpotlightStep(
                id = "bb_empty_create_bill",
                targetKey = PosSpotlightIds.BILLBOOK_EMPTY_CTA,
                badge = stringResource(R.string.billbook_new_bill_short),
                title = stringResource(R.string.billbook_new_bill_cta),
                description = stringResource(R.string.empty_bills_subtitle),
                tip = stringResource(R.string.tutorial_step_billbook_tip),
                icon = PosIcons.ReceiptIndianRupee,
                iconTint = primaryTint,
                cornerRadiusDp = 16.dp,
                paddingDp = 6.dp,
            ),
        )
        PosTutorialTourId.CUSTOMERS_EMPTY_GUIDE -> listOf(
            SpotlightStep(
                id = "cust_empty_add_first",
                targetKey = PosSpotlightIds.CUSTOMERS_EMPTY_ADD_BTN,
                badge = stringResource(R.string.customers_add_short),
                title = stringResource(R.string.customer_add_sheet_title),
                description = stringResource(R.string.customers_empty_subtitle),
                tip = stringResource(R.string.tutorial_cust_step2_tip),
                icon = PosIcons.UserPlus,
                iconTint = ext.info,
                cornerRadiusDp = 16.dp,
                paddingDp = 6.dp,
            ),
        )
    }
}

@Composable
fun PosSpotlightOverlay(
    steps: List<SpotlightStep>,
    registry: SpotlightRegistry,
    onComplete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onNoTargets: (() -> Unit)? = null,
    onActiveStepsShown: ((List<SpotlightStep>) -> Unit)? = null,
) {
    if (steps.isEmpty()) return

    // Strict Contextual Tutoring: ONLY show steps whose UI target(s) are currently rendered
    // on screen (or explicit targetKey == null overview steps). If zero targets are live,
    // abort silently instead of rendering floating cards over empty/mismatched screens.
    val contextualSteps = steps.filter { s ->
        if (s.targetKey == null) {
            true
        } else {
            val hasPrimary = registry.get(s.targetKey)?.let { it.width > 1f && it.height > 1f } == true
            val hasExtra = s.extraTargetKeys.any { key ->
                registry.get(key)?.let { it.width > 1f && it.height > 1f } == true
            }
            hasPrimary || hasExtra
        }
    }
    if (contextualSteps.isEmpty()) {
        LaunchedEffect(steps) {
            onNoTargets?.invoke() ?: onDismiss()
        }
        return
    }
    val activeSteps = contextualSteps

    var currentIndex by remember(steps) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, activeSteps.lastIndex)
    val step = activeSteps[safeIndex]
    val liveRects = buildList {
        registry.get(step.targetKey)?.takeIf { it.width > 1f && it.height > 1f }?.let { add(it) }
        step.extraTargetKeys.forEach { key ->
            registry.get(key)?.takeIf { it.width > 1f && it.height > 1f }?.let { add(it) }
        }
    }
    val targetRect = liveRects.firstOrNull()
    val extraRects = if (liveRects.size > 1) liveRects.drop(1) else emptyList()

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val speaker = rememberPosTutorialSpeaker()
    val currentSpokenText = remember(step.id, step.title, step.description, step.tip) {
        buildTutorialSpokenText(step.title, step.description, step.tip)
    }
    LaunchedEffect(step.id) {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        delay(80)
        registry.bringIntoView(step.targetKey)
    }
    LaunchedEffect(step.id, speaker.autoReadEnabled) {
        if (speaker.autoReadEnabled) {
            speaker.speak(context, currentSpokenText)
        } else {
            speaker.stop()
        }
    }

    BackHandler(onBack = {
        speaker.stop()
        onActiveStepsShown?.invoke(activeSteps)
        onDismiss()
    })

    val density = LocalDensity.current
    val safePadding = WindowInsets.safeDrawing.asPaddingValues()
    val highlightColor = MaterialTheme.colorScheme.primary
    val padPx = with(density) { step.paddingDp.toPx() }
    val radiusPx = with(density) { step.cornerRadiusDp.toPx() }

    val backButtonWeight by animateFloatAsState(
        targetValue = if (safeIndex == 0) 0f else 1f,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "backBtnWeight",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .zIndex(2000f)
            .pointerInput(Unit) { detectTapGestures { } }
            .testTag(PosTestTags.SPOTLIGHT_OVERLAY),
    ) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val edgeInsetPx = with(density) { 5.dp.toPx() }
        val safeTopDp = safePadding.calculateTopPadding() + 8.dp
        val safeBottomDp = safePadding.calculateBottomPadding() + 8.dp
        val safeTopPx = with(density) { safeTopDp.toPx() }
        val safeBottomPx = with(density) { safeBottomDp.toPx() }
        val viewportBottomPx = (screenHeightPx - safeBottomPx).coerceAtLeast(safeTopPx + 1f)
        val cutoutTopBoundPx = with(density) { (safePadding.calculateTopPadding() + 2.dp).toPx() }
        val cutoutBottomBoundPx = (screenHeightPx - with(density) { (safePadding.calculateBottomPadding() + 2.dp).toPx() })
            .coerceAtLeast(cutoutTopBoundPx + 1f)
        val gapPx = with(density) { 12.dp.toPx() }

        // Track natural unshrunk tooltip height so the card is NEVER squeezed or clipped
        val defaultCardHeightPx = with(density) { 270.dp.toPx() }
        var measuredCardHeightPx by remember { mutableFloatStateOf(0f) }
        val effectiveCardHeightPx = if (measuredCardHeightPx > 1f) measuredCardHeightPx else defaultCardHeightPx

        // Clip target bounds strictly inside the safe viewport (never over status bar or phone nav bar)
        val rawCombinedTop = if (liveRects.isNotEmpty()) {
            (liveRects.minOf { it.top } - padPx).coerceIn(safeTopPx, viewportBottomPx)
        } else safeTopPx
        val rawCombinedBottom = if (liveRects.isNotEmpty()) {
            (liveRects.maxOf { it.bottom } + padPx).coerceIn(rawCombinedTop, viewportBottomPx)
        } else safeTopPx

        val spaceAbove = (rawCombinedTop - safeTopPx).coerceAtLeast(0f)
        val spaceBelow = (viewportBottomPx - rawCombinedBottom).coerceAtLeast(0f)
        val placeBelow = spaceBelow >= spaceAbove

        // Compute tooltip Y offset inside the full safe viewport — card always renders at 100% full height
        val viewportHeightPx = (viewportBottomPx - safeTopPx).coerceAtLeast(1f)
        val cardOffsetYInViewportPx: Float = when {
            liveRects.isEmpty() -> ((viewportHeightPx - effectiveCardHeightPx) / 2f).coerceAtLeast(0f)
            placeBelow && spaceBelow >= effectiveCardHeightPx + gapPx ->
                (rawCombinedBottom + gapPx - safeTopPx).coerceAtMost((viewportHeightPx - effectiveCardHeightPx).coerceAtLeast(0f))
            !placeBelow && spaceAbove >= effectiveCardHeightPx + gapPx ->
                (rawCombinedTop - gapPx - effectiveCardHeightPx - safeTopPx).coerceAtLeast(0f)
            placeBelow -> (viewportHeightPx - effectiveCardHeightPx).coerceAtLeast(0f)
            else -> 0f
        }
        // Clip spotlight cutouts strictly to the phone's safe viewport so every target renders 100% whole
        val clampedLeft = targetRect?.let { (it.left - padPx).coerceAtLeast(edgeInsetPx) } ?: 0f
        val clampedRight = targetRect?.let { (it.right + padPx).coerceAtMost(screenWidthPx - edgeInsetPx) } ?: 0f
        val clampedTop = targetRect?.let { (it.top - padPx).coerceIn(cutoutTopBoundPx, cutoutBottomBoundPx) } ?: 0f
        val clampedBottom = targetRect?.let { (it.bottom + padPx).coerceIn(clampedTop, cutoutBottomBoundPx) } ?: 0f

        val animLeft by animateFloatAsState(
            targetValue = clampedLeft,
            animationSpec = tween(260, easing = FastOutSlowInEasing),
            label = "spotLeft",
        )
        val animTop by animateFloatAsState(
            targetValue = clampedTop,
            animationSpec = tween(260, easing = FastOutSlowInEasing),
            label = "spotTop",
        )
        val animWidth by animateFloatAsState(
            targetValue = (clampedRight - clampedLeft).coerceAtLeast(0f),
            animationSpec = tween(260, easing = FastOutSlowInEasing),
            label = "spotWidth",
        )
        val animHeight by animateFloatAsState(
            targetValue = (clampedBottom - clampedTop).coerceAtLeast(0f),
            animationSpec = tween(260, easing = FastOutSlowInEasing),
            label = "spotHeight",
        )

        // Dimmed backdrop with BlendMode.Clear rounded-rect cutout (clamped so all 4 edges always show)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.72f))
            if (targetRect != null && animWidth > 1f && animHeight > 1f) {
                val cr = CornerRadius(radiusPx, radiusPx)
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(animLeft, animTop),
                    size = Size(animWidth, animHeight),
                    cornerRadius = cr,
                    blendMode = BlendMode.Clear,
                )
                drawRoundRect(
                    color = highlightColor,
                    topLeft = Offset(animLeft, animTop),
                    size = Size(animWidth, animHeight),
                    cornerRadius = cr,
                    style = Stroke(width = 3.dp.toPx()),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(animLeft - 2.dp.toPx(), animTop - 2.dp.toPx()),
                    size = Size(animWidth + 4.dp.toPx(), animHeight + 4.dp.toPx()),
                    cornerRadius = CornerRadius(radiusPx + 2.dp.toPx(), radiusPx + 2.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
            // Multi-area spotlight: cut & highlight all additional entry points simultaneously
            extraRects.forEach { rect ->
                val eLeft = (rect.left - padPx).coerceAtLeast(edgeInsetPx)
                val eRight = (rect.right + padPx).coerceAtMost(screenWidthPx - edgeInsetPx)
                val eTop = (rect.top - padPx).coerceIn(cutoutTopBoundPx, cutoutBottomBoundPx)
                val eBottom = (rect.bottom + padPx).coerceIn(eTop, cutoutBottomBoundPx)
                val eWidth = (eRight - eLeft).coerceAtLeast(0f)
                val eHeight = (eBottom - eTop).coerceAtLeast(0f)
                if (eWidth > 1f && eHeight > 1f) {
                    val cr = CornerRadius(radiusPx, radiusPx)
                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = Offset(eLeft, eTop),
                        size = Size(eWidth, eHeight),
                        cornerRadius = cr,
                        blendMode = BlendMode.Clear,
                    )
                    drawRoundRect(
                        color = highlightColor,
                        topLeft = Offset(eLeft, eTop),
                        size = Size(eWidth, eHeight),
                        cornerRadius = cr,
                        style = Stroke(width = 3.dp.toPx()),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.65f),
                        topLeft = Offset(eLeft - 2.dp.toPx(), eTop - 2.dp.toPx()),
                        size = Size(eWidth + 4.dp.toPx(), eHeight + 4.dp.toPx()),
                        cornerRadius = CornerRadius(radiusPx + 2.dp.toPx(), radiusPx + 2.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }
        }

        val animCardOffsetY by animateFloatAsState(
            targetValue = cardOffsetYInViewportPx,
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            label = "spotlightCardOffsetY",
        )

        // Full safe-viewport container so SpotlightTooltipCard NEVER shrinks or clips its buttons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = safeTopDp,
                    bottom = safeBottomDp,
                ),
            contentAlignment = Alignment.TopCenter,
        ) {
            AnimatedContent(
                targetState = safeIndex,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "spotlightCardStep",
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(0, animCardOffsetY.roundToInt()) }
                    .onSizeChanged { measuredCardHeightPx = it.height.toFloat() },
            ) { idx ->
                val activeStep = activeSteps[idx.coerceIn(0, activeSteps.lastIndex)]
                val spokenText = remember(activeStep.id, activeStep.title, activeStep.description, activeStep.tip) {
                    buildTutorialSpokenText(activeStep.title, activeStep.description, activeStep.tip)
                }
                SpotlightTooltipCard(
                    step = activeStep,
                    stepIndex = idx.coerceIn(0, activeSteps.lastIndex),
                    totalSteps = activeSteps.size,
                    backButtonWeight = backButtonWeight,
                    showInlinePreview = registry.get(activeStep.targetKey) == null &&
                        activeStep.preview != SpotlightVisualPreview.NONE,
                    isVoiceGuideOn = speaker.autoReadEnabled,
                    onToggleVoiceGuide = { speaker.toggleVoiceGuide(context, spokenText) },
                    onBack = {
                        speaker.stop()
                        if (currentIndex > 0) currentIndex -= 1
                    },
                    onNext = {
                        speaker.stop()
                        if (currentIndex < activeSteps.lastIndex) {
                            currentIndex += 1
                        } else {
                            onActiveStepsShown?.invoke(activeSteps)
                            onComplete()
                        }
                    },
                    onSkip = {
                        speaker.stop()
                        onActiveStepsShown?.invoke(activeSteps)
                        onDismiss()
                    },
                )
            }
        }
    }
}

/**
 * Single uniform guide card used across ALL Spotlight tooltips (screens & bottom sheets)
 * AND ALL inline bottom-sheet help cards so header alignment, 32dp chips, Listen button,
 * far-right Skip/Dismiss button, icon, typography, tip pill, and pager dots are 100% consistent.
 */
@Composable
fun PosGuideIcon(
    imageVector: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(22.dp),
    )
}

@Composable
fun PosGuideCard(
    badge: String,
    title: String,
    description: String,
    icon: (@Composable () -> Unit)? = null,
    isVoiceGuideOn: Boolean,
    onToggleVoiceGuide: () -> Unit,
    modifier: Modifier = Modifier,
    tip: String? = null,
    rightActionLabel: String? = null,
    rightActionShowArrow: Boolean = false,
    rightActionTestTag: String? = null,
    onRightAction: (() -> Unit)? = null,
    pagerTotal: Int = 0,
    pagerIndex: Int = 0,
    elevated: Boolean = true,
    bodyExtra: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val ext = MaterialTheme.extendedColors
    Card(
        shape = RoundedCornerShape(if (elevated) DailyPlazaRadii.sheetTop else DailyPlazaRadii.xl),
        colors = CardDefaults.cardColors(
            containerColor = if (elevated) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            },
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = if (elevated) 14.dp else 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .then(if (elevated) Modifier.widthIn(max = 420.dp) else Modifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (elevated) 16.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Uniform Header Row: Left Badge (flex width) + Right Listen & Far-Right Action (exact 32dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                        modifier = Modifier.height(30.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosListenPillButton(
                        isVoiceGuideOn = isVoiceGuideOn,
                        onClick = onToggleVoiceGuide,
                    )
                    if (!rightActionLabel.isNullOrBlank() && onRightAction != null) {
                        Surface(
                            onClick = onRightAction,
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = if (rightActionShowArrow) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .height(32.dp)
                                .then(
                                    if (rightActionTestTag != null) Modifier.testTag(rightActionTestTag)
                                    else Modifier,
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    start = 10.dp,
                                    end = if (rightActionShowArrow) 8.dp else 10.dp,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = rightActionLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (rightActionShowArrow) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                if (rightActionShowArrow) {
                                    Icon(
                                        imageVector = PosIcons.ArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Uniform Body: 44dp Icon + Title + Description
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (icon != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            icon()
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            bodyExtra?.invoke()

            // Uniform Practical Tip pill
            if (!tip.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = ext.warningContainer,
                    border = BorderStroke(1.dp, ext.warningBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = PosIcons.Lightbulb,
                            contentDescription = null,
                            tint = ext.warningDark,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ext.warningDark,
                        )
                    }
                }
            }

            // Uniform Centered Pager Dots (shown whenever > 1 step)
            if (pagerTotal > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(pagerTotal) { dotIdx ->
                        val active = dotIdx == pagerIndex
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 18.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                ),
                        )
                    }
                }
            }

            footer?.invoke()
        }
    }
}

@Composable
private fun SpotlightTooltipCard(
    step: SpotlightStep,
    stepIndex: Int,
    totalSteps: Int,
    backButtonWeight: Float,
    showInlinePreview: Boolean,
    isVoiceGuideOn: Boolean,
    onToggleVoiceGuide: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val isFirst = stepIndex == 0
    val isLast = stepIndex == totalSteps - 1

    val resolvedIconSlot: (@Composable () -> Unit)? = when {
        step.iconSlot != null -> step.iconSlot
        step.icon != null -> {
            {
                PosGuideIcon(
                    imageVector = step.icon,
                    tint = if (step.iconTint != Color.Unspecified) {
                        step.iconTint
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
        else -> null
    }

    PosGuideCard(
        badge = step.badge,
        title = step.title,
        description = step.description,
        icon = resolvedIconSlot,
        isVoiceGuideOn = isVoiceGuideOn,
        onToggleVoiceGuide = onToggleVoiceGuide,
        tip = step.tip,
        rightActionLabel = if (!isLast) stringResource(R.string.shop_intro_skip) else null,
        rightActionShowArrow = !isLast,
        rightActionTestTag = if (!isLast) PosTestTags.SPOTLIGHT_SKIP_BTN else null,
        onRightAction = if (!isLast) onSkip else null,
        pagerTotal = totalSteps,
        pagerIndex = stepIndex,
        elevated = true,
        bodyExtra = if (showInlinePreview) {
            { SpotlightCheckoutPreviewStrip(preview = step.preview) }
        } else {
            null
        },
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (backButtonWeight > 0.02f) {
                    Surface(
                        onClick = onBack,
                        enabled = !isFirst,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(backButtonWeight)
                            .defaultMinSize(minHeight = 44.dp)
                            .graphicsLayer(alpha = backButtonWeight.coerceIn(0f, 1f)),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(
                                text = stringResource(R.string.shop_intro_back),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width((10f * backButtonWeight).dp))
                }
                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .weight(1.3f)
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag(PosTestTags.SPOTLIGHT_NEXT_BTN),
                ) {
                    Text(
                        text = stringResource(
                            if (isLast) R.string.tutorial_done_cta else R.string.shop_intro_next,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            }
        },
    )
}

@Composable
private fun SpotlightCheckoutPreviewStrip(preview: SpotlightVisualPreview) {
    val ext = MaterialTheme.extendedColors
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val previewNoteRes = when (preview) {
                SpotlightVisualPreview.BILLBOOK_CARD_ACTIONS -> R.string.tutorial_bb_preview_card_note
                SpotlightVisualPreview.BILLBOOK_UDHAAR_SETTLE -> R.string.tutorial_bb_preview_udhaar_note
                SpotlightVisualPreview.CUSTOMERS_CARD_ACTIONS -> R.string.tutorial_cust_preview_card_note
                SpotlightVisualPreview.CUSTOMERS_LEDGER_OTP -> R.string.tutorial_cust_preview_otp_note
                SpotlightVisualPreview.SHOP_PROFIT_SUMMARY -> R.string.tutorial_shop_preview_profit_note
                SpotlightVisualPreview.SHOP_CATALOG_RATES -> R.string.tutorial_shop_preview_catalog_note
                SpotlightVisualPreview.SHOP_TOP_INSIGHTS -> R.string.tutorial_shop_preview_insights_note
                SpotlightVisualPreview.HISAAB_TODAY_SALES -> R.string.tutorial_hisaab_preview_sales_note
                SpotlightVisualPreview.HISAAB_PENDING_DUES -> R.string.tutorial_hisaab_preview_dues_note
                SpotlightVisualPreview.HISAAB_UNCATALOGUED_SAVE -> R.string.tutorial_hisaab_preview_uncat_note
                SpotlightVisualPreview.SETTINGS_FREE_USAGE_PREVIEW -> R.string.tutorial_set_preview_free_note
                SpotlightVisualPreview.SETTINGS_LANG_PREVIEW -> R.string.tutorial_set_preview_lang_note
                SpotlightVisualPreview.SETTINGS_RULES_PREVIEW -> R.string.tutorial_set_preview_rules_note
                SpotlightVisualPreview.SETTINGS_SAFETY_PREVIEW -> R.string.tutorial_set_preview_safety_note
                else -> R.string.tutorial_preview_dock_note
            }
            Text(
                text = stringResource(previewNoteRes),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when (preview) {
                SpotlightVisualPreview.CUSTOMER_DISCOUNT_BAR -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, ext.primaryBorder),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.add_discount),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = PosIcons.UserRound,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(R.string.customer),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                SpotlightVisualPreview.PAYMENT_MODES_BAR -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.pay_cash), ext.success, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.pay_upi), MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.pay_credit), MaterialTheme.colorScheme.error, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.pay_split), ext.warningDark, Color.White, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.BILLBOOK_CARD_ACTIONS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.view_details), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Modifier.weight(1.2f))
                        PreviewPayChip(stringResource(R.string.action_share), ext.successContainer, ext.successDark, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.action_return), ext.warningContainer, ext.warningDark, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.BILLBOOK_UDHAAR_SETTLE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.mark_paid), MaterialTheme.colorScheme.secondary, Color.White, Modifier.weight(1.25f))
                        PreviewPayChip(stringResource(R.string.action_call), MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(0.9f))
                        PreviewPayChip(stringResource(R.string.action_whatsapp), ext.success, Color.White, Modifier.weight(1.1f))
                    }
                }
                SpotlightVisualPreview.CUSTOMERS_CARD_ACTIONS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.customers_action_remind), ext.warningContainer, ext.warningDark, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.customers_action_settle), ext.successContainer, ext.successDark, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.customers_action_new_bill), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Modifier.weight(1.1f))
                    }
                }
                SpotlightVisualPreview.CUSTOMERS_LEDGER_OTP -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.customers_verify_otp_cta), MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(1.1f))
                        PreviewPayChip(stringResource(R.string.action_whatsapp), ext.success, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.customers_verified_badge_short), ext.successContainer, ext.successDark, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.SHOP_PROFIT_SUMMARY -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.shop_intro_v1_sales), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.shop_intro_v1_cost), ext.warningContainer, ext.warningDark, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.tutorial_shop_chip_profit), ext.success, Color.White, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.SHOP_CATALOG_RATES -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.tutorial_shop_chip_catalog), MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.tutorial_shop_chip_buy_rates), ext.successContainer, ext.successDark, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.SHOP_TOP_INSIGHTS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.tutorial_shop_chip_top_skus), MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.tutorial_shop_chip_collections), ext.warningContainer, ext.warningDark, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.HISAAB_TODAY_SALES -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.pay_cash), ext.success, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.pay_upi), MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.pay_credit), MaterialTheme.colorScheme.error, Color.White, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.HISAAB_PENDING_DUES -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.tutorial_hisaab_chip_today_due), ext.warningContainer, ext.warningDark, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.tutorial_hisaab_chip_older_due), MaterialTheme.colorScheme.errorContainer, ext.errorDark, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.HISAAB_UNCATALOGUED_SAVE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.hisaab_save_one_tap), MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.SETTINGS_FREE_USAGE_PREVIEW -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.tutorial_set_free_chip_active), ext.successContainer, ext.successDark, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.tutorial_set_free_chip_add), MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.tutorial_set_free_chip_refresh), ext.warningContainer, ext.warningDark, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.tutorial_set_free_chip_support), MaterialTheme.colorScheme.errorContainer, ext.errorDark, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.SETTINGS_LANG_PREVIEW -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.lang_english), MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.lang_hindi), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.SETTINGS_RULES_PREVIEW -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip("20%", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        PreviewPayChip("50%", MaterialTheme.colorScheme.primary, Color.White, Modifier.weight(1f))
                        PreviewPayChip("100%", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.SETTINGS_SAFETY_PREVIEW -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PreviewPayChip(stringResource(R.string.settings_privacy_policy), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        PreviewPayChip(stringResource(R.string.settings_support_label), ext.successContainer, ext.successDark, Modifier.weight(1f))
                    }
                }
                SpotlightVisualPreview.NONE -> Unit
            }
        }
    }
}

@Composable
private fun PreviewPayChip(
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosTutorialMenuSheet(
    completedTours: Set<PosTutorialTourId>,
    onStartTour: (PosTutorialTourId) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        PosSheetScaffold(
            title = stringResource(R.string.tutorial_menu_title),
            subtitle = stringResource(R.string.tutorial_menu_subtitle),
            leading = { PosSheetHeaderIcon(icon = Icons.AutoMirrored.Outlined.HelpOutline) },
            trailing = { PosSheetQuietCloseButton(onClick = onDismiss) },
            modifier = Modifier.testTag(PosTestTags.TUTORIAL_MENU_SHEET),
        ) {

            // Quick 4-step Billing Journey Strip
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.tutorial_journey_flow_label),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.tutorial_journey_flow_steps),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Tour 1: Complete Billing & Bill Book Journey (Featured)
            TutorialMenuCard(
                icon = PosIcons.ReceiptIndianRupee,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                title = stringResource(R.string.tutorial_tour_full_title),
                subtitle = stringResource(R.string.tutorial_tour_full_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 5),
                isCompleted = PosTutorialTourId.FULL_BILLING_JOURNEY in completedTours,
                isFeatured = true,
                onClick = { onStartTour(PosTutorialTourId.FULL_BILLING_JOURNEY) },
            )

            // Tour 2: Blank Screen to First Bill
            TutorialMenuCard(
                icon = PosIcons.ScanBarcode,
                iconBg = ext.successContainer,
                iconTint = ext.successDark,
                title = stringResource(R.string.tutorial_tour_blank_title),
                subtitle = stringResource(R.string.tutorial_tour_blank_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 3),
                isCompleted = PosTutorialTourId.BLANK_SCREEN_ADD_BILL in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.BLANK_SCREEN_ADD_BILL) },
            )

            // Tour 3: Udhaar & Bill Book
            TutorialMenuCard(
                icon = PosIcons.BookOpen,
                iconBg = ext.warningContainer,
                iconTint = ext.warningDark,
                title = stringResource(R.string.tutorial_tour_udhaar_title),
                subtitle = stringResource(R.string.tutorial_tour_udhaar_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.UDHAAR_AND_BILLBOOK in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.UDHAAR_AND_BILLBOOK) },
            )

            // Tour 4: Bill Book Screen Basic Journey
            TutorialMenuCard(
                icon = PosIcons.BookText,
                iconBg = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.secondary,
                title = stringResource(R.string.tutorial_tour_billbook_title),
                subtitle = stringResource(R.string.tutorial_tour_billbook_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.BILLBOOK_BASIC_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.BILLBOOK_BASIC_JOURNEY) },
            )

            // Tour 5: Customers Screen Demo & Udhaar Ledger
            TutorialMenuCard(
                icon = PosIcons.Users,
                iconBg = ext.successContainer,
                iconTint = ext.successDark,
                title = stringResource(R.string.tutorial_tour_customers_title),
                subtitle = stringResource(R.string.tutorial_tour_customers_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY) },
            )

            // Tour 6: Shop Screen Profit, Catalog & Registration
            TutorialMenuCard(
                icon = PosIcons.Store,
                iconBg = ext.warningContainer,
                iconTint = ext.warningDark,
                title = stringResource(R.string.tutorial_tour_shop_title),
                subtitle = stringResource(R.string.tutorial_tour_shop_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 5),
                isCompleted = PosTutorialTourId.SHOP_BASIC_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.SHOP_BASIC_JOURNEY) },
            )

            // Tour 7: Daily Ledger (Hisaab) Sheet
            TutorialMenuCard(
                icon = PosIcons.PieChart,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                title = stringResource(R.string.tutorial_tour_hisaab_title),
                subtitle = stringResource(R.string.tutorial_tour_hisaab_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.HISAAB_BASIC_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.HISAAB_BASIC_JOURNEY) },
            )

            // Tour 8: Settings Screen (Permissions, Language & Udhaar Rules)
            TutorialMenuCard(
                icon = PosIcons.Settings,
                iconBg = MaterialTheme.colorScheme.surfaceVariant,
                iconTint = MaterialTheme.colorScheme.onSurface,
                title = stringResource(R.string.tutorial_tour_settings_title),
                subtitle = stringResource(R.string.tutorial_tour_settings_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.SETTINGS_BASIC_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.SETTINGS_BASIC_JOURNEY) },
            )

            // Section 2 Header — Bottom Sheets, Forms & Modals
            Text(
                text = stringResource(R.string.tutorial_menu_sheets_section),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 6.dp),
            )

            // Tour 9: Billing Bottom Sheets (Scanner, Voice AI, Edit, Discount, Split & Customer Picker)
            TutorialMenuCard(
                icon = PosIcons.Split,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                title = stringResource(R.string.tutorial_tour_bs_title),
                subtitle = stringResource(R.string.tutorial_tour_bs_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 5),
                isCompleted = PosTutorialTourId.BILLING_SHEETS_GUIDE in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.BILLING_SHEETS_GUIDE) },
            )

            // Tour 10: Bill Book Action Sheets & Modals (Settle Due, Return, Void)
            TutorialMenuCard(
                icon = PosIcons.RotateCcw,
                iconBg = ext.warningContainer,
                iconTint = ext.warningDark,
                title = stringResource(R.string.tutorial_tour_bbs_title),
                subtitle = stringResource(R.string.tutorial_tour_bbs_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 3),
                isCompleted = PosTutorialTourId.BILLBOOK_SHEETS_GUIDE in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.BILLBOOK_SHEETS_GUIDE) },
            )

            // Tour 11: Customer Forms & Sheets (Add/Edit, Ledger, Combined Reminder, OTP)
            TutorialMenuCard(
                icon = PosIcons.ShieldCheck,
                iconBg = ext.successContainer,
                iconTint = ext.successDark,
                title = stringResource(R.string.tutorial_tour_cs_title),
                subtitle = stringResource(R.string.tutorial_tour_cs_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.CUSTOMER_SHEETS_GUIDE in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.CUSTOMER_SHEETS_GUIDE) },
            )

            // Tour 12: Shop Form & Inventory Sheets (9-Field Form, Catalog, Buy Rates, Top 100)
            TutorialMenuCard(
                icon = PosIcons.Package,
                iconBg = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.secondary,
                title = stringResource(R.string.tutorial_tour_ss_title),
                subtitle = stringResource(R.string.tutorial_tour_ss_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.SHOP_SHEETS_GUIDE in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.SHOP_SHEETS_GUIDE) },
            )

            // Section 3 Header — Deep-Dive Workflow Journeys
            Text(
                text = stringResource(R.string.tutorial_menu_deepdive_section),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 6.dp),
            )

            // Tour 13: Cart Management & Quick-Add
            TutorialMenuCard(
                icon = PosIcons.Package,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                title = stringResource(R.string.tutorial_tour_cart_title),
                subtitle = stringResource(R.string.tutorial_tour_cart_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.CART_MANAGEMENT_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.CART_MANAGEMENT_JOURNEY) },
            )

            // Tour 14: Overdue Blocking & Auto-Unblock Recovery
            TutorialMenuCard(
                icon = PosIcons.ShieldCheck,
                iconBg = MaterialTheme.colorScheme.errorContainer,
                iconTint = ext.errorDark,
                title = stringResource(R.string.tutorial_tour_overdue_title),
                subtitle = stringResource(R.string.tutorial_tour_overdue_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.OVERDUE_RECOVERY_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.OVERDUE_RECOVERY_JOURNEY) },
            )

            // Tour 15: Shop Registration Validation & Location Picker
            TutorialMenuCard(
                icon = PosIcons.MapPin,
                iconBg = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.secondary,
                title = stringResource(R.string.tutorial_tour_shopreg_title),
                subtitle = stringResource(R.string.tutorial_tour_shopreg_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.SHOP_REGISTRATION_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.SHOP_REGISTRATION_JOURNEY) },
            )

            // Tour 16: Permissions & Offline Smart AI Voice Setup
            TutorialMenuCard(
                icon = PosIcons.Mic,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                title = stringResource(R.string.tutorial_tour_permvoice_title),
                subtitle = stringResource(R.string.tutorial_tour_permvoice_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.PERMISSIONS_VOICE_AI_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.PERMISSIONS_VOICE_AI_JOURNEY) },
            )

            // Tour 17: WhatsApp Receipts & Return/Refund Accounting
            TutorialMenuCard(
                icon = PosIcons.Share2,
                iconBg = ext.successContainer,
                iconTint = ext.successDark,
                title = stringResource(R.string.tutorial_tour_receipt_title),
                subtitle = stringResource(R.string.tutorial_tour_receipt_sub),
                stepsLabel = stringResource(R.string.tutorial_steps_count, 4),
                isCompleted = PosTutorialTourId.RECEIPT_RETURN_JOURNEY in completedTours,
                isFeatured = false,
                onClick = { onStartTour(PosTutorialTourId.RECEIPT_RETURN_JOURNEY) },
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun TutorialMenuCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    stepsLabel: String,
    isCompleted: Boolean,
    isFeatured: Boolean,
    onClick: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
        color = if (isFeatured) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isFeatured) 1.5.dp else 1.dp,
            color = if (isFeatured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isCompleted) {
                        Icon(
                            imageVector = PosIcons.CircleCheck,
                            contentDescription = null,
                            tint = ext.successDark,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stepsLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Icon(
                imageVector = PosIcons.ArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Compact contextual `?` help button for Bottom Sheet headers.
 * Automatically hides when the user turns off "In-App Help & Guides" in Settings.
 */
@Composable
fun PosSheetHelpButton(
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!LocalHelpGuidesEnabled.current) return
    PosSheetActionIcon(
        icon = Icons.AutoMirrored.Outlined.HelpOutline,
        contentDescription = stringResource(R.string.tutorial_menu_title),
        onClick = onToggle,
        modifier = modifier,
        tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        containerColor = if (expanded) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else Color.Transparent,
    )
}

/**
 * Builds section-by-section live Spotlight steps rendered INSIDE an open PosModalBottomSheet.
 */
@Composable
fun buildSheetSpotlightSteps(sheetId: PosSheetTourId): List<SpotlightStep> {
    val primaryTint = MaterialTheme.colorScheme.primary
    val errorTint = MaterialTheme.colorScheme.error
    val ext = MaterialTheme.extendedColors
    return when (sheetId) {
    PosSheetTourId.DISCOUNT -> listOf(
        SpotlightStep(
            id = "sh_disc_1",
            targetKey = PosSpotlightIds.SHEET_DISCOUNT_INPUTS,
            badge = stringResource(R.string.sheet_badge_discount_input),
            title = stringResource(R.string.sheet_tour_discount_s1_title),
            description = stringResource(R.string.sheet_tour_discount_s1_desc),
            tip = stringResource(R.string.tutorial_bs_step4_tip),
            icon = PosIcons.ReceiptIndianRupee,
            iconTint = primaryTint,
            cornerRadiusDp = 18.dp,
        ),
        SpotlightStep(
            id = "sh_disc_2",
            targetKey = PosSpotlightIds.SHEET_DISCOUNT_QUICK,
            badge = stringResource(R.string.sheet_badge_discount_quick),
            title = stringResource(R.string.sheet_tour_discount_s2_title),
            description = stringResource(R.string.sheet_tour_discount_s2_desc),
            icon = PosIcons.Zap,
            iconTint = primaryTint,
            cornerRadiusDp = 16.dp,
        ),
    )
    PosSheetTourId.SPLIT_PAYMENT -> listOf(
        SpotlightStep(
            id = "sh_split_1",
            targetKey = PosSpotlightIds.SHEET_SPLIT_PAID,
            badge = stringResource(R.string.sheet_badge_split_paid),
            title = stringResource(R.string.sheet_tour_split_s1_title),
            description = stringResource(R.string.sheet_tour_split_s1_desc),
            icon = PosIcons.Banknote,
            iconTint = ext.success,
            cornerRadiusDp = 20.dp,
        ),
        SpotlightStep(
            id = "sh_split_2",
            targetKey = PosSpotlightIds.SHEET_SPLIT_REMAINING,
            badge = stringResource(R.string.sheet_badge_split_due),
            title = stringResource(R.string.sheet_tour_split_s2_title),
            description = stringResource(R.string.sheet_tour_split_s2_desc),
            tip = stringResource(R.string.tutorial_bs_step5_tip),
            icon = PosIcons.Split,
            iconTint = primaryTint,
            cornerRadiusDp = 20.dp,
        ),
    )
    PosSheetTourId.CUSTOMER_PICKER -> listOf(
        SpotlightStep(
            id = "sh_pick_1",
            targetKey = PosSpotlightIds.SHEET_PICKER_SEARCH,
            badge = stringResource(R.string.sheet_badge_picker_search),
            title = stringResource(R.string.sheet_tour_picker_s1_title),
            description = stringResource(R.string.sheet_tour_picker_s1_desc),
            icon = PosIcons.Search,
            iconTint = primaryTint,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_pick_add_dual",
            targetKey = PosSpotlightIds.SHEET_PICKER_NEW_BTN,
            extraTargetKeys = listOf(PosSpotlightIds.SHEET_PICKER_EMPTY_ADD_BTN),
            badge = stringResource(R.string.sheet_badge_picker_add),
            title = stringResource(R.string.sheet_tour_picker_add_title),
            description = stringResource(R.string.sheet_tour_picker_add_desc),
            icon = PosIcons.UserPlus,
            iconTint = ext.info,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_pick_2",
            targetKey = PosSpotlightIds.SHEET_PICKER_LIST,
            badge = stringResource(R.string.sheet_badge_picker_list),
            title = stringResource(R.string.sheet_tour_picker_s2_title),
            description = stringResource(R.string.sheet_tour_picker_s2_desc),
            tip = stringResource(R.string.sheet_help_customer_picker_tip),
            icon = PosIcons.Users,
            iconTint = ext.info,
            cornerRadiusDp = 16.dp,
        ),
    )
    PosSheetTourId.BARCODE_SCANNER -> listOf(
        SpotlightStep(
            id = "sh_scan_1",
            targetKey = PosSpotlightIds.SHEET_SCANNER_CAMERA,
            badge = stringResource(R.string.sheet_badge_scan_live),
            title = stringResource(R.string.sheet_tour_scanner_s1_title),
            description = stringResource(R.string.sheet_tour_scanner_s1_desc),
            icon = PosIcons.ScanBarcode,
            iconTint = primaryTint,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_scan_2",
            targetKey = PosSpotlightIds.SHEET_SCANNER_TORCH,
            badge = stringResource(R.string.sheet_badge_scan_torch),
            title = stringResource(R.string.sheet_tour_scanner_torch_title),
            description = stringResource(R.string.sheet_tour_scanner_torch_desc),
            icon = PosIcons.Zap,
            iconTint = primaryTint,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_scan_3",
            targetKey = PosSpotlightIds.SHEET_SCANNER_MANUAL,
            badge = stringResource(R.string.sheet_badge_scan_manual),
            title = stringResource(R.string.sheet_tour_scanner_s2_title),
            description = stringResource(R.string.sheet_tour_scanner_s2_desc),
            tip = stringResource(R.string.tutorial_bs_step1_tip),
            icon = PosIcons.Pencil,
            iconTint = primaryTint,
            cornerRadiusDp = 16.dp,
        ),
    )
    PosSheetTourId.VOICE_AI -> listOf(
        SpotlightStep(
            id = "sh_voice_input",
            targetKey = PosSpotlightIds.SHEET_VOICE_AI_INPUT,
            badge = stringResource(R.string.sheet_badge_voice_input),
            title = stringResource(R.string.sheet_tour_voice_input_title),
            description = stringResource(R.string.sheet_tour_voice_input_desc),
            icon = PosIcons.Mic,
            iconTint = primaryTint,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_voice_chips",
            targetKey = PosSpotlightIds.SHEET_VOICE_AI_CHIPS,
            badge = stringResource(R.string.sheet_badge_voice_chips),
            title = stringResource(R.string.sheet_tour_voice_chips_title),
            description = stringResource(R.string.sheet_tour_voice_chips_desc),
            icon = PosIcons.Zap,
            iconTint = primaryTint,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_voice_preview",
            targetKey = PosSpotlightIds.SHEET_VOICE_AI_PREVIEW,
            badge = stringResource(R.string.sheet_badge_voice_preview),
            title = stringResource(R.string.sheet_tour_voice_preview_title),
            description = stringResource(R.string.sheet_tour_voice_preview_desc),
            tip = stringResource(R.string.tutorial_bs_step2_tip),
            icon = PosIcons.CircleCheck,
            iconTint = ext.success,
            cornerRadiusDp = 18.dp,
        ),
    )
    PosSheetTourId.PARSED_PREVIEW -> listOf(
        SpotlightStep(
            id = "sh_parsed_delete",
            targetKey = PosSpotlightIds.SHEET_PARSED_DELETE,
            badge = stringResource(R.string.sheet_badge_parsed_delete),
            title = stringResource(R.string.sheet_tour_parsed_delete_title),
            description = stringResource(R.string.sheet_tour_parsed_delete_desc),
            icon = PosIcons.Trash2,
            iconTint = errorTint,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_parsed_1",
            targetKey = PosSpotlightIds.SHEET_PARSED_CORE,
            badge = stringResource(R.string.sheet_badge_parsed_core),
            title = stringResource(R.string.sheet_tour_parsed_s1_title),
            description = stringResource(R.string.sheet_tour_parsed_s1_desc),
            icon = PosIcons.Pencil,
            iconTint = primaryTint,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_parsed_variant",
            targetKey = PosSpotlightIds.SHEET_PARSED_OPT_VARIANT,
            badge = stringResource(R.string.sheet_badge_parsed_variant),
            title = stringResource(R.string.sheet_tour_parsed_variant_title),
            description = stringResource(R.string.sheet_tour_parsed_variant_desc),
            icon = PosIcons.Package,
            iconTint = ext.info,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_parsed_mrp",
            targetKey = PosSpotlightIds.SHEET_PARSED_OPT_MRP,
            badge = stringResource(R.string.sheet_badge_parsed_mrp),
            title = stringResource(R.string.sheet_tour_parsed_mrp_title),
            description = stringResource(R.string.sheet_tour_parsed_mrp_desc),
            icon = PosIcons.ReceiptIndianRupee,
            iconTint = primaryTint,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_parsed_brand",
            targetKey = PosSpotlightIds.SHEET_PARSED_OPT_BRAND,
            badge = stringResource(R.string.sheet_badge_parsed_brand),
            title = stringResource(R.string.sheet_tour_parsed_brand_title),
            description = stringResource(R.string.sheet_tour_parsed_brand_desc),
            icon = PosIcons.BadgeCheck,
            iconTint = ext.success,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_parsed_category",
            targetKey = PosSpotlightIds.SHEET_PARSED_OPT_CATEGORY,
            badge = stringResource(R.string.sheet_badge_parsed_category),
            title = stringResource(R.string.sheet_tour_parsed_category_title),
            description = stringResource(R.string.sheet_tour_parsed_category_desc),
            tip = stringResource(R.string.tutorial_bs_step3_tip),
            icon = PosIcons.Store,
            iconTint = ext.info,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_parsed_total",
            targetKey = PosSpotlightIds.SHEET_PARSED_TOTAL,
            badge = stringResource(R.string.sheet_badge_parsed_total),
            title = stringResource(R.string.sheet_tour_parsed_total_title),
            description = stringResource(R.string.sheet_tour_parsed_total_desc),
            icon = PosIcons.ReceiptIndianRupee,
            iconTint = primaryTint,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_parsed_3",
            targetKey = PosSpotlightIds.SHEET_PARSED_CONFIRM,
            badge = stringResource(R.string.sheet_badge_parsed_save),
            title = stringResource(R.string.sheet_tour_parsed_s3_title),
            description = stringResource(R.string.sheet_tour_parsed_s3_desc),
            icon = PosIcons.CircleCheck,
            iconTint = ext.success,
            cornerRadiusDp = 16.dp,
        ),
    )
    PosSheetTourId.SETTLE_DUE -> listOf(
        SpotlightStep(
            id = "sh_settle_1",
            targetKey = PosSpotlightIds.SHEET_SETTLE_MODE,
            badge = stringResource(R.string.sheet_badge_settle_mode),
            title = stringResource(R.string.sheet_tour_settle_s1_title),
            description = stringResource(R.string.sheet_tour_settle_s1_desc),
            icon = PosIcons.Banknote,
            iconTint = ext.success,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_settle_2",
            targetKey = PosSpotlightIds.SHEET_SETTLE_AMOUNT,
            badge = stringResource(R.string.sheet_badge_settle_amount),
            title = stringResource(R.string.sheet_tour_settle_s2_title),
            description = stringResource(R.string.sheet_tour_settle_s2_desc),
            tip = stringResource(R.string.tutorial_bbs_step1_tip),
            icon = PosIcons.CircleCheck,
            iconTint = ext.success,
            cornerRadiusDp = 16.dp,
        ),
    )
    PosSheetTourId.RETURN_ITEMS -> listOf(
        SpotlightStep(
            id = "sh_ret_1",
            targetKey = PosSpotlightIds.SHEET_RETURN_ITEMS,
            badge = stringResource(R.string.sheet_badge_return_qty),
            title = stringResource(R.string.sheet_tour_return_s1_title),
            description = stringResource(R.string.sheet_tour_return_s1_desc),
            icon = PosIcons.RotateCcw,
            iconTint = ext.warningDark,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_ret_2",
            targetKey = PosSpotlightIds.SHEET_RETURN_REFUND,
            badge = stringResource(R.string.sheet_badge_return_refund),
            title = stringResource(R.string.sheet_tour_return_s2_title),
            description = stringResource(R.string.sheet_tour_return_s2_desc),
            tip = stringResource(R.string.tutorial_bbs_step2_tip),
            icon = PosIcons.Banknote,
            iconTint = ext.success,
            cornerRadiusDp = 16.dp,
        ),
    )
    PosSheetTourId.CUSTOMER_EDITOR -> listOf(
        SpotlightStep(
            id = "sh_cedit_1",
            targetKey = PosSpotlightIds.SHEET_CUST_EDIT_FIELDS,
            badge = stringResource(R.string.sheet_badge_custedit_name),
            title = stringResource(R.string.sheet_tour_custedit_s1_title),
            description = stringResource(R.string.sheet_tour_custedit_s1_desc),
            icon = PosIcons.UserRound,
            iconTint = ext.info,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_cedit_2",
            targetKey = PosSpotlightIds.SHEET_CUST_EDIT_MOBILE,
            badge = stringResource(R.string.sheet_badge_custedit_mobile),
            title = stringResource(R.string.sheet_tour_custedit_s2_title),
            description = stringResource(R.string.sheet_tour_custedit_s2_desc),
            tip = stringResource(R.string.tutorial_cs_step1_tip),
            icon = PosIcons.PhoneCall,
            iconTint = ext.success,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_cedit_3",
            targetKey = PosSpotlightIds.SHEET_CUST_EDIT_PROFILE,
            badge = stringResource(R.string.sheet_badge_custedit_profile),
            title = stringResource(R.string.sheet_tour_custedit_s3_title),
            description = stringResource(R.string.sheet_tour_custedit_s3_desc),
            icon = PosIcons.Users,
            iconTint = ext.info,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_cedit_4",
            targetKey = PosSpotlightIds.SHEET_CUST_EDIT_AGE,
            badge = stringResource(R.string.sheet_badge_custedit_age),
            title = stringResource(R.string.sheet_tour_custedit_age_title),
            description = stringResource(R.string.sheet_tour_custedit_age_desc),
            icon = PosIcons.Clock,
            iconTint = ext.warningDark,
            cornerRadiusDp = 16.dp,
        ),
        SpotlightStep(
            id = "sh_cedit_5",
            targetKey = PosSpotlightIds.SHEET_CUST_EDIT_SAVE,
            badge = stringResource(R.string.sheet_badge_custedit_save),
            title = stringResource(R.string.sheet_tour_custedit_save_title),
            description = stringResource(R.string.sheet_tour_custedit_save_desc),
            icon = PosIcons.CircleCheck,
            iconTint = ext.success,
            cornerRadiusDp = 16.dp,
        ),
    )
    PosSheetTourId.CUSTOMER_DETAIL -> listOf(
        SpotlightStep(
            id = "sh_cdet_1",
            targetKey = PosSpotlightIds.SHEET_CUST_DETAIL_BODY,
            badge = stringResource(R.string.sheet_badge_custdetail),
            title = stringResource(R.string.sheet_tour_custdetail_s1_title),
            description = stringResource(R.string.sheet_tour_custdetail_s1_desc),
            tip = stringResource(R.string.tutorial_cs_step2_tip),
            icon = PosIcons.BookOpen,
            iconTint = ext.info,
            cornerRadiusDp = 18.dp,
        ),
    )
    PosSheetTourId.CUSTOMER_REMINDER -> listOf(
        SpotlightStep(
            id = "sh_crem_1",
            targetKey = PosSpotlightIds.SHEET_REMINDER_BODY,
            badge = stringResource(R.string.sheet_badge_reminder),
            title = stringResource(R.string.sheet_tour_reminder_s1_title),
            description = stringResource(R.string.sheet_tour_reminder_s1_desc),
            tip = stringResource(R.string.tutorial_cs_step3_tip),
            icon = PosIcons.MessageSquareText,
            iconTint = ext.info,
            cornerRadiusDp = 18.dp,
        ),
    )
    PosSheetTourId.CUSTOMER_OTP -> listOf(
        SpotlightStep(
            id = "sh_cotp_1",
            targetKey = PosSpotlightIds.SHEET_OTP_BODY,
            badge = stringResource(R.string.sheet_badge_otp),
            title = stringResource(R.string.sheet_tour_otp_s1_title),
            description = stringResource(R.string.sheet_tour_otp_s1_desc),
            tip = stringResource(R.string.tutorial_cs_step4_tip),
            icon = PosIcons.ShieldCheck,
            iconTint = ext.success,
            cornerRadiusDp = 18.dp,
        ),
    )
    PosSheetTourId.HISAAB -> listOf(
        SpotlightStep(
            id = "sh_hisaab_1",
            targetKey = PosSpotlightIds.SHEET_HISAAB_BODY,
            badge = stringResource(R.string.sheet_badge_hisaab_total),
            title = stringResource(R.string.sheet_tour_hisaab_total_title),
            description = stringResource(R.string.sheet_tour_hisaab_total_desc),
            icon = PosIcons.PieChart,
            iconTint = ext.success,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_hisaab_cash",
            targetKey = PosSpotlightIds.SHEET_HISAAB_CASH,
            badge = stringResource(R.string.sheet_badge_hisaab_cash),
            title = stringResource(R.string.sheet_tour_hisaab_cash_title),
            description = stringResource(R.string.sheet_tour_hisaab_cash_desc),
            icon = PosIcons.Banknote,
            iconTint = ext.success,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_hisaab_upi",
            targetKey = PosSpotlightIds.SHEET_HISAAB_UPI,
            badge = stringResource(R.string.sheet_badge_hisaab_upi),
            title = stringResource(R.string.sheet_tour_hisaab_upi_title),
            description = stringResource(R.string.sheet_tour_hisaab_upi_desc),
            icon = PosIcons.QrCode,
            iconTint = ext.info,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_hisaab_credit",
            targetKey = PosSpotlightIds.SHEET_HISAAB_CREDIT,
            badge = stringResource(R.string.sheet_badge_hisaab_credit),
            title = stringResource(R.string.sheet_tour_hisaab_credit_title),
            description = stringResource(R.string.sheet_tour_hisaab_credit_desc),
            icon = PosIcons.BookOpen,
            iconTint = ext.info,
            cornerRadiusDp = 14.dp,
        ),
        SpotlightStep(
            id = "sh_hisaab_pending",
            targetKey = PosSpotlightIds.SHEET_HISAAB_PENDING_UDHAAR,
            badge = stringResource(R.string.sheet_badge_hisaab_pending),
            title = stringResource(R.string.sheet_tour_hisaab_pending_title),
            description = stringResource(R.string.sheet_tour_hisaab_pending_desc),
            icon = PosIcons.Clock,
            iconTint = ext.warningDark,
            cornerRadiusDp = 18.dp,
        ),
        SpotlightStep(
            id = "sh_hisaab_view_all",
            targetKey = PosSpotlightIds.SHEET_HISAAB_VIEW_ALL_CREDIT,
            badge = stringResource(R.string.sheet_badge_hisaab_view_all),
            title = stringResource(R.string.sheet_tour_hisaab_view_all_title),
            description = stringResource(R.string.sheet_tour_hisaab_view_all_desc),
            tip = stringResource(R.string.tutorial_hisaab_step2_tip),
            icon = PosIcons.BookText,
            iconTint = ext.info,
            cornerRadiusDp = 16.dp,
        ),
    )
    PosSheetTourId.CATALOG_UPDATE,
    PosSheetTourId.PURCHASE_RATES,
    PosSheetTourId.TOP_SELLING -> listOf(
        SpotlightStep(
            id = "sh_shop_1",
            targetKey = PosSpotlightIds.SHEET_SHOP_LIST,
            badge = stringResource(R.string.sheet_badge_shop_list),
            title = stringResource(R.string.sheet_tour_shop_s1_title),
            description = stringResource(R.string.sheet_tour_shop_s1_desc),
            tip = stringResource(R.string.tutorial_ss_step2_tip),
            icon = PosIcons.Package,
            iconTint = ext.info,
            cornerRadiusDp = 18.dp,
        ),
    )
}
}

/**
 * Inline expandable help card rendered right below a Bottom Sheet header.
 * Keeps quick text help intact AND offers a 1-tap "Step-by-Step Tour" button
 * that launches a live section-by-section Spotlight overlay inside the open sheet.
 */
@Composable
fun PosSheetInlineHelpCard(
    visible: Boolean,
    title: String,
    description: String,
    tip: String? = null,
    spotlightSteps: List<SpotlightStep>? = null,
    tourCtaLabel: String? = null,
    onBeforeStartTour: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val helpEnabled = LocalHelpGuidesEnabled.current
    val sheetSpotlightLauncher = LocalSheetSpotlightLauncher.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val speaker = rememberPosTutorialSpeaker()
    val spokenText = remember(title, description, tip) {
        buildTutorialSpokenText(title, description, tip)
    }
    LaunchedEffect(visible) {
        if (visible) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
        }
    }
    LaunchedEffect(visible, speaker.autoReadEnabled) {
        if (visible && speaker.autoReadEnabled) {
            speaker.speak(context, spokenText)
        } else if (!visible) {
            speaker.stop()
        }
    }
    AnimatedVisibility(visible = visible && helpEnabled, modifier = modifier) {
        PosGuideCard(
            badge = stringResource(R.string.tutorial_menu_title),
            title = title,
            description = description,
            icon = {
                PosGuideIcon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            isVoiceGuideOn = speaker.autoReadEnabled,
            onToggleVoiceGuide = { speaker.toggleVoiceGuide(context, spokenText) },
            tip = tip,
            rightActionLabel = stringResource(R.string.tutorial_done_cta),
            rightActionShowArrow = false,
            onRightAction = {
                speaker.stop()
                onDismiss()
            },
            elevated = false,
            footer = if (!spotlightSteps.isNullOrEmpty() && sheetSpotlightLauncher != null) {
                {
                    Surface(
                        onClick = {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                            speaker.stop()
                            onBeforeStartTour?.invoke()
                            onDismiss()
                            sheetSpotlightLauncher(spotlightSteps)
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 40.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = tourCtaLabel ?: stringResource(R.string.sheet_help_start_tour_cta),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
            } else {
                null
            },
        )
    }
}
