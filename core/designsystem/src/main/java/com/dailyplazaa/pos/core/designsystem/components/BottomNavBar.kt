package com.dailyplazaa.pos.core.designsystem.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailyplazaa.pos.core.designsystem.R

enum class PosTab(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
) {
    BILL("billing", R.string.tab_bill, PosIcons.ReceiptIndianRupee, PosTestTags.TAB_BILL),
    BILL_BOOK("billbook", R.string.tab_bill_book, PosIcons.BookText, PosTestTags.TAB_BILL_BOOK),
    CUSTOMERS("customers", R.string.tab_customers, PosIcons.Users, PosTestTags.TAB_CUSTOMERS),
    SETTINGS("settings", R.string.tab_settings, PosIcons.Settings, PosTestTags.TAB_SETTINGS),
}

@Composable
fun BottomNavBar(
    selectedTab: PosTab,
    onSelectTab: (PosTab) -> Unit,
    modifier: Modifier = Modifier,
    hasCustomerAlert: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PosTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val contentColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .then(
                            when (tab) {
                                PosTab.BILL_BOOK -> Modifier.spotlightTarget(PosSpotlightIds.NAV_BILL_BOOK)
                                PosTab.CUSTOMERS -> Modifier.spotlightTarget(PosSpotlightIds.NAV_CUSTOMERS)
                                else -> Modifier
                            },
                        )
                        .clickable { onSelectTab(tab) }
                        .testTag(tab.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = stringResource(tab.labelRes),
                                tint = contentColor,
                                modifier = Modifier
                                    .padding(bottom = 2.dp)
                                    .size(20.dp),
                            )
                            if (tab == PosTab.CUSTOMERS && hasCustomerAlert) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 3.dp, y = (-1).dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error),
                                )
                            }
                        }
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
