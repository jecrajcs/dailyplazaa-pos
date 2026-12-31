package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

/**
 * Edge-to-edge bottom-anchored modal sheet that strictly wraps its content height
 * and stays pinned flush to the bottom edge of the screen with zero transparent gap.
 */
/**
 * Density-preserving Dialog wrapper so Compose's separate DialogWindow ALWAYS inherits
 * DailyPlazaTheme's screen-adaptive LocalDensity and script-adaptive fontScale.
 */
@Composable
fun PosDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    content: @Composable () -> Unit,
) {
    val adaptedDensity = LocalDensity.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        CompositionLocalProvider(LocalDensity provides adaptedDensity) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER")
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val snackbarHostState = LocalPosSnackbarHostState.current
    val activeSheetDepth = LocalActiveSheetDepth.current
    DisposableEffect(activeSheetDepth) {
        activeSheetDepth?.let { it.intValue += 1 }
        onDispose {
            activeSheetDepth?.let { it.intValue = (it.intValue - 1).coerceAtLeast(0) }
        }
    }
    PosDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val sheetSpotlightRegistry = remember { SpotlightRegistry() }
        var activeSheetTourSteps by remember { mutableStateOf<List<SpotlightStep>?>(null) }
        CompositionLocalProvider(
            LocalSpotlightRegistry provides sheetSpotlightRegistry,
            LocalSheetSpotlightLauncher provides { steps ->
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                activeSheetTourSteps = steps
            },
        ) {
        val scope = rememberCoroutineScope()
        val dragOffsetPx = remember { Animatable(0f) }
        var sheetHeightPx by remember { mutableFloatStateOf(0f) }
        var isDismissing by remember { mutableStateOf(false) }
        val dismissThresholdPx = with(LocalDensity.current) { 110.dp.toPx() }
        val dismissWithSlide: () -> Unit = {
            if (!isDismissing) {
                isDismissing = true
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                scope.launch {
                    val target = sheetHeightPx.coerceAtLeast(800f)
                    dragOffsetPx.animateTo(
                        targetValue = target,
                        animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing),
                    )
                    onDismissRequest()
                }
            }
        }
        val scrimProgress = if (sheetHeightPx > 0f) {
            (1f - (dragOffsetPx.value / sheetHeightPx)).coerceIn(0f, 1f)
        } else {
            1f
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ext.sheetScrim.copy(alpha = ext.sheetScrim.alpha * scrimProgress))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = dismissWithSlide,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = DailyPlazaRadii.sheetTop,
                    topEnd = DailyPlazaRadii.sheetTop,
                ),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 16.dp,
                modifier = modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .onSizeChanged { sheetHeightPx = it.height.toFloat() }
                    .graphicsLayer { translationY = dragOffsetPx.value }
                    .pointerInput(Unit) {
                        detectTapGestures {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                        }
                    },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding(),
                ) {
                    // Drag-to-dismiss handle with live translationY and smooth spring/slide
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        if (dragOffsetPx.value > dismissThresholdPx) {
                                            dismissWithSlide()
                                        } else {
                                            scope.launch {
                                                dragOffsetPx.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                                        stiffness = Spring.StiffnessMediumLow,
                                                    ),
                                                )
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            dragOffsetPx.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                                    stiffness = Spring.StiffnessMediumLow,
                                                ),
                                            )
                                        }
                                    },
                                    onVerticalDrag = { _, dragAmount ->
                                        if (!isDismissing) {
                                            val next = (dragOffsetPx.value + dragAmount).coerceAtLeast(0f)
                                            scope.launch { dragOffsetPx.snapTo(next) }
                                        }
                                    },
                                )
                            }
                            .padding(top = 10.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outline),
                        )
                    }
                    content()
                }
            }
            if (snackbarHostState != null) {
                PosSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(bottom = 12.dp)
                        .zIndex(1000f),
                )
            }
            activeSheetTourSteps?.let { steps ->
                PosSpotlightOverlay(
                    steps = steps,
                    registry = sheetSpotlightRegistry,
                    onComplete = { activeSheetTourSteps = null },
                    onDismiss = { activeSheetTourSteps = null },
                    modifier = Modifier.zIndex(900f),
                )
            }
        }
        }
    }
}

/**
 * High-contrast 44x44dp rounded-square icon button for bottom sheet headers
 * (Close, Info, etc.) with crisp border and clearly distinguishable background.
 */
