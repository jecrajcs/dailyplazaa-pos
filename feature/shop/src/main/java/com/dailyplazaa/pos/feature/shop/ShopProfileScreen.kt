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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.ProductThumbnail
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import java.io.File
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.LocalGrowthShowcaseVisual
import com.dailyplazaa.pos.core.designsystem.components.PosFeatureOnboardingPager
import com.dailyplazaa.pos.core.designsystem.components.PosHighlightChip
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosSearchTextField
import com.dailyplazaa.pos.core.designsystem.components.PosShowcaseSlide
import com.dailyplazaa.pos.core.designsystem.components.ProfitMarginShowcaseVisual
import com.dailyplazaa.pos.core.designsystem.components.PurchaseCatalogShowcaseVisual
import com.dailyplazaa.pos.core.designsystem.components.TopSellingSkusShowcaseVisual
import com.dailyplazaa.pos.core.designsystem.components.VerifiedReceiptShowcaseVisual
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetInlineHelpCard
import com.dailyplazaa.pos.core.designsystem.components.PosSheetTourId
import com.dailyplazaa.pos.core.designsystem.components.buildSheetSpotlightSteps
import com.dailyplazaa.pos.core.designsystem.components.TypeAheadSelectField
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.rules.ValidationRules
import com.dailyplazaa.pos.core.domain.model.PartyAddress
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import com.dailyplazaa.pos.core.domain.model.ProfitMode
import com.dailyplazaa.pos.core.domain.model.TopSellingItem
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
    onOpenTutorials: (() -> Unit)? = null,
    includeStatusBarInsets: Boolean = true,
    isReadOnly: Boolean = false,
    onReadOnlyBlocked: (String) -> Unit = {},
) {
    val ext = MaterialTheme.extendedColors
    val actionEditShop = stringResource(DesignR.string.read_only_action_edit_shop)
    val actionSaveCatalog = stringResource(DesignR.string.read_only_action_save_catalog)
    val actionSavePurchaseRates = stringResource(DesignR.string.read_only_action_save_purchase_rates)
    val showForm = !state.shop.isRegistered || state.editingProfile
    var introDismissed by remember(state.shop.isRegistered) { mutableStateOf(state.shop.isRegistered) }
    var isIntroLastPage by remember(state.shop.isRegistered) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag(PosTestTags.SHOP_SCREEN),
    ) {
        TopAppBar(
            windowInsets = if (includeStatusBarInsets) TopAppBarDefaults.windowInsets else WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                scrolledContainerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            ),
            navigationIcon = {
                IconButton(onClick = {
                    onIntent(ShopIntent.ResetUnsavedDraft)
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
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = toShopTitleCase(state.shop.displayName),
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 10.dp),
                    ) {
                        if (onOpenTutorials != null) {
                            Surface(
                                onClick = onOpenTutorials,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, ext.primaryBorder),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag(PosTestTags.SHOP_TUTORIAL_BTN),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                        contentDescription = stringResource(DesignR.string.tutorial_menu_title),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = { if (isReadOnly) onReadOnlyBlocked(actionEditShop) else onIntent(ShopIntent.SetEditingProfile(true)) },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, ext.primaryBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .alpha(if (isReadOnly) 0.45f else 1f)
                                .spotlightTarget(PosSpotlightIds.SHOP_EDIT_OR_SAVE)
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
                } else if (introDismissed && onOpenTutorials != null) {
                    Surface(
                        onClick = onOpenTutorials,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, ext.primaryBorder),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(44.dp)
                            .testTag(PosTestTags.SHOP_TUTORIAL_BTN),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = stringResource(DesignR.string.tutorial_menu_title),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                } else if (!introDismissed && !isIntroLastPage) {
                    TextButton(
                        onClick = { introDismissed = true },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(DesignR.string.shop_intro_skip),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            },
        )
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        if (showForm && !introDismissed) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                ShopRegistrationFlashIntro(
                    onProceedToForm = { introDismissed = true },
                    onPageChanged = { _, isLast -> isIntroLastPage = isLast },
                )
            }
        } else if (showForm) {
            ShopFormBody(
                state = state,
                onIntent = onIntent,
                onPickPhoto = { if (isReadOnly) onReadOnlyBlocked(actionEditShop) else onPickPhoto() },
                onRequestLocation = { if (isReadOnly) onReadOnlyBlocked(actionEditShop) else onRequestLocation() },
            )
        } else {
            ShopDashboardBody(
                state = state,
                onIntent = onIntent,
                isReadOnly = isReadOnly,
                onPickPhoto = { if (isReadOnly) onReadOnlyBlocked(actionEditShop) else onPickPhoto() },
            )
        }
    }

    if (state.showCatalogSheet) {
        CatalogUpdateSheet(
            state = state,
            isReadOnly = isReadOnly,
            onSaveItem = { if (isReadOnly) onReadOnlyBlocked(actionSaveCatalog) else onIntent(ShopIntent.UpsertCatalogItem(it)) },
            onDismiss = { onIntent(ShopIntent.OpenCatalogSheet(false)) },
        )
    }

    if (state.showPurchasePriceSheet) {
        PurchasePriceSheet(
            catalog = state.catalog,
            isReadOnly = isReadOnly,
            onSave = { if (isReadOnly) onReadOnlyBlocked(actionSavePurchaseRates) else onIntent(ShopIntent.SavePurchaseRates(it)) },
            onDismiss = { onIntent(ShopIntent.OpenPurchasePriceSheet(false)) },
        )
    }

    if (state.showTopSellingSheet) {
        TopSellingItemsSheet(
            items = state.topSelling,
            totalSoldUnits = state.totalCatalogSoldUnits,
            onDismiss = { onIntent(ShopIntent.OpenTopSellingSheet(false)) },
        )
    }
}

