package com.example.traders.feature.shops

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.formatPlain
import com.example.traders.core.util.toAmount
import com.example.traders.data.model.Shop
import com.example.traders.data.model.ShopForm
import com.example.traders.feature.shops.constants.ShopStrings
import com.example.traders.ui.theme.AppColors

/** Add / Edit Delivery Point form (same fields and checks as the web). */
@Composable
fun ShopFormDialog(
    editing: Shop?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (ShopForm) -> Unit
) {
    var name by remember { mutableStateOf(editing?.name.orEmpty()) }
    var owner by remember { mutableStateOf(editing?.owner.orEmpty()) }
    var phone by remember { mutableStateOf(editing?.phone.orEmpty()) }
    var location by remember { mutableStateOf(editing?.location.orEmpty()) }
    var extraRate by remember { mutableStateOf(editing?.extraRate?.let { formatPlain(it) } ?: AppStrings.ZERO) }
    var isActive by remember { mutableStateOf(editing?.isActive ?: true) }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }

    fun validate(): Boolean {
        val e = mutableMapOf<String, String>()
        if (name.isBlank()) e[FIELD_NAME] = ShopStrings.ERR_NAME
        if (owner.isBlank()) e[FIELD_OWNER] = ShopStrings.ERR_OWNER
        if (phone.isBlank()) e[FIELD_PHONE] = ShopStrings.ERR_PHONE_EMPTY
        else if (phone.length < 10) e[FIELD_PHONE] = ShopStrings.ERR_PHONE_SHORT
        errors = e
        return e.isEmpty()
    }

    AppDialog(
        title = if (editing != null) ShopStrings.EDIT_TITLE else ShopStrings.ADD_TITLE,
        subtitle = ShopStrings.FORM_SUBTITLE,
        onDismiss = onDismiss,
        footer = {
            AppButton(AppStrings.CANCEL, onDismiss, style = ButtonStyle.Outline, modifier = Modifier.weight(1f))
            AppButton(
                text = if (editing != null) ShopStrings.SAVE_EDIT else ShopStrings.SAVE_NEW,
                onClick = {
                    if (validate()) {
                        onSave(
                            ShopForm(
                                id = editing?.id,
                                shopNo = editing?.shopNo,
                                name = name.trim(),
                                owner = owner.trim(),
                                phone = phone.trim(),
                                location = location.trim(),
                                extraRate = extraRate.toAmount(),
                                isActive = isActive
                            )
                        )
                    }
                },
                loading = isSaving,
                modifier = Modifier.weight(2f)
            )
        }
    ) {
        Column {
            FieldLabel(ShopStrings.NAME_LABEL, required = true)
            AppTextField(
                value = name,
                onValueChange = { name = it; errors = errors - FIELD_NAME },
                placeholder = ShopStrings.NAME_HINT,
                leadingIcon = Icons.Outlined.Storefront,
                error = errors[FIELD_NAME]
            )
        }
        Column {
            FieldLabel(ShopStrings.OWNER_LABEL, required = true)
            AppTextField(
                value = owner,
                onValueChange = { owner = it; errors = errors - FIELD_OWNER },
                placeholder = ShopStrings.OWNER_HINT,
                leadingIcon = Icons.Outlined.Person,
                error = errors[FIELD_OWNER]
            )
        }
        Column {
            FieldLabel(ShopStrings.PHONE_LABEL, required = true)
            AppTextField(
                value = phone,
                onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10); errors = errors - FIELD_PHONE },
                placeholder = ShopStrings.PHONE_HINT,
                leadingIcon = Icons.Outlined.Phone,
                prefix = ShopStrings.PHONE_PREFIX,
                keyboardType = KeyboardType.Phone,
                error = errors[FIELD_PHONE]
            )
        }
        Column {
            FieldLabel(ShopStrings.LOCATION_LABEL)
            AppTextField(
                value = location,
                onValueChange = { location = it },
                placeholder = ShopStrings.LOCATION_HINT,
                leadingIcon = Icons.Outlined.LocationOn
            )
        }
        Column {
            FieldLabel(ShopStrings.EXTRA_RATE_LABEL)
            AppTextField(
                value = extraRate,
                onValueChange = { extraRate = it.filter { c -> c.isDigit() || c == '.' } },
                placeholder = AppStrings.ZERO,
                leadingIcon = Icons.Outlined.CurrencyRupee,
                suffix = ShopStrings.PER_KG_SUFFIX,
                keyboardType = KeyboardType.Decimal
            )
            Spacer(Modifier.height(8.dp))
            val current = extraRate.toAmount()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShopStrings.EXTRA_RATE_CHIPS.forEach { value ->
                    FilterChip(
                        selected = current == value.toDouble(),
                        onClick = { extraRate = value.toString() },
                        label = {
                            Text(
                                if (value == 0) AppStrings.RUPEE + value else AppStrings.PLUS + AppStrings.RUPEE + value,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Primary,
                            selectedLabelColor = AppColors.OnPrimary
                        )
                    )
                }
            }
        }
        InfoBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ShopStrings.STATUS_LABEL, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                    Text(
                        if (isActive) ShopStrings.STATUS_ACTIVE_HINT else ShopStrings.STATUS_INACTIVE_HINT,
                        fontSize = 12.sp,
                        color = AppColors.TextSecondary
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            SegmentedSelector(
                options = listOf(true, false),
                selected = isActive,
                label = { if (it) ShopStrings.ACTIVE else ShopStrings.INACTIVE },
                onSelect = { isActive = it },
                selectedColor = { if (it) AppColors.Success else AppColors.Danger }
            )
        }
    }
}

private const val FIELD_NAME = "name"
private const val FIELD_OWNER = "owner"
private const val FIELD_PHONE = "phone"
