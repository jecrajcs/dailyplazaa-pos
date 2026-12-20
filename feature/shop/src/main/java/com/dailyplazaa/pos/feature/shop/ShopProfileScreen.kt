package com.dailyplazaa.pos.feature.shop

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.dailyplazaa.pos.core.designsystem.components.ProductThumbnail
import java.io.File
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.ProfitMode
import com.dailyplazaa.pos.core.domain.rules.PricingRules
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopProfileScreen(
    state: ShopUiState,
    onIntent: (ShopIntent) -> Unit,
    onBack: () -> Unit,
    onPickPhoto: () -> Unit,
    onRequestLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = MaterialTheme.extendedColors
    val showForm = !state.shop.isRegistered || state.editingProfile

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag(PosTestTags.SHOP_SCREEN),
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            navigationIcon = {
                IconButton(onClick = {
                    if (state.editingProfile && state.shop.isRegistered) {
                        onIntent(ShopIntent.SetEditingProfile(false))
                    } else {
                        onBack()
                    }
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(DesignR.string.close))
                }
            },
            title = {
                if (showForm) {
                    Text(
                        text = stringResource(
                            if (state.shop.isRegistered) DesignR.string.shop_edit_request_title else DesignR.string.shop_register_title,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = state.shop.displayName,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = ext.success,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            },
            actions = {
                if (!showForm) {
                    Surface(
                        onClick = { onIntent(ShopIntent.SetEditingProfile(true)) },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, ext.primaryBorder),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag(PosTestTags.SHOP_EDIT_BTN),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            Text(
                                text = stringResource(DesignR.string.shop_edit),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            },
        )
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        if (showForm) {
            ShopFormBody(
                state = state,
                onIntent = onIntent,
                onPickPhoto = onPickPhoto,
                onRequestLocation = onRequestLocation,
            )
        } else {
            ShopDashboardBody(
                state = state,
                onIntent = onIntent,
                onPickPhoto = onPickPhoto,
            )
        }
    }

    if (state.showCatalogSheet) {
        CatalogUpdateSheet(
            state = state,
            onSaveItem = { onIntent(ShopIntent.UpsertCatalogItem(it)) },
            onDismiss = { onIntent(ShopIntent.OpenCatalogSheet(false)) },
        )
    }

    if (state.showPurchasePriceSheet) {
        PurchasePriceSheet(
            catalog = state.catalog,
            onSave = { onIntent(ShopIntent.SavePurchaseRates(it)) },
            onDismiss = { onIntent(ShopIntent.OpenPurchasePriceSheet(false)) },
        )
    }
}

@Composable
private fun ShopDashboardBody(
    state: ShopUiState,
    onIntent: (ShopIntent) -> Unit,
    onPickPhoto: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val initial = state.shop.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    val missingRatesCount = state.catalog.count { it.buyRate == null }
    val uncataloguedCount = state.uncataloguedItems.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.shop.pendingEditApproval) {
            item {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = ext.warningContainer,
                    border = BorderStroke(1.dp, ext.warningBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(DesignR.string.shop_edit_approval_banner),
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.warningDark,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        // Card 1 — Dark Gradient Hero Overview Card
        item {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.sheetTop),
                color = Color.Transparent,
                border = BorderStroke(1.dp, ext.heroBorder.copy(alpha = 0.6f)),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.inverseSurface,
                                ext.heroGradientMid,
                                MaterialTheme.colorScheme.inverseSurface,
                            ),
                        ),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(DailyPlazaRadii.xxl))
                                .background(MaterialTheme.colorScheme.primary)
                                .border(1.dp, ext.primaryActionLight.copy(alpha = 0.4f), RoundedCornerShape(DailyPlazaRadii.xxl)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = initial, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = state.shop.displayName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = ext.success.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, ext.successAccent.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = stringResource(DesignR.string.shop_verified),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.successBorder,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = ext.successAccent, modifier = Modifier.size(12.dp))
                                Text(
                                    text = state.shop.displayArea.ifBlank { "Gwalior, MP • 474001" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.primaryBorder,
                                )
                            }
                            Text(
                                text = "📞 ${state.shop.phone.ifBlank { "-" }} • ${stringResource(DesignR.string.shop_category_default)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }

                    // Storefront Photo Banner
                    val heroBitmap = remember(state.shop.photoPath) {
                        state.shop.photoPath?.takeIf { File(it).exists() }?.let {
                            runCatching { BitmapFactory.decodeFile(it)?.asImageBitmap() }.getOrNull()
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
                            .height(136.dp)
                            .clip(RoundedCornerShape(DailyPlazaRadii.xxl))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(DailyPlazaRadii.xxl)),
                    ) {
                        if (heroBitmap != null) {
                            Image(
                                bitmap = heroBitmap,
                                contentDescription = state.shop.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Storefront,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .size(56.dp)
                                    .align(Alignment.Center),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = ext.success.copy(alpha = 0.95f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                Text(stringResource(DesignR.string.shop_verified_banner), style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                        Surface(
                            onClick = onPickPhoto,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            border = BorderStroke(1.dp, ext.primaryBorder),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                Text(stringResource(DesignR.string.shop_update_photo), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    // Footer Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.25f))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.shop_bill_header, state.shop.displayName, state.shop.displayArea.ifBlank { "-" }),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.primaryContainerSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = stringResource(DesignR.string.shop_items_count, state.catalog.size),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.successLight,
                        )
                    }
                }
            }
        }

        // Card 2 — Cumulative Business Summary & Purchase Cost
        item {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(DesignR.string.shop_business_summary), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
                        Text(stringResource(DesignR.string.shop_all_time_label), style = MaterialTheme.typography.labelMedium, color = ext.onSurfaceMuted)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SummaryTile(stringResource(DesignR.string.shop_today), "₹${state.todaySales}", stringResource(DesignR.string.shop_orders_count, state.todayOrders), MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surfaceVariant, Modifier.weight(1f))
                        SummaryTile(stringResource(DesignR.string.shop_this_month), "₹${state.profit.monthSales}", stringResource(DesignR.string.shop_orders_count, state.monthOrders), MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), ext.primaryContainerSoft, Modifier.weight(1f))
                        SummaryTile(stringResource(DesignR.string.shop_all_time), "₹${state.profit.allTimeSales}", stringResource(DesignR.string.shop_orders_count, state.allTimeOrders), ext.successContainer.copy(alpha = 0.6f), ext.successContainerBorder, Modifier.weight(1f))
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CostTile(stringResource(DesignR.string.shop_month_cost), "~₹${state.profit.monthCost}", ext.warningContainer.copy(alpha = 0.6f), ext.warningContainerBorder, Modifier.weight(1f))
                        CostTile(stringResource(DesignR.string.shop_total_cost), "~₹${state.profit.totalCost}", MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.outlineVariant, Modifier.weight(1f))
                    }
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, ext.errorBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(stringResource(DesignR.string.shop_total_pending_udhaar), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ext.errorOnContainer)
                            Text("₹${state.pendingUdhaar}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ext.errorDark)
                        }
                    }
                }
            }
        }

        // Card 3 — Shop Catalog & New Sold Items
        item {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (uncataloguedCount > 0) ext.warningBorder else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(DesignR.string.shop_catalog_title), style = MaterialTheme.typography.labelLarge)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (uncataloguedCount > 0) ext.warningContainer else ext.successContainer)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = if (uncataloguedCount > 0) stringResource(DesignR.string.shop_catalog_new_pill, uncataloguedCount) else stringResource(DesignR.string.shop_catalog_synced_pill),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uncataloguedCount > 0) ext.warningDark else ext.successDark,
                            )
                        }
                    }
                    Text(
                        text = stringResource(DesignR.string.shop_catalog_desc),
                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = { onIntent(ShopIntent.OpenCatalogSheet(true)) },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp),
                    ) {
                        Text(
                            text = if (uncataloguedCount > 0) stringResource(DesignR.string.shop_save_new_items, uncataloguedCount) else stringResource(DesignR.string.shop_view_update_catalog),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }

        // Card 4 — Partial / Full / Approx Profit Card
        item {
            val profitTitle = when (state.profit.mode) {
                ProfitMode.EXACT -> stringResource(DesignR.string.shop_profit_exact)
                ProfitMode.PARTIAL -> stringResource(DesignR.string.shop_profit_partial)
                ProfitMode.APPROX -> stringResource(DesignR.string.shop_profit_approx)
            }
            val profitBorder = when (state.profit.mode) {
                ProfitMode.EXACT -> ext.successBorder
                ProfitMode.PARTIAL -> ext.primaryBorder
                ProfitMode.APPROX -> ext.warningBorder
            }
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, profitBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(profitTitle, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = stringResource(DesignR.string.shop_margin_badge, state.profit.marginPct, state.profit.pricedItemCount, state.profit.totalCatalogCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CostTile(stringResource(DesignR.string.shop_month_profit), "₹${state.profit.monthProfit}", MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.outlineVariant, Modifier.weight(1f), valueColor = ext.successDark)
                        CostTile(stringResource(DesignR.string.shop_total_profit), "₹${state.profit.totalProfit}", MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.outlineVariant, Modifier.weight(1f))
                    }
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (missingRatesCount > 0) stringResource(DesignR.string.shop_missing_rates, missingRatesCount) else stringResource(DesignR.string.shop_all_rates_set),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = { onIntent(ShopIntent.OpenPurchasePriceSheet(true)) },
                                shape = RoundedCornerShape(DailyPlazaRadii.lg),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            ) {
                                Text(
                                    text = if (missingRatesCount > 0) stringResource(DesignR.string.shop_add_remaining_rates, missingRatesCount) else stringResource(DesignR.string.shop_edit_purchase_rates),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Card 5 — Top Selling Items + Collection Rate Progress Bars
        item {
            val maxQty = state.topSelling.maxOfOrNull { it.qty }?.coerceAtLeast(1) ?: 1
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(DesignR.string.shop_top_selling), style = MaterialTheme.typography.labelLarge)
                        Text(stringResource(DesignR.string.shop_items_count, state.topSelling.size), style = MaterialTheme.typography.labelMedium, color = ext.onSurfaceMuted)
                    }
                    state.topSelling.forEachIndexed { idx, item ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${idx + 1}. ${item.name}", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text("${item.qty} • ₹${item.revenue}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(
                                progress = { item.qty.toFloat() / maxQty.toFloat() },
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(DesignR.string.shop_collection_rate), style = MaterialTheme.typography.labelMedium)
                        Text("${state.collectionRatePct}%", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ext.successDark)
                    }
                    LinearProgressIndicator(
                        progress = { state.collectionRatePct / 100f },
                        color = ext.success,
                        trackColor = MaterialTheme.colorScheme.errorContainer,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CostTile(stringResource(DesignR.string.shop_avg_bill), "₹${state.avgBill}", MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.outlineVariant, Modifier.weight(1f))
                        CostTile(stringResource(DesignR.string.shop_total_disc), "₹${state.totalDiscount}", MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.outlineVariant, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopFormBody(
    state: ShopUiState,
    onIntent: (ShopIntent) -> Unit,
    onPickPhoto: () -> Unit,
    onRequestLocation: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    var name by remember(state.shop) { mutableStateOf(state.shop.displayName) }
    var phone by remember(state.shop) { mutableStateOf(state.shop.phone) }
    var colony by remember(state.shop) { mutableStateOf(state.shop.colony) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = if (state.shop.isRegistered) ext.warningContainer else MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, if (state.shop.isRegistered) ext.warningBorder else ext.primaryBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (state.shop.isRegistered) {
                        Text(stringResource(DesignR.string.shop_edit_approval_banner), style = MaterialTheme.typography.labelMedium, color = ext.warningDark)
                    } else {
                        Text(stringResource(DesignR.string.shop_register_benefits_title), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(stringResource(DesignR.string.shop_register_benefit_1), style = MaterialTheme.typography.labelMedium)
                        Text(stringResource(DesignR.string.shop_register_benefit_2), style = MaterialTheme.typography.labelMedium)
                        Text(stringResource(DesignR.string.shop_register_benefit_3), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(DesignR.string.shop_name_label)) },
                        placeholder = { Text(stringResource(DesignR.string.shop_name_hint)) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val formBitmap = remember(state.draftPhotoPath) {
                        state.draftPhotoPath?.takeIf { File(it).exists() }?.let {
                            runCatching { BitmapFactory.decodeFile(it)?.asImageBitmap() }.getOrNull()
                        }
                    }
                    if (formBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .clip(RoundedCornerShape(DailyPlazaRadii.xxl))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(DailyPlazaRadii.xxl)),
                        ) {
                            Image(
                                bitmap = formBitmap,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                onClick = onPickPhoto,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .defaultMinSize(minHeight = 44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(stringResource(DesignR.string.shop_photo_retake), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    } else {
                        Surface(
                            onClick = onPickPhoto,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, ext.primaryBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(
                                    text = stringResource(DesignR.string.shop_photo_capture_cta),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text(stringResource(DesignR.string.shop_phone_label)) },
                        placeholder = { Text(stringResource(DesignR.string.shop_phone_hint)) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (state.draftCityState.isNotBlank() && state.draftPincode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = ext.successContainer,
                            border = BorderStroke(1.dp, ext.successBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("📍 ${state.draftCityState} • ${state.draftPincode}", style = MaterialTheme.typography.labelMedium, color = ext.successDark)
                                Surface(onClick = onRequestLocation, color = Color.Transparent, modifier = Modifier.defaultMinSize(minHeight = 36.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(stringResource(DesignR.string.shop_change_location), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            onClick = onRequestLocation,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = ext.warningContainer,
                            border = BorderStroke(1.dp, ext.warningBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(stringResource(DesignR.string.shop_location_autofill), style = MaterialTheme.typography.labelLarge, color = ext.warningDark)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = colony,
                        onValueChange = { colony = it },
                        label = { Text(stringResource(DesignR.string.shop_address_label)) },
                        placeholder = { Text(stringResource(DesignR.string.shop_address_hint)) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    onIntent(
                        ShopIntent.SaveShopProfile(
                            name = name,
                            phone = phone,
                            colony = colony,
                            cityState = state.draftCityState,
                            pincode = state.draftPincode,
                        ),
                    )
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag(PosTestTags.SHOP_SAVE_BTN),
            ) {
                Text(
                    text = stringResource(if (state.shop.isRegistered) DesignR.string.shop_submit_edit else DesignR.string.shop_submit_register),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun SummaryTile(
    label: String,
    amount: String,
    sub: String,
    bg: Color,
    border: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.extendedColors.onSurfaceMuted)
        }
    }
}

@Composable
private fun CostTile(
    label: String,
    value: String,
    bg: Color,
    border: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = valueColor)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogUpdateSheet(
    state: ShopUiState,
    onSaveItem: (CatalogItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.84f).dp
    var tab by remember { mutableIntStateOf(if (state.uncataloguedItems.isNotEmpty()) 0 else 1) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var itemName by remember { mutableStateOf("") }
    var itemVariant by remember { mutableStateOf("") }
    var itemRate by remember { mutableStateOf("") }
    var itemBuyRate by remember { mutableStateOf("") }
    var itemBarcode by remember { mutableStateOf("") }
    var itemIconKey by remember { mutableStateOf("box") }
    val iconKeys = listOf("bulb", "tube", "switch", "socket", "wire", "mcb", "fan", "tape", "pipe", "electrical", "box")

    PosModalBottomSheet(onDismissRequest = onDismiss, modifier = Modifier.heightIn(max = maxHeight)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    0 to stringResource(DesignR.string.catalog_tab_new, state.uncataloguedItems.size),
                    1 to stringResource(DesignR.string.catalog_tab_mine, state.catalog.size),
                ).forEach { (idx, label) ->
                    Surface(
                        onClick = { tab = idx },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = if (tab == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = if (tab == idx) Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            if (tab == 0) {
                LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.uncataloguedItems) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.itemName, style = MaterialTheme.typography.labelLarge)
                                Text("₹${row.rate} • ×${row.soldCount}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(
                                onClick = {
                                    onSaveItem(CatalogItem(itemId = UUID.randomUUID().toString(), name = row.itemName, rate = row.rate))
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            ) { Text(stringResource(DesignR.string.add)) }
                        }
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = itemName, onValueChange = { itemName = it }, placeholder = { Text(stringResource(DesignR.string.catalog_item_name)) }, singleLine = true, modifier = Modifier.weight(1.3f))
                    OutlinedTextField(value = itemVariant, onValueChange = { itemVariant = it }, placeholder = { Text(stringResource(DesignR.string.catalog_item_variant)) }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = itemRate, onValueChange = { itemRate = it.filter { c -> c.isDigit() } }, placeholder = { Text(stringResource(DesignR.string.catalog_item_rate)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = itemBuyRate, onValueChange = { itemBuyRate = it.filter { c -> c.isDigit() } }, placeholder = { Text(stringResource(DesignR.string.catalog_item_buy_rate)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = itemBarcode, onValueChange = { itemBarcode = it.filter { c -> c.isDigit() } }, placeholder = { Text(stringResource(DesignR.string.catalog_item_barcode)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.1f))
                }
                Text(stringResource(DesignR.string.icon_picker_label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(iconKeys) { key ->
                        val selected = key == itemIconKey
                        Surface(
                            onClick = { itemIconKey = key },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            ProductThumbnail(iconKey = key, contentDescription = key, size = 40.dp)
                        }
                    }
                }
                Button(
                    onClick = {
                        val r = itemRate.toIntOrNull()
                        if (itemName.isNotBlank() && r != null && r > 0) {
                            onSaveItem(
                                CatalogItem(
                                    itemId = editingId ?: UUID.randomUUID().toString(),
                                    name = itemName.trim(),
                                    variant = itemVariant.trim().ifBlank { null },
                                    barcode = itemBarcode.trim().ifBlank { null },
                                    rate = r,
                                    buyRate = itemBuyRate.toIntOrNull(),
                                    iconKey = itemIconKey,
                                ),
                            )
                            editingId = null; itemName = ""; itemVariant = ""; itemRate = ""; itemBuyRate = ""; itemBarcode = ""; itemIconKey = "box"
                        }
                    },
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) { Text(stringResource(if (editingId != null) DesignR.string.save else DesignR.string.catalog_add_item)) }
                LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.catalog, key = { it.itemId }) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProductThumbnail(iconKey = item.iconKey, contentDescription = item.name, size = 36.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "₹${item.rate}" + (item.buyRate?.let { " • Buy ₹$it" } ?: "") + (item.barcode?.let { " • $it" } ?: ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    editingId = item.itemId
                                    itemName = item.name
                                    itemVariant = item.variant.orEmpty()
                                    itemRate = item.rate.toString()
                                    itemBuyRate = item.buyRate?.toString().orEmpty()
                                    itemBarcode = item.barcode.orEmpty()
                                    itemIconKey = item.iconKey
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            ) {
                                Text(stringResource(DesignR.string.edit), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PurchasePriceSheet(
    catalog: List<CatalogItem>,
    onSave: (Map<String, Int>) -> Unit,
    onDismiss: () -> Unit,
) {
    val edits = remember(catalog) {
        mutableStateMapOf<String, String>().apply {
            catalog.forEach { put(it.itemId, it.buyRate?.toString().orEmpty()) }
        }
    }
    val ext = MaterialTheme.extendedColors

    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(DesignR.string.purchase_rates_title), style = MaterialTheme.typography.titleLarge)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(catalog, key = { it.itemId }) { item ->
                    val raw = edits[item.itemId].orEmpty()
                    val buyVal = raw.toIntOrNull()
                    val isInvalid = buyVal != null && buyVal > item.rate
                    val margin = if (buyVal != null && buyVal in 1..item.rate) {
                        PricingRules.calculateMarginPct(item.rate, buyVal)
                    } else null
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(stringResource(DesignR.string.purchase_rates_sell, item.rate), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (isInvalid) {
                                Text(stringResource(DesignR.string.purchase_rate_invalid), style = MaterialTheme.typography.labelSmall, color = ext.errorDark)
                            } else {
                                margin?.let {
                                    Text(stringResource(DesignR.string.purchase_rates_margin, it), style = MaterialTheme.typography.labelSmall, color = ext.successDark)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = raw,
                            onValueChange = { edits[item.itemId] = it.filter { c -> c.isDigit() } },
                            placeholder = { Text("₹") },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.size(width = 104.dp, height = 52.dp),
                        )
                    }
                }
            }
            Button(
                onClick = {
                    val map = edits.mapNotNull { (k, v) -> v.toIntOrNull()?.let { k to it } }.toMap()
                    onSave(map)
                },
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(stringResource(DesignR.string.save))
            }
        }
    }
}