@Composable
private fun ShopDashboardBody(
    state: ShopUiState,
    onIntent: (ShopIntent) -> Unit,
    isReadOnly: Boolean = false,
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
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHOP_HERO_OR_PREVIEW),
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
                                    text = toShopTitleCase(state.shop.displayName),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF10B981).copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.45f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = PosIcons.CircleCheck,
                                            contentDescription = null,
                                            tint = Color(0xFF6EE7B7),
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = stringResource(DesignR.string.shop_verified),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = Color(0xFFA7F3D0),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 5.dp),
                            ) {
                                Icon(
                                    imageVector = PosIcons.MapPin,
                                    contentDescription = null,
                                    tint = Color(0xFF6EE7B7),
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = state.shop.displayArea.ifBlank { "Gwalior, MP • 474001" },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = Color(0xFFC7D2FE),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
                            // Branded Storefront Signboard Preview matching 03_shop_profile_screen.png
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ext.heroGradientMid,
                                border = BorderStroke(1.5.dp, ext.warningBorder),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.1f))
                                            .border(1.5.dp, ext.warningBorder, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Storefront,
                                            contentDescription = null,
                                            tint = ext.warningBorder,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = toShopTitleCase(state.shop.displayName),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = PosIcons.MapPin,
                                                contentDescription = null,
                                                tint = Color(0xFF6EE7B7),
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Text(
                                                text = state.shop.displayArea.ifBlank { "Gwalior, MP • 474001" },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                ),
                                                color = Color(0xFFC7D2FE),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF059669).copy(alpha = 0.95f),
                            border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.45f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = PosIcons.CircleCheck,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stringResource(DesignR.string.shop_verified_banner),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                )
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
                                .defaultMinSize(minHeight = 44.dp)
                                .alpha(if (isReadOnly) 0.45f else 1f),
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

                    // Footer Strip (Bill Header — dark translucent bar matching prototype)
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = Color.White.copy(alpha = 0.12f),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF020617).copy(alpha = 0.55f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val headerPrefix = stringResource(DesignR.string.shop_bill_header_prefix)
                        val areaText = state.shop.displayArea.ifBlank { "-" }
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                    append(headerPrefix)
                                    append(" ")
                                }
                                withStyle(SpanStyle(color = Color(0xFFE0E7FF), fontWeight = FontWeight.SemiBold)) {
                                    append("★ ${toShopTitleCase(state.shop.displayName)}")
                                }
                                withStyle(SpanStyle(color = Color(0xFFC7D2FE), fontWeight = FontWeight.Medium)) {
                                    append(" ($areaText)")
                                }
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = stringResource(DesignR.string.shop_items_count, state.catalog.size),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFF6EE7B7),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        // Card 2 — Cumulative Business Summary & Purchase Cost (1:1 prototype parity)
        item {
            val costPrefix = if (state.profit.mode == ProfitMode.EXACT) "" else "~"
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHOP_SUMMARY_CARD),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.shop_business_summary),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = Color(0xFF1E293B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                        Text(
                            text = stringResource(DesignR.string.shop_all_time_label),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SummaryTile(
                            label = stringResource(DesignR.string.shop_today),
                            amount = "₹${state.todaySales}",
                            sub = stringResource(DesignR.string.shop_orders_count, state.todayOrders),
                            bg = Color(0xFFF8FAFC),
                            border = Color(0xFFE2E8F0).copy(alpha = 0.7f),
                            labelColor = Color(0xFF64748B),
                            labelWeight = FontWeight.Medium,
                            amountColor = Color(0xFF0F172A),
                            subColor = Color(0xFF94A3B8),
                            modifier = Modifier.weight(1f),
                        )
                        SummaryTile(
                            label = stringResource(DesignR.string.shop_this_month),
                            amount = "₹${state.profit.monthSales}",
                            sub = stringResource(DesignR.string.shop_orders_count, state.monthOrders),
                            bg = Color(0xFFEEF2FF).copy(alpha = 0.75f),
                            border = Color(0xFFE0E7FF),
                            labelColor = Color(0xFF4338CA),
                            labelWeight = FontWeight.SemiBold,
                            amountColor = Color(0xFF1E1B4B),
                            subColor = Color(0xFF4F46E5).copy(alpha = 0.85f),
                            modifier = Modifier.weight(1f),
                        )
                        SummaryTile(
                            label = stringResource(DesignR.string.shop_all_time),
                            amount = "₹${state.profit.allTimeSales}",
                            sub = stringResource(DesignR.string.shop_orders_count, state.allTimeOrders),
                            bg = Color(0xFFECFDF5).copy(alpha = 0.75f),
                            border = Color(0xFFD1FAE5),
                            labelColor = Color(0xFF047857),
                            labelWeight = FontWeight.SemiBold,
                            amountColor = Color(0xFF022C22),
                            subColor = Color(0xFF047857).copy(alpha = 0.85f),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFF1F5F9))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CostTile(
                            label = stringResource(DesignR.string.shop_month_cost),
                            value = "${costPrefix}₹${state.profit.monthCost}",
                            bg = Color(0xFFFFFBEB),
                            border = Color(0xFFFEF3C7),
                            labelColor = Color(0xFF78350F),
                            valueColor = Color(0xFF0F172A),
                            modifier = Modifier.weight(1f),
                        )
                        CostTile(
                            label = stringResource(DesignR.string.shop_total_cost),
                            value = "${costPrefix}₹${state.profit.totalCost}",
                            bg = Color(0xFFF8FAFC),
                            border = Color(0xFFE2E8F0),
                            labelColor = Color(0xFF475569),
                            valueColor = Color(0xFF0F172A),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = Color(0xFFFFF1F2),
                        border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(DesignR.string.shop_total_pending_udhaar),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFF881337),
                            )
                            Text(
                                text = "₹${state.pendingUdhaar}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color(0xFFBE123C),
                            )
                        }
                    }
                }
            }
        }

        // Card 3 — Shop Catalog & New Sold Items (dynamic + 1:1 prototype parity)
        item {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = Color.White,
                border = BorderStroke(
                    if (uncataloguedCount > 0) 1.5.dp else 1.dp,
                    if (uncataloguedCount > 0) Color(0xFFFCD34D) else Color(0xFFE2E8F0),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.shop_catalog_title),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (uncataloguedCount > 0) Color(0xFFFEF3C7) else Color(0xFFECFDF5),
                        ) {
                            Text(
                                text = if (uncataloguedCount > 0) {
                                    stringResource(DesignR.string.shop_catalog_new_pill, uncataloguedCount)
                                } else {
                                    stringResource(DesignR.string.shop_catalog_count_pill, state.catalog.size)
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (uncataloguedCount > 0) Color(0xFF78350F) else Color(0xFF047857),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (uncataloguedCount > 0) {
                        val boldPart = stringResource(DesignR.string.shop_catalog_uncat_bold, uncataloguedCount)
                        val tailPart = stringResource(DesignR.string.shop_catalog_uncat_tail)
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color(0xFF0F172A), fontWeight = FontWeight.ExtraBold)) {
                                    append(boldPart)
                                }
                                withStyle(SpanStyle(color = Color(0xFF475569), fontWeight = FontWeight.Normal)) {
                                    append(tailPart)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                            ),
                        )
                    } else {
                        Text(
                            text = stringResource(DesignR.string.shop_catalog_ready_desc, state.catalog.size),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 18.sp,
                            ),
                            color = Color(0xFF475569),
                        )
                    }
                    Button(
                        onClick = { onIntent(ShopIntent.OpenCatalogSheet(true)) },
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .spotlightTarget(PosSpotlightIds.SHOP_CATALOG_CARD),
                    ) {
                        Text(
                            text = if (uncataloguedCount > 0) {
                                stringResource(DesignR.string.shop_save_new_items, uncataloguedCount)
                            } else {
                                stringResource(DesignR.string.shop_view_update_catalog)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Card 4 — Partial / Full / Approx Profit Card (1:1 Prototype Parity)
        item {
            val profitTitle = when (state.profit.mode) {
                ProfitMode.EXACT -> stringResource(DesignR.string.shop_profit_exact)
                ProfitMode.PARTIAL -> stringResource(DesignR.string.shop_profit_partial)
                ProfitMode.APPROX -> stringResource(DesignR.string.shop_profit_approx)
            }
            val profitBorder = when (state.profit.mode) {
                ProfitMode.EXACT -> Color(0xFFA7F3D0)
                ProfitMode.PARTIAL -> Color(0xFFC7D2FE)
                ProfitMode.APPROX -> Color(0xFFFDE68A)
            }
            val pillBg = when (state.profit.mode) {
                ProfitMode.EXACT -> Color(0xFFECFDF5)
                ProfitMode.PARTIAL -> Color(0xFFEEF2FF)
                ProfitMode.APPROX -> Color(0xFFFFFBEB)
            }
            val pillText = when (state.profit.mode) {
                ProfitMode.EXACT -> Color(0xFF047857)
                ProfitMode.PARTIAL -> Color(0xFF4338CA)
                ProfitMode.APPROX -> Color(0xFF92400E)
            }
            val badgeLabel = when (state.profit.mode) {
                ProfitMode.EXACT -> stringResource(
                    DesignR.string.shop_profit_badge_exact,
                    state.profit.marginPct,
                    state.profit.totalCatalogCount,
                    state.profit.totalCatalogCount,
                )
                ProfitMode.PARTIAL -> stringResource(
                    DesignR.string.shop_margin_badge,
                    state.profit.marginPct,
                    state.profit.pricedItemCount,
                    state.profit.totalCatalogCount,
                )
                ProfitMode.APPROX -> stringResource(
                    DesignR.string.shop_profit_badge_approx,
                    state.profit.marginPct,
                )
            }
            val approxPrefix = if (state.profit.mode == ProfitMode.EXACT) "" else "~"

            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, profitBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = profitTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = CircleShape,
                            color = pillBg,
                            border = BorderStroke(1.dp, profitBorder),
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = pillText,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.shop_month_profit),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${approxPrefix}₹${state.profit.monthProfit}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = Color(0xFF047857),
                                    maxLines = 1,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.shop_total_profit),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${approxPrefix}₹${state.profit.totalProfit}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = Color(0xFF0F172A),
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    if (state.catalog.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val descText = when (state.profit.mode) {
                                    ProfitMode.EXACT -> buildAnnotatedString {
                                        append(
                                            stringResource(
                                                DesignR.string.shop_profit_desc_exact,
                                                state.profit.totalCatalogCount,
                                            ),
                                        )
                                    }
                                    ProfitMode.PARTIAL -> {
                                        val pPrefix = stringResource(
                                            DesignR.string.shop_profit_desc_partial_prefix,
                                            state.profit.pricedItemCount,
                                        )
                                        val pBold = stringResource(
                                            DesignR.string.shop_profit_desc_partial_bold,
                                            missingRatesCount,
                                        )
                                        val pSuffix = stringResource(DesignR.string.shop_profit_desc_partial_suffix)
                                        buildAnnotatedString {
                                            append(pPrefix)
                                            withStyle(SpanStyle(color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)) {
                                                append(pBold)
                                            }
                                            append(pSuffix)
                                        }
                                    }
                                    ProfitMode.APPROX -> {
                                        val aPrefix = stringResource(DesignR.string.shop_profit_desc_approx_prefix)
                                        val aBold = stringResource(
                                            DesignR.string.shop_profit_desc_approx_bold,
                                            state.profit.totalCatalogCount,
                                        )
                                        val aSuffix = stringResource(DesignR.string.shop_profit_desc_approx_suffix)
                                        buildAnnotatedString {
                                            append(aPrefix)
                                            withStyle(SpanStyle(color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)) {
                                                append(aBold)
                                            }
                                            append(aSuffix)
                                        }
                                    }
                                }
                                Text(
                                    text = descText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                    ),
                                    color = Color(0xFF475569),
                                    modifier = Modifier.weight(1f),
                                )
                                val ctaLabel = when (state.profit.mode) {
                                    ProfitMode.EXACT -> stringResource(DesignR.string.shop_profit_cta_change)
                                    ProfitMode.PARTIAL -> stringResource(DesignR.string.shop_add_remaining_rates, missingRatesCount)
                                    ProfitMode.APPROX -> stringResource(DesignR.string.shop_profit_cta_add_buy)
                                }
                                Button(
                                    onClick = { onIntent(ShopIntent.OpenPurchasePriceSheet(true)) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 44.dp)
                                        .spotlightTarget(PosSpotlightIds.SHOP_PURCHASE_CARD),
                                ) {
                                    Text(
                                        text = ctaLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Card 5 — Top Selling Catalog Items (Top 5 preview + Top 100 Sheet)
        item {
            val previewItems = state.topSelling.take(5)
            val totalSoldUnits = state.totalCatalogSoldUnits
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.shop_top_selling_title),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(DesignR.string.shop_top_selling_subtitle, totalSoldUnits),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = Color(0xFF64748B),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFEEF2FF),
                            border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.shop_top_selling_pill, state.topSelling.size),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFF4338CA),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    if (previewItems.isNotEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            previewItems.forEachIndexed { idx, item ->
                                val sharePct = if (totalSoldUnits > 0) {
                                    ((item.qty * 100.0) / totalSoldUnits).toInt().coerceIn(0, 100)
                                } else {
                                    0
                                }
                                TopSellingFlatRow(
                                    rank = idx + 1,
                                    item = item,
                                    sharePct = sharePct,
                                    isFirst = idx == 0,
                                    isLast = idx == previewItems.lastIndex,
                                )
                                if (idx < previewItems.lastIndex) {
                                    HorizontalDivider(color = Color(0xFFF1F5F9))
                                }
                            }
                        }

                        Button(
                            onClick = { onIntent(ShopIntent.OpenTopSellingSheet(true)) },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .spotlightTarget(PosSpotlightIds.SHOP_TOP_SELLING_CARD),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.shop_top_selling_view_all, state.topSelling.size),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color.White,
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEEF2FF)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = PosIcons.PieChart,
                                        contentDescription = null,
                                        tint = Color(0xFF4F46E5),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(DesignR.string.shop_top_selling_empty_title),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color(0xFF1E293B),
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = stringResource(DesignR.string.shop_top_selling_empty_desc),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                    ),
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Card 6 — Collection & Bill Insights (Separated from Top Selling Items)
        item {
            val isHealthyCollection = state.collectionRatePct >= 80
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.shop_collection_insights_title),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (isHealthyCollection) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, if (isHealthyCollection) Color(0xFFA7F3D0) else Color(0xFFFDE68A)),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.shop_collection_pct_pill, state.collectionRatePct),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = if (isHealthyCollection) Color(0xFF047857) else Color(0xFF92400E),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = { (state.collectionRatePct / 100f).coerceIn(0f, 1f) },
                            color = Color(0xFF10B981),
                            trackColor = Color(0xFFFFE4E6),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(DesignR.string.shop_collection_paid_label, state.collectedSales),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFF047857),
                            )
                            Text(
                                text = stringResource(DesignR.string.shop_collection_pending_label, state.pendingUdhaar),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFFBE123C),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.shop_avg_bill),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = Color(0xFF64748B),
                                )
                                Text(
                                    text = "₹${state.avgBill}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = Color(0xFF0F172A),
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.shop_total_disc),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = Color(0xFF64748B),
                                )
                                Text(
                                    text = "₹${state.totalDiscount}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = Color(0xFF0F172A),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopRegistrationFlashIntro(
    onProceedToForm: () -> Unit,
    onPageChanged: (Int, Boolean) -> Unit = { _, _ -> },
) {
    val dayLabels = stringResource(DesignR.string.shop_intro_v1_days).split(",")

    val slides = listOf(
        PosShowcaseSlide(
            eyebrow = stringResource(DesignR.string.shop_intro_slide1_badge),
            title = stringResource(DesignR.string.shop_intro_slide1_title),
            subtitle = stringResource(DesignR.string.shop_intro_slide1_desc),
            stageGradient = listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF064E3B)),
            eyebrowTextColor = Color(0xFFA7F3D0),
            eyebrowBgColor = Color(0xFF10B981).copy(alpha = 0.2f),
            eyebrowBorderColor = Color(0xFF34D399).copy(alpha = 0.35f),
            highlights = listOf(
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide1_chip1), PosIcons.PieChart),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide1_chip2), PosIcons.Banknote),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide1_chip3), PosIcons.Clock),
            ),
            visual = {
                ProfitMarginShowcaseVisual(
                    todayProfitLabel = stringResource(DesignR.string.shop_intro_v1_profit),
                    totalSalesLabel = stringResource(DesignR.string.shop_intro_v1_sales),
                    purchaseCostLabel = stringResource(DesignR.string.shop_intro_v1_cost),
                    dayLabels = dayLabels,
                )
            },
        ),
        PosShowcaseSlide(
            eyebrow = stringResource(DesignR.string.shop_intro_slide2_badge),
            title = stringResource(DesignR.string.shop_intro_slide2_title),
            subtitle = stringResource(DesignR.string.shop_intro_slide2_desc),
            stageGradient = listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF0F172A)),
            eyebrowTextColor = Color(0xFFE0E7FF),
            eyebrowBgColor = Color(0xFF818CF8).copy(alpha = 0.2f),
            eyebrowBorderColor = Color(0xFFA5B4FC).copy(alpha = 0.35f),
            highlights = listOf(
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide2_chip1), PosIcons.ReceiptIndianRupee),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide2_chip2), PosIcons.Package),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide2_chip3), PosIcons.Zap),
            ),
            visual = {
                PurchaseCatalogShowcaseVisual(
                    headerLabel = stringResource(DesignR.string.shop_intro_v2_header),
                    buyLabel = stringResource(DesignR.string.shop_intro_v2_buy),
                    sellLabel = stringResource(DesignR.string.shop_intro_v2_sell),
                )
            },
        ),
        PosShowcaseSlide(
            eyebrow = stringResource(DesignR.string.shop_intro_slide3_badge),
            title = stringResource(DesignR.string.shop_intro_slide3_title),
            subtitle = stringResource(DesignR.string.shop_intro_slide3_desc),
            stageGradient = listOf(Color(0xFF020617), Color(0xFF451A03), Color(0xFF0F172A)),
            eyebrowTextColor = Color(0xFFFDE68A),
            eyebrowBgColor = Color(0xFFF59E0B).copy(alpha = 0.2f),
            eyebrowBorderColor = Color(0xFFFCD34D).copy(alpha = 0.35f),
            highlights = listOf(
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide3_chip1), PosIcons.Zap),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide3_chip2), PosIcons.PieChart),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide3_chip3), PosIcons.Bell),
            ),
            visual = {
                TopSellingSkusShowcaseVisual(
                    headerLabel = stringResource(DesignR.string.shop_intro_v3_header),
                    liveRankLabel = stringResource(DesignR.string.shop_intro_v3_live),
                    itemSubtitles = listOf(
                        stringResource(DesignR.string.shop_intro_v3_sub1),
                        stringResource(DesignR.string.shop_intro_v3_sub2),
                        stringResource(DesignR.string.shop_intro_v3_sub3),
                    ),
                )
            },
        ),
        PosShowcaseSlide(
            eyebrow = stringResource(DesignR.string.shop_intro_slide4_badge),
            title = stringResource(DesignR.string.shop_intro_slide4_title),
            subtitle = stringResource(DesignR.string.shop_intro_slide4_desc),
            stageGradient = listOf(Color(0xFF042F2E), Color(0xFF064E3B), Color(0xFF0F172A)),
            eyebrowTextColor = Color(0xFFCCFBF1),
            eyebrowBgColor = Color(0xFF2DD4BF).copy(alpha = 0.2f),
            eyebrowBorderColor = Color(0xFF5EEAD4).copy(alpha = 0.35f),
            highlights = listOf(
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide4_chip1), PosIcons.BadgeCheck),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide4_chip2), PosIcons.Store),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide4_chip3), PosIcons.Receipt),
            ),
            visual = {
                VerifiedReceiptShowcaseVisual(
                    shopName = stringResource(DesignR.string.shop_intro_v4_shop),
                    verifiedLabel = stringResource(DesignR.string.shop_intro_v4_verified),
                    paidLabel = stringResource(DesignR.string.shop_intro_v4_paid),
                    totalLabel = stringResource(DesignR.string.shop_intro_v4_total),
                )
            },
        ),
        PosShowcaseSlide(
            eyebrow = stringResource(DesignR.string.shop_intro_slide5_badge),
            title = stringResource(DesignR.string.shop_intro_slide5_title),
            subtitle = stringResource(DesignR.string.shop_intro_slide5_desc),
            stageGradient = listOf(Color(0xFF1E1B4B), Color(0xFF3B0764), Color(0xFF020617)),
            eyebrowTextColor = Color(0xFFEDE9FE),
            eyebrowBgColor = Color(0xFFA78BFA).copy(alpha = 0.2f),
            eyebrowBorderColor = Color(0xFFC4B5FD).copy(alpha = 0.35f),
            highlights = listOf(
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide5_chip1), PosIcons.MapPin),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide5_chip2), PosIcons.Package),
                PosHighlightChip(stringResource(DesignR.string.shop_intro_slide5_chip3), PosIcons.ShieldCheck),
            ),
            visual = {
                LocalGrowthShowcaseVisual(
                    localityTitle = stringResource(DesignR.string.shop_intro_v5_locality),
                    localBuyersLabel = stringResource(DesignR.string.shop_intro_v5_buyers),
                    wholesaleLabel = stringResource(DesignR.string.shop_intro_v5_wholesale),
                    backupLabel = stringResource(DesignR.string.shop_intro_v5_backup),
                )
            },
        ),
    )

    PosFeatureOnboardingPager(
        slides = slides,
        nextLabel = stringResource(DesignR.string.shop_intro_next),
        finishLabel = stringResource(DesignR.string.shop_intro_start_cta),
        onFinish = onProceedToForm,
        onPageChanged = onPageChanged,
    )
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
    var addressLine1 by remember(state.shop) { mutableStateOf(state.shop.address.line1) }
    var addressLine2 by remember(state.shop) { mutableStateOf(state.shop.address.line2) }
    var city by remember(state.shop, state.draftCity, state.locationClearedTick) {
        mutableStateOf(
            if (state.locationClearedTick > 0) state.draftCity else state.draftCity.ifBlank { state.shop.address.city },
        )
    }
    var stateRegion by remember(state.shop, state.draftState, state.locationClearedTick) {
        mutableStateOf(
            if (state.locationClearedTick > 0) state.draftState else state.draftState.ifBlank { state.shop.address.state },
        )
    }
    var pincode by remember(state.shop, state.draftPincode, state.locationClearedTick) {
        mutableStateOf(
            if (state.locationClearedTick > 0) state.draftPincode else state.draftPincode.ifBlank { state.shop.address.pincode },
        )
    }
    var nameTouched by remember { mutableStateOf(false) }
    var nameHadFocus by remember { mutableStateOf(false) }
    var phoneTouched by remember { mutableStateOf(false) }
    var phoneHadFocus by remember { mutableStateOf(false) }
    var locationTouched by remember { mutableStateOf(false) }
    var line1Touched by remember { mutableStateOf(false) }
    var line1HadFocus by remember { mutableStateOf(false) }
    var cityTouched by remember { mutableStateOf(false) }
    var cityHadFocus by remember { mutableStateOf(false) }
    var stateTouched by remember { mutableStateOf(false) }
    var stateHadFocus by remember { mutableStateOf(false) }
    var pincodeTouched by remember { mutableStateOf(false) }
    var pincodeHadFocus by remember { mutableStateOf(false) }
    val phoneErrorMsg = stringResource(DesignR.string.shop_phone_required_error)
    val isPhotoValid = !state.draftPhotoPath.isNullOrBlank()
    val isNameValid = name.isNotBlank()
    val isPhoneValid = ValidationRules.isValidIndianMobile(phone)
    val isLine1Valid = addressLine1.isNotBlank()
    val isCityValid = city.isNotBlank()
    val isStateValid = stateRegion.isNotBlank()
    val isPincodeValid = pincode.filter { it.isDigit() }.length == 6
    val isGpsLatSet = state.draftLatitude != null
    val isGpsLngSet = state.draftLongitude != null
    val isGpsCaptured = isGpsLatSet && isGpsLngSet
    val requiredFilledCount = listOf(
        isPhotoValid, isNameValid, isPhoneValid,
        isLine1Valid, isCityValid, isStateValid, isPincodeValid,
        isGpsLatSet, isGpsLngSet,
    ).count { it }
    val isFormReady = requiredFilledCount == 9
    val progressTarget = (requiredFilledCount.toFloat() / 9f).coerceIn(0.06f, 1f)

    val animatedProgress by animateFloatAsState(targetValue = progressTarget, label = "shopFormProgress")
    val previewBitmap = remember(state.draftPhotoPath) {
        state.draftPhotoPath?.takeIf { File(it).exists() }?.let {
            runCatching { BitmapFactory.decodeFile(it)?.asImageBitmap() }.getOrNull()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onIntent(ShopIntent.ResetUnsavedDraft)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        // Static Live Receipt Header Preview Card (always pinned at top while form fields scroll below)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 6.dp)
                .spotlightTarget(PosSpotlightIds.SHOP_HERO_OR_PREVIEW),
        ) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = Color.Transparent,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF312E81)),
                                ),
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(DesignR.string.shop_form_preview_label),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                ),
                                color = Color(0xFFA5B4FC),
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (isFormReady) Color(0xFF10B981).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isFormReady) Color(0xFF34D399).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.2f),
                                ),
                            ) {
                                Text(
                                    text = if (isFormReady) {
                                        stringResource(DesignR.string.shop_form_ready_badge)
                                    } else {
                                        stringResource(DesignR.string.shop_form_step_progress, requiredFilledCount)
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = if (isFormReady) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(DailyPlazaRadii.lg))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(DailyPlazaRadii.lg)),
                            ) {
                                if (previewBitmap != null) {
                                    Image(
                                        bitmap = previewBitmap,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = PosIcons.Store,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                val displayNameTitle = toShopTitleCase(name.trim())
                                Text(
                                    text = displayNameTitle.ifBlank { stringResource(DesignR.string.shop_form_preview_placeholder) },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (displayNameTitle.isNotBlank()) Color.White else Color.White.copy(alpha = 0.55f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = PosIcons.PhoneCall,
                                        contentDescription = null,
                                        tint = Color(0xFFA5B4FC),
                                        modifier = Modifier.size(12.dp),
                                    )
                                    val cleanDigits = phone.filter { it.isDigit() }.takeLast(10)
                                    Text(
                                        text = if (cleanDigits.isNotBlank()) "+91 $cleanDigits" else "+91 ••••••••••",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFC7D2FE),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                val previewCityState = listOf(city.trim(), stateRegion.trim()).filter { it.isNotBlank() }.joinToString(", ")
                                val previewLocText = listOf(previewCityState, pincode.trim()).filter { it.isNotBlank() }.joinToString(" • ")
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = PosIcons.MapPin,
                                        contentDescription = null,
                                        tint = if (isGpsCaptured) Color(0xFF6EE7B7) else Color(0xFFFCD34D),
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = previewLocText.ifBlank {
                                            if (addressLine1.isNotBlank()) addressLine1.trim() else stringResource(DesignR.string.shop_form_missing_location)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (previewLocText.isNotBlank()) Color(0xFFC7D2FE) else Color(0xFFFDE68A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        // Slim animated completion progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedProgress)
                                    .clip(CircleShape)
                                    .background(if (isFormReady) Color(0xFF34D399) else Color(0xFF818CF8)),
                            )
                        }
                    }
                }
        }

        // Non-scrollable mandatory fields note pinned right below the preview card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(DesignR.string.shop_required_fields_note),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ext.errorDark,
                maxLines = 1,
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.shop.isRegistered) {
            item {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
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

        item {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 1. Shop Photo / Image Choose (FIRST)
                    val isPhotoDirtyError = false
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        RequiredFieldLabel(
                            text = stringResource(DesignR.string.shop_photo_section_label),
                            isFilled = isPhotoValid,
                            isDirty = false,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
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
                                    .height(136.dp)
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
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = PosIcons.Camera,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = stringResource(DesignR.string.shop_photo_retake),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                onClick = onPickPhoto,
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                color = if (isPhotoDirtyError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(
                                    1.25.dp,
                                    if (isPhotoDirtyError) MaterialTheme.colorScheme.error else ext.primaryBorder,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = PosIcons.Camera,
                                        contentDescription = null,
                                        tint = if (isPhotoDirtyError) ext.errorDark else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = stringResource(DesignR.string.shop_photo_capture_cta),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isPhotoDirtyError) ext.errorDark else MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            if (isPhotoDirtyError) {
                                Text(
                                    text = stringResource(DesignR.string.shop_err_photo_required),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(start = 12.dp),
                                )
                            }
                        }
                    }

                    // 2. Shop Name * (SECOND — Mandatory)
                    val isNameDirtyError = nameTouched && !isNameValid
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameTouched = true
                        },
                        label = {
                            RequiredFieldLabel(
                                text = stringResource(DesignR.string.shop_name_required_label),
                                isFilled = isNameValid,
                                isDirty = nameTouched,
                            )
                        },
                        placeholder = { Text(stringResource(DesignR.string.shop_name_hint)) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        singleLine = true,
                        isError = isNameDirtyError,
                        supportingText = if (isNameDirtyError) {
                            { Text(text = stringResource(DesignR.string.shop_err_name_required), color = MaterialTheme.colorScheme.error) }
                        } else null,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { f ->
                                if (f.isFocused) nameHadFocus = true
                                else if (nameHadFocus) nameTouched = true
                            },
                    )

                    // 3. Mobile Number * (THIRD — Mandatory)
                    val isPhoneDirtyError = phoneTouched && !isPhoneValid
                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it.filter { c -> c.isDigit() }.take(10)
                            phoneTouched = true
                        },
                        label = {
                            RequiredFieldLabel(
                                text = stringResource(DesignR.string.shop_phone_required_label),
                                isFilled = isPhoneValid,
                                isDirty = phoneTouched,
                            )
                        },
                        placeholder = { Text(stringResource(DesignR.string.shop_phone_hint)) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        isError = isPhoneDirtyError,
                        supportingText = if (isPhoneDirtyError) {
                            { Text(text = phoneErrorMsg, color = MaterialTheme.colorScheme.error) }
                        } else null,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { f ->
                                if (f.isFocused) phoneHadFocus = true
                                else if (phoneHadFocus) phoneTouched = true
                            },
                    )

                    // 4. Location Picker * (Mandatory — silently stores coordinates without showing raw lat/lng)
                    val isLocationDirtyError = locationTouched && !isGpsCaptured
                    RequiredFieldLabel(
                        text = stringResource(DesignR.string.shop_location_section_label),
                        isFilled = isGpsCaptured,
                        isDirty = locationTouched,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                    val locationSummary = listOf(city, stateRegion).filter { it.isNotBlank() }.joinToString(", ")
                    val hasLocation = locationSummary.isNotBlank() || pincode.isNotBlank()
                    if (state.isLocationLoading) {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, ext.primaryBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = stringResource(DesignR.string.shop_location_loading),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    } else if (hasLocation) {
                        Surface(
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = ext.successContainer,
                            border = BorderStroke(1.dp, ext.successBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = PosIcons.MapPin,
                                        contentDescription = null,
                                        tint = ext.successDark,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    val displayLoc = if (locationSummary.isNotBlank() && pincode.isNotBlank()) {
                                        "$locationSummary • $pincode"
                                    } else {
                                        locationSummary.ifBlank { pincode }
                                    }
                                    Text(
                                        text = displayLoc,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ext.successDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Surface(
                                    onClick = onRequestLocation,
                                    shape = RoundedCornerShape(DailyPlazaRadii.lg),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.primaryBorder),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .spotlightTarget(PosSpotlightIds.SHOP_FORM_LOCATION_BTN),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = PosIcons.Pencil,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = stringResource(DesignR.string.shop_change_location),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        city = ""
                                        stateRegion = ""
                                        pincode = ""
                                        locationTouched = true
                                        onIntent(ShopIntent.ClearLocation)
                                    },
                                    shape = RoundedCornerShape(DailyPlazaRadii.lg),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    border = BorderStroke(1.dp, ext.errorBorder),
                                    modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = PosIcons.Trash2,
                                            contentDescription = stringResource(DesignR.string.shop_remove_location),
                                            tint = ext.errorDark,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = stringResource(DesignR.string.shop_remove_location),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ext.errorDark,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            onClick = onRequestLocation,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (isLocationDirtyError) MaterialTheme.colorScheme.errorContainer else ext.warningContainer,
                            border = BorderStroke(
                                1.dp,
                                if (isLocationDirtyError) MaterialTheme.colorScheme.error else ext.warningBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = PosIcons.MapPin,
                                    contentDescription = null,
                                    tint = if (isLocationDirtyError) ext.errorDark else ext.warningDark,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(DesignR.string.shop_location_autofill),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isLocationDirtyError) ext.errorDark else ext.warningDark,
                                )
                            }
                        }
                    }
                    if (isLocationDirtyError) {
                        Text(
                            text = stringResource(DesignR.string.shop_err_location_required),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }

                    val isLine1DirtyError = line1Touched && !isLine1Valid
                    OutlinedTextField(
                        value = addressLine1,
                        onValueChange = {
                            addressLine1 = it
                            line1Touched = true
                        },
                        label = {
                            RequiredFieldLabel(
                                text = stringResource(DesignR.string.shop_address_line1_label),
                                isFilled = isLine1Valid,
                                isDirty = line1Touched,
                            )
                        },
                        placeholder = { Text(stringResource(DesignR.string.shop_address_line1_hint)) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        isError = isLine1DirtyError,
                        supportingText = if (isLine1DirtyError) {
                            { Text(text = stringResource(DesignR.string.shop_err_line1_required), color = MaterialTheme.colorScheme.error) }
                        } else null,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { f ->
                                if (f.isFocused) line1HadFocus = true
                                else if (line1HadFocus) line1Touched = true
                            },
                    )

                    OutlinedTextField(
                        value = addressLine2,
                        onValueChange = { addressLine2 = it },
                        label = { Text(stringResource(DesignR.string.shop_address_line2_label)) },
                        placeholder = { Text(stringResource(DesignR.string.shop_address_line2_hint)) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        singleLine = true,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val isCityDirtyError = cityTouched && !isCityValid
                    val isStateDirtyError = stateTouched && !isStateValid
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = city,
                            onValueChange = {
                                city = it
                                cityTouched = true
                            },
                            label = {
                                RequiredFieldLabel(
                                    text = stringResource(DesignR.string.shop_address_city_label),
                                    isFilled = isCityValid,
                                    isDirty = cityTouched,
                                )
                            },
                            placeholder = { Text(stringResource(DesignR.string.shop_address_city_hint)) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            isError = isCityDirtyError,
                            supportingText = if (isCityDirtyError) {
                                { Text(text = stringResource(DesignR.string.shop_err_city_required), color = MaterialTheme.colorScheme.error) }
                            } else null,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { f ->
                                    if (f.isFocused) cityHadFocus = true
                                    else if (cityHadFocus) cityTouched = true
                                },
                        )
                        OutlinedTextField(
                            value = stateRegion,
                            onValueChange = {
                                stateRegion = it
                                stateTouched = true
                            },
                            label = {
                                RequiredFieldLabel(
                                    text = stringResource(DesignR.string.shop_address_state_label),
                                    isFilled = isStateValid,
                                    isDirty = stateTouched,
                                )
                            },
                            placeholder = { Text(stringResource(DesignR.string.shop_address_state_hint)) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            isError = isStateDirtyError,
                            supportingText = if (isStateDirtyError) {
                                { Text(text = stringResource(DesignR.string.shop_err_state_required), color = MaterialTheme.colorScheme.error) }
                            } else null,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { f ->
                                    if (f.isFocused) stateHadFocus = true
                                    else if (stateHadFocus) stateTouched = true
                                },
                        )
                    }

                    val isPincodeDirtyError = pincodeTouched && !isPincodeValid
                    OutlinedTextField(
                        value = pincode,
                        onValueChange = {
                            pincode = it.filter { c -> c.isDigit() }.take(6)
                            pincodeTouched = true
                        },
                        label = {
                            RequiredFieldLabel(
                                text = stringResource(DesignR.string.shop_address_pincode_label),
                                isFilled = isPincodeValid,
                                isDirty = pincodeTouched,
                            )
                        },
                        placeholder = { Text(stringResource(DesignR.string.shop_address_pincode_hint)) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = isPincodeDirtyError,
                        supportingText = if (isPincodeDirtyError) {
                            { Text(text = stringResource(DesignR.string.shop_err_pincode_required), color = MaterialTheme.colorScheme.error) }
                        } else null,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { f ->
                                if (f.isFocused) pincodeHadFocus = true
                                else if (pincodeHadFocus) pincodeTouched = true
                            },
                    )
                }
            }
        }

        }

        // Sticky Bottom Bar matching BottomNavBar styling (flat surface + crisp 1dp divider, zero muddy shadow)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Button(
                    onClick = {
                        onIntent(
                            ShopIntent.SaveShopProfile(
                                name = name,
                                phone = phone,
                                address = PartyAddress(
                                    line1 = addressLine1,
                                    line2 = addressLine2,
                                    city = city,
                                    state = stateRegion,
                                    pincode = pincode,
                                ),
                            ),
                        )
                    },
                    enabled = isFormReady,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFormReady) ext.success else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            contentColor = if (isFormReady) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = if (isFormReady) 2.dp else 0.dp,
                            pressedElevation = 0.dp,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .spotlightTarget(PosSpotlightIds.SHOP_EDIT_OR_SAVE)
                            .testTag(PosTestTags.SHOP_SAVE_BTN),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(18.dp),
                        )
                    Text(
                        text = stringResource(if (state.shop.isRegistered) DesignR.string.shop_submit_edit else DesignR.string.shop_submit_register),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                    )
                }
            }
        }
    }

}

