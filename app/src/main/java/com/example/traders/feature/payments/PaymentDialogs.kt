package com.example.traders.feature.payments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.constants.PaymentModes
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.formatPlain
import com.example.traders.core.util.formatRupees
import com.example.traders.core.util.formatRupeesAbs
import com.example.traders.core.util.toAmount
import com.example.traders.data.model.AppData
import com.example.traders.data.model.NewPayment
import com.example.traders.data.model.Payment
import com.example.traders.feature.payments.constants.PaymentStrings
import com.example.traders.feature.shops.constants.ShopStrings
import com.example.traders.ui.theme.AppColors
import kotlin.math.max

/** Colour pair for a payment mode badge (same as the web). */
fun modeColors(mode: String) = when (mode) {
    PaymentModes.CASH -> AppColors.SuccessLight to AppColors.Success
    PaymentModes.UPI -> AppColors.UpiLight to AppColors.Upi
    else -> AppColors.BankLight to AppColors.Bank
}

/** One payment line (used on Home, Payments and Shop History). */
@Composable
fun PaymentRow(payment: Payment, showShop: Boolean = true, onDelete: (() -> Unit)? = null) {
    val (modeBg, modeFg) = modeColors(payment.mode)
    AppCard(color = AppColors.SurfaceMuted, padding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showShop) ShopAvatar(payment.point, 36.dp)
            else IconBadge(Icons.Outlined.Payments, AppColors.Success, AppColors.SuccessLight, 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (showShop) payment.point else PaymentModes.label(payment.mode),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(DateUtils.display(payment.date), fontSize = 11.5.sp, color = AppColors.TextSecondary)
                    Spacer(Modifier.width(6.dp))
                    Pill(text = PaymentModes.shortLabel(payment.mode), background = modeBg, content = modeFg, fontSize = 10)
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = AppStrings.PLUS + formatRupees(payment.amount),
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppColors.Success
            )
            if (onDelete != null) {
                Spacer(Modifier.width(8.dp))
                RowIconButton(
                    icon = Icons.Outlined.Delete,
                    contentDescription = AppStrings.DELETE,
                    onClick = onDelete,
                    tint = AppColors.Danger,
                    background = AppColors.DangerSoft,
                    borderColor = AppColors.DangerLight
                )
            }
        }
    }
}

/** "Add Payment" for one shop (web: payment modal). */
@Composable
fun AddPaymentDialog(
    shopName: String,
    due: Double,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (NewPayment) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(PaymentModes.CASH) }
    var error by remember { mutableStateOf<String?>(null) }
    val amount = amountText.toAmount()
    val left = max(0.0, due - amount)

    AppDialog(
        title = AppStrings.ADD_PAYMENT,
        onDismiss = onDismiss,
        footer = {
            AppButton(AppStrings.CANCEL, onDismiss, style = ButtonStyle.Outline, modifier = Modifier.weight(1f))
            AppButton(
                text = PaymentStrings.SAVE_PAYMENT,
                onClick = {
                    if (amount <= 0) error = PaymentStrings.ERR_AMOUNT
                    else onSave(NewPayment(DateUtils.todayIso(), shopName, amount, mode))
                },
                icon = Icons.Outlined.Check,
                style = ButtonStyle.Success,
                loading = isSaving,
                modifier = Modifier.weight(2f)
            )
        }
    ) {
        InfoBox(background = AppColors.PrimarySoft, borderColor = AppColors.PrimaryLight) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LabelValue(PaymentStrings.SHOP_NAME_LABEL, shopName, modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(PaymentStrings.BALANCE_DUE, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary)
                    Text(
                        formatRupeesAbs(due),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (due > 0) AppColors.Danger else AppColors.Success
                    )
                }
            }
        }

        Column {
            FieldLabel(PaymentStrings.AMOUNT_PAID, trailing = if (due > 0) {
                {
                    TextButton(onClick = { amountText = formatPlain(due); error = null }, contentPadding = PaddingValues(0.dp)) {
                        Text(PaymentStrings.fillFull(formatRupeesAbs(due)), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Primary)
                    }
                }
            } else null)
            AppTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                placeholder = AppStrings.ZERO,
                keyboardType = KeyboardType.Decimal,
                prefix = AppStrings.RUPEE,
                error = error,
                bold = true
            )
            if (amount > 0 && due > 0) {
                Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Text(PaymentStrings.BALANCE_AFTER, fontSize = 12.sp, color = AppColors.TextSecondary, modifier = Modifier.weight(1f))
                    Text(
                        text = if (left == 0.0) PaymentStrings.PAID_FULL else formatRupeesAbs(left),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (left == 0.0) AppColors.Success else AppColors.TextPrimary
                    )
                }
            }
        }

        Column {
            FieldLabel(PaymentStrings.HOW_PAID)
            SegmentedSelector(
                options = PaymentModes.all,
                selected = mode,
                label = { PaymentModes.label(it) },
                onSelect = { mode = it }
            )
        }
    }
}

