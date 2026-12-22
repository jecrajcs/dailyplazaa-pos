package com.dailyplazaa.pos.core.platform.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.components.PosDialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

/**
 * Strictly 4 real Android runtime permissions in Daily Plazaa POS.
 * Zero CALL_PHONE, zero SEND_SMS, zero READ_MEDIA_IMAGES, zero READ_CONTACTS.
 */
enum class PosPermission(
    val manifestPermission: String?,
    @param:StringRes val titleRes: Int,
    @param:StringRes val reasonRes: Int,
    @param:StringRes val bullet1Res: Int,
    @param:StringRes val bullet2Res: Int,
    val icon: ImageVector,
) {
    CAMERA(
        manifestPermission = Manifest.permission.CAMERA,
        titleRes = DesignR.string.perm_camera_title,
        reasonRes = DesignR.string.perm_camera_reason,
        bullet1Res = DesignR.string.perm_camera_bullet_1,
        bullet2Res = DesignR.string.perm_camera_bullet_2,
        icon = Icons.Outlined.CameraAlt,
    ),
    MICROPHONE(
        manifestPermission = Manifest.permission.RECORD_AUDIO,
        titleRes = DesignR.string.perm_mic_title,
        reasonRes = DesignR.string.perm_mic_reason,
        bullet1Res = DesignR.string.perm_mic_bullet_1,
        bullet2Res = DesignR.string.perm_mic_bullet_2,
        icon = Icons.Outlined.Mic,
    ),
    LOCATION(
        manifestPermission = Manifest.permission.ACCESS_COARSE_LOCATION,
        titleRes = DesignR.string.perm_location_title,
        reasonRes = DesignR.string.perm_location_reason,
        bullet1Res = DesignR.string.perm_location_bullet_1,
        bullet2Res = DesignR.string.perm_location_bullet_2,
        icon = Icons.Outlined.LocationOn,
    ),
    NOTIFICATIONS(
        manifestPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null
        },
        titleRes = DesignR.string.perm_notif_title,
        reasonRes = DesignR.string.perm_notif_reason,
        bullet1Res = DesignR.string.perm_notif_bullet_1,
        bullet2Res = DesignR.string.perm_notif_bullet_2,
        icon = Icons.Outlined.NotificationsActive,
    ),
}

/**
 * Ported from DailyPlazaa MVP `DpPermissionManager`, trimmed to our 4 real runtime permissions.
 */
object PosPermissionManager {
    private const val PREFS = "dailyplazaa_pos_permissions"

    fun isGranted(context: Context, permission: PosPermission): Boolean {
        val perm = permission.manifestPermission ?: return true
        return ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
    }

    fun recordResult(context: Context, permission: PosPermission, granted: Boolean) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getInt("denied_${permission.name}", 0)
        prefs.edit()
            .putInt("denied_${permission.name}", if (granted) 0 else current + 1)
            .apply()
    }

    fun resetAllTracking(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { context.startActivity(intent) }
    }
}

/**
 * Clean centered-icon Pre-Request Rationale Dialog matching exact Section 7.1 spec.
 */
@Composable
fun PermissionPreRequestDialog(
    permission: PosPermission,
    onContinue: () -> Unit,
    onNotNow: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val (tint, bg) = when (permission) {
        PosPermission.CAMERA -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
        PosPermission.MICROPHONE -> MaterialTheme.colorScheme.secondary to ext.secondaryContainer
        PosPermission.LOCATION -> ext.warning to ext.warningContainer
        PosPermission.NOTIFICATIONS -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.errorContainer
    }

    PosDialog(
        onDismissRequest = onNotNow,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = RoundedCornerShape(DailyPlazaRadii.sheetTop),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 330.dp)
                .testTag(PosTestTags.PERMISSION_DIALOG),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(DailyPlazaRadii.xxl))
                            .background(bg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = permission.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Text(
                        text = stringResource(permission.titleRes),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }

                Column(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BulletRow(stringResource(permission.bullet1Res))
                    BulletRow(stringResource(permission.bullet2Res))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onNotNow,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ext.errorBorderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            contentColor = ext.errorDark,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag(PosTestTags.PERMISSION_NOT_NOW),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(DesignR.string.not_now),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(start = 4.dp),
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = onContinue,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag(PosTestTags.PERMISSION_CONTINUE),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.continue_action),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(end = 4.dp),
                            maxLines = 1,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BulletRow(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Normal,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