@Composable
private fun RequiredFieldLabel(
    text: String,
    isFilled: Boolean,
    isDirty: Boolean,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyMedium,
) {
    val cleanLabel = text.trimEnd().removeSuffix("*").trimEnd()
    val starColor = when {
        isFilled -> MaterialTheme.colorScheme.onSurface
        isDirty -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(
        text = buildAnnotatedString {
            append(cleanLabel)
            append(" ")
            withStyle(SpanStyle(color = starColor, fontWeight = FontWeight.Bold)) {
                append("*")
            }
        },
        style = style,
    )
}

private fun toShopTitleCase(raw: String): String =
    buildString(raw.length) {
        var capNext = true
        for (ch in raw) {
            if (ch.isWhitespace()) {
                capNext = true
                append(ch)
            } else if (capNext) {
                append(ch.titlecaseChar())
                capNext = false
            } else {
                append(ch)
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
    labelColor: Color = Color(0xFF64748B),
    labelWeight: FontWeight = FontWeight.Medium,
    amountColor: Color = Color(0xFF0F172A),
    subColor: Color = Color(0xFF94A3B8),
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = labelWeight,
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = amountColor,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
    labelColor: Color = Color(0xFF475569),
    valueColor: Color = Color(0xFF0F172A),
) {
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 6.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = valueColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogUpdateSheet(
    state: ShopUiState,
    isReadOnly: Boolean = false,
    onSaveItem: (CatalogItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.88f).dp
    var tab by remember { mutableIntStateOf(if (state.uncataloguedItems.isNotEmpty()) 0 else 1) }
    // formMode: null = list view, "promote" | "edit" | "add" = dedicated scrollable form
    var formMode by remember { mutableStateOf<String?>(null) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var itemName by remember { mutableStateOf("") }
    var itemVariant by remember { mutableStateOf("") }
    var itemBrand by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf("") }
    var itemMrp by remember { mutableStateOf("") }
    var itemRate by remember { mutableStateOf("") }
    var itemBuyRate by remember { mutableStateOf("") }
    var itemBarcode by remember { mutableStateOf("") }
    var itemIconKey by remember { mutableStateOf("bulb") }
    val variantOptions = remember(state.catalog) {
        state.catalog.mapNotNull { it.variant }.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    val brandOptions = remember(state.catalog) {
        state.catalog.mapNotNull { it.brand }.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    val categoryOptions = remember(state.catalog) {
        state.catalog.mapNotNull { it.category }.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    val categories = listOf(
        "bulb" to "Bulb",
        "tube" to "Tube / LED",
        "switch" to "Switch",
        "socket" to "Socket",
        "wire" to "Wire",
        "mcb" to "MCB",
        "fan" to "Fan",
        "tape" to "Tape",
        "pipe" to "Pipe",
        "electrical" to "Electrical",
        "box" to "General",
    )
    val genericNames = setOf("general item", "सामान्य आइटम")

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss, modifier = Modifier.heightIn(max = maxHeight)) {
        if (formMode != null) {
            val sellNum = itemRate.toIntOrNull() ?: 0
            val buyNum = if (itemBuyRate.isBlank()) null else itemBuyRate.toIntOrNull()
            val buyInvalid = buyNum != null && (buyNum <= 0 || (sellNum > 0 && buyNum > sellNum))
            val canSave = itemName.isNotBlank() && sellNum > 0 && !buyInvalid
            val formTitleRes = when (formMode) {
                "promote" -> DesignR.string.catalog_form_promote_title
                "edit" -> DesignR.string.catalog_form_edit_title
                else -> DesignR.string.catalog_form_add_title
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(formTitleRes),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = Color(0xFF0F172A),
                            )
                            Text(
                                text = stringResource(DesignR.string.catalog_form_subtitle),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = Color(0xFF64748B),
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                            TextButton(
                                onClick = { formMode = null },
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.catalog_form_back),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color(0xFF4338CA),
                                )
                            }
                        }
                    }
                }
                item {
                    PosSheetInlineHelpCard(
                        visible = showSheetHelp,
                        title = stringResource(DesignR.string.tutorial_ss_step2_title),
                        description = stringResource(DesignR.string.tutorial_ss_step2_desc),
                        tip = stringResource(DesignR.string.tutorial_ss_step2_tip),
                        spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.CATALOG_UPDATE),
                        tourCtaLabel = stringResource(DesignR.string.sheet_cta_shop_list),
                        onDismiss = { showSheetHelp = false },
                    )
                }

                // Top Primary Fields: Name + Variant side-by-side, then Sale Price *
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        OutlinedTextField(
                            value = itemName,
                            onValueChange = { itemName = it },
                            label = { Text(stringResource(DesignR.string.item_name_required_label)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.2f),
                        )
                        TypeAheadSelectField(
                            value = itemVariant,
                            onValueChange = { itemVariant = it },
                            options = variantOptions,
                            label = stringResource(DesignR.string.catalog_item_variant),
                            placeholder = stringResource(DesignR.string.variant_hint),
                            modifier = Modifier.weight(0.95f),
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = itemRate,
                        onValueChange = { itemRate = it.filter { c -> c.isDigit() } },
                        label = { Text(stringResource(DesignR.string.sale_price_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Single Grouped Optional Details Card (All optional fields inside ONE bordered card)
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.optional_details_label),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF475569),
                            )
                            HorizontalDivider(color = Color(0xFFE2E8F0))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = itemMrp,
                                    onValueChange = { itemMrp = it.filter { c -> c.isDigit() } },
                                    label = { Text(stringResource(DesignR.string.catalog_item_mrp)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = itemBuyRate,
                                    onValueChange = { itemBuyRate = it.filter { c -> c.isDigit() } },
                                    label = {
                                        Text(
                                            sellNum.takeIf { it > 0 }?.let { "Buy ≤₹$it" }
                                                ?: stringResource(DesignR.string.catalog_item_buy_rate),
                                        )
                                    },
                                    isError = buyInvalid,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (buyInvalid && sellNum > 0) {
                                Text(
                                    text = stringResource(DesignR.string.catalog_buy_invalid_range, sellNum),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color(0xFFDC2626),
                                )
                            }
                            TypeAheadSelectField(
                                value = itemBrand,
                                onValueChange = { itemBrand = it },
                                options = brandOptions,
                                label = stringResource(DesignR.string.brand_label),
                                placeholder = stringResource(DesignR.string.brand_hint),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            TypeAheadSelectField(
                                value = itemCategory,
                                onValueChange = { itemCategory = it },
                                options = categoryOptions,
                                label = stringResource(DesignR.string.category_label),
                                placeholder = stringResource(DesignR.string.category_hint),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = itemBarcode,
                                onValueChange = { itemBarcode = it.filter { c -> c.isDigit() } },
                                label = { Text(stringResource(DesignR.string.catalog_item_barcode)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(DesignR.string.icon_picker_label),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFF334155),
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { (key, catLabel) ->
                                val selected = key == itemIconKey
                                Surface(
                                    onClick = { itemIconKey = key },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) Color(0xFFEEF2FF) else Color.White,
                                    border = BorderStroke(
                                        if (selected) 2.dp else 1.dp,
                                        if (selected) Color(0xFF4F46E5) else Color(0xFFE2E8F0),
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        ProductThumbnail(iconKey = key, contentDescription = catLabel, size = 28.dp)
                                        Text(
                                            text = catLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                            ),
                                            color = if (selected) Color(0xFF4338CA) else Color(0xFF334155),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (canSave) {
                                onSaveItem(
                                    CatalogItem(
                                        itemId = editingId ?: UUID.randomUUID().toString(),
                                        name = itemName.trim(),
                                        variant = ValidationRules.formatVariantSpec(itemVariant),
                                        barcode = itemBarcode.trim().ifBlank { null },
                                        mrp = itemMrp.toIntOrNull(),
                                        rate = sellNum,
                                        buyRate = buyNum,
                                        brand = itemBrand.trim().ifBlank { null },
                                        category = itemCategory.trim().ifBlank { null },
                                        iconKey = itemIconKey,
                                    ),
                                )
                                formMode = null
                                editingId = null
                                tab = 1
                            }
                        },
                        enabled = canSave,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4F46E5),
                            disabledContainerColor = Color(0xFFE2E8F0),
                            disabledContentColor = Color(0xFF94A3B8),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .alpha(if (isReadOnly) 0.45f else 1f),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.catalog_form_save_cta),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = if (canSave) Color.White else Color(0xFF94A3B8),
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.catalog_sheet_title),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = Color(0xFF0F172A),
                        )
                        Text(
                            text = stringResource(DesignR.string.catalog_sheet_subtitle),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Color(0xFF64748B),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.close),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFF64748B),
                            )
                        }
                    }
                }
                PosSheetInlineHelpCard(
                    visible = showSheetHelp,
                    title = stringResource(DesignR.string.tutorial_ss_step2_title),
                    description = stringResource(DesignR.string.tutorial_ss_step2_desc),
                    tip = stringResource(DesignR.string.tutorial_ss_step2_tip),
                    spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.CATALOG_UPDATE),
                    tourCtaLabel = stringResource(DesignR.string.sheet_cta_shop_list),
                    onDismiss = { showSheetHelp = false },
                )

                // Segmented Tabs (1:1 Prototype)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            0 to stringResource(DesignR.string.catalog_tab_new, state.uncataloguedItems.size),
                            1 to stringResource(DesignR.string.catalog_tab_mine, state.catalog.size),
                        ).forEach { (idx, label) ->
                            val isSelected = tab == idx
                            Surface(
                                onClick = { tab = idx },
                                shape = RoundedCornerShape(9.dp),
                                color = if (isSelected) Color.White else Color.Transparent,
                                shadowElevation = if (isSelected) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 42.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = if (isSelected) Color(0xFF4338CA) else Color(0xFF475569),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                if (tab == 0) {
                    if (state.uncataloguedItems.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFECFDF5),
                            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.catalog_uncat_all_saved),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFF065F46),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 18.dp),
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.catalog_uncat_info_banner),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 17.sp,
                                ),
                                color = Color(0xFF78350F),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                        LazyColumn(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(state.uncataloguedItems) { row ->
                                val isGeneric = row.itemName.trim().lowercase() in genericNames
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = row.itemName,
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                    ),
                                                    color = Color(0xFF0F172A),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (isGeneric) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = Color(0xFFFEF3C7),
                                                    ) {
                                                        Text(
                                                            text = stringResource(DesignR.string.catalog_needs_name_badge),
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 10.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                            ),
                                                            color = Color(0xFF78350F),
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = stringResource(
                                                    DesignR.string.catalog_uncat_pcs_sold,
                                                    row.rate,
                                                    row.soldCount,
                                                ),
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                                color = Color(0xFF64748B),
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                editingId = null
                                                itemName = if (isGeneric) "" else row.itemName
                                                itemVariant = ""
                                                itemBrand = ""
                                                itemCategory = ""
                                                itemMrp = ""
                                                itemRate = row.rate.toString()
                                                itemBuyRate = ""
                                                itemBarcode = ""
                                                itemIconKey = "bulb"
                                                formMode = "promote"
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 42.dp),
                                        ) {
                                            Text(
                                                text = stringResource(DesignR.string.catalog_save_item_cta),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = Color.White,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Tab 1: My Catalog
                    Surface(
                        onClick = {
                            editingId = null
                            itemName = ""
                            itemVariant = ""
                            itemBrand = ""
                            itemCategory = ""
                            itemMrp = ""
                            itemRate = ""
                            itemBuyRate = ""
                            itemBarcode = ""
                            itemIconKey = "bulb"
                            formMode = "add"
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEEF2FF),
                        border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 12.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.catalog_add_new_cta),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFF4338CA),
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.catalog, key = { it.itemId }) { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ProductThumbnail(iconKey = item.iconKey, contentDescription = item.name, size = 38.dp)
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = Color(0xFF0F172A),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        val priceText = if (item.buyRate != null) {
                                            stringResource(DesignR.string.catalog_row_sell_buy, item.rate, item.buyRate!!)
                                        } else {
                                            stringResource(DesignR.string.catalog_row_sell_only, item.rate)
                                        }
                                        Text(
                                            text = priceText,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = Color(0xFF64748B),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            editingId = item.itemId
                                            itemName = item.name
                                            itemVariant = item.variant.orEmpty()
                                            itemBrand = item.brand.orEmpty()
                                            itemCategory = item.category.orEmpty()
                                            itemMrp = item.mrp?.toString().orEmpty()
                                            itemRate = item.rate.toString()
                                            itemBuyRate = item.buyRate?.toString().orEmpty()
                                            itemBarcode = item.barcode.orEmpty()
                                            itemIconKey = item.iconKey
                                            formMode = "edit"
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        ) {
                                            Text(
                                                text = stringResource(DesignR.string.edit),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = Color(0xFF334155),
                                            )
                                        }
                                    }
                                }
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
    isReadOnly: Boolean = false,
    onSave: (Map<String, Int>) -> Unit,
    onDismiss: () -> Unit,
) {
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.86f).dp
    val edits = remember(catalog) {
        mutableStateMapOf<String, String>().apply {
            catalog.forEach { put(it.itemId, it.buyRate?.toString().orEmpty()) }
        }
    }
    val hasInvalid = catalog.any { item ->
        val raw = edits[item.itemId].orEmpty()
        val buyVal = if (raw.isBlank()) null else raw.toIntOrNull()
        buyVal != null && (buyVal <= 0 || buyVal > item.rate)
    }

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss, modifier = Modifier.heightIn(max = maxHeight)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(DesignR.string.purchase_rates_title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = Color(0xFF0F172A),
                    )
                    Text(
                        text = stringResource(DesignR.string.purchase_rates_subtitle),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color(0xFF64748B),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.close),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFF64748B),
                        )
                    }
                }
            }
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_ss_step3_title),
                description = stringResource(DesignR.string.tutorial_ss_step3_desc),
                tip = stringResource(DesignR.string.tutorial_ss_step3_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.PURCHASE_RATES),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_shop_list),
                onDismiss = { showSheetHelp = false },
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .spotlightTarget(PosSpotlightIds.SHEET_SHOP_LIST),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(catalog, key = { it.itemId }) { item ->
                    val raw = edits[item.itemId].orEmpty()
                    val buyVal = if (raw.isBlank()) null else raw.toIntOrNull()
                    val isInvalid = buyVal != null && (buyVal <= 0 || buyVal > item.rate)
                    val profit = if (buyVal != null && !isInvalid) (item.rate - buyVal) else null
                    val pct = if (profit != null && item.rate > 0) {
                        PricingRules.calculateMarginPct(item.rate, buyVal!!)
                    } else null

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isInvalid) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            1.dp,
                            if (isInvalid) Color(0xFFFDA4AF) else Color(0xFFE2E8F0),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color(0xFF0F172A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val sellPrefix = stringResource(DesignR.string.purchase_rates_sell)
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = Color(0xFF64748B))) {
                                            append(sellPrefix)
                                        }
                                        withStyle(SpanStyle(color = Color(0xFF334155), fontWeight = FontWeight.Bold)) {
                                            append("₹${item.rate}")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                )
                                when {
                                    isInvalid -> {
                                        Text(
                                            text = stringResource(DesignR.string.purchase_rates_range_error, item.rate),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = Color(0xFFDC2626),
                                        )
                                    }
                                    profit != null && pct != null -> {
                                        Text(
                                            text = stringResource(DesignR.string.purchase_rates_profit_line, profit, pct),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = Color(0xFF047857),
                                        )
                                    }
                                    else -> {
                                        Text(
                                            text = stringResource(DesignR.string.purchase_rates_max_hint, item.rate),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                            color = Color(0xFF94A3B8),
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = raw,
                                onValueChange = { edits[item.itemId] = it.filter { c -> c.isDigit() } },
                                prefix = {
                                    Text(
                                        text = "₹",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = Color(0xFF94A3B8),
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = "≤${item.rate}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                        color = Color(0xFF94A3B8),
                                    )
                                },
                                isError = isInvalid,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isInvalid) Color(0xFFBE123C) else Color(0xFF0F172A),
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    errorContainerColor = Color.White,
                                    focusedBorderColor = Color(0xFF4F46E5),
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    errorBorderColor = Color(0xFFFB7185),
                                ),
                                modifier = Modifier.width(104.dp),
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val map = catalog.mapNotNull { item ->
                        val v = edits[item.itemId]?.toIntOrNull()
                        if (v != null && v in 1..item.rate) item.itemId to v else null
                    }.toMap()
                    onSave(map)
                },
                enabled = !hasInvalid,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4F46E5),
                    disabledContainerColor = Color(0xFFE2E8F0),
                    disabledContentColor = Color(0xFF94A3B8),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .alpha(if (isReadOnly) 0.45f else 1f),
            ) {
                Text(
                    text = stringResource(DesignR.string.purchase_rates_save_cta),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = if (!hasInvalid) Color.White else Color(0xFF94A3B8),
                )
            }
        }
    }
}

