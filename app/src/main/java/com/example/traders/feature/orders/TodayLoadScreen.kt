package com.example.traders.feature.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.formatPlain
import com.example.traders.core.util.formatRupees
import com.example.traders.core.util.formatWeight
import com.example.traders.core.util.toAmount
import com.example.traders.data.model.Order
import com.example.traders.feature.main.AppUiState
import com.example.traders.feature.main.AppViewModel
import com.example.traders.feature.orders.constants.OrderStrings
import com.example.traders.ui.theme.AppColors

/** Today's Load: pick a date, set the company rate, weigh and bill each shop's boxes. */
@Composable
fun TodayLoadScreen(state: AppUiState, viewModel: AppViewModel) {
    val context = LocalContext.current
    val data = state.data
    val today = remember { DateUtils.todayIso() }
    val yesterday = remember { DateUtils.yesterdayIso() }

    // Open on yesterday if today has no orders but yesterday still has work left (like the web)
    var date by rememberSaveable {
        val hasToday = data.orders.any { it.date == today }
        val yesterdayPending = data.orders.any { it.date == yesterday && (!it.isWeighed || !it.isBilled) }
        mutableStateOf(if (!hasToday && yesterdayPending) yesterday else today)
    }
    var search by rememberSaveable { mutableStateOf("") }
    var rateText by remember(date, data.dailyRates[date]) { mutableStateOf(data.dailyRates[date]?.let { formatPlain(it) } ?: "") }
    var rateError by remember { mutableStateOf<String?>(null) }
    val selectedIds = remember { mutableStateListOf<String>() }

    var showTakeOrder by remember { mutableStateOf(false) }
    var weighing by remember { mutableStateOf<Order?>(null) }
    var editing by remember { mutableStateOf<Order?>(null) }
    var deleting by remember { mutableStateOf<List<Order>?>(null) }

    LaunchedEffect(date) { selectedIds.clear() }

    val dayOrders = data.orders.filter { it.date == date }
    val visible = dayOrders
        .filter { search.isBlank() || it.point.lowercase().contains(search.trim().lowercase()) }
        .sortedBy { if (it.isWeighed) 1 else 0 }
    val totalBoxes = dayOrders.sumOf { it.boxes }
    val totalWeight = dayOrders.sumOf { it.weight }
    val totalBill = dayOrders.sumOf { it.totalBill }
    val unweighed = dayOrders.count { !it.isWeighed }
    val yesterdayPending = data.orders.count { it.date == yesterday && (!it.isWeighed || !it.isBilled) }
    val savedRate = data.dailyRates[date]
    val selectedOrders = visible.filter { it.id in selectedIds }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date choice
        item(key = "date") {
            AppCard {
                FieldLabel(OrderStrings.ORDER_DATE)
                SegmentedSelector(
                    options = listOf(today, yesterday),
                    selected = date,
                    label = {
                        if (it == today) "${OrderStrings.TODAY} (${DateUtils.display(it)})"
                        else "${OrderStrings.YESTERDAY} (${DateUtils.display(it)})" +
                            (if (yesterdayPending > 0 && date != yesterday) " • $yesterdayPending" else "")
                    },
                    onSelect = { date = it }
                )
                Spacer(Modifier.height(8.dp))
                DateField(value = date, onValueChange = { if (it.isNotBlank()) date = it }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                AppButton(
                    text = OrderStrings.TAKE_NEW_ORDERS,
                    onClick = { showTakeOrder = true },
                    icon = Icons.Outlined.Add,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Day summary
        item(key = "summary") {
            Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard(
                    label = OrderStrings.TOTAL_BOXES,
                    value = totalBoxes.toString(),
                    hint = "${dayOrders.size} ${AppStrings.shopsLabel(dayOrders.size)}",
                    icon = Icons.Outlined.Inventory2,
                    iconTint = AppColors.Primary,
                    iconBackground = AppColors.PrimaryLight,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                KpiCard(
                    label = OrderStrings.TOTAL_WEIGHT,
                    value = if (totalWeight > 0) formatWeight(totalWeight) + " " + AppStrings.KG else AppStrings.DASH,
                    hint = if (unweighed > 0) OrderStrings.left(unweighed) else null,
                    icon = Icons.Outlined.Scale,
                    iconTint = AppColors.Orange,
                    iconBackground = AppColors.OrangeLight,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                KpiCard(
                    label = OrderStrings.TOTAL_BILL,
                    value = if (totalBill > 0) formatRupees(totalBill) else AppStrings.DASH,
                    valueColor = AppColors.Success,
                    icon = Icons.Outlined.CurrencyRupee,
                    iconTint = AppColors.Success,
                    iconBackground = AppColors.SuccessLight,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }

        // Company rate
        item(key = "rate") {
            AppCard(color = AppColors.PrimarySoft, borderColor = AppColors.PrimaryLight) {
                Text(
                    "${OrderStrings.COMPANY_RATE} (${DateUtils.display(date)})",
                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary
                )
                Text(
                    text = savedRate?.let { OrderStrings.savedRate(formatPlain(it)) } ?: OrderStrings.RATE_HINT,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (savedRate != null) AppColors.Success else AppColors.TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(
                        value = rateText,
                        onValueChange = { rateText = it.filter { c -> c.isDigit() || c == '.' }; rateError = null },
                        placeholder = OrderStrings.RATE_PLACEHOLDER,
                        keyboardType = KeyboardType.Decimal,
                        prefix = AppStrings.RUPEE,
                        suffix = AppStrings.PER_KG,
                        error = rateError,
                        bold = true,
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        text = OrderStrings.SAVE_RATE,
                        onClick = {
                            val rate = rateText.toAmount()
                            if (rate <= 0) rateError = OrderStrings.ENTER_RATE
                            else viewModel.saveDailyRate(date, rate)
                        },
                        icon = Icons.Outlined.Check,
                        style = ButtonStyle.Dark,
                        loading = state.isSaving,
                        height = FieldHeight
                    )
                }
            }
        }

        // Search + bulk select
        if (dayOrders.isNotEmpty()) {
            item(key = "search") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SearchField(value = search, onValueChange = { search = it }, placeholder = AppStrings.SEARCH_SHOP)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(OrderStrings.showing(visible.size), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            val ids = visible.map { it.id }
                            if (selectedIds.containsAll(ids)) selectedIds.removeAll(ids) else ids.forEach { if (it !in selectedIds) selectedIds.add(it) }
                        }) {
                            Text(OrderStrings.SELECT_ALL, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Primary)
                        }
                    }
                }
            }
        }
        if (selectedOrders.isNotEmpty()) {
            item(key = "selection") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppColors.DangerSoft,
                    border = BorderStroke(1.dp, AppColors.DangerLight)
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(OrderStrings.selected(selectedOrders.size), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = AppColors.Danger, modifier = Modifier.weight(1f))
                        TextButton(onClick = { selectedIds.clear() }) { Text(AppStrings.CLEAR, color = AppColors.TextSecondary) }
                        AppButton(
                            text = OrderStrings.deleteSelected(selectedOrders.size),
                            onClick = { deleting = selectedOrders },
                            icon = Icons.Outlined.Delete,
                            style = ButtonStyle.Danger,
                            height = 36.dp
                        )
                    }
                }
            }
        }

        // Orders
        if (visible.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = OrderStrings.noOrdersFor(DateUtils.display(date)),
                    message = OrderStrings.NO_ORDERS_HINT,
                    icon = Icons.Outlined.Inventory2,
                    actionText = OrderStrings.TAKE_NEW_ORDERS,
                    onAction = { showTakeOrder = true }
                )
            }
        } else {
            itemsIndexed(visible, key = { _, o -> o.id }) { index, order ->
                OrderCard(
                    order = order,
                    shop = data.shopByName(order.point),
                    showDate = false,
                    index = index + 1,
                    selectable = true,
                    selected = order.id in selectedIds,
                    onToggleSelect = { if (order.id in selectedIds) selectedIds.remove(order.id) else selectedIds.add(order.id) },
                    onWeigh = { weighing = order },
                    onSendBill = { sendBill(context, order, data.shopByName(order.point)) },
                    onEdit = { editing = order },
                    onDelete = { deleting = listOf(order) }
                )
            }
        }

        item(key = "bottom_space") { Spacer(Modifier.height(4.dp)) }
    }

    // Dialogs
    if (showTakeOrder) {
        TakeOrdersDialog(
            data = data,
            isSaving = state.isSaving,
            onDismiss = { showTakeOrder = false },
            onSave = { d, boxes ->
                viewModel.saveOrdersBulk(d, boxes) {
                    showTakeOrder = false
                    date = d
                }
            }
        )
    }
    weighing?.let { order ->
        // Next unweighed order of the same date (for "Save & Next")
        val next = data.orders.firstOrNull { it.date == order.date && !it.isWeighed && it.id != order.id }
        WeightBillDialog(
            order = order,
            data = data,
            isSaving = state.isSaving,
            hasNext = next != null,
            onDismiss = { weighing = null },
            onSave = { w, r, t, goNext ->
                viewModel.saveWeightBill(order, w, r, t) { weighing = if (goNext) next else null }
            }
        )
    }
    editing?.let { order ->
        EditOrderDialog(
            order = order,
            shops = data.shops,
            isSaving = state.isSaving,
            onDismiss = { editing = null },
            onSave = { updated -> viewModel.updateOrder(updated) { editing = null } }
        )
    }
    deleting?.let { list ->
        DeleteOrdersDialog(
            orders = list,
            onConfirm = {
                viewModel.deleteOrders(list) { selectedIds.clear() }
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}
