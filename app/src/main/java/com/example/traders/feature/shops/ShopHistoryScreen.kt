package com.example.traders.feature.shops

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.ShareUtils
import com.example.traders.core.util.formatPlain
import com.example.traders.core.util.formatRupeesAbs
import com.example.traders.core.util.formatWeight
import com.example.traders.data.model.Order
import com.example.traders.data.model.Payment
import com.example.traders.data.model.Shop
import com.example.traders.feature.main.AppUiState
import com.example.traders.feature.main.AppViewModel
import com.example.traders.feature.orders.orderDescription
import com.example.traders.feature.payments.AddPaymentDialog
import com.example.traders.feature.payments.PaymentRow
import com.example.traders.feature.shops.constants.ShopStrings
import com.example.traders.ui.theme.AppColors

private enum class HistoryTab { Ledger, Orders, Payments }

/** One line of the running account (order = bill, payment = paid). */
private data class LedgerEntry(
    val key: String,
    val date: String,
    val isOrder: Boolean,
    val description: String,
    val billed: Double,
    val paid: Double,
    val balance: Double
)

/** Shop history: account summary, running ledger, orders and payments for one shop. */
@Composable
fun ShopHistoryScreen(
    shopName: String,
    state: AppUiState,
    viewModel: AppViewModel
) {
    val context = LocalContext.current
    val data = state.data
    val shop = data.shopByName(shopName) ?: Shop("", 0, shopName, "", "", "", 0.0, true)
    val summary = remember(data, shopName) { data.summaryOf(shop) }
    var tab by remember { mutableStateOf(HistoryTab.Ledger) }
    var dateFilter by remember { mutableStateOf("") }
    var paying by remember { mutableStateOf(false) }

    val shopOrders = remember(data, shopName) { data.orders.filter { it.point == shopName } }
    val shopPayments = remember(data, shopName) { data.payments.filter { it.point == shopName } }
    val ledger = remember(shopOrders, shopPayments) { buildLedger(shopOrders, shopPayments) }

    val ledgerShown = ledger.asReversed().filter { dateFilter.isBlank() || it.date == dateFilter }
    val ordersShown = shopOrders.sortedByDescending { it.date }.filter { dateFilter.isBlank() || it.date == dateFilter }
    val paymentsShown = shopPayments.filter { dateFilter.isBlank() || it.date == dateFilter }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Shop card
        item(key = "hero") {
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShopAvatar(shop.name, 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(shop.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(ShopStrings.OWNER_PREFIX + shop.owner.ifBlank { AppStrings.NOT_AVAILABLE }, fontSize = 12.5.sp, color = AppColors.TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Pill(
                            text = if (shop.extraRate > 0) ShopStrings.extraRateTag(formatPlain(shop.extraRate)) else ShopStrings.NORMAL_RATE_TAG,
                            background = if (shop.extraRate > 0) AppColors.WarningLight else AppColors.Tag,
                            content = if (shop.extraRate > 0) AppColors.Warning else AppColors.TagText
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                InfoBox(
                    background = if (summary.due > 0) AppColors.DangerSoft else AppColors.PrimarySoft,
                    borderColor = if (summary.due > 0) AppColors.DangerLight else AppColors.PrimaryLight
                ) {
                    Text(
                        if (summary.due > 0) ShopStrings.BALANCE_DUE else ShopStrings.ACCOUNT_CLEAR,
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary
                    )
                    Text(
                        formatRupeesAbs(summary.due),
                        fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
                        color = if (summary.due > 0) AppColors.Danger else AppColors.Success
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (shop.phone.isNotBlank()) {
                        AssistChip(
                            onClick = { ShareUtils.call(context, shop.phone) },
                            label = { Text(shop.phone, fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Outlined.Phone, null, Modifier.size(15.dp)) }
                        )
                    }
                    if (shop.location.isNotBlank()) {
                        AssistChip(
                            onClick = { ShareUtils.openMap(context, shop.location) },
                            label = { Text(shop.location, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Outlined.LocationOn, null, Modifier.size(15.dp)) }
                        )
                    }
                }
            }
        }

        // Actions
        item(key = "actions") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppButton(
                    text = AppStrings.ADD_PAYMENT,
                    onClick = { paying = true },
                    icon = Icons.Outlined.Payments,
                    style = ButtonStyle.Success,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    text = AppStrings.WHATSAPP,
                    onClick = { sendStatement(context, summary) },
                    icon = Icons.AutoMirrored.Outlined.Chat,
                    style = ButtonStyle.Soft,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // KPIs
        item(key = "kpis") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(ShopStrings.TOTAL_BILL, formatRupeesAbs(summary.totalBill), Icons.Outlined.Receipt, AppColors.Primary, AppColors.PrimaryLight,
                        modifier = Modifier.weight(1f).fillMaxHeight())
                    KpiCard(ShopStrings.TOTAL_PAID, formatRupeesAbs(summary.totalPaid), Icons.Outlined.Payments, AppColors.Success, AppColors.SuccessLight,
                        valueColor = AppColors.Success, modifier = Modifier.weight(1f).fillMaxHeight())
                }
                KpiCard(
                    label = ShopStrings.TOTAL_DELIVERED,
                    value = summary.totalBoxes.toString() + " " + AppStrings.BOXES,
                    hint = formatWeight(summary.totalWeight) + " " + AppStrings.KG,
                    icon = Icons.Outlined.Inventory2,
                    iconTint = AppColors.Warning,
                    iconBackground = AppColors.WarningLight
                )
            }
        }

        // Tabs + date filter
        item(key = "tabs") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SegmentedSelector(
                    options = HistoryTab.entries,
                    selected = tab,
                    label = {
                        when (it) {
                            HistoryTab.Ledger -> "${ShopStrings.TAB_LEDGER} (${ledgerShown.size})"
                            HistoryTab.Orders -> "${ShopStrings.TAB_ORDERS} (${ordersShown.size})"
                            HistoryTab.Payments -> "${ShopStrings.TAB_PAYMENTS} (${paymentsShown.size})"
                        }
                    },
                    onSelect = { tab = it }
                )
                DateField(
                    value = dateFilter,
                    onValueChange = { dateFilter = it },
                    placeholder = ShopStrings.FILTER_BY_DATE,
                    clearable = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        when (tab) {
            HistoryTab.Ledger -> if (ledgerShown.isEmpty()) {
                item(key = "empty_ledger") { EmptyState(AppStrings.NO_MATCHES, ShopStrings.noRecords(shop.name), Icons.AutoMirrored.Outlined.ReceiptLong) }
            } else {
                items(ledgerShown, key = { it.key }) { LedgerRow(it) }
            }

            HistoryTab.Orders -> if (ordersShown.isEmpty()) {
                item(key = "empty_orders") { EmptyState(AppStrings.NO_MATCHES, ShopStrings.noOrders(shop.name), Icons.Outlined.Inventory2) }
            } else {
                items(ordersShown, key = { "o_" + it.id }) { order ->
                    AppCard(color = AppColors.SurfaceMuted, padding = 10.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(DateUtils.display(order.date), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary)
                                Text(orderDescription(order), fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                            }
                            Text(formatRupeesAbs(order.totalBill), fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Primary)
                        }
                    }
                }
            }

            HistoryTab.Payments -> if (paymentsShown.isEmpty()) {
                item(key = "empty_payments") { EmptyState(AppStrings.NO_MATCHES, ShopStrings.noPayments(shop.name), Icons.Outlined.Payments) }
            } else {
                items(paymentsShown, key = { "p_" + it.id }) { PaymentRow(payment = it, showShop = false) }
            }
        }

        item(key = "bottom_space") { Spacer(Modifier.height(4.dp)) }
    }

    if (paying) {
        AddPaymentDialog(
            shopName = shop.name,
            due = summary.due,
            isSaving = state.isSaving,
            onDismiss = { paying = false },
            onSave = { payment -> viewModel.savePayments(listOf(payment)) { paying = false } }
        )
    }
}

@Composable
private fun LedgerRow(entry: LedgerEntry) {
    AppCard(color = AppColors.SurfaceMuted, padding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(DateUtils.display(entry.date), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary, modifier = Modifier.weight(1f))
            if (entry.isOrder) Pill(ShopStrings.TYPE_ORDER, AppColors.PrimaryLight, AppColors.PrimaryDark, icon = Icons.Outlined.Inventory2)
            else Pill(AppStrings.PAID, AppColors.SuccessLight, AppColors.Success, icon = Icons.Outlined.Payments)
        }
        Spacer(Modifier.height(4.dp))
        Text(entry.description, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
        HorizontalDivider(color = AppColors.Border, modifier = Modifier.padding(vertical = 6.dp))
        Row {
            Text(
                text = if (entry.billed > 0) ShopStrings.BILL_PREFIX + formatRupeesAbs(entry.billed)
                else ShopStrings.PAID_PREFIX + formatRupeesAbs(entry.paid),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (entry.billed > 0) AppColors.TextPrimary else AppColors.Success,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = ShopStrings.DUE_PREFIX + formatRupeesAbs(entry.balance),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (entry.balance > 0) AppColors.Danger else AppColors.Success
            )
        }
    }
}

/** Orders and payments by date with a running balance (oldest first). */
private fun buildLedger(orders: List<Order>, payments: List<Payment>): List<LedgerEntry> {
    data class Raw(val key: String, val date: String, val isOrder: Boolean, val description: String, val billed: Double, val paid: Double)

    val raw = orders.mapIndexed { i, o ->
        Raw("ord-" + o.id.ifBlank { i.toString() }, o.date, true, orderDescription(o), o.totalBill, 0.0)
    } + payments.mapIndexed { i, p ->
        Raw("tx-" + p.id.ifBlank { i.toString() }, p.date, false, ShopStrings.paidVia(p.mode), 0.0, p.amount)
    }
    var running = 0.0
    return raw.sortedBy { it.date }.map {
        running += it.billed - it.paid
        LedgerEntry(it.key, it.date, it.isOrder, it.description, it.billed, it.paid, running)
    }
}