@Composable
private fun TopSellingFlatRow(
    rank: Int,
    item: TopSellingItem,
    sharePct: Int,
    isFirst: Boolean,
    isLast: Boolean,
) {
    val badgeBg = when {
        rank == 1 -> Color(0xFFFEF3C7)
        rank <= 3 -> Color(0xFFEEF2FF)
        else -> Color(0xFFF1F5F9)
    }
    val badgeFg = when {
        rank == 1 -> Color(0xFF92400E)
        rank <= 3 -> Color(0xFF4338CA)
        else -> Color(0xFF475569)
    }
    val topPad = if (isFirst) 2.dp else 10.dp
    val bottomPad = if (isLast) 2.dp else 10.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topPad, bottom = bottomPad),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBg,
                ) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = badgeFg,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(DesignR.string.shop_top_selling_sold_unit, item.qty),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = Color(0xFF4338CA),
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFCBD5E1),
                )
                Text(
                    text = "₹${item.revenue}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color(0xFF334155),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LinearProgressIndicator(
                progress = { (sharePct / 100f).coerceIn(0.03f, 1f) },
                color = Color(0xFF6366F1),
                trackColor = Color(0xFFF1F5F9),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape),
            )
            Text(
                text = "${sharePct}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color(0xFF64748B),
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.width(32.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopSellingItemsSheet(
    items: List<TopSellingItem>,
    totalSoldUnits: Int,
    onDismiss: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    val rankedItems = remember(items) { items.mapIndexed { idx, it -> (idx + 1) to it } }
    val filtered = remember(rankedItems, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) rankedItems else rankedItems.filter { (_, it) -> it.name.lowercase().contains(q) }
    }

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(DesignR.string.shop_top_selling_sheet_title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = Color(0xFF0F172A),
                    )
                    Text(
                        text = stringResource(
                            DesignR.string.shop_top_selling_sheet_subtitle,
                            items.size,
                            totalSoldUnits,
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                        ),
                        color = Color(0xFF64748B),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.close),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF64748B),
                        )
                    }
                }
            }
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_ss_step4_title),
                description = stringResource(DesignR.string.tutorial_ss_step4_desc),
                tip = stringResource(DesignR.string.tutorial_ss_step4_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.TOP_SELLING),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_shop_list),
                onDismiss = { showSheetHelp = false },
            )

            PosSearchTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = stringResource(DesignR.string.shop_top_selling_search_hint),
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_SHOP_LIST),
            )

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(DesignR.string.shop_top_selling_no_match),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                ) {
                    items(filtered, key = { (rank, it) -> "${rank}_${it.name}" }) { (rank, item) ->
                        val sharePct = if (totalSoldUnits > 0) {
                            ((item.qty * 100.0) / totalSoldUnits).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }
                        TopSellingFlatRow(
                            rank = rank,
                            item = item,
                            sharePct = sharePct,
                            isFirst = rank == filtered.first().first,
                            isLast = rank == filtered.last().first,
                        )
                        if (rank != filtered.last().first) {
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }
        }
    }
}