/** "Collect Payments (All Shops)": type the money next to each shop, save all at once. */
@Composable
fun CollectPaymentsDialog(
    data: AppData,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (List<NewPayment>) -> Unit
) {
    var date by remember { mutableStateOf(DateUtils.todayIso()) }
    var search by remember { mutableStateOf("") }
    var balanceOnly by remember { mutableStateOf(false) }
    var defaultMode by remember { mutableStateOf(PaymentModes.CASH) }
    val amounts = remember { mutableStateMapOf<String, String>() }
    val modes = remember { mutableStateMapOf<String, String>() }
    var error by remember { mutableStateOf<String?>(null) }

    val balances = remember(data) { data.balances() }
    val shops = remember(data, search, balanceOnly) {
        val q = search.trim().lowercase()
        data.shops
            .filter { !(balanceOnly && (balances[it.name] ?: 0.0) <= 0) }
            .filter {
                q.isEmpty() || it.shopNo.toString() == q || "#${it.shopNo}".contains(q) ||
                    it.name.lowercase().contains(q) || it.owner.lowercase().contains(q) || it.location.lowercase().contains(q)
            }
            .sortedByDescending { balances[it.name] ?: 0.0 }
    }
    val entered = amounts.filterValues { it.toAmount() > 0 }
    val total = entered.values.sumOf { it.toAmount() }

    AppDialog(
        title = PaymentStrings.COLLECT_TITLE,
        subtitle = PaymentStrings.COLLECT_SUBTITLE,
        onDismiss = onDismiss,
        scrollable = false,
        footer = {
            Column(modifier = Modifier.weight(1f)) {
                Text(PaymentStrings.paidShops(entered.size), fontSize = 12.sp, color = AppColors.TextSecondary)
                Text(formatRupees(total), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Success)
            }
            AppButton(
                text = PaymentStrings.savePayments(entered.size),
                onClick = {
                    val list = entered.map { (shop, value) ->
                        NewPayment(date, shop, value.toAmount(), modes[shop] ?: defaultMode)
                    }
                    if (list.isEmpty()) error = PaymentStrings.ERR_NO_AMOUNT else onSave(list)
                },
                style = ButtonStyle.Success,
                loading = isSaving,
                enabled = entered.isNotEmpty()
            )
        }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateField(value = date, onValueChange = { date = it }, modifier = Modifier.weight(1f))
            SelectField(
                options = PaymentModes.all.map { SelectOption(it, PaymentModes.label(it)) },
                selected = defaultMode,
                onSelect = { defaultMode = it },
                placeholder = PaymentStrings.DEFAULT_MODE,
                searchable = false,
                modifier = Modifier.weight(1f)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            SearchField(value = search, onValueChange = { search = it }, placeholder = AppStrings.SEARCH_SHOP, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = balanceOnly,
                onClick = { balanceOnly = !balanceOnly },
                label = { Text(PaymentStrings.BALANCE_ONLY, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.PrimaryLight,
                    selectedLabelColor = AppColors.PrimaryDark
                ),
                modifier = Modifier.height(FieldHeight)
            )
        }
        error?.let { ErrorBanner(it) }

        if (shops.isEmpty()) {
            EmptyState(
                title = AppStrings.NO_MATCHES,
                message = if (data.shops.isEmpty()) PaymentStrings.NO_SHOPS else PaymentStrings.NO_SHOPS_MATCH
            )
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(shops, key = { it.id.ifBlank { it.name } }) { shop ->
                    val balance = balances[shop.name] ?: 0.0
                    val value = amounts[shop.name].orEmpty()
                    val hasValue = value.toAmount() > 0
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasValue) AppColors.PrimarySoft else AppColors.Surface,
                        border = BorderStroke(1.5.dp, if (hasValue) AppColors.Primary else AppColors.Border)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ShopAvatar(shop.name, 34.dp)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ShopNoBadge(shop.shopNo)
                                        Spacer(Modifier.width(6.dp))
                                        Text(shop.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        text = if (balance > 0) PaymentStrings.balance(formatRupeesAbs(balance)) else ShopStrings.NO_BALANCE,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (balance > 0) AppColors.Danger else AppColors.Success
                                    )
                                }
                                if (balance > 0) {
                                    TextButton(onClick = { amounts[shop.name] = formatPlain(balance); error = null }) {
                                        Text(AppStrings.FULL, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.Primary)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                SelectField(
                                    options = PaymentModes.all.map { SelectOption(it, PaymentModes.shortLabel(it)) },
                                    selected = modes[shop.name] ?: defaultMode,
                                    onSelect = { modes[shop.name] = it },
                                    placeholder = PaymentStrings.DEFAULT_MODE,
                                    searchable = false,
                                    modifier = Modifier.weight(1f)
                                )
                                AppTextField(
                                    value = value,
                                    onValueChange = { amounts[shop.name] = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                                    placeholder = AppStrings.ZERO,
                                    keyboardType = KeyboardType.Decimal,
                                    prefix = AppStrings.RUPEE,
                                    bold = true,
                                    modifier = Modifier.weight(1.3f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
