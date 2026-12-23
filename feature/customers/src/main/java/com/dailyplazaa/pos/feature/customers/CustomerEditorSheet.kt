package com.dailyplazaa.pos.feature.customers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosOutlinedTextField
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetInlineHelpCard
import com.dailyplazaa.pos.core.designsystem.components.PosSheetTourId
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.buildSheetSpotlightSteps
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.components.PosSheetCloseButton
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.rules.ValidationRules

/**
 * Shared Add / Edit Customer bottom sheet reused across :feature:customers and :feature:billing.
 * Automatically resets mobile verification status when an existing customer's phone number changes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerEditorSheet(
    existingCustomer: Customer?,
    initialName: String = "",
    initialPhone: String = "",
    forCredit: Boolean = false,
    onSaveNew: (name: String, phone: String, role: String, ageGroup: String) -> Unit,
    onSaveEdit: (Customer) -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    val isEditing = existingCustomer != null
    var name by remember(existingCustomer, initialName) { mutableStateOf(existingCustomer?.name ?: initialName) }
    var phone by remember(existingCustomer, initialPhone) { mutableStateOf(existingCustomer?.phone ?: initialPhone) }
    var role by remember(existingCustomer) { mutableStateOf(existingCustomer?.role?.ifBlank { "Male" } ?: "Male") }
    var ageGroup by remember(existingCustomer) { mutableStateOf(existingCustomer?.ageGroup?.ifBlank { "30-50" } ?: "30-50") }
    var formError by remember { mutableStateOf<String?>(null) }

    val nameRequiredError = stringResource(DesignR.string.customer_name_required_error)
    val phoneRequiredError = stringResource(DesignR.string.customer_phone_required_udhaar)
    val phoneInvalidError = stringResource(DesignR.string.customer_phone_invalid_error)

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, ext.primaryBorder),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isEditing) PosIcons.Pencil else PosIcons.UserRound,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                    Text(
                        text = stringResource(
                            if (isEditing) DesignR.string.customer_edit_sheet_title
                            else DesignR.string.customer_add_sheet_title,
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                    PosSheetCloseButton(onClick = onDismiss)
                }
            }
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_cs_step1_title),
                description = stringResource(DesignR.string.tutorial_cs_step1_desc),
                tip = stringResource(DesignR.string.tutorial_cs_step1_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.CUSTOMER_EDITOR),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_cust_edit),
                onDismiss = { showSheetHelp = false },
            )

            PosOutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    formError = null
                },
                label = stringResource(DesignR.string.customer_name_required_hint),
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_CUST_EDIT_FIELDS),
            )

            PosOutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it.filter { c -> c.isDigit() }.take(10)
                    formError = null
                },
                label = stringResource(
                    if (forCredit) DesignR.string.customer_phone_udhaar_hint
                    else DesignR.string.customer_phone_hint,
                ),
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_CUST_EDIT_MOBILE),
            )

            formError?.let {
                Text(
                    text = it,
                    color = ext.errorDark,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            // Who came? (3-column equal grid)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_CUST_EDIT_PROFILE),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(DesignR.string.customer_who_came_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ext.onSurfaceMuted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        "Male" to DesignR.string.customer_role_male,
                        "Female" to DesignR.string.customer_role_female,
                        "Shop" to DesignR.string.customer_role_shop,
                    ).forEach { (r, labelRes) ->
                        val active = role == r
                        Surface(
                            onClick = { role = r },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            // Age Group (2x2 equal grid)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.SHEET_CUST_EDIT_AGE),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(DesignR.string.customer_age_group_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ext.onSurfaceMuted,
                )
                val ageOptions = listOf(
                    "<15" to DesignR.string.customer_age_kid,
                    "15-30" to DesignR.string.customer_age_young,
                    "30-50" to DesignR.string.customer_age_mid,
                    "50+" to DesignR.string.customer_age_senior_plus,
                )
                ageOptions.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowItems.forEach { (age, labelRes) ->
                            val active = ageGroup == age
                            Surface(
                                onClick = { ageGroup = age },
                                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val digits = phone.filter { it.isDigit() }
                    when {
                        trimmedName.isBlank() -> formError = nameRequiredError
                        forCredit && !ValidationRules.isValidIndianMobile(digits) -> formError = phoneRequiredError
                        digits.isNotEmpty() && !ValidationRules.isValidIndianMobile(digits) -> formError = phoneInvalidError
                        else -> {
                            if (existingCustomer != null) {
                                val prevDigits = existingCustomer.phone.filter { it.isDigit() }.takeLast(10)
                                val phoneChanged = prevDigits != digits
                                onSaveEdit(
                                    existingCustomer.copy(
                                        name = trimmedName,
                                        phone = digits,
                                        role = role,
                                        ageGroup = ageGroup,
                                        isVerified = if (phoneChanged) false else existingCustomer.isVerified,
                                        verifiedAt = if (phoneChanged) null else existingCustomer.verifiedAt,
                                    ),
                                )
                            } else {
                                onSaveNew(trimmedName, digits, role, ageGroup)
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .spotlightTarget(PosSpotlightIds.SHEET_CUST_EDIT_SAVE),
            ) {
                Icon(
                    imageVector = if (isEditing) PosIcons.CircleCheck else PosIcons.UserPlus,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        if (isEditing) DesignR.string.customer_save_changes
                        else DesignR.string.customer_save_and_select,
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
