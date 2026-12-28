package com.dailyplazaa.pos

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosDialog
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosOutlinedTextField
import com.dailyplazaa.pos.core.designsystem.components.PosSheetCloseButton
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.promo.PromoExtensionState
import com.dailyplazaa.pos.core.domain.promo.PromoSubmissionStatus
import com.dailyplazaa.pos.core.domain.promo.PromoSubmitResult
import com.dailyplazaa.pos.core.domain.promo.PromoUrlNormalizer
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromoExtensionSheet(
    promoState: PromoExtensionState,
    currentExpiryEpochDay: Long,
    renewalWindowDays: Long = 7L,
    onSubmitUrl: suspend (String) -> PromoSubmitResult,
    onRefreshStatus: suspend () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var urlInput by rememberSaveable { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isErrorFeedback by remember { mutableStateOf(false) }

    val statusRefreshedMsg = stringResource(DesignR.string.promo_status_refreshed)
    val submitSuccessActiveMsg = stringResource(DesignR.string.promo_submit_success_active)
    val submitSuccessWaitMsg = stringResource(DesignR.string.promo_submit_success_wait)
    val errDuplicateMsg = stringResource(DesignR.string.promo_error_duplicate)
    val errInvalidUrlMsg = stringResource(DesignR.string.promo_error_invalid_url)
    val errUnreachableMsg = stringResource(DesignR.string.promo_error_unreachable)
    val errBlockedMsg = stringResource(DesignR.string.promo_error_blocked)
    val errAlreadyPendingMsg = stringResource(DesignR.string.promo_error_already_pending)

    // Silently sync latest server status when opening the sheet (if an active submission exists)
    LaunchedEffect(Unit) {
        if (promoState.status != PromoSubmissionStatus.NONE || promoState.isBlocked) {
            runCatching { onRefreshStatus() }
        }
    }

    // Clear stale refresh feedback whenever server status changes (e.g. Pending -> Approved/Rejected)
    LaunchedEffect(promoState.status, promoState.approvedExpiryEpochDay, promoState.isBlocked) {
        feedbackMessage = null
    }

    val activeLocale = context.resources.configuration.locales[0] ?: Locale.getDefault()
    val todayEpochDay = remember { LocalDate.now().toEpochDay() }
    val effectiveExpiry = maxOf(currentExpiryEpochDay, promoState.approvedExpiryEpochDay ?: -1L)
    val isValidityActive = effectiveExpiry <= 0L || effectiveExpiry >= todayEpochDay
    val expiryShortDate = if (effectiveExpiry > 0L) {
        formatPromoDate(effectiveExpiry, activeLocale)
    } else {
        null
    }
    val isRenewalLocked = promoState.isRenewalLocked(
        effectiveExpiryEpochDay = effectiveExpiry,
        todayEpochDay = todayEpochDay,
        renewalWindowDays = renewalWindowDays,
    )
    val nextRenewalEpochDay = (effectiveExpiry - renewalWindowDays.coerceAtLeast(0L)).coerceAtLeast(todayEpochDay)
    val nextRenewalShortDate = formatPromoDate(nextRenewalEpochDay, activeLocale)
    val canSubmit = !promoState.isBlocked &&
        promoState.status != PromoSubmissionStatus.PENDING &&
        !isRenewalLocked
    var useDifferentLink by rememberSaveable(promoState.postUrl, promoState.rejectionReason) {
        mutableStateOf(false)
    }
    val showSamePostRetry = canSubmit &&
        promoState.status == PromoSubmissionStatus.REJECTED &&
        promoState.postUrl.isNotBlank() &&
        isSamePostFixableReason(promoState.rejectionReason) &&
        !useDifferentLink
    val isUrlFormatValid = remember(urlInput) { PromoUrlNormalizer.isValidSocialVideoUrl(urlInput) }

    val triggerRefresh: () -> Unit = {
        if (!isRefreshing) {
            scope.launch {
                val prevStatus = promoState.status
                val prevApproved = promoState.approvedExpiryEpochDay
                val prevBlocked = promoState.isBlocked
                isRefreshing = true
                feedbackMessage = null
                onRefreshStatus()
                isRefreshing = false
                if (promoState.status == prevStatus &&
                    promoState.approvedExpiryEpochDay == prevApproved &&
                    promoState.isBlocked == prevBlocked
                ) {
                    Toast.makeText(context, statusRefreshedMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val openSupportEmail: () -> Unit = {
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:developer.rajtomar@gmail.com?subject=${Uri.encode("Daily Plazaa POS Validity Support")}")
            }
            context.startActivity(intent)
        }
    }

    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Clean 2-Line Header: Gift Icon + App Validity + "Valid till 25 Jan" + [Active/Expired] Pill + Close (X)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, ext.primaryBorder),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.CardGiftcard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (isRenewalLocked || promoState.isBlocked) DesignR.string.promo_settings_title else DesignR.string.promo_sheet_title,
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (expiryShortDate != null) {
                                Text(
                                    text = stringResource(
                                        if (isValidityActive) DesignR.string.promo_valid_till_short else DesignR.string.promo_free_ended_short,
                                        expiryShortDate,
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.onSurfaceSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            StatusPillBadge(
                                text = stringResource(
                                    if (isValidityActive) {
                                        DesignR.string.promo_valid_active
                                    } else {
                                        DesignR.string.promo_valid_expired
                                    },
                                ),
                                bg = if (isValidityActive) ext.successContainer else MaterialTheme.colorScheme.errorContainer,
                                border = if (isValidityActive) ext.successBorder else ext.errorBorder,
                                fg = if (isValidityActive) ext.successDark else ext.errorDark,
                            )
                        }
                    }
                }
                PosSheetCloseButton(onClick = onDismiss)
            }

            // 2. Single Contextual Status Strip (ONLY when Rejected / Pending / Blocked / Approved — zero box when NONE)
            when {
                promoState.isBlocked -> {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, ext.errorBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StatusPillBadge(
                                text = stringResource(
                                    if (promoState.isManualBlock) {
                                        DesignR.string.promo_pill_blocked_manual
                                    } else {
                                        DesignR.string.promo_pill_blocked
                                    },
                                ),
                                bg = MaterialTheme.colorScheme.surface,
                                border = ext.errorBorderStrong,
                                fg = ext.errorDark,
                            )
                            if (!promoState.isManualBlock && promoState.postUrl.isNotBlank()) {
                                Text(
                                    text = promoState.postUrl.removePrefix("https://").removePrefix("http://"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.errorOnContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (!promoState.rejectionReason.isNullOrBlank()) {
                                Text(
                                    text = localizePromoReason(promoState.rejectionReason, context),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.errorDark,
                                )
                            }
                            Text(
                                text = stringResource(
                                    if (promoState.isManualBlock) {
                                        DesignR.string.promo_blocked_manual_desc
                                    } else {
                                        DesignR.string.promo_blocked_desc
                                    },
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.errorOnContainer,
                            )
                        }
                    }
                }
                promoState.status == PromoSubmissionStatus.PENDING -> {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = ext.warningContainer,
                        border = BorderStroke(1.dp, ext.warningBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPillBadge(
                                    text = stringResource(DesignR.string.promo_status_pending_title),
                                    bg = MaterialTheme.colorScheme.surface,
                                    border = ext.warningBorder,
                                    fg = ext.warningDark,
                                )
                                Text(
                                    text = stringResource(
                                        if (isValidityActive || promoState.graceAllowedForPending) {
                                            DesignR.string.promo_status_pending_grace_sub
                                        } else {
                                            DesignR.string.promo_status_pending_wait_sub
                                        },
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.warningDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (promoState.postUrl.isNotBlank()) {
                                Text(
                                    text = promoState.postUrl.removePrefix("https://").removePrefix("http://"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.onSurfaceSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                promoState.status == PromoSubmissionStatus.REJECTED -> {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = ext.warningContainer,
                        border = BorderStroke(1.dp, ext.warningBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPillBadge(
                                    text = stringResource(DesignR.string.promo_pill_rejected),
                                    bg = MaterialTheme.colorScheme.surface,
                                    border = ext.warningBorder,
                                    fg = ext.warningDark,
                                )
                                Text(
                                    text = stringResource(DesignR.string.promo_attempt_count, promoState.rejectionCount),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.warningDark,
                                )
                            }
                            if (promoState.postUrl.isNotBlank()) {
                                Text(
                                    text = promoState.postUrl.removePrefix("https://").removePrefix("http://"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.onSurfaceSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (!promoState.rejectionReason.isNullOrBlank()) {
                                Text(
                                    text = stringResource(DesignR.string.promo_reason_prefix, localizePromoReason(promoState.rejectionReason, context)),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = ext.errorDark,
                                )
                            }
                        }
                    }
                }
                isRenewalLocked -> {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = ext.successContainer,
                        border = BorderStroke(1.dp, ext.successBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPillBadge(
                                    text = stringResource(DesignR.string.promo_status_approved_title),
                                    bg = MaterialTheme.colorScheme.surface,
                                    border = ext.successBorder,
                                    fg = ext.successDark,
                                )
                                Text(
                                    text = stringResource(DesignR.string.promo_status_approved_sub),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.successDark,
                                )
                            }
                            Text(
                                text = stringResource(DesignR.string.promo_next_window_info, nextRenewalShortDate),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onSurfaceStrong,
                            )
                        }
                    }
                }
            }

            // 3. Full-Width Plain 3-Step Micro-Guide (no card box around it; shown only when user can submit)
            if (canSubmit && !showSamePostRetry) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PromoStepRow(
                        number = "1",
                        lead = stringResource(DesignR.string.promo_step_1_lead),
                        body = stringResource(DesignR.string.promo_step_1),
                    )
                    PromoStepRow(
                        number = "2",
                        lead = stringResource(DesignR.string.promo_step_2_lead),
                        body = stringResource(DesignR.string.promo_step_2),
                    )
                    PromoStepRow(
                        number = "3",
                        lead = stringResource(DesignR.string.promo_step_3_lead),
                        body = stringResource(DesignR.string.promo_step_3),
                    )
                }
            }

            // 4. Input Field (ONLY when user can submit — hidden when Pending or Blocked)
            if (canSubmit && !showSamePostRetry) {
                PosOutlinedTextField(
                    value = urlInput,
                    onValueChange = { raw ->
                        urlInput = raw.replace("\n", "").replace("\r", "")
                        feedbackMessage = null
                    },
                    label = stringResource(DesignR.string.promo_url_field_label),
                    placeholder = "Instagram, Facebook, or YouTube link",
                    singleLine = true,
                    enabled = !isSubmitting,
                    isError = (isErrorFeedback && feedbackMessage != null) || (urlInput.isNotBlank() && !isUrlFormatValid),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done,
                    ),
                    trailingIcon = if (urlInput.isNotEmpty() && !isSubmitting) {
                        {
                            IconButton(onClick = {
                                urlInput = ""
                                feedbackMessage = null
                            }) {
                                Icon(
                                    imageVector = PosIcons.X,
                                    contentDescription = stringResource(DesignR.string.close),
                                    tint = ext.onSurfaceMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (canSubmit && !showSamePostRetry && urlInput.isNotBlank() && !isUrlFormatValid && feedbackMessage == null) {
                Text(
                    text = stringResource(DesignR.string.promo_url_format_hint),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ext.errorDark,
                )
            }

            if (isSubmitting) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LinearProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape),
                    )
                    Text(
                        text = stringResource(DesignR.string.promo_verifying_link),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (feedbackMessage != null) {
                Text(
                    text = feedbackMessage!!,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isErrorFeedback) ext.errorDark else ext.successDark,
                )
            }

            // 5. Single Full-Width Outcome Primary CTA
            when {
                promoState.isBlocked -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = triggerRefresh,
                            enabled = !isRefreshing,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = PosIcons.RotateCcw,
                                    contentDescription = null,
                                    tint = LocalContentColor.current,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(16.dp),
                                )
                                Text(
                                    text = stringResource(DesignR.string.promo_refresh_short_cta),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Button(
                            onClick = openSupportEmail,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = LocalContentColor.current,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(16.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.promo_support_short_cta),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                isRenewalLocked -> {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Icon(
                            imageVector = PosIcons.CircleCheck,
                            contentDescription = null,
                            tint = LocalContentColor.current,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = stringResource(DesignR.string.promo_done_cta),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                showSamePostRetry -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    isSubmitting = true
                                    feedbackMessage = null
                                    val result = onSubmitUrl(promoState.postUrl)
                                    isSubmitting = false
                                    when (result) {
                                        is PromoSubmitResult.Submitted -> {
                                            urlInput = ""
                                            isErrorFeedback = false
                                            feedbackMessage = when {
                                                isValidityActive -> submitSuccessActiveMsg
                                                result.state.graceAllowedForPending -> null
                                                else -> submitSuccessWaitMsg
                                            }
                                        }
                                        PromoSubmitResult.DuplicateUrl -> {
                                            isErrorFeedback = true
                                            feedbackMessage = errDuplicateMsg
                                        }
                                        PromoSubmitResult.InvalidUrl -> {
                                            isErrorFeedback = true
                                            feedbackMessage = errInvalidUrlMsg
                                        }
                                        PromoSubmitResult.UnreachableUrl -> {
                                            isErrorFeedback = true
                                            feedbackMessage = errUnreachableMsg
                                        }
                                        PromoSubmitResult.Blocked -> {
                                            isErrorFeedback = true
                                            feedbackMessage = errBlockedMsg
                                        }
                                        PromoSubmitResult.AlreadyPending -> {
                                            isErrorFeedback = false
                                            feedbackMessage = errAlreadyPendingMsg
                                        }
                                        is PromoSubmitResult.AlreadyExtended -> {
                                            isErrorFeedback = false
                                            feedbackMessage = context.getString(
                                                DesignR.string.promo_error_already_extended,
                                                formatPromoDate(result.nextOpenEpochDay, activeLocale),
                                            )
                                        }
                                        is PromoSubmitResult.Failed -> {
                                            isErrorFeedback = true
                                            feedbackMessage = result.message
                                        }
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = PosIcons.RotateCcw,
                                contentDescription = null,
                                tint = LocalContentColor.current,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(18.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.promo_resubmit_same_cta),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        TextButton(
                            onClick = {
                                useDifferentLink = true
                                urlInput = ""
                                feedbackMessage = null
                            },
                            enabled = !isSubmitting,
                        ) {
                            Text(
                                text = stringResource(DesignR.string.promo_use_different_link_cta),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                canSubmit -> {
                    Button(
                        onClick = {
                            scope.launch {
                                isSubmitting = true
                                feedbackMessage = null
                                val result = onSubmitUrl(urlInput)
                                isSubmitting = false
                                when (result) {
                                    is PromoSubmitResult.Submitted -> {
                                        urlInput = ""
                                        isErrorFeedback = false
                                        feedbackMessage = when {
                                            isValidityActive -> submitSuccessActiveMsg
                                            result.state.graceAllowedForPending -> null
                                            else -> submitSuccessWaitMsg
                                        }
                                    }
                                    PromoSubmitResult.DuplicateUrl -> {
                                        isErrorFeedback = true
                                        feedbackMessage = errDuplicateMsg
                                    }
                                    PromoSubmitResult.InvalidUrl -> {
                                        isErrorFeedback = true
                                        feedbackMessage = errInvalidUrlMsg
                                    }
                                    PromoSubmitResult.UnreachableUrl -> {
                                        isErrorFeedback = true
                                        feedbackMessage = errUnreachableMsg
                                    }
                                    PromoSubmitResult.Blocked -> {
                                        isErrorFeedback = true
                                        feedbackMessage = errBlockedMsg
                                    }
                                    PromoSubmitResult.AlreadyPending -> {
                                        isErrorFeedback = false
                                        feedbackMessage = errAlreadyPendingMsg
                                    }
                                    is PromoSubmitResult.AlreadyExtended -> {
                                        isErrorFeedback = false
                                        feedbackMessage = context.getString(
                                            DesignR.string.promo_error_already_extended,
                                            formatPromoDate(result.nextOpenEpochDay, activeLocale),
                                        )
                                    }
                                    is PromoSubmitResult.Failed -> {
                                        isErrorFeedback = true
                                        feedbackMessage = result.message
                                    }
                                }
                            }
                        },
                        enabled = !isSubmitting && isUrlFormatValid,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(
                                imageVector = PosIcons.CircleCheck,
                                contentDescription = null,
                                tint = LocalContentColor.current,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(18.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.promo_submit_cta),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                else -> {
                    Button(
                        onClick = triggerRefresh,
                        enabled = !isRefreshing,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(
                                imageVector = PosIcons.RotateCcw,
                                contentDescription = null,
                                tint = LocalContentColor.current,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(18.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.promo_check_status),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoStepRow(
    number: String,
    lead: String,
    body: String,
) {
    val ext = MaterialTheme.extendedColors
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, ext.primaryBorder),
            modifier = Modifier
                .padding(top = 1.dp)
                .size(20.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = onSurface)) {
                    append(lead)
                }
                append(" ")
                append(body)
            },
            style = MaterialTheme.typography.bodySmall,
            color = ext.onSurfaceStrong,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatusPillBadge(
    text: String,
    bg: Color,
    border: Color,
    fg: Color,
) {
    Surface(
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun PromoStatusNoticeDialog(
    promoState: PromoExtensionState,
    onDismissNotice: () -> Unit,
    onOpenSubmitSheet: () -> Unit,
) {
    val notice = promoState.unseenNoticeType ?: return
    val ext = MaterialTheme.extendedColors
    val isApproved = notice == "APPROVED"
    val noticeContext = LocalContext.current
    val noticeLocale = noticeContext.resources.configuration.locales[0] ?: Locale.getDefault()
    val approvedDate = promoState.approvedExpiryEpochDay?.let { formatPromoDate(it, noticeLocale) }
        ?: stringResource(DesignR.string.promo_notice_next_month)
    val blockedReason = localizePromoReason(promoState.rejectionReason, noticeContext).ifBlank {
        stringResource(DesignR.string.promo_notice_blocked_default_reason)
    }
    val rejectedReason = localizePromoReason(promoState.rejectionReason, noticeContext).ifBlank {
        stringResource(DesignR.string.promo_notice_rejected_default_reason)
    }

    PosDialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(DailyPlazaRadii.xxl),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val iconBg = when {
                    isApproved -> ext.successContainer
                    promoState.isBlocked -> MaterialTheme.colorScheme.errorContainer
                    else -> ext.warningContainer
                }
                val iconBorder = when {
                    isApproved -> ext.successBorder
                    promoState.isBlocked -> ext.errorBorder
                    else -> ext.warningBorder
                }
                val iconTint = when {
                    isApproved -> ext.successDark
                    promoState.isBlocked -> ext.errorDark
                    else -> ext.warningDark
                }
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = iconBg,
                    border = BorderStroke(1.dp, iconBorder),
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isApproved) Icons.Outlined.CardGiftcard else PosIcons.Ban,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Text(
                    text = when {
                        isApproved -> stringResource(DesignR.string.promo_notice_approved_title)
                        promoState.isManualBlock -> stringResource(DesignR.string.promo_notice_blocked_manual_title)
                        promoState.isBlocked -> stringResource(DesignR.string.promo_notice_blocked_title)
                        else -> stringResource(DesignR.string.promo_notice_rejected_title, promoState.rejectionCount)
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = when {
                        isApproved -> stringResource(DesignR.string.promo_notice_approved_body, approvedDate)
                        promoState.isBlocked -> stringResource(DesignR.string.promo_notice_blocked_body, blockedReason)
                        else -> stringResource(DesignR.string.promo_notice_rejected_body, rejectedReason)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!isApproved && !promoState.isBlocked) {
                        OutlinedButton(
                            onClick = onDismissNotice,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            border = BorderStroke(1.dp, ext.errorBorderStrong),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = ext.errorDark,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = PosIcons.X,
                                contentDescription = null,
                                tint = LocalContentColor.current,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(18.dp),
                            )
                            Text(
                                text = stringResource(DesignR.string.promo_notice_later_cta),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                            )
                        }
                    }
                    Button(
                        onClick = {
                            onDismissNotice()
                            if (!isApproved && !promoState.isBlocked) {
                                onOpenSubmitSheet()
                            }
                        },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Icon(
                            imageVector = PosIcons.CircleCheck,
                            contentDescription = null,
                            tint = LocalContentColor.current,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = stringResource(
                                if (isApproved || promoState.isBlocked) {
                                    DesignR.string.shop_form_missing_dialog_ok
                                } else {
                                    DesignR.string.promo_notice_submit_new_cta
                                },
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

internal fun formatPromoShortDate(
    epochDay: Long,
    todayEpochDay: Long,
    locale: Locale = Locale.getDefault(),
): String {
    val date = LocalDate.ofEpochDay(epochDay)
    val today = LocalDate.ofEpochDay(todayEpochDay)
    val monthToken = if (locale.language.equals("hi", ignoreCase = true)) "MMMM" else "MMM"
    val pattern = if (kotlin.math.abs(epochDay - todayEpochDay) <= 180L || date.year == today.year) {
        "d $monthToken"
    } else {
        "d $monthToken yyyy"
    }
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}

internal fun formatPromoDate(
    epochDay: Long,
    locale: Locale = Locale.getDefault(),
): String {
    val pattern = if (locale.language.equals("hi", ignoreCase = true)) "d MMMM yyyy" else "d MMM yyyy"
    return LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern(pattern, locale))
}

internal fun localizePromoReason(
    rawReason: String?,
    context: android.content.Context,
): String {
    val trimmed = rawReason?.trim().orEmpty()
    if (trimmed.isEmpty()) return ""
    return when {
        trimmed.equals("Your video does not show or talk about Daily Plazaa POS", ignoreCase = true) ->
            context.getString(DesignR.string.promo_reject_reason_not_about_app)
        trimmed.equals("Missing @dailyplazaa or #DailyPlazaa tag in your post", ignoreCase = true) ->
            context.getString(DesignR.string.promo_reject_reason_missing_tag)
        trimmed.startsWith("Video link is private, deleted, or unavailable", ignoreCase = true) ->
            context.getString(DesignR.string.promo_reject_reason_private_or_deleted)
        trimmed.equals("Duplicate or previously submitted video link", ignoreCase = true) ->
            context.getString(DesignR.string.promo_reject_reason_duplicate)
        else -> trimmed
    }
}

internal fun isSamePostFixableReason(rawReason: String?): Boolean {
    val trimmed = rawReason?.trim().orEmpty()
    if (trimmed.isEmpty()) return false
    return trimmed.equals("Missing @dailyplazaa or #DailyPlazaa tag in your post", ignoreCase = true) ||
        trimmed.startsWith("Video link is private, deleted, or unavailable", ignoreCase = true)
}
