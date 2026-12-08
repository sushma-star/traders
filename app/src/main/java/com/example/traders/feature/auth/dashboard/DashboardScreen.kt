package com.example.traders.feature.auth.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.formatRupees
import com.example.traders.data.model.Shop
import com.example.traders.feature.auth.dashboard.constants.DashboardStrings
import com.example.traders.feature.main.AppTab
import com.example.traders.feature.main.AppUiState
import com.example.traders.feature.main.AppViewModel
import com.example.traders.feature.orders.TakeOrdersDialog
import com.example.traders.feature.payments.AddPaymentDialog
import com.example.traders.feature.payments.CollectPaymentsDialog
import com.example.traders.feature.payments.PaymentRow
import com.example.traders.feature.shops.ShopFormDialog
import com.example.traders.ui.theme.AppColors

@Composable
fun DashboardScreen(
    state: AppUiState,
    viewModel: AppViewModel,
    onNavigate: (AppTab) -> Unit,
    onOpenHistory: (String) -> Unit
) {
    val dashboard = remember(state.data) { buildDashboardState(state.data) }

    var showTakeOrder by remember { mutableStateOf(false) }
    var showCollect by remember { mutableStateOf(false) }
    var showAddShop by remember { mutableStateOf(false) }
    var payShop by remember { mutableStateOf<ShopDue?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.error?.let { item(key = "error") { ErrorBanner(text = it, onRetry = viewModel::refresh) } }

        // Header
        item(key = "header") {
            Column {
                Pill(
                    text = DateUtils.display(dashboard.today),
                    background = AppColors.PrimaryLight,
                    content = AppColors.PrimaryDark,
                    icon = Icons.Outlined.CalendarToday
                )
                Spacer(Modifier.height(8.dp))
                ScreenHeader(DashboardStrings.HEADING, DashboardStrings.SUBHEADING)
            }
        }

        // Quick actions
        item(key = "actions") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppButton(
                    text = AppStrings.TAKE_ORDER,
                    onClick = { showTakeOrder = true },
                    icon = Icons.Outlined.Inventory2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton(
                        text = DashboardStrings.COLLECT_PAYMENT,
                        onClick = { showCollect = true },
                        icon = Icons.Outlined.Payments,
                        style = ButtonStyle.Success,
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        text = AppStrings.ADD_SHOP,
                        onClick = { showAddShop = true },
                        icon = Icons.Outlined.AddBusiness,
                        style = ButtonStyle.Outline,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Overview cards
        item(key = "overview") {
            val hasDue = dashboard.totalDue > 0
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    label = DashboardStrings.PENDING_DUES,
                    value = formatRupees(dashboard.totalDue),
                    valueColor = if (hasDue) AppColors.Danger else AppColors.TextPrimary,
                    hint = if (hasDue) DashboardStrings.PENDING_HINT else DashboardStrings.ALL_CLEARED_HINT,
                    icon = Icons.Outlined.AccountBalanceWallet,
                    iconTint = if (hasDue) AppColors.Danger else AppColors.Success,
                    iconBackground = if (hasDue) AppColors.DangerLight else AppColors.SuccessLight
                )
                Row(
                    modifier = Modifier.height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        label = DashboardStrings.TODAY_COLLECTIONS,
                        value = formatRupees(dashboard.todayCollection),
                        valueColor = AppColors.Success,
                        hint = DashboardStrings.COLLECTIONS_HINT,
                        icon = Icons.Outlined.CurrencyRupee,
                        iconTint = AppColors.Success,
                        iconBackground = AppColors.SuccessLight,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    KpiCard(
                        label = DashboardStrings.TODAY_LOAD,
                        value = dashboard.todayLoadBoxes.toString() + " " + AppStrings.BOXES,
                        hint = DashboardStrings.LOAD_HINT,
                        icon = Icons.Outlined.Inventory2,
                        iconTint = AppColors.Warning,
                        iconBackground = AppColors.WarningLight,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }

        // Weighing progress
        item(key = "weighing") {
            val w = dashboard.weighing
            AppCard(onClick = { onNavigate(AppTab.Load) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Outlined.Scale, AppColors.Primary, AppColors.PrimaryLight, 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(DashboardStrings.WEIGHING_TITLE, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(
                            text = if (w.total == 0) DashboardStrings.NO_ORDERS_TODAY
                            else DashboardStrings.shopsDone(w.delivered, w.total, w.pending),
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                    LinkText(DashboardStrings.OPEN_LOAD) { onNavigate(AppTab.Load) }
                }
                if (w.total > 0) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = { w.percent / 100f },
                            modifier = Modifier.weight(1f).height(8.dp),
                            color = AppColors.Primary,
                            trackColor = AppColors.PrimaryLight,
                            strokeCap = StrokeCap.Round,
                            gapSize = 0.dp,
                            drawStopIndicator = {}
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(w.percent.toString() + AppStrings.PERCENT, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                    }
                }
            }
        }

        // Top balance shops
        item(key = "top_shops") {
            AppCard {
                SectionTitle(
                    title = DashboardStrings.TOP_BALANCE_TITLE,
                    icon = Icons.Outlined.ErrorOutline,
                    iconTint = AppColors.Danger,
                    count = dashboard.pendingShopsCount,
                    trailing = { LinkText(DashboardStrings.VIEW_ALL) { onNavigate(AppTab.Shops) } }
                )
                if (dashboard.topDueShops.isEmpty()) {
                    EmptyState(
                        title = DashboardStrings.ALL_DUES_CLEARED,
                        message = DashboardStrings.ALL_DUES_CLEARED_SUB,
                        icon = Icons.Outlined.CheckCircle,
                        background = AppColors.PrimarySoft,
                        borderColor = AppColors.PrimaryLight,
                        textColor = AppColors.PrimaryDark
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dashboard.topDueShops.forEach { item ->
                            key(item.shop.id.ifBlank { item.shop.name }) {
                                ShopDueRow(
                                    item = item,
                                    onHistory = { onOpenHistory(item.shop.name) },
                                    onCollect = { payShop = item }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent payments
        item(key = "recent_payments") {
            AppCard {
                SectionTitle(
                    title = DashboardStrings.RECENT_PAYMENTS_TITLE,
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    iconTint = AppColors.Primary,
                    trailing = { LinkText(DashboardStrings.ALL_PAYMENTS) { onNavigate(AppTab.Payments) } }
                )
                if (dashboard.recentPayments.isEmpty()) {
                    EmptyState(title = DashboardStrings.NO_PAYMENTS_TITLE, message = DashboardStrings.NO_PAYMENTS)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dashboard.recentPayments.forEach { payment ->
                            key(payment.id) { PaymentRow(payment = payment) }
                        }
                    }
                }
            }
        }

        item(key = "bottom_space") { Spacer(Modifier.height(4.dp)) }
    }

    // Dialogs
    if (showTakeOrder) {
        TakeOrdersDialog(
            data = state.data,
            isSaving = state.isSaving,
            onDismiss = { showTakeOrder = false },
            onSave = { date, boxes -> viewModel.saveOrdersBulk(date, boxes) { showTakeOrder = false } }
        )
    }
    if (showCollect) {
        CollectPaymentsDialog(
            data = state.data,
            isSaving = state.isSaving,
            onDismiss = { showCollect = false },
            onSave = { list -> viewModel.savePayments(list) { showCollect = false } }
        )
    }
    if (showAddShop) {
        ShopFormDialog(
            editing = null,
            isSaving = state.isSaving,
            onDismiss = { showAddShop = false },
            onSave = { form -> viewModel.saveShop(form) { showAddShop = false } }
        )
    }
    payShop?.let { item ->
        AddPaymentDialog(
            shopName = item.shop.name,
            due = item.due,
            isSaving = state.isSaving,
            onDismiss = { payShop = null },
            onSave = { payment -> viewModel.savePayments(listOf(payment)) { payShop = null } }
        )
    }
}

@Composable
private fun ShopDueRow(item: ShopDue, onHistory: () -> Unit, onCollect: () -> Unit) {
    val shop: Shop = item.shop
    AppCard(color = AppColors.SurfaceMuted, padding = 10.dp, onClick = onHistory) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ShopAvatar(shop.name, 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(shop.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = shop.owner.ifBlank { AppStrings.NO_OWNER } + AppStrings.DOT_SEPARATOR + shop.phone,
                    fontSize = 11.5.sp,
                    color = AppColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .widthIn(max = 140.dp)
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.DangerLight)
                ) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(item.barPercent / 100f).background(AppColors.Danger))
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(formatRupees(item.due), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.Danger)
                Spacer(Modifier.height(4.dp))
                AppButton(
                    text = DashboardStrings.COLLECT,
                    onClick = onCollect,
                    style = ButtonStyle.Success,
                    height = 30.dp
                )
            }
        }
    }
}

@Composable
fun LinkText(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
        Text(text, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Primary)
        Spacer(Modifier.width(2.dp))
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(14.dp))
    }
}
