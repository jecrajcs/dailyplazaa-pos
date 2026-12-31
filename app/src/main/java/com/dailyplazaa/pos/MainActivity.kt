package com.dailyplazaa.pos

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.runtime.saveable.rememberSaveable
import com.dailyplazaa.pos.core.platform.locale.LocaleHelper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHeaderIcon
import com.dailyplazaa.pos.core.designsystem.components.PosSheetQuietCloseButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetScaffold
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.SpotlightStep
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.BottomNavBar
import com.dailyplazaa.pos.core.designsystem.components.DraggableVoiceFab
import androidx.compose.foundation.layout.navigationBarsPadding
import com.dailyplazaa.pos.core.designsystem.components.clearFocusOnOutsideTap
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.zIndex
import com.dailyplazaa.pos.core.designsystem.components.LocalActiveSheetDepth
import com.dailyplazaa.pos.core.designsystem.components.LocalPosSnackbarHostState
import com.dailyplazaa.pos.core.designsystem.components.LocalHelpGuidesEnabled
import com.dailyplazaa.pos.core.designsystem.components.LocalSpotlightRegistry
import com.dailyplazaa.pos.core.designsystem.components.PosSnackbarHost
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightOverlay
import com.dailyplazaa.pos.core.designsystem.components.PosTab
import com.dailyplazaa.pos.core.designsystem.components.PosTabContentHost
import com.dailyplazaa.pos.core.designsystem.components.PosTutorialMenuSheet
import com.dailyplazaa.pos.core.designsystem.components.PosTutorialPrefs
import com.dailyplazaa.pos.core.designsystem.components.PosTutorialTourId
import com.dailyplazaa.pos.core.designsystem.components.SpotlightRegistry
import com.dailyplazaa.pos.core.designsystem.components.TopShopAppBar
import com.dailyplazaa.pos.core.designsystem.components.buildBillingTutorialSteps
import com.dailyplazaa.pos.core.designsystem.components.showPosToast
import kotlinx.coroutines.delay
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaTheme
import com.dailyplazaa.pos.core.domain.model.AppRoute
import com.dailyplazaa.pos.core.platform.permissions.PermissionPreRequestDialog
import com.dailyplazaa.pos.core.platform.permissions.PosPermission
import com.dailyplazaa.pos.core.platform.permissions.PosPermissionManager
import com.dailyplazaa.pos.feature.billbook.BillBookEffect
import com.dailyplazaa.pos.feature.billbook.BillBookIntent
import com.dailyplazaa.pos.feature.billbook.BillBookScreen
import com.dailyplazaa.pos.feature.billbook.BillBookTopFilterHeader
import com.dailyplazaa.pos.feature.billbook.BillBookViewModel
import com.dailyplazaa.pos.feature.billbook.BillFilter
import com.dailyplazaa.pos.feature.billing.BillingEffect
import com.dailyplazaa.pos.feature.billing.BillingIntent
import com.dailyplazaa.pos.feature.billing.BillingScreen
import com.dailyplazaa.pos.feature.billing.BillingTopSearchHeader
import com.dailyplazaa.pos.feature.billing.BillingViewModel
import com.dailyplazaa.pos.feature.billing.GlobalVoiceSheet
import com.dailyplazaa.pos.feature.customers.CustomerFilter
import com.dailyplazaa.pos.feature.customers.CustomersEffect
import com.dailyplazaa.pos.feature.customers.CustomersIntent
import com.dailyplazaa.pos.feature.customers.CustomersScreen
import com.dailyplazaa.pos.feature.customers.CustomersTopHeader
import com.dailyplazaa.pos.feature.customers.CustomersViewModel
import com.dailyplazaa.pos.feature.hisaab.HisaabSheet
import com.dailyplazaa.pos.feature.hisaab.HisaabViewModel
import com.dailyplazaa.pos.feature.settings.SettingsEffect
import com.dailyplazaa.pos.feature.settings.SettingsScreen
import com.dailyplazaa.pos.feature.settings.SettingsViewModel
import com.dailyplazaa.pos.feature.shop.ShopEffect
import com.dailyplazaa.pos.feature.shop.ShopIntent
import com.dailyplazaa.pos.feature.shop.CatalogUpdateSheet
import com.dailyplazaa.pos.feature.shop.ShopProfileScreen
import com.dailyplazaa.pos.feature.shop.ShopViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.dailyplazaa.pos.core.domain.ports.RemoteConfigPort
import com.dailyplazaa.pos.core.domain.promo.PromoExtensionPort
import com.dailyplazaa.pos.core.domain.promo.PromoExtensionState
import com.dailyplazaa.pos.core.domain.promo.PromoSubmissionStatus
import com.dailyplazaa.pos.core.domain.promo.PromoSubmitResult
import java.time.LocalDate
import java.util.Locale
import androidx.lifecycle.lifecycleScope
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    companion object {
        private var cachedStartupGateState: StartupGateState? = null
        private var expiringSoonDismissedInSession: Boolean = false
        private const val STATE_SHOW_PROMO_SHEET = "state_show_promo_sheet"
    }

    @Inject lateinit var remoteConfig: RemoteConfigPort
    @Inject lateinit var promoExtension: PromoExtensionPort
    private var promoState by mutableStateOf(PromoExtensionState())
    private var showPromoSheet by mutableStateOf(false)
    private var isRefreshingPromoInPlace by mutableStateOf(false)
    private var currentShopDisplayName: String = "Daily Plazaa Shop"
    private var startupGateState by mutableStateOf<StartupGateState>(
        cachedStartupGateState ?: StartupGateState.Checking,
    )
    private var remoteConfigRetryJob: Job? = null
    private var isNetworkCallbackRegistered: Boolean = false
    private var skipInitialOnResumeUpdateCheck: Boolean = false

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            if (cachedStartupGateState != null && (!remoteConfig.lastFetchSucceeded() || promoState.status == PromoSubmissionStatus.PENDING || startupGateState is StartupGateState.Expired)) {
                if (BuildConfig.DEBUG) {
                    Log.d("StartupGate", "networkAvailable -> retrying Remote Config fetch")
                }
                retryRemoteConfigInBackground(reason = "networkAvailable")
            }
        }
    }
    private var isFlexibleUpdateDownloaded by mutableStateOf(false)
    private val appUpdateManager: AppUpdateManager by lazy { AppUpdateManagerFactory.create(this) }
    private val inAppUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (BuildConfig.DEBUG) {
            Log.d("StartupGate", "inAppUpdateResult code=${result.resultCode}")
        }
    }
    private val installStateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            isFlexibleUpdateDownloaded = true
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        runCatching { appUpdateManager.registerListener(installStateListener) }
        runCatching {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.registerDefaultNetworkCallback(networkCallback)
            isNetworkCallbackRegistered = cm != null
        }

        showPromoSheet = savedInstanceState?.getBoolean(STATE_SHOW_PROMO_SHEET, false) == true
        promoState = promoExtension.cachedState()
        promoExtension.scheduleOvernightSyncIfPending()

        if (cachedStartupGateState == null) {
            skipInitialOnResumeUpdateCheck = true
            lifecycleScope.launch {
            val startMs = System.currentTimeMillis()
            val todayEpochDay = LocalDate.now().toEpochDay()
            val fetchDeferred = async {
                runCatching { remoteConfig.fetchAndActivate() }.getOrDefault(false)
            }
            val promoSyncDeferred = async {
                runCatching { promoExtension.syncStatus(todayEpochDay = todayEpochDay) }
                    .getOrElse { promoExtension.cachedState() }
            }
            val fetched = withTimeoutOrNull(AppExpiryPolicy.OFFLINE_TIMEOUT_MS) {
                val rc = fetchDeferred.await()
                promoState = promoSyncDeferred.await()
                rc
            }
            if (BuildConfig.DEBUG) {
                Log.d("StartupGate", "remoteConfigFetched=$fetched (timeoutMs=${AppExpiryPolicy.OFFLINE_TIMEOUT_MS})")
            }
            var evaluated = AppExpiryPolicy.evaluate(
                context = this@MainActivity,
                currentVersionCode = BuildConfig.VERSION_CODE,
                appConfig = remoteConfig.appConfig(),
                legacyRemoteAnchorEpochDay = remoteConfig.expiryAnchorEpochDay(),
                promoState = promoState,
            )
            // Non-blocking Play In-App Update (IMMEDIATE when forced/expired, FLEXIBLE otherwise)
            checkAndStartPlayInAppUpdate(evaluated)
            val remainingMs = (1250L - (System.currentTimeMillis() - startMs)).coerceAtLeast(0L)
            if (remainingMs > 0L) delay(remainingMs)
            if (BuildConfig.DEBUG) {
                Log.d("StartupGate", "result=$evaluated (elapsedMs=${System.currentTimeMillis() - startMs})")
            }
            cachedStartupGateState = evaluated
            startupGateState = evaluated

            // Keep the in-flight fetch alive past the 2s cap and immediately enforce blocking states.
            if (fetched == null) {
                val lateFetched = fetchDeferred.await()
                promoState = promoSyncDeferred.await()
                val reEvaluated = AppExpiryPolicy.evaluate(
                    context = this@MainActivity,
                    currentVersionCode = BuildConfig.VERSION_CODE,
                    appConfig = remoteConfig.appConfig(),
                    legacyRemoteAnchorEpochDay = remoteConfig.expiryAnchorEpochDay(),
                    promoState = promoState,
                )
                if (BuildConfig.DEBUG) {
                    Log.d(
                        "StartupGate",
                        "lateFetchComplete updated=$lateFetched result=$reEvaluated (elapsedMs=${System.currentTimeMillis() - startMs})",
                    )
                }
                val shouldApplyLate =
                    reEvaluated is StartupGateState.ForceUpdate ||
                        reEvaluated is StartupGateState.Expired ||
                        (reEvaluated is StartupGateState.ExpiringSoon &&
                            !expiringSoonDismissedInSession &&
                            startupGateState is StartupGateState.Allowed) ||
                        (reEvaluated is StartupGateState.Allowed && startupGateState is StartupGateState.Expired)
                if (shouldApplyLate) {
                    cachedStartupGateState = reEvaluated
                    startupGateState = reEvaluated
                    if (reEvaluated is StartupGateState.ForceUpdate || reEvaluated is StartupGateState.Expired) {
                        checkAndStartPlayInAppUpdate(reEvaluated)
                    }
                }
            }
        }
        }

        setContent {
            DailyPlazaTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                val context = LocalContext.current
                var onboardingDone by rememberSaveable {
                    mutableStateOf(LocaleHelper.isOnboardingDone(context))
                }
                StartupGateHost(
                    state = startupGateState,
                    onContinueAnyway = {
                        expiringSoonDismissedInSession = true
                        cachedStartupGateState = StartupGateState.Allowed
                        startupGateState = StartupGateState.Allowed
                    },
                    onExtendFreeClick = { showPromoSheet = true },
                ) {
                    when {
                        !onboardingDone -> StartupOnboardingScreen(
                            selectedLanguage = LocaleHelper.getSavedLanguage(context),
                            onSelectLanguage = { lang ->
                                if (lang != LocaleHelper.getSavedLanguage(context)) {
                                    LocaleHelper.saveLanguage(context, lang)
                                    (context as? Activity)?.recreate()
                                } else {
                                    LocaleHelper.saveLanguage(context, lang)
                                }
                            },
                            onComplete = {
                                LocaleHelper.markOnboardingDone(context)
                                onboardingDone = true
                            },
                        )
                        else -> DailyPlazaPosApp(
                            updateReadyToRestart = isFlexibleUpdateDownloaded,
                            onRestartForUpdate = {
                                runCatching { appUpdateManager.completeUpdate() }
                            },
                            isReadOnly = startupGateState is StartupGateState.Expired,
                            readOnlyReason = (startupGateState as? StartupGateState.Expired)?.reason,
                            onUpdateForReadOnly = { openPlayStoreForUpdate(context) },
                            promoState = promoState,
                            warningWindowDays = remoteConfig.appConfig().lifecycle.warningWindowDays.coerceAtLeast(0L),
                            isPromoRefreshing = isRefreshingPromoInPlace,
                            onRefreshPromoStatus = {
                                if (!isRefreshingPromoInPlace) {
                                    lifecycleScope.launch {
                                        val prevStatus = promoState.status
                                        val prevApproved = promoState.approvedExpiryEpochDay
                                        val prevBlocked = promoState.isBlocked
                                        isRefreshingPromoInPlace = true
                                        val updated = runCatching {
                                            promoExtension.syncStatus(LocalDate.now().toEpochDay())
                                        }.getOrElse { promoState }
                                        promoState = updated
                                        reEvaluateStartupGateWithPromo()
                                        isRefreshingPromoInPlace = false
                                        if (updated.status == prevStatus &&
                                            updated.approvedExpiryEpochDay == prevApproved &&
                                            updated.isBlocked == prevBlocked
                                        ) {
                                            android.widget.Toast.makeText(
                                                this@MainActivity,
                                                getString(DesignR.string.promo_status_refreshed),
                                                android.widget.Toast.LENGTH_SHORT,
                                            ).show()
                                        }
                                    }
                                }
                            },
                            onOpenPromoExtension = { showPromoSheet = true },
                            onShopNameKnown = { name ->
                                if (name.isNotBlank()) currentShopDisplayName = name
                            },
                        )
                    }
                }

                if (promoState.unseenNoticeType != null && startupGateState !is StartupGateState.Checking) {
                    PromoStatusNoticeDialog(
                        promoState = promoState,
                        onDismissNotice = {
                            promoExtension.markNoticeSeen()
                            promoState = promoExtension.cachedState()
                        },
                        onOpenSubmitSheet = { showPromoSheet = true },
                    )
                }

                if (showPromoSheet) {
                    val activeRenewalWindowDays = remoteConfig.appConfig().lifecycle.warningWindowDays.coerceAtLeast(0L)
                    PromoExtensionSheet(
                        promoState = promoState,
                        currentExpiryEpochDay = AppExpiryPolicy.currentBaseExpiryEpochDay(this@MainActivity),
                        renewalWindowDays = activeRenewalWindowDays,
                        onSubmitUrl = { rawUrl ->
                            val today = LocalDate.now().toEpochDay()
                            val baseExpiry = AppExpiryPolicy.currentBaseExpiryEpochDay(this@MainActivity)
                                .takeIf { it > 0L } ?: today
                            val result = promoExtension.submitPostUrl(
                                rawUrl = rawUrl,
                                shopName = currentShopDisplayName,
                                baseExpiryEpochDay = baseExpiry,
                                todayEpochDay = today,
                                renewalWindowDays = activeRenewalWindowDays,
                            )
                            if (result is PromoSubmitResult.Submitted) {
                                promoState = result.state
                                reEvaluateStartupGateWithPromo()
                            } else {
                                promoState = promoExtension.cachedState()
                            }
                            result
                        },
                        onRefreshStatus = {
                            promoState = promoExtension.syncStatus(LocalDate.now().toEpochDay())
                            reEvaluateStartupGateWithPromo()
                        },
                        onDismiss = { showPromoSheet = false },
                    )
                }
                }
            }
        }
    }

    private fun reEvaluateStartupGateWithPromo() {
        val reEvaluated = AppExpiryPolicy.evaluate(
            context = this,
            currentVersionCode = BuildConfig.VERSION_CODE,
            appConfig = remoteConfig.appConfig(),
            legacyRemoteAnchorEpochDay = remoteConfig.expiryAnchorEpochDay(),
            promoState = promoState,
        )
        if (reEvaluated is StartupGateState.Allowed && startupGateState !is StartupGateState.Allowed) {
            cachedStartupGateState = reEvaluated
            startupGateState = reEvaluated
        } else if (reEvaluated is StartupGateState.Expired || reEvaluated is StartupGateState.ForceUpdate) {
            cachedStartupGateState = reEvaluated
            startupGateState = reEvaluated
        }
    }

    override fun onResume() {
        super.onResume()
        if (cachedStartupGateState != null && (!remoteConfig.lastFetchSucceeded() || promoState.status == PromoSubmissionStatus.PENDING || startupGateState is StartupGateState.Expired || BuildConfig.DEBUG)) {
            retryRemoteConfigInBackground(reason = "onResume")
        }
        if (skipInitialOnResumeUpdateCheck) {
            skipInitialOnResumeUpdateCheck = false
            return
        }
        runCatching {
            appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        isFlexibleUpdateDownloaded = true
                    }
                    info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                        runCatching {
                            appUpdateManager.startUpdateFlowForResult(
                                info,
                                inAppUpdateLauncher,
                                AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_SHOW_PROMO_SHEET, showPromoSheet)
    }

    override fun onDestroy() {
        remoteConfigRetryJob?.cancel()
        if (isNetworkCallbackRegistered) {
            runCatching {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                cm?.unregisterNetworkCallback(networkCallback)
            }
            isNetworkCallbackRegistered = false
        }
        runCatching { appUpdateManager.unregisterListener(installStateListener) }
        super.onDestroy()
    }

    private fun retryRemoteConfigInBackground(reason: String) {
        if (remoteConfigRetryJob?.isActive == true) return
        remoteConfigRetryJob = lifecycleScope.launch {
            val rcDeferred = async { runCatching { remoteConfig.fetchAndActivate() }.getOrDefault(false) }
            val promoDeferred = async {
                runCatching { promoExtension.syncStatus(todayEpochDay = LocalDate.now().toEpochDay()) }
                    .getOrElse { promoExtension.cachedState() }
            }
            val updated = rcDeferred.await()
            val latestPromo = promoDeferred.await()
            val promoChanged = latestPromo != promoState
            promoState = latestPromo
            val reEvaluated = AppExpiryPolicy.evaluate(
                context = this@MainActivity,
                currentVersionCode = BuildConfig.VERSION_CODE,
                appConfig = remoteConfig.appConfig(),
                legacyRemoteAnchorEpochDay = remoteConfig.expiryAnchorEpochDay(),
                promoState = promoState,
            )
            if (BuildConfig.DEBUG) {
                Log.d(
                    "StartupGate",
                    "retryRemoteConfig($reason) ok=${remoteConfig.lastFetchSucceeded()} updated=$updated promoChanged=$promoChanged result=$reEvaluated",
                )
            }
            if (remoteConfig.lastFetchSucceeded() || promoChanged) {
                val shouldApply =
                    reEvaluated is StartupGateState.ForceUpdate ||
                        reEvaluated is StartupGateState.Expired ||
                        (reEvaluated is StartupGateState.ExpiringSoon &&
                            !expiringSoonDismissedInSession &&
                            startupGateState is StartupGateState.Allowed) ||
                        (reEvaluated is StartupGateState.Allowed && startupGateState is StartupGateState.Expired)
                if (shouldApply) {
                    cachedStartupGateState = reEvaluated
                    startupGateState = reEvaluated
                    if (reEvaluated is StartupGateState.ForceUpdate || reEvaluated is StartupGateState.Expired) {
                        checkAndStartPlayInAppUpdate(reEvaluated)
                    }
                }
            }
        }
    }

    private fun checkAndStartPlayInAppUpdate(evaluated: StartupGateState) {
        val isMandatory = evaluated is StartupGateState.ForceUpdate ||
            (evaluated is StartupGateState.Expired && evaluated.reason is ReadOnlyReason.VersionExpired)
        runCatching {
            appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    isFlexibleUpdateDownloaded = true
                    return@addOnSuccessListener
                }
                if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                    runCatching {
                        appUpdateManager.startUpdateFlowForResult(
                            info,
                            inAppUpdateLauncher,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                        )
                    }
                    return@addOnSuccessListener
                }
                if (info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE) {
                    return@addOnSuccessListener
                }
                val stalenessForce = info.clientVersionStalenessDays()?.let { it >= 30 } == true
                if (isMandatory || stalenessForce) {
                    if (stalenessForce && evaluated !is StartupGateState.ForceUpdate) {
                        val forced = StartupGateState.ForceUpdate(
                            minVersionCode = info.availableVersionCode().toLong(),
                            currentVersionCode = BuildConfig.VERSION_CODE,
                            isForceLocked = false,
                        )
                        cachedStartupGateState = forced
                        startupGateState = forced
                    }
                    if (info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                        runCatching {
                            appUpdateManager.startUpdateFlowForResult(
                                info,
                                inAppUpdateLauncher,
                                AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                            )
                        }
                    }
                } else if (info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                    runCatching {
                        appUpdateManager.startUpdateFlowForResult(
                            info,
                            inAppUpdateLauncher,
                            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyPlazaPosApp(
    updateReadyToRestart: Boolean = false,
    onRestartForUpdate: () -> Unit = {},
    isReadOnly: Boolean = false,
    readOnlyReason: ReadOnlyReason? = null,
    onUpdateForReadOnly: () -> Unit = {},
    promoState: PromoExtensionState = PromoExtensionState(),
    warningWindowDays: Long = 7L,
    isPromoRefreshing: Boolean = false,
    onRefreshPromoStatus: () -> Unit = {},
    onOpenPromoExtension: () -> Unit = {},
    onShopNameKnown: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val updateReadyMsg = stringResource(DesignR.string.in_app_update_ready_msg)
    val updateRestartCta = stringResource(DesignR.string.in_app_update_restart_cta)
    val readOnlyActionNewBill = stringResource(DesignR.string.read_only_action_new_bill)
    val readOnlyActionRegisterShop = stringResource(DesignR.string.read_only_action_register_shop)
    val readOnlyUpdateCta = stringResource(DesignR.string.read_only_update_cta)
    val tutorialReadOnlyBadge = stringResource(DesignR.string.tutorial_read_only_badge)
    val tutorialReadOnlyTitle = stringResource(DesignR.string.tutorial_read_only_title)
    var lastReadOnlyNoticeMs by remember { mutableStateOf(0L) }
    var lastReadOnlyAction by remember { mutableStateOf("") }
    val notifyReadOnlyBlocked: (String) -> Unit = { actionLabel ->
        val now = System.currentTimeMillis()
        val isSameRecentAction = actionLabel == lastReadOnlyAction && now - lastReadOnlyNoticeMs < 2500L
        if (!isSameRecentAction) {
            lastReadOnlyNoticeMs = now
            lastReadOnlyAction = actionLabel
            snackbarHostState.currentSnackbarData?.dismiss()
            val message = context.getString(DesignR.string.read_only_action_blocked_msg, actionLabel)
            scope.launch {
                val res = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = readOnlyUpdateCta,
                    duration = SnackbarDuration.Short,
                )
                if (res == SnackbarResult.ActionPerformed) {
                    onUpdateForReadOnly()
                }
            }
        }
    }
    val notifyBillingReadOnlyBlocked: () -> Unit = { notifyReadOnlyBlocked(readOnlyActionNewBill) }
    LaunchedEffect(updateReadyToRestart) {
        if (updateReadyToRestart) {
            val res = snackbarHostState.showSnackbar(
                message = updateReadyMsg,
                actionLabel = updateRestartCta,
                duration = SnackbarDuration.Indefinite,
            )
            if (res == SnackbarResult.ActionPerformed) {
                onRestartForUpdate()
            }
        }
    }
    val activeSheetDepth = remember { mutableIntStateOf(0) }
    val spotlightRegistry = remember { SpotlightRegistry() }
    var helpGuidesEnabled by remember { mutableStateOf(PosTutorialPrefs.isHelpGuidesEnabled(context)) }
    var showTutorialMenu by rememberSaveable { mutableStateOf(false) }
    var activeTutorialTour by remember { mutableStateOf<PosTutorialTourId?>(null) }
    var activeTutorialAutoMode by remember { mutableStateOf(false) }
    var completedTours by remember {
        mutableStateOf(
            PosTutorialTourId.entries.filter { PosTutorialPrefs.isTourCompleted(context, it) }.toSet(),
        )
    }

    val billingVm: BillingViewModel = hiltViewModel()
    val billBookVm: BillBookViewModel = hiltViewModel()
    val customersVm: CustomersViewModel = hiltViewModel()
    val hisaabVm: HisaabViewModel = hiltViewModel()
    val shopVm: ShopViewModel = hiltViewModel()
    val settingsVm: SettingsViewModel = hiltViewModel()

    val billingState by billingVm.uiState.collectAsStateWithLifecycle()
    val billBookState by billBookVm.uiState.collectAsStateWithLifecycle()
    val customersState by customersVm.uiState.collectAsStateWithLifecycle()
    val hisaabState by hisaabVm.uiState.collectAsStateWithLifecycle()
    val shopState by shopVm.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsVm.uiState.collectAsStateWithLifecycle()

    var currentRoute by rememberSaveable { mutableStateOf(AppRoute.BILLING) }
    var selectedTab by rememberSaveable { mutableStateOf(PosTab.BILL) }
    var showHisaabSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(currentRoute) {
        snackbarHostState.currentSnackbarData?.dismiss()
        settingsVm.setDebugSummaryActive(currentRoute == AppRoute.SETTINGS)
    }
    LaunchedEffect(showHisaabSheet) {
        hisaabVm.setActive(showHisaabSheet)
    }
    var showVoiceSheet by rememberSaveable { mutableStateOf(false) }
    var isVoiceListening by remember { mutableStateOf(false) }
    var voiceFabToggleSignal by remember { mutableIntStateOf(0) }
    var showPhotoSourceSheet by rememberSaveable { mutableStateOf(false) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var pendingPermission by remember { mutableStateOf<PosPermission?>(null) }
    var pendingPermissionCallback by remember { mutableStateOf<(() -> Unit)?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            shopVm.onIntent(ShopIntent.SavePhotoUri(uri.toString()))
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null) {
            shopVm.onIntent(ShopIntent.SavePhotoUri(uri.toString()))
        }
    }

    val permSkippedMsg = context.getString(DesignR.string.perm_denied_snackbar)
    val settingsLabel = context.getString(DesignR.string.settings_action)
    val viewLabel = context.getString(DesignR.string.view_action)
    val undoLabel = context.getString(DesignR.string.undo_action)

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val perm = pendingPermission
        if (perm != null) {
            PosPermissionManager.recordResult(context, perm, granted)
        }
        val callback = pendingPermissionCallback
        pendingPermission = null
        pendingPermissionCallback = null
        if (granted) {
            callback?.invoke()
        } else {
            scope.launch {
                val res = snackbarHostState.showSnackbar(
                    message = permSkippedMsg,
                    actionLabel = settingsLabel,
                    duration = SnackbarDuration.Short,
                )
                if (res == SnackbarResult.ActionPerformed) {
                    PosPermissionManager.openAppSettings(context)
                }
            }
        }
    }

    fun requestPermissionFlow(permission: PosPermission, onGranted: () -> Unit) {
        if (PosPermissionManager.isGranted(context, permission)) {
            onGranted()
        } else {
            pendingPermission = permission
            pendingPermissionCallback = onGranted
        }
    }

    // Collect one-shot Effects
    LaunchedEffect(Unit) {
        billingVm.effects.collect { effect ->
            when (effect) {
                is BillingEffect.ShowBillSavedSnackbar -> {
                    showHisaabSheet = true
                    scope.launch {
                        val res = snackbarHostState.showSnackbar(
                            message = context.getString(DesignR.string.bill_saved_toast, effect.billNo, effect.total),
                            actionLabel = if (effect.canUndo) undoLabel else viewLabel,
                            duration = if (effect.canUndo) SnackbarDuration.Long else SnackbarDuration.Short,
                        )
                        if (res == SnackbarResult.ActionPerformed) {
                            showHisaabSheet = false
                            if (effect.canUndo) {
                                billingVm.onIntent(BillingIntent.UndoLastBillToDraft)
                            } else {
                                selectedTab = PosTab.BILL_BOOK
                                currentRoute = AppRoute.BILL_BOOK
                            }
                        }
                    }
                }
                is BillingEffect.ShowScannedToast -> {
                    showPosToast(context, context.getString(DesignR.string.item_scanned_toast, effect.itemName, effect.rate))
                }
                is BillingEffect.ShowBarcodeNotFound -> {
                    showPosToast(context, context.getString(DesignR.string.barcode_not_found_toast, effect.barcode))
                }
                BillingEffect.ShowBillUndoneToast -> {
                    showPosToast(context, context.getString(DesignR.string.bill_undone_to_draft_toast))
                }
                is BillingEffect.ShowMessageToast -> showPosToast(context, effect.message)
                is BillingEffect.ShowCustomerBlocked -> {
                    showPosToast(context, context.getString(DesignR.string.customer_blocked_toast, effect.customerName))
                }
                is BillingEffect.ShowCustomerPhoneRequiredForCredit -> {
                    showPosToast(context, context.getString(DesignR.string.udhaar_mobile_required_toast, effect.customerName))
                }
                BillingEffect.RequestNotificationPermissionForCredit -> {
                    if (!PosPermissionManager.isGranted(context, PosPermission.NOTIFICATIONS) &&
                        PosPermission.NOTIFICATIONS.manifestPermission != null
                    ) {
                        requestPermissionFlow(PosPermission.NOTIFICATIONS) {}
                    }
                }
                BillingEffect.RequestCameraPermissionForScanner -> {
                    requestPermissionFlow(PosPermission.CAMERA) {
                        billingVm.onIntent(BillingIntent.OpenScanner(true))
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        billBookVm.effects.collect { effect ->
            val msg = when (effect) {
                is BillBookEffect.DueSettled -> context.getString(DesignR.string.due_settled_toast, effect.amount)
                BillBookEffect.ReturnRecorded -> context.getString(DesignR.string.return_recorded_toast)
                is BillBookEffect.BillVoided -> context.getString(DesignR.string.bill_voided_toast, effect.billNo)
                BillBookEffect.NoPhone -> context.getString(DesignR.string.no_phone_available)
                BillBookEffect.AppUnavailable -> context.getString(DesignR.string.app_not_available)
            }
            showPosToast(context, msg)
        }
    }
    LaunchedEffect(Unit) {
        customersVm.effects.collect { effect ->
            val msg = when (effect) {
                is CustomersEffect.CustomerAdded -> context.getString(DesignR.string.customer_added_toast, effect.name)
                is CustomersEffect.CustomerUpdated -> context.getString(DesignR.string.customer_updated_toast, effect.name)
                is CustomersEffect.CustomerVerified -> context.getString(DesignR.string.customers_verified_toast, effect.name)
                is CustomersEffect.DueSettled -> context.getString(DesignR.string.due_settled_toast, effect.amount)
                is CustomersEffect.ReminderSent -> context.getString(DesignR.string.customers_reminder_sent_toast, effect.customerName)
                CustomersEffect.NoPhone -> context.getString(DesignR.string.no_phone_available)
                CustomersEffect.AppUnavailable -> context.getString(DesignR.string.app_not_available)
            }
            showPosToast(context, msg)
        }
    }
    LaunchedEffect(Unit) {
        shopVm.effects.collect { effect ->
            val msg = when (effect) {
                ShopEffect.ShopSaved -> context.getString(DesignR.string.shop_saved_toast)
                is ShopEffect.LocationCaptured -> "📍 ${effect.summary}"
                ShopEffect.LocationUnavailable -> context.getString(DesignR.string.location_unavailable_toast)
                ShopEffect.PhotoSaved -> context.getString(DesignR.string.shop_photo_saved_toast)
                ShopEffect.CatalogUpdated -> context.getString(DesignR.string.catalog_updated_toast)
                ShopEffect.PurchaseRatesSaved -> context.getString(DesignR.string.purchase_rates_saved_toast)
            }
            showPosToast(context, msg)
        }
    }
    LaunchedEffect(Unit) {
        settingsVm.effects.collect { effect ->
            when (effect) {
                SettingsEffect.DemoDbReset -> showPosToast(context, context.getString(DesignR.string.db_reset_toast))
                SettingsEffect.DataWiped -> showPosToast(context, context.getString(DesignR.string.data_wiped_toast))
                is SettingsEffect.LanguageChanged -> {
                    LocaleHelper.saveLanguage(context, effect.languageCode)
                    (context as? Activity)?.recreate()
                }
            }
        }
    }

    val hasCartItems = billingState.cart.isNotEmpty()
    val hasBills = billBookState.allBills.isNotEmpty()
    val hasPendingUdhaarBill = billBookState.allBills.any { it.udhaarAmt > 0 && it.status != BillStatus.CANCELLED }
    val hasCustomers = customersState.totalCustomers > 0
    val isShopRegistered = shopState.shop.isRegistered

    // Strictly contextual auto-tutorials: fire ONLY when the relevant UI/data is actually on screen
    // (e.g., never auto-fire Bill Book or Customers tours on empty screens; fire checkout / Udhaar
    // steps automatically the first time a cart item or Udhaar bill appears).
    LaunchedEffect(
        currentRoute,
        helpGuidesEnabled,
        hasCartItems,
        hasBills,
        hasPendingUdhaarBill,
        hasCustomers,
        isShopRegistered,
    ) {
        if (!helpGuidesEnabled || activeTutorialTour != null) return@LaunchedEffect
        when (currentRoute) {
            AppRoute.BILLING -> {
                val expectedIds = if (hasCartItems) {
                    listOf("step_cart_item_edit", "step_customer_discount", "step_pay_udhaar")
                } else {
                    listOf("step_search", "step_blank_actions", "step_voice")
                }
                if (PosTutorialPrefs.hasUnseenStepIds(context, PosTutorialTourId.FULL_BILLING_JOURNEY, expectedIds)) {
                    delay(650L)
                    if (currentRoute == AppRoute.BILLING &&
                        activeTutorialTour == null &&
                        PosTutorialPrefs.hasUnseenStepIds(context, PosTutorialTourId.FULL_BILLING_JOURNEY, expectedIds)
                    ) {
                        activeTutorialAutoMode = true
                        activeTutorialTour = PosTutorialTourId.FULL_BILLING_JOURNEY
                    }
                }
            }
            AppRoute.BILL_BOOK -> if (hasBills) {
                val expectedIds = if (hasPendingUdhaarBill) {
                    listOf("bb_step_filters", "bb_step_card_details", "bb_step_settle_remind", "bb_step_udhaar_remind")
                } else {
                    listOf("bb_step_filters", "bb_step_card_details")
                }
                if (PosTutorialPrefs.hasUnseenStepIds(context, PosTutorialTourId.BILLBOOK_BASIC_JOURNEY, expectedIds)) {
                    delay(650L)
                    if (currentRoute == AppRoute.BILL_BOOK &&
                        activeTutorialTour == null &&
                        billBookState.allBills.isNotEmpty() &&
                        PosTutorialPrefs.hasUnseenStepIds(context, PosTutorialTourId.BILLBOOK_BASIC_JOURNEY, expectedIds)
                    ) {
                        activeTutorialAutoMode = true
                        activeTutorialTour = PosTutorialTourId.BILLBOOK_BASIC_JOURNEY
                    }
                }
            }
            AppRoute.CUSTOMERS -> if (hasCustomers) {
                val expectedIds = listOf("cust_step_kpi", "cust_step_search_add", "cust_step_filters")
                if (PosTutorialPrefs.hasUnseenStepIds(context, PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY, expectedIds)) {
                    delay(650L)
                    if (currentRoute == AppRoute.CUSTOMERS &&
                        activeTutorialTour == null &&
                        customersState.totalCustomers > 0 &&
                        PosTutorialPrefs.hasUnseenStepIds(context, PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY, expectedIds)
                    ) {
                        activeTutorialAutoMode = true
                        activeTutorialTour = PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY
                    }
                }
            }
            AppRoute.SHOP_PROFILE -> if (isShopRegistered && !PosTutorialPrefs.hasSeenShopAutoTour(context)) {
                delay(650L)
                if (currentRoute == AppRoute.SHOP_PROFILE &&
                    activeTutorialTour == null &&
                    shopState.shop.isRegistered &&
                    !PosTutorialPrefs.hasSeenShopAutoTour(context)
                ) {
                    activeTutorialAutoMode = true
                    activeTutorialTour = PosTutorialTourId.SHOP_BASIC_JOURNEY
                }
            }
            AppRoute.SETTINGS -> if (
                !PosTutorialPrefs.hasSeenSettingsAutoTour(context) ||
                PosTutorialPrefs.seenStepVersion(context, "set_step_free_usage", legacyScreenSeen = true) < 1
            ) {
                delay(650L)
                if (currentRoute == AppRoute.SETTINGS &&
                    activeTutorialTour == null && (
                        !PosTutorialPrefs.hasSeenSettingsAutoTour(context) ||
                        PosTutorialPrefs.seenStepVersion(context, "set_step_free_usage", legacyScreenSeen = true) < 1
                    )
                ) {
                    activeTutorialAutoMode = true
                    activeTutorialTour = PosTutorialTourId.SETTINGS_BASIC_JOURNEY
                }
            }
        }
    }

    LaunchedEffect(shopState.shop.displayName) {
        onShopNameKnown(shopState.shop.displayName)
    }

    LaunchedEffect(isReadOnly) {
        billingVm.setReadOnly(isReadOnly)
        billBookVm.setReadOnly(isReadOnly)
        customersVm.setReadOnly(isReadOnly)
        hisaabVm.setReadOnly(isReadOnly)
        shopVm.setReadOnly(isReadOnly)
    }

    val isShopScreen = currentRoute == AppRoute.SHOP_PROFILE
    val checkoutDockVisible = currentRoute == AppRoute.BILLING && billingState.cart.isNotEmpty()
    val onRequestBillingScan: () -> Unit = {
        if (isReadOnly) {
            notifyBillingReadOnlyBlocked()
        } else {
            requestPermissionFlow(PosPermission.CAMERA) {
                billingVm.onIntent(BillingIntent.OpenScanner(true))
            }
        }
    }

    CompositionLocalProvider(
        LocalPosSnackbarHostState provides snackbarHostState,
        LocalActiveSheetDepth provides activeSheetDepth,
        LocalSpotlightRegistry provides spotlightRegistry,
        LocalHelpGuidesEnabled provides helpGuidesEnabled,
    ) {
    // Root Box hosts Scaffold + Global DraggableVoiceFab + Topmost Snackbar overlay
    Box(modifier = Modifier.fillMaxSize().clearFocusOnOutsideTap()) {
        Scaffold(
            topBar = {
                val todayEpochForBanner = LocalDate.now().toEpochDay()
                val baseExpForBanner = AppExpiryPolicy.currentBaseExpiryEpochDay(context)
                val effExpForBanner = maxOf(baseExpForBanner, promoState.approvedExpiryEpochDay ?: -1L)
                val bannerDaysRemaining = if (effExpForBanner > 0L) effExpForBanner - todayEpochForBanner else Long.MAX_VALUE
                val showExpiringSoonBanner = !isReadOnly &&
                    !promoState.isBlocked &&
                    effExpForBanner > 0L &&
                    bannerDaysRemaining in 0L..warningWindowDays &&
                    promoState.status != PromoSubmissionStatus.PENDING
                val hasTopStatusBanner = isReadOnly || showExpiringSoonBanner
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isReadOnly) {
                        ReadOnlyModeBanner(
                            onUpdateClick = onUpdateForReadOnly,
                            contentModifier = Modifier.spotlightTarget(PosSpotlightIds.READ_ONLY_BANNER),
                            onExtendFreeClick = onOpenPromoExtension,
                            reason = readOnlyReason,
                        )
                    } else if (showExpiringSoonBanner) {
                        ExpiringSoonBanner(
                            daysRemaining = bannerDaysRemaining,
                            onExtendFreeClick = onOpenPromoExtension,
                        )
                    }
                    if (!isShopScreen) {
                        TopShopAppBar(
                            shopName = shopState.shop.displayName,
                            shopArea = shopState.shop.displayArea,
                            isRegistered = shopState.shop.isRegistered,
                            overdueCount = hisaabState.overdueCount,
                            onOpenShopProfile = {
                                if (isReadOnly && !shopState.shop.isRegistered) {
                                    notifyReadOnlyBlocked(readOnlyActionRegisterShop)
                                } else {
                                    currentRoute = AppRoute.SHOP_PROFILE
                                }
                            },
                            onOpenLedger = { showHisaabSheet = true },
                            includeStatusBarInsets = !hasTopStatusBanner,
                            isShopRegisterLocked = isReadOnly && !shopState.shop.isRegistered,
                            bottomContent = when (currentRoute) {
                                AppRoute.BILLING -> {
                                    {
                                        BillingTopSearchHeader(
                                            state = billingState,
                                            onIntent = billingVm::onIntent,
                                            onRequestScan = onRequestBillingScan,
                                            isReadOnly = isReadOnly,
                                            onReadOnlyBlocked = notifyBillingReadOnlyBlocked,
                                        )
                                    }
                                }
                                AppRoute.BILL_BOOK -> if (billBookState.allBills.isNotEmpty() || billBookState.searchQuery.isNotBlank()) {
                                    {
                                        BillBookTopFilterHeader(
                                            state = billBookState,
                                            onIntent = billBookVm::onIntent,
                                            onOpenReceiptReturnTour = if (helpGuidesEnabled) ({ activeTutorialTour = PosTutorialTourId.RECEIPT_RETURN_JOURNEY }) else null,
                                            onNewBill = {
                                                selectedTab = PosTab.BILL
                                                currentRoute = AppRoute.BILLING
                                            },
                                        )
                                    }
                                } else null
                                AppRoute.CUSTOMERS -> if (customersState.totalCustomers > 0 || customersState.searchQuery.isNotBlank()) {
                                    {
                                        CustomersTopHeader(
                                            state = customersState,
                                            onIntent = customersVm::onIntent,
                                            onOpenTutorials = if (helpGuidesEnabled) ({
                                activeTutorialAutoMode = false
                                activeTutorialTour = if (customersState.totalCustomers == 0) {
                                    PosTutorialTourId.CUSTOMERS_EMPTY_GUIDE
                                } else {
                                    PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY
                                }
                            }) else null,
                                            isReadOnly = isReadOnly,
                                            onReadOnlyBlocked = notifyReadOnlyBlocked,
                                        )
                                    }
                                } else null
                                else -> null
                            },
                        )
                    }
                }
            },
            bottomBar = {
                if (!isShopScreen) {
                    BottomNavBar(
                        selectedTab = selectedTab,
                        hasCustomerAlert = customersState.overdueCount > 0,
                        onSelectTab = { tab ->
                            selectedTab = tab
                            currentRoute = when (tab) {
                                PosTab.BILL -> AppRoute.BILLING
                                PosTab.BILL_BOOK -> AppRoute.BILL_BOOK
                                PosTab.CUSTOMERS -> AppRoute.CUSTOMERS
                                PosTab.SETTINGS -> AppRoute.SETTINGS
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            if (isShopScreen) {
                ShopProfileScreen(
                    state = shopState,
                    onIntent = shopVm::onIntent,
                    onBack = {
                        currentRoute = when (selectedTab) {
                            PosTab.BILL -> AppRoute.BILLING
                            PosTab.BILL_BOOK -> AppRoute.BILL_BOOK
                            PosTab.CUSTOMERS -> AppRoute.CUSTOMERS
                            PosTab.SETTINGS -> AppRoute.SETTINGS
                        }
                    },
                    onPickPhoto = { showPhotoSourceSheet = true },
                    onRequestLocation = {
                        requestPermissionFlow(PosPermission.LOCATION) {
                            shopVm.onIntent(ShopIntent.LookupLocation)
                        }
                    },
                    onOpenTutorials = if (helpGuidesEnabled) ({
                        activeTutorialTour = if (shopState.shop.isRegistered) {
                            PosTutorialTourId.SHOP_BASIC_JOURNEY
                        } else {
                            PosTutorialTourId.SHOP_REGISTRATION_JOURNEY
                        }
                    }) else null,
                    includeStatusBarInsets = !isReadOnly,
                    isReadOnly = isReadOnly,
                    onReadOnlyBlocked = notifyReadOnlyBlocked,
                    modifier = Modifier
                        .padding(top = innerPadding.calculateTopPadding())
                        .imePadding(),
                )
            } else {
                PosTabContentHost(
                    innerPadding = innerPadding,
                    floatingContent = when (currentRoute) {
                        AppRoute.BILLING -> if (!showVoiceSheet) {
                            {
                                DraggableVoiceFab(
                                    checkoutDockVisible = checkoutDockVisible && !showVoiceSheet,
                                    isListening = !isReadOnly && showVoiceSheet && isVoiceListening,
                                    constrainToContainer = true,
                                    modifier = Modifier.alpha(if (isReadOnly) 0.45f else 1f),
                                    onClick = {
                                        if (isReadOnly) {
                                            notifyBillingReadOnlyBlocked()
                                        } else if (showVoiceSheet) {
                                            voiceFabToggleSignal += 1
                                        } else if (PosPermissionManager.isGranted(context, PosPermission.MICROPHONE)) {
                                            showVoiceSheet = true
                                        } else {
                                            requestPermissionFlow(PosPermission.MICROPHONE) { showVoiceSheet = true }
                                        }
                                    },
                                )
                            }
                        } else {
                            null
                        }
                        else -> null
                    },
                ) {
                    when (currentRoute) {
                        AppRoute.BILLING -> {
                            BillingScreen(
                                state = billingState,
                                onIntent = billingVm::onIntent,
                                onRequestScan = onRequestBillingScan,
                                onRequestVoice = {
                                    if (isReadOnly) {
                                        notifyBillingReadOnlyBlocked()
                                    } else if (PosPermissionManager.isGranted(context, PosPermission.MICROPHONE)) {
                                        showVoiceSheet = true
                                    } else {
                                        requestPermissionFlow(PosPermission.MICROPHONE) { showVoiceSheet = true }
                                    }
                                },
                                onRequestCameraPermissionInSheet = {
                                    if (isReadOnly) {
                                        notifyBillingReadOnlyBlocked()
                                    } else {
                                        requestPermissionFlow(PosPermission.CAMERA) {
                                            billingVm.onIntent(BillingIntent.OpenScanner(true))
                                        }
                                    }
                                },
                                isReadOnly = isReadOnly,
                                onReadOnlyBlocked = notifyReadOnlyBlocked,
                                onOpenTutorials = if (helpGuidesEnabled) ({ activeTutorialTour = PosTutorialTourId.BLANK_SCREEN_ADD_BILL }) else null,
                                onOpenCartTour = if (helpGuidesEnabled) ({ activeTutorialTour = PosTutorialTourId.CART_MANAGEMENT_JOURNEY }) else null,
                                showTopEntryPanel = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        AppRoute.BILL_BOOK -> BillBookScreen(
                            state = billBookState,
                            onIntent = billBookVm::onIntent,
                            verifiedCustomerIds = customersState.items.filter { it.customer.isVerified }.map { it.customer.customerId }.toSet(),
                            onOpenTutorials = if (helpGuidesEnabled) ({
                                activeTutorialAutoMode = false
                                activeTutorialTour = if (billBookState.allBills.isEmpty()) {
                                    PosTutorialTourId.BILLBOOK_EMPTY_GUIDE
                                } else {
                                    PosTutorialTourId.BILLBOOK_BASIC_JOURNEY
                                }
                            }) else null,
                            onOpenReceiptReturnTour = if (helpGuidesEnabled) ({ activeTutorialTour = PosTutorialTourId.RECEIPT_RETURN_JOURNEY }) else null,
                            onNewBill = {
                                selectedTab = PosTab.BILL
                                currentRoute = AppRoute.BILLING
                            },
                            showTopFilterHeader = false,
                            isReadOnly = isReadOnly,
                            onReadOnlyBlocked = notifyReadOnlyBlocked,
                            modifier = Modifier.fillMaxSize(),
                        )
                        AppRoute.CUSTOMERS -> CustomersScreen(
                            state = customersState,
                            onIntent = customersVm::onIntent,
                            observeBillPayments = customersVm::observePaymentsForBill,
                            onStartBillForCustomer = { cust ->
                                billingVm.onIntent(BillingIntent.SelectCustomer(cust))
                                selectedTab = PosTab.BILL
                                currentRoute = AppRoute.BILLING
                                showPosToast(context, context.getString(DesignR.string.customers_selected_for_bill_toast, cust.name))
                            },
                            onOpenTutorials = if (helpGuidesEnabled) ({
                                activeTutorialAutoMode = false
                                activeTutorialTour = if (customersState.totalCustomers == 0) {
                                    PosTutorialTourId.CUSTOMERS_EMPTY_GUIDE
                                } else {
                                    PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY
                                }
                            }) else null,
                            showTopHeader = false,
                            isReadOnly = isReadOnly,
                            onReadOnlyBlocked = notifyReadOnlyBlocked,
                            modifier = Modifier.fillMaxSize(),
                        )
                        AppRoute.SETTINGS -> SettingsScreen(
                            state = settingsState,
                            onSetLanguage = settingsVm::setLanguage,
                            onSetUnblockPct = settingsVm::setUnblockPct,
                            onSetIncludeSmsLink = settingsVm::setIncludeSmsLink,
                            onSetCrashDiagnostics = settingsVm::setCrashDiagnostics,
                            onRequestPermission = { perm -> requestPermissionFlow(perm) {} },
                            onResetDemoDb = settingsVm::resetDemoDatabase,
                            onWipeAll = settingsVm::wipeAll,
                            onOpenSupport = settingsVm::openSupportEmail,
                            catalogCount = billingState.catalog.size,
                            onOpenCatalog = { shopVm.onIntent(ShopIntent.OpenCatalogSheet(true)) },
                            helpGuidesEnabled = helpGuidesEnabled,
                            onSetHelpGuidesEnabled = { enabled ->
                                helpGuidesEnabled = enabled
                                PosTutorialPrefs.setHelpGuidesEnabled(context, enabled)
                            },
                            onOpenTutorials = { showTutorialMenu = true },
                            onOpenOverdueTour = if (helpGuidesEnabled) ({
                                selectedTab = PosTab.CUSTOMERS
                                currentRoute = AppRoute.CUSTOMERS
                                activeTutorialTour = PosTutorialTourId.OVERDUE_RECOVERY_JOURNEY
                            }) else null,
                            onOpenPermissionsVoiceTour = if (helpGuidesEnabled) ({
                                activeTutorialTour = PosTutorialTourId.PERMISSIONS_VOICE_AI_JOURNEY
                            }) else null,
                            promoValidityDateLabel = run {
                                val activeLocale = context.resources.configuration.locales[0] ?: Locale.getDefault()
                                val baseExp = AppExpiryPolicy.currentBaseExpiryEpochDay(context)
                                val effExp = maxOf(baseExp, promoState.approvedExpiryEpochDay ?: -1L)
                                if (effExp > 0L) formatPromoDate(effExp, activeLocale) else null
                            },
                            promoValidityIsActive = run {
                                val todayDay = LocalDate.now().toEpochDay()
                                val baseExp = AppExpiryPolicy.currentBaseExpiryEpochDay(context)
                                val effExp = maxOf(baseExp, promoState.approvedExpiryEpochDay ?: -1L)
                                effExp <= 0L || effExp >= todayDay
                            },
                            promoStatusLabel = run {
                                val todayDay = LocalDate.now().toEpochDay()
                                val baseExp = AppExpiryPolicy.currentBaseExpiryEpochDay(context)
                                val effExp = maxOf(baseExp, promoState.approvedExpiryEpochDay ?: -1L)
                                val isLocked = promoState.isRenewalLocked(effExp, todayDay, warningWindowDays)
                                when {
                                    promoState.isManualBlock -> stringResource(DesignR.string.promo_settings_status_blocked_manual)
                                    promoState.isBlocked -> stringResource(DesignR.string.promo_settings_status_blocked)
                                    promoState.status == PromoSubmissionStatus.PENDING -> stringResource(DesignR.string.promo_settings_status_pending)
                                    isLocked -> {
                                        val nextOpenDay = (effExp - warningWindowDays.coerceAtLeast(0L)).coerceAtLeast(todayDay)
                                        val activeLocale = context.resources.configuration.locales[0] ?: Locale.getDefault()
                                        stringResource(
                                            DesignR.string.promo_settings_next_window,
                                            formatPromoDate(nextOpenDay, activeLocale),
                                        )
                                    }
                                    promoState.status == PromoSubmissionStatus.REJECTED -> stringResource(DesignR.string.promo_settings_status_rejected, promoState.rejectionCount)
                                    else -> null
                                }
                            },
                            promoStatusTone = run {
                                val todayDay = LocalDate.now().toEpochDay()
                                val baseExp = AppExpiryPolicy.currentBaseExpiryEpochDay(context)
                                val effExp = maxOf(baseExp, promoState.approvedExpiryEpochDay ?: -1L)
                                val daysLeft = if (effExp > 0L) effExp - todayDay else Long.MAX_VALUE
                                val isExpired = effExp > 0L && daysLeft < 0L
                                val isLocked = promoState.isRenewalLocked(effExp, todayDay, warningWindowDays)
                                when {
                                    promoState.isBlocked && isExpired -> "error"
                                    promoState.isBlocked -> "warning"
                                    promoState.status == PromoSubmissionStatus.PENDING || promoState.status == PromoSubmissionStatus.REJECTED -> "warning"
                                    isLocked -> "muted"
                                    else -> null
                                }
                            },
                            promoCardTone = run {
                                val todayDay = LocalDate.now().toEpochDay()
                                val baseExp = AppExpiryPolicy.currentBaseExpiryEpochDay(context)
                                val effExp = maxOf(baseExp, promoState.approvedExpiryEpochDay ?: -1L)
                                val daysLeft = if (effExp > 0L) effExp - todayDay else Long.MAX_VALUE
                                val isExpired = effExp > 0L && daysLeft < 0L
                                val isLocked = promoState.isRenewalLocked(effExp, todayDay, warningWindowDays)
                                when {
                                    isExpired -> "error"
                                    promoState.isBlocked || promoState.status == PromoSubmissionStatus.REJECTED || daysLeft <= warningWindowDays -> "warning"
                                    isLocked -> "success"
                                    else -> "primary"
                                }
                            },
                            promoActionLabel = run {
                                val todayDay = LocalDate.now().toEpochDay()
                                val baseExp = AppExpiryPolicy.currentBaseExpiryEpochDay(context)
                                val effExp = maxOf(baseExp, promoState.approvedExpiryEpochDay ?: -1L)
                                val isLocked = promoState.isRenewalLocked(effExp, todayDay, warningWindowDays)
                                when {
                                    promoState.isBlocked -> stringResource(DesignR.string.promo_settings_action_support)
                                    promoState.status == PromoSubmissionStatus.PENDING -> stringResource(DesignR.string.promo_settings_action_view)
                                    promoState.status == PromoSubmissionStatus.REJECTED -> stringResource(DesignR.string.promo_settings_action_retry)
                                    isLocked -> stringResource(DesignR.string.promo_valid_active)
                                    else -> stringResource(DesignR.string.promo_settings_open)
                                }
                            },
                            promoActionType = run {
                                val todayDay = LocalDate.now().toEpochDay()
                                val baseExp = AppExpiryPolicy.currentBaseExpiryEpochDay(context)
                                val effExp = maxOf(baseExp, promoState.approvedExpiryEpochDay ?: -1L)
                                val isLocked = promoState.isRenewalLocked(effExp, todayDay, warningWindowDays)
                                when {
                                    promoState.isBlocked -> "support"
                                    promoState.status == PromoSubmissionStatus.PENDING -> "status"
                                    promoState.status == PromoSubmissionStatus.REJECTED -> "retry"
                                    isLocked -> "active"
                                    else -> "add"
                                }
                            },
                            isPromoRefreshing = isPromoRefreshing,
                            onRefreshPromoStatus = onRefreshPromoStatus,
                            onOpenPromoExtension = onOpenPromoExtension,
                            modifier = Modifier.fillMaxSize(),
                        )
                        AppRoute.SHOP_PROFILE -> Unit
                    }
                }
            }
        }

        if (shopState.showCatalogSheet && !isShopScreen) {
            CatalogUpdateSheet(
                state = shopState,
                isReadOnly = isReadOnly,
                onSaveItem = {
                    if (isReadOnly) {
                        notifyReadOnlyBlocked(context.getString(DesignR.string.read_only_action_save_catalog))
                    } else {
                        shopVm.onIntent(ShopIntent.UpsertCatalogItem(it))
                    }
                },
                onDismiss = { shopVm.onIntent(ShopIntent.OpenCatalogSheet(false)) },
            )
        }

        // In-window Voice Assistant Sheet (renders below DraggableVoiceFab so the SAME FAB stays outside & morphs Speak <-> Pause!)
        if (showVoiceSheet) {
            GlobalVoiceSheet(
                activeRoute = currentRoute,
                catalog = billingState.catalog,
                hasMicPermission = PosPermissionManager.isGranted(context, PosPermission.MICROPHONE),
                externalToggleSignal = voiceFabToggleSignal,
                onListeningChange = { isVoiceListening = it },
                onRequestMicPermission = {
                    showVoiceSheet = false
                    isVoiceListening = false
                    requestPermissionFlow(PosPermission.MICROPHONE) { showVoiceSheet = true }
                },
                onPreviewBillingItems = { raw -> billingVm.previewVoiceItems(raw) },
                onCheckVoiceCapability = { billingVm.checkVoiceParserCapability() },
                onDownloadVoiceAiModel = { billingVm.downloadVoiceAiModel() },
                onParseBillingItemsSmart = { raw, engine -> billingVm.parseVoiceItemsSmart(raw, engine) },
                onConfirmBillingItems = { items -> billingVm.onIntent(BillingIntent.AddConfirmedVoiceItems(items)) },
                onRunCommand = { cmd ->
                    when (currentRoute) {
                        AppRoute.BILLING -> billingVm.onIntent(BillingIntent.ExecuteVoiceCommand(cmd, currentRoute))
                        AppRoute.BILL_BOOK -> {
                            val lower = cmd.lowercase()
                            when {
                                lower.contains("credit") || lower.contains("उधार") -> billBookVm.onIntent(BillBookIntent.SetFilter(BillFilter.CREDIT))
                                lower.contains("cash") || lower.contains("नकद") -> billBookVm.onIntent(BillBookIntent.SetFilter(BillFilter.CASH))
                                lower.contains("upi") || lower.contains("यूपीआई") -> billBookVm.onIntent(BillBookIntent.SetFilter(BillFilter.UPI))
                                else -> billBookVm.onIntent(BillBookIntent.SetFilter(BillFilter.ALL))
                            }
                        }
                        AppRoute.CUSTOMERS -> {
                            val lower = cmd.lowercase()
                            when {
                                lower.contains("overdue") || lower.contains("ओवरड्यू") -> customersVm.onIntent(CustomersIntent.SetFilter(CustomerFilter.OVERDUE))
                                lower.contains("udhaar") || lower.contains("credit") || lower.contains("उधार") -> customersVm.onIntent(CustomersIntent.SetFilter(CustomerFilter.DUE))
                                else -> customersVm.onIntent(CustomersIntent.SetFilter(CustomerFilter.ALL))
                            }
                        }
                        AppRoute.SETTINGS -> Unit
                        AppRoute.SHOP_PROFILE -> {
                            val lower = cmd.lowercase()
                            if (lower.contains("catalog")) shopVm.onIntent(ShopIntent.OpenCatalogSheet(true))
                            else if (lower.contains("profit")) shopVm.onIntent(ShopIntent.OpenPurchasePriceSheet(true))
                        }
                    }
                },
                onDismiss = {
                    showVoiceSheet = false
                    isVoiceListening = false
                },
            )
            if (currentRoute == AppRoute.BILLING && !isShopScreen) {
                DraggableVoiceFab(
                    checkoutDockVisible = false,
                    isListening = !isReadOnly && isVoiceListening,
                    constrainToContainer = false,
                    modifier = Modifier
                        .zIndex(80f)
                        .alpha(if (isReadOnly) 0.45f else 1f),
                    onClick = {
                        if (isReadOnly) {
                            notifyBillingReadOnlyBlocked()
                        } else {
                            voiceFabToggleSignal += 1
                        }
                    },
                )
            }
        }



        // Interactive Step-by-Step Spotlight Coach-Mark Overlay (renders above Scaffold & DraggableVoiceFab)
        activeTutorialTour?.let { tourId ->
            val allTourSteps = buildBillingTutorialSteps(tourId)
            val baseSteps = if (activeTutorialAutoMode) {
                PosTutorialPrefs.filterAutoSteps(context, tourId, allTourSteps, registry = spotlightRegistry)
            } else {
                allTourSteps
            }
            if (baseSteps.isEmpty()) {
                activeTutorialTour = null
                activeTutorialAutoMode = false
                return@let
            }
            val readOnlyActionRes = tourId.readOnlyActionRes
            val steps = if (isReadOnly && readOnlyActionRes != null) {
                val actionLabel = stringResource(readOnlyActionRes)
                val readOnlyDesc = stringResource(DesignR.string.tutorial_read_only_desc, actionLabel)
                listOf(
                    SpotlightStep(
                        id = "read_only_update_first",
                        targetKey = PosSpotlightIds.READ_ONLY_BANNER,
                        badge = tutorialReadOnlyBadge,
                        title = tutorialReadOnlyTitle,
                        description = readOnlyDesc,
                        icon = PosIcons.ShieldCheck,
                        iconTint = MaterialTheme.extendedColors.warningDark,
                        cornerRadiusDp = 12.dp,
                        paddingDp = 2.dp,
                    ),
                ) + baseSteps
            } else {
                baseSteps
            }
            PosSpotlightOverlay(
                steps = steps,
                registry = spotlightRegistry,
                onActiveStepsShown = { shownSteps ->
                    PosTutorialPrefs.markStepsSeen(context, shownSteps)
                },
                onNoTargets = {
                    activeTutorialTour = null
                    activeTutorialAutoMode = false
                },
                onComplete = {
                    PosTutorialPrefs.markTourCompleted(context, tourId)
                    completedTours = completedTours + tourId
                    activeTutorialTour = null
                    activeTutorialAutoMode = false
                    showPosToast(context, context.getString(DesignR.string.tutorial_completed_toast))
                },
                onDismiss = {
                    when (tourId) {
                        PosTutorialTourId.SHOP_BASIC_JOURNEY -> PosTutorialPrefs.markShopAutoTourSeen(context)
                        PosTutorialTourId.SETTINGS_BASIC_JOURNEY -> PosTutorialPrefs.markSettingsAutoTourSeen(context)
                        else -> Unit
                    }
                    activeTutorialTour = null
                    activeTutorialAutoMode = false
                },
            )
        }

        // Always-in-front bottom notification host (above FABs & bars; handed off to PosModalBottomSheet when a sheet is open)
        if (activeSheetDepth.intValue == 0) {
            PosSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(bottom = if (!isShopScreen) 66.dp else 12.dp)
                    .zIndex(10_000f),
            )
        }
    }

    // Interactive Tutorial Menu Bottom Sheet
    if (showTutorialMenu) {
        PosTutorialMenuSheet(
            completedTours = completedTours,
            onStartTour = { tourId ->
                showTutorialMenu = false
                showHisaabSheet = false
                showVoiceSheet = false
                when (tourId) {
                    PosTutorialTourId.BILLBOOK_BASIC_JOURNEY,
                    PosTutorialTourId.BILLBOOK_SHEETS_GUIDE,
                    PosTutorialTourId.RECEIPT_RETURN_JOURNEY -> {
                        selectedTab = PosTab.BILL_BOOK
                        currentRoute = AppRoute.BILL_BOOK
                    }
                    PosTutorialTourId.CUSTOMERS_BASIC_JOURNEY,
                    PosTutorialTourId.CUSTOMER_SHEETS_GUIDE,
                    PosTutorialTourId.OVERDUE_RECOVERY_JOURNEY -> {
                        selectedTab = PosTab.CUSTOMERS
                        currentRoute = AppRoute.CUSTOMERS
                    }
                    PosTutorialTourId.SHOP_BASIC_JOURNEY,
                    PosTutorialTourId.SHOP_SHEETS_GUIDE,
                    PosTutorialTourId.SHOP_REGISTRATION_JOURNEY -> {
                        currentRoute = AppRoute.SHOP_PROFILE
                    }
                    PosTutorialTourId.SETTINGS_BASIC_JOURNEY,
                    PosTutorialTourId.PERMISSIONS_VOICE_AI_JOURNEY -> {
                        selectedTab = PosTab.SETTINGS
                        currentRoute = AppRoute.SETTINGS
                    }
                    PosTutorialTourId.HISAAB_BASIC_JOURNEY -> {
                        if (currentRoute == AppRoute.SHOP_PROFILE) {
                            selectedTab = PosTab.BILL
                            currentRoute = AppRoute.BILLING
                        }
                    }
                    else -> {
                        selectedTab = PosTab.BILL
                        currentRoute = AppRoute.BILLING
                    }
                }
                activeTutorialTour = tourId
            },
            onDismiss = { showTutorialMenu = false },
        )
    }

    // Hisaab Ledger Sheet
    if (showHisaabSheet) {
        HisaabSheet(
            state = hisaabState,
            onSaveUncatalogued = {
                showHisaabSheet = false
                shopVm.onIntent(ShopIntent.OpenCatalogSheet(true))
            },
            onRemindOverdue = {
                showHisaabSheet = false
                billBookVm.onIntent(BillBookIntent.SetFilter(BillFilter.CREDIT))
                selectedTab = PosTab.BILL_BOOK
                currentRoute = AppRoute.BILL_BOOK
            },
            onDismiss = { showHisaabSheet = false },
            isReadOnly = isReadOnly,
            onReadOnlyBlocked = notifyReadOnlyBlocked,
        )
    }



    // Shop Photo Source Sheet: Camera (TakePicture + FileProvider) OR Gallery (PickVisualMedia)
    if (showPhotoSourceSheet) {
        PosModalBottomSheet(onDismissRequest = { showPhotoSourceSheet = false }) {
            PosSheetScaffold(
                title = stringResource(DesignR.string.photo_source_title),
                leading = { PosSheetHeaderIcon(icon = PosIcons.Camera) },
                trailing = { PosSheetQuietCloseButton(onClick = { showPhotoSourceSheet = false }) },
                scrollable = false,
                showDividers = false,
                contentSpacing = 10.dp,
            ) {
                Surface(
                    onClick = {
                        showPhotoSourceSheet = false
                        requestPermissionFlow(PosPermission.CAMERA) {
                            val dir = File(context.filesDir, "attachments/shop").apply { mkdirs() }
                            val photoFile = File(dir, "capture_${System.currentTimeMillis()}.jpg")
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                photoFile,
                            )
                            pendingCameraUri = uri
                            runCatching { takePictureLauncher.launch(uri) }
                        }
                    },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(stringResource(DesignR.string.photo_source_camera), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Surface(
                    onClick = {
                        showPhotoSourceSheet = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                        Text(stringResource(DesignR.string.photo_source_gallery), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    // 2-Step Permission Pre-Request Rationale Dialog
    pendingPermission?.let { permission ->
        PermissionPreRequestDialog(
            permission = permission,
            onContinue = {
                val manifestPerm = permission.manifestPermission
                if (manifestPerm != null) {
                    permissionLauncher.launch(manifestPerm)
                } else {
                    pendingPermissionCallback?.invoke()
                    pendingPermission = null
                    pendingPermissionCallback = null
                }
            },
            onNotNow = {
                pendingPermission = null
                pendingPermissionCallback = null
                scope.launch {
                    val res = snackbarHostState.showSnackbar(
                        message = permSkippedMsg,
                        actionLabel = settingsLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        PosPermissionManager.openAppSettings(context)
                    }
                }
            },
        )
    }
    }
}