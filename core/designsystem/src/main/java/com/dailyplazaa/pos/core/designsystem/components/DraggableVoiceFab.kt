package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailyplazaa.pos.core.designsystem.R
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Root app-level topmost overlay Voice AI FAB.
 * Stays floating OUTSIDE bottom sheets at the exact same dragged/default position and
 * smoothly morphs between Speak (Mic) and Pause (Red) while Voice Assistant is listening.
 */
@Composable
fun DraggableVoiceFab(
    checkoutDockVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isListening: Boolean = false,
    constrainToContainer: Boolean = false,
) {
    val ext = MaterialTheme.extendedColors
    val density = LocalDensity.current
    val fabSize = 56.dp
    val fabSizePx = with(density) { fabSize.toPx() }
    val dragThresholdPx = with(density) { 6.dp.toPx() }
    val safePadding = WindowInsets.safeDrawing.asPaddingValues()

    val defaultBottomOffsetDp by animateDpAsState(
        targetValue = if (constrainToContainer) {
            if (checkoutDockVisible) 144.dp else 14.dp
        } else {
            if (checkoutDockVisible) 204.dp else 68.dp
        },
        label = "voiceFabBottomOffset",
    )

    val startColor by animateColorAsState(
        targetValue = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        animationSpec = tween(220),
        label = "voiceFabStartColor",
    )
    val midColor by animateColorAsState(
        targetValue = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
        animationSpec = tween(220),
        label = "voiceFabMidColor",
    )
    val endColor by animateColorAsState(
        targetValue = if (isListening) ext.errorDark else ext.info,
        animationSpec = tween(220),
        label = "voiceFabEndColor",
    )

    var hasUserDragged by remember { mutableStateOf(false) }
    var userOffsetX by remember { mutableFloatStateOf(0f) }
    var userOffsetY by remember { mutableFloatStateOf(0f) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .zIndex(100f),
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val edgePadPx = with(density) { 8.dp.toPx() }
        val minXPx = if (constrainToContainer) edgePadPx else with(density) { safePadding.calculateLeftPadding(LayoutDirection.Ltr).toPx() }
        val maxXPx = if (constrainToContainer) {
            (maxWidthPx - fabSizePx - edgePadPx).coerceAtLeast(minXPx)
        } else {
            (maxWidthPx - fabSizePx - with(density) { safePadding.calculateRightPadding(LayoutDirection.Ltr).toPx() }).coerceAtLeast(minXPx)
        }
        val minYPx = if (constrainToContainer) edgePadPx else with(density) { safePadding.calculateTopPadding().toPx() }
        val maxYPx = if (constrainToContainer) {
            (maxHeightPx - fabSizePx - edgePadPx).coerceAtLeast(minYPx)
        } else {
            (maxHeightPx - fabSizePx - with(density) { safePadding.calculateBottomPadding().toPx() }).coerceAtLeast(minYPx)
        }

        val defaultX = (maxXPx - with(density) { if (constrainToContainer) 6.dp.toPx() else 14.dp.toPx() }).coerceIn(minXPx, maxXPx)
        val bottomInsetPx = if (constrainToContainer) 0f else with(density) { safePadding.calculateBottomPadding().toPx() }
        val defaultY = (maxHeightPx - fabSizePx - with(density) { defaultBottomOffsetDp.toPx() } - bottomInsetPx)
            .coerceIn(minYPx, maxYPx)

        val resolvedX = if (hasUserDragged) userOffsetX.coerceIn(minXPx, maxXPx) else defaultX
        val resolvedY = if (hasUserDragged) userOffsetY.coerceIn(minYPx, maxYPx) else defaultY

        Box(
            modifier = Modifier
                .offset { IntOffset(resolvedX.roundToInt(), resolvedY.roundToInt()) }
                .size(fabSize)
                .shadow(elevation = 10.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(startColor, midColor, endColor)))
                .border(2.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                .pointerInput(minXPx, maxXPx, minYPx, maxYPx, defaultX, defaultY) {
                    detectDragGestures(
                        onDragStart = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                            if (!hasUserDragged) {
                                userOffsetX = defaultX
                                userOffsetY = defaultY
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragAccumX += dragAmount.x
                            dragAccumY += dragAmount.y
                            if (!hasUserDragged && hypot(dragAccumX, dragAccumY) > dragThresholdPx) {
                                hasUserDragged = true
                            }
                            if (hasUserDragged) {
                                userOffsetX = (userOffsetX + dragAmount.x).coerceIn(minXPx, maxXPx)
                                userOffsetY = (userOffsetY + dragAmount.y).coerceIn(minYPx, maxYPx)
                            }
                        },
                    )
                }
                .spotlightTarget(PosSpotlightIds.BILLING_VOICE_FAB)
                .clickable(onClick = onClick)
                .testTag(PosTestTags.GLOBAL_VOICE_FAB),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = isListening,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.8f, animationSpec = tween(180)))
                        .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.8f, animationSpec = tween(140)))
                },
                label = "voiceFabContentMorph",
            ) { listeningNow ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (listeningNow) Icons.Rounded.Pause else PosIcons.Mic,
                        contentDescription = stringResource(
                            if (listeningNow) R.string.voice_pause_short else R.string.speak,
                        ),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(
                            if (listeningNow) R.string.voice_pause_short else R.string.speak,
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
