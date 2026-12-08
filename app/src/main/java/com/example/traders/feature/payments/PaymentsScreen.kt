package com.example.traders.feature.payments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.constants.PaymentModes
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.ShareUtils
import com.example.traders.core.util.formatPlain
import com.example.traders.core.util.formatRupees
import com.example.traders.data.model.Payment
import com.example.traders.feature.main.AppUiState
import com.example.traders.feature.main.AppViewModel
import com.example.traders.feature.payments.constants.PaymentStrings
import com.example.traders.ui.theme.AppColors

/** Payments Received: totals, filters and every payment, with add / delete. */
@Composable
fun PaymentsScreen(state: AppUiState, viewModel: AppViewModel) {
    val context = LocalContext.current
    var search by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableStateOf(MODE_ALL) }
    var date by rememberSaveable { mutableStateOf("") }
    var showCollect by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Payment?>(null) }

    val payments = state.data.payments
    val filtered = remember(payments, search, mode, date) {
        val q = search.trim().lowercase()
        payments.filter { p ->
            (mode == MODE_ALL || p.mode == mode) &&
                (date.isBlank() || p.date == date) &&
                (q.isEmpty() || p.point.lowercase().contains(q) || p.date.contains(q) ||
                    DateUtils.display(p.date).contains(q) || p.mode.lowercase().contains(q))
        }
    }
    val total = filtered.sumOf { it.amount }
    val cash = filtered.filter { it.mode == PaymentModes.CASH }
    val digital = filtered.filter { it.mode != PaymentModes.CASH }
    val hasFilters = search.isNotBlank() || date.isNotBlank() || mode != MODE_ALL

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") { ScreenSubtitle(PaymentStrings.SUBTITLE) }

        item(key = "actions") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppButton(
                    text = AppStrings.ADD_PAYMENT,
                    onClick = { showCollect = true },
                    icon = Icons.Outlined.Add,
                    style = ButtonStyle.Success,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    text = AppStrings.EXCEL,
                    onClick = {
                        val rows = listOf(PaymentStrings.CSV_HEADER) + payments.map {
                            listOf(it.date, it.point, formatPlain(it.amount), it.mode)
                        }
                        ShareUtils.shareCsv(context, PaymentStrings.CSV_FILE, rows)
                    },
                    icon = Icons.Outlined.FileDownload,
                    style = ButtonStyle.Outline
                )
            }
        }

        item(key = "kpis") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    label = PaymentStrings.TOTAL_RECEIVED,
                    value = formatRupees(total),
                    valueColor = AppColors.Success,
                    hint = PaymentStrings.across(filtered.size),
                    icon = Icons.Outlined.AccountBalanceWallet,
                    iconTint = AppColors.Success,
                    iconBackground = AppColors.SuccessLight
                )
                Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        label = PaymentStrings.CASH_PAYMENTS,
                        value = formatRupees(cash.sumOf { it.amount }),
                        hint = PaymentStrings.cashEntries(cash.size),
                        icon = Icons.Outlined.Money,
                        iconTint = AppColors.Warning,
                        iconBackground = AppColors.WarningLight,
                        selected = mode == PaymentModes.CASH,
                        onClick = { mode = if (mode == PaymentModes.CASH) MODE_ALL else PaymentModes.CASH },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    KpiCard(
                        label = PaymentStrings.DIGITAL_PAYMENTS,
                        value = formatRupees(digital.sumOf { it.amount }),
                        valueColor = AppColors.Upi,
                        hint = PaymentStrings.digitalEntries(digital.size),
                        icon = Icons.Outlined.PhoneAndroid,
                        iconTint = AppColors.Upi,
                        iconBackground = AppColors.UpiLight,
                        selected = mode == PaymentModes.UPI,
                        onClick = { mode = if (mode == PaymentModes.UPI) MODE_ALL else PaymentModes.UPI },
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
                        options = listOf(SelectOption(MODE_ALL, AppStrings.ALL)) +
                            PaymentModes.all.map { SelectOption(it, PaymentModes.label(it)) },
                        selected = mode,
                        onSelect = { mode = it },
                        placeholder = PaymentStrings.MODE_TITLE,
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
                    title = PaymentStrings.NO_PAYMENTS_FOUND,
                    message = if (hasFilters) PaymentStrings.NO_PAYMENTS_FILTERED else PaymentStrings.NO_PAYMENTS_YET,
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    actionText = if (hasFilters) AppStrings.CLEAR_FILTERS else null,
                    onAction = { search = ""; date = ""; mode = MODE_ALL }
                )
            }
        } else {
            items(filtered, key = { it.id }) { payment ->
                PaymentRow(payment = payment, onDelete = { deleting = payment })
            }
        }

        item(key = "bottom_space") { Spacer(Modifier.height(4.dp)) }
    }

    if (showCollect) {
        CollectPaymentsDialog(
            data = state.data,
            isSaving = state.isSaving,
            onDismiss = { showCollect = false },
            onSave = { list -> viewModel.savePayments(list) { showCollect = false } }
        )
    }
    deleting?.let { payment ->
        ConfirmDialog(
            title = PaymentStrings.DELETE_TITLE,
            message = PaymentStrings.deleteMessage(formatRupees(payment.amount), payment.point),
            confirmText = PaymentStrings.DELETE_TITLE,
            onConfirm = {
                viewModel.deletePayment(payment)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

private const val MODE_ALL = "all"
