package com.example.traders.feature.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.ShareUtils
import com.example.traders.core.util.formatPlain
import com.example.traders.core.util.formatRupees
import com.example.traders.core.util.formatWeight
import com.example.traders.data.model.Order
import com.example.traders.feature.main.AppUiState
import com.example.traders.feature.main.AppViewModel
import com.example.traders.feature.orders.constants.OrderStrings
import com.example.traders.ui.theme.AppColors

private enum class OrderStatusFilter(val label: String) {
    All(AppStrings.ALL), Billed(AppStrings.BILLED), Pending(AppStrings.PENDING)
}

/** Past Orders: every delivery with weight and bill, filters and edit / delete. */
@Composable
fun PastOrdersScreen(state: AppUiState, viewModel: AppViewModel) {
    val context = LocalContext.current
    val data = state.data
    var search by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(OrderStatusFilter.All) }

    var weighing by remember { mutableStateOf<Order?>(null) }
    var editing by remember { mutableStateOf<Order?>(null) }
    var deleting by remember { mutableStateOf<List<Order>?>(null) }

    val filtered = remember(data.orders, search, date, status) {
        val q = search.trim().lowercase()
        data.orders
            .sortedByDescending { it.date }
            .filter { o ->
                when (status) {
                    OrderStatusFilter.All -> true
                    OrderStatusFilter.Billed -> o.isWeighed
                    OrderStatusFilter.Pending -> !o.isWeighed
                }
            }
            .filter { date.isBlank() || it.date == date }
            .filter { q.isEmpty() || it.point.lowercase().contains(q) || it.date.contains(q) || DateUtils.display(it.date).contains(q) }
    }
    val weighed = filtered.filter { it.isWeighed }
    val totalBoxes = filtered.sumOf { it.boxes }
    val pendingCount = filtered.size - weighed.size
    val hasFilters = search.isNotBlank() || date.isNotBlank() || status != OrderStatusFilter.All

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") { ScreenSubtitle(OrderStrings.PAST_SUBTITLE) }

        item(key = "export") {
            AppButton(
                text = AppStrings.EXCEL,
                onClick = {
                    val rows = listOf(OrderStrings.CSV_HEADER) + data.orders.map {
                        listOf(it.date, it.point, it.boxes.toString(), formatPlain(it.weight), formatPlain(it.rate), formatPlain(it.totalBill))
                    }
                    ShareUtils.shareCsv(context, OrderStrings.CSV_FILE, rows)
                },
                icon = Icons.Outlined.FileDownload,
                style = ButtonStyle.Outline,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item(key = "kpis") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    label = OrderStrings.TOTAL_BOXES,
                    value = "$totalBoxes ${AppStrings.BOXES}",
                    hint = OrderStrings.ACROSS + filtered.size + " " + AppStrings.ordersLabel(filtered.size),
                    icon = Icons.Outlined.Inventory2,
                    iconTint = AppColors.Warning,
                    iconBackground = AppColors.WarningLight
                )
                Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        label = OrderStrings.NOT_BILLED_YET,
                        value = "$pendingCount ${AppStrings.ordersLabel(pendingCount).replaceFirstChar { it.uppercase() }}",
                        valueColor = if (pendingCount > 0) AppColors.Orange else AppColors.TextPrimary,
                        hint = OrderStrings.TAP_TO_FILTER_PENDING,
                        icon = Icons.Outlined.Schedule,
                        iconTint = AppColors.Orange,
                        iconBackground = AppColors.OrangeLight,
                        selected = status == OrderStatusFilter.Pending,
                        onClick = { status = if (status == OrderStatusFilter.Pending) OrderStatusFilter.All else OrderStatusFilter.Pending },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    KpiCard(
                        label = OrderStrings.TOTAL_BILL_VALUE,
                        value = formatRupees(weighed.sumOf { it.totalBill }),
                        valueColor = AppColors.Primary,
                        hint = OrderStrings.kgDelivered(formatWeight(weighed.sumOf { it.weight })),
                        icon = Icons.Outlined.CurrencyRupee,
                        iconTint = AppColors.Primary,
                        iconBackground = AppColors.PrimaryLight,
                        selected = status == OrderStatusFilter.Billed,
                        onClick = { status = if (status == OrderStatusFilter.Billed) OrderStatusFilter.All else OrderStatusFilter.Billed },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }

        item(key = "filters") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SearchField(value = search, onValueChange = { search = it }, placeholder = AppStrings.SEARCH_SHOP)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DateField(value = date, onValueChange = { date = it }, clearable = true, modifier = Modifier.weight(1f))
                    SelectField(
                        options = OrderStatusFilter.entries.map { SelectOption(it, it.label) },
                        selected = status,
                        onSelect = { status = it },
                        placeholder = OrderStrings.STATUS_TITLE,
                        leadingIcon = Icons.Outlined.FilterList,
                        searchable = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = OrderStrings.NO_ORDERS_FOUND,
                    message = if (hasFilters) OrderStrings.NO_ORDERS_FILTERED else OrderStrings.NO_ORDERS_YET,
                    icon = Icons.Outlined.Inventory2,
                    actionText = if (hasFilters) AppStrings.CLEAR_FILTERS else null,
                    onAction = { search = ""; date = ""; status = OrderStatusFilter.All }
                )
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                OrderCard(
                    order = order,
                    shop = data.shopByName(order.point),
                    showDate = true,
                    onWeigh = { weighing = order },
                    onSendBill = { sendBill(context, order, data.shopByName(order.point)) },
                    onEdit = { editing = order },
                    onDelete = { deleting = listOf(order) }
                )
            }
        }

        item(key = "bottom_space") { Spacer(Modifier.height(4.dp)) }
    }

    weighing?.let { order ->
        WeightBillDialog(
            order = order,
            data = data,
            isSaving = state.isSaving,
            hasNext = false,
            onDismiss = { weighing = null },
            onSave = { w, r, t, _ -> viewModel.saveWeightBill(order, w, r, t) { weighing = null } }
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
                viewModel.deleteOrders(list)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}
