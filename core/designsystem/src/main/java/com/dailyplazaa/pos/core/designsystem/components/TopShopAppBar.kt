package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors

@Composable
fun TopShopAppBar(
    shopName: String,
    shopArea: String?,
    isRegistered: Boolean,
    overdueCount: Int,
    onOpenShopProfile: () -> Unit,
    onOpenLedger: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenTutorials: (() -> Unit)? = null,
    includeStatusBarInsets: Boolean = true,
    isShopRegisterLocked: Boolean = false,
    bottomContent: (@Composable () -> Unit)? = null,
) {
    val ext = MaterialTheme.extendedColors
    val defaultName = stringResource(R.string.default_shop_name)
    val displayTitle = if (isRegistered) shopName.ifBlank { defaultName } else defaultName
    val initial = if (isRegistered) {
        displayTitle.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "D"
    } else {
        "D"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .then(if (includeStatusBarInsets) Modifier.statusBarsPadding() else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = 6.dp,
                    bottom = if (bottomContent != null) 0.dp else 6.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                    onClick = onOpenShopProfile,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(48.dp)
                        .testTag(PosTestTags.TOP_BAR_AVATAR),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isRegistered) ext.success else MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp, end = 10.dp)
                    .defaultMinSize(minHeight = 44.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onOpenShopProfile,
                    )
                    .testTag(PosTestTags.TOP_BAR_TITLE),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isRegistered) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = stringResource(R.string.shop_verified),
                                tint = ext.success,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    if (isRegistered && !shopArea.isNullOrBlank()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = ext.successDark,
                                modifier = Modifier.size(10.dp),
                            )
                            Text(
                                text = shopArea,
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.successDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.register_shop),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.warning,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.alpha(if (isShopRegisterLocked) 0.45f else 1f),
                        )
                    }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 10.dp),
                ) {
                    // Action 1: Ledger / Hisaab button
                    Surface(
                        onClick = onOpenLedger,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .spotlightTarget(PosSpotlightIds.TOP_BAR_LEDGER)
                            .testTag(PosTestTags.TOP_BAR_LEDGER),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PosIcons.PieChart,
                                contentDescription = null,
                                tint = ext.primaryBorder,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.ledger),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                            )
                            if (overdueCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(DailyPlazaRadii.md))
                                        .background(MaterialTheme.colorScheme.error)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.due_remind_count, overdueCount),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }

                    // Action 1B: Tutorial / Help Menu button
                    if (onOpenTutorials != null) {
                        Surface(
                            onClick = onOpenTutorials,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, ext.primaryBorder),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag(PosTestTags.TOP_BAR_TUTORIAL),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                    contentDescription = stringResource(R.string.tutorial_menu_title),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    // Action 2: Shop button
                    Box(
                        modifier = Modifier
                            .alpha(if (isShopRegisterLocked && !isRegistered) 0.45f else 1f)
                            .testTag(PosTestTags.TOP_BAR_SHOP),
                    ) {
                        Surface(
                            onClick = onOpenShopProfile,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (isRegistered) ext.successContainer else ext.warningContainer,
                            border = BorderStroke(
                                1.dp,
                                if (isRegistered) ext.successBorder else ext.warningBorder,
                            ),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = PosIcons.Store,
                                    contentDescription = stringResource(R.string.open_shop_profile),
                                    tint = if (isRegistered) ext.successDark else ext.warningDark,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        if (!isRegistered) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = (-2).dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ext.warning)
                                    .border(2.dp, Color.White, CircleShape),
                            )
                        }
                    }
            }
        }
        if (bottomContent != null) {
            bottomContent()
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}
