package com.dailyplazaa.pos.core.designsystem.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

/**
 * App-wide SnackbarHostState provided at root so both the main window overlay
 * and every PosModalBottomSheet Dialog window render short-lived notifications
 * strictly on top (z-index) of bottom sheets, scrims, and FABs.
 */
val LocalPosSnackbarHostState = compositionLocalOf<SnackbarHostState?> { null }
val LocalActiveSheetDepth = compositionLocalOf<MutableIntState?> { null }

@Composable
fun PosSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 12.dp, vertical = 12.dp),
    ) { data: SnackbarData ->
        PosSnackbarCard(data)
    }
}

@Composable
private fun PosSnackbarCard(data: SnackbarData) {
    val ext = MaterialTheme.extendedColors
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.colorScheme.inverseSurface,
        border = BorderStroke(1.dp, ext.inverseBorder.copy(alpha = 0.8f)),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = data.visuals.message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            data.visuals.actionLabel?.let { label ->
                Surface(
                    shape = CircleShape,
                    color = ext.primaryActionLight.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ext.primaryActionLight.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(CircleShape)
                        .clickable { data.performAction() },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = ext.primaryActionLight,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
            IconButton(
                onClick = { data.dismiss() },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = PosIcons.X,
                    contentDescription = stringResource(DesignR.string.close),
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

private var activeToastRef: java.lang.ref.WeakReference<Toast>? = null

fun showPosToast(context: Context, message: String) {
    activeToastRef?.get()?.cancel()
    val toast = Toast.makeText(context.applicationContext, message, Toast.LENGTH_SHORT)
    activeToastRef = java.lang.ref.WeakReference(toast)
    toast.show()
}