@Composable
fun PosSheetHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    tinted: Boolean = false,
    destructive: Boolean = false,
) {
    val ext = MaterialTheme.extendedColors
    val containerColor = when {
        destructive -> MaterialTheme.colorScheme.errorContainer
        active -> MaterialTheme.colorScheme.primary
        tinted -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = when {
        destructive -> ext.errorBorderStrong
        active -> MaterialTheme.colorScheme.primary
        tinted -> ext.primaryBorder
        else -> MaterialTheme.colorScheme.outline
    }
    val iconTint = when {
        destructive -> ext.errorDark
        active -> Color.White
        tinted -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = containerColor,
        border = BorderStroke(1.25.dp, borderColor),
        modifier = modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/**
 * Standard bottom sheet Close (X) icon button: 44x44dp, 12dp rounded corners,
 * clearly visible border/fill, and larger 22dp crisp Close icon.
 */
@Composable
fun PosSheetCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    PosSheetHeaderIconButton(
        icon = Icons.Rounded.Close,
        contentDescription = stringResource(DesignR.string.close_short),
        onClick = onClick,
        modifier = modifier,
        destructive = destructive,
    )
}

/**
 * Reusable mobile-OTP verified badge shared across Customer List, Customer Detail,
 * and Billing Customer Picker.
 */
@Composable
fun PosVerifiedBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val ext = MaterialTheme.extendedColors
    Surface(
        shape = CircleShape,
        color = ext.infoContainer,
        border = BorderStroke(1.dp, ext.info.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 2.dp else 3.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = PosIcons.BadgeCheck,
                contentDescription = null,
                tint = ext.info,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp),
            )
            Text(
                text = stringResource(DesignR.string.customer_verified_badge),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.5.sp else 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = ext.info,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/**
 * Standard 36x36dp leading icon badge for bottom sheet headers.
 */
@Composable
fun PosSheetHeaderIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.primary,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        modifier = modifier.size(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Reusable Slot-API layout for bottom sheets:
 * Pinned Header (leading icon/back + title + optional subtitle + trailing actions)
 * + scrollable/custom middle (`weight(1f, fill = false)` so short sheets wrap tightly)
 * + optional IME-aware sticky footer above the keyboard.
 */
@Composable
fun PosSheetScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleContent: (@Composable () -> Unit)? = null,
    subtitleContent: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    scrollable: Boolean = true,
    showDividers: Boolean = true,
    contentSpacing: androidx.compose.ui.unit.Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding(),
    ) {
        val hasSubtitle = subtitleContent != null || !subtitle.isNullOrBlank()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = if (hasSubtitle) Alignment.Top else Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Box(modifier = if (hasSubtitle) Modifier.padding(top = 2.dp) else Modifier) {
                    leading()
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(if (hasSubtitle) Modifier.padding(top = 2.dp) else Modifier),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (titleContent != null) {
                    titleContent()
                } else {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (subtitleContent != null) {
                    subtitleContent()
                } else if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailing != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.Top,
                    content = trailing,
                )
            }
        }
        if (showDividers) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(contentSpacing),
            content = content,
        )
        if (footer != null) {
            if (showDividers) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                footer()
            }
        }
    }
}

/**
 * Quiet, boxless 20dp header icon button with a full 48x48dp invisible touch target
 * via Material 3 `minimumInteractiveComponentSize()`.
 */
@Composable
fun PosSheetActionIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = Color.Transparent,
    rippleColor: Color = Color.Unspecified,
    iconSize: Dp = 20.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = rippleColor),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Quiet, boxless Close (×) icon button for bottom sheet headers with 48x48dp touch target.
 */
@Composable
fun PosSheetQuietCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PosSheetActionIcon(
        icon = Icons.Rounded.Close,
        contentDescription = stringResource(DesignR.string.close),
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
fun PosCustomerName(
    name: String,
    isVerified: Boolean,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
    color: Color = MaterialTheme.colorScheme.onSurface,
    iconSize: Dp = 15.dp,
) {
    val ext = MaterialTheme.extendedColors
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (isVerified) {
            Icon(
                imageVector = PosIcons.BadgeCheck,
                contentDescription = stringResource(DesignR.string.customer_verified_badge),
                tint = ext.info,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}
