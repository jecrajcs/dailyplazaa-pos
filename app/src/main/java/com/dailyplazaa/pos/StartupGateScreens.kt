package com.dailyplazaa.pos

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.InterFontFamily
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

fun openPlayStoreForUpdate(context: Context) {
    val pkg = context.packageName
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
        .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    val webIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$pkg"),
    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    runCatching { context.startActivity(marketIntent) }
        .onFailure { runCatching { context.startActivity(webIntent) } }
}

@Composable
fun StartupGateBlockScreen(
    title: String,
    message: String,
    primaryLabel: String,
    isWarning: Boolean = false,
    highlightText: String? = null,
    secondaryLabel: String? = null,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: (() -> Unit)? = null,
) {
    val ext = MaterialTheme.extendedColors
    val badgeBg = if (isWarning) ext.warningContainer else MaterialTheme.colorScheme.errorContainer
    val badgeTint = if (isWarning) ext.warningDark else MaterialTheme.colorScheme.error
    val onSurface = MaterialTheme.colorScheme.onSurface
    val formattedMessage = buildAnnotatedString {
        append(message)
        if (!highlightText.isNullOrBlank()) {
            val start = message.indexOf(highlightText)
            if (start >= 0) {
                addStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight.ExtraBold,
                        color = onSurface,
                    ),
                    start = start,
                    end = start + highlightText.length,
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Centered main content (unaffected by the floating top-right Skip button)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = CircleShape,
                color = badgeBg,
                modifier = Modifier.size(92.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isWarning) PosIcons.Clock else PosIcons.ShieldCheck,
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(44.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = formattedMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onPrimaryClick,
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Icon(
                        imageVector = PosIcons.ArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Floating top-right Skip button (takes zero space from centered content)
        if (secondaryLabel != null && onSecondaryClick != null) {
            TextButton(
                onClick = onSecondaryClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = secondaryLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = PosIcons.ArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun StartupGateHost(
    state: StartupGateState,
    onContinueAnyway: () -> Unit,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    when (state) {
        is StartupGateState.ForceUpdate -> StartupGateBlockScreen(
            title = stringResource(DesignR.string.gate_force_update_title),
            message = if (state.isForceLocked) {
                stringResource(DesignR.string.gate_force_lock_desc, state.currentVersionCode)
            } else {
                stringResource(
                    DesignR.string.gate_force_update_desc,
                    state.currentVersionCode,
                    state.minVersionCode,
                )
            },
            primaryLabel = stringResource(DesignR.string.gate_update_now_cta),
            isWarning = false,
            onPrimaryClick = { openPlayStoreForUpdate(context) },
        )
        is StartupGateState.Expired -> {
            val expiredLabel = if (state.isYesterday) {
                stringResource(DesignR.string.gate_expired_yesterday_word)
            } else {
                state.expiryDateFormatted
            }
            StartupGateBlockScreen(
                title = stringResource(DesignR.string.gate_expired_title),
                message = stringResource(
                    if (state.isYesterday) DesignR.string.gate_expired_yesterday_desc else DesignR.string.gate_expired_desc,
                    expiredLabel,
                ),
                primaryLabel = stringResource(DesignR.string.gate_update_now_cta),
                isWarning = false,
                highlightText = expiredLabel,
                onPrimaryClick = { openPlayStoreForUpdate(context) },
            )
        }
        is StartupGateState.ExpiringSoon -> StartupGateBlockScreen(
            title = if (state.daysRemaining == 0L) {
                stringResource(DesignR.string.gate_expiring_today_title)
            } else {
                stringResource(DesignR.string.gate_expiring_title, state.daysRemaining)
            },
            message = stringResource(DesignR.string.gate_expiring_desc, state.expiryDateFormatted),
            primaryLabel = stringResource(DesignR.string.gate_update_now_cta),
            isWarning = true,
            highlightText = state.expiryDateFormatted,
            secondaryLabel = stringResource(DesignR.string.gate_continue_later_cta),
            onPrimaryClick = { openPlayStoreForUpdate(context) },
            onSecondaryClick = onContinueAnyway,
        )
        StartupGateState.Checking -> StartupCheckingLoaderScreen()
        StartupGateState.Allowed -> content()
    }
}


/**
 * Seamless white checking screen shown for up to 2s while Remote Config & Play update checks run.
 * Matches the exact native splash logo so there is zero harsh flash, with a clean animated progress bar.
 */
@Composable
fun StartupCheckingLoaderScreen() {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1200,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_splash_dp_logo),
            contentDescription = stringResource(DesignR.string.app_name),
            modifier = Modifier.size(116.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(DesignR.string.app_name),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(DesignR.string.startup_splash_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .width(180.dp)
                .height(5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.value)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}
