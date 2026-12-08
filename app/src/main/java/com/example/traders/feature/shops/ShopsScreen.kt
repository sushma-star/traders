package com.example.traders.feature.shops

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.ShareUtils
import com.example.traders.core.util.formatPlain
import com.example.traders.core.util.formatRupeesAbs
import com.example.traders.data.model.Shop
import com.example.traders.feature.main.AppUiState
import com.example.traders.feature.main.AppViewModel
import com.example.traders.feature.payments.AddPaymentDialog
import com.example.traders.feature.shops.constants.ShopStrings
import com.example.traders.ui.theme.AppColors

private enum class ShopFilter(val label: String) {
    All(AppStrings.ALL), HasDue(ShopStrings.FILTER_HAS_DUE), FullyPaid(ShopStrings.NO_BALANCE)
}

private enum class ShopSort(val label: String) {
    DueDesc(ShopStrings.SORT_DUE_DESC),
    DueAsc(ShopStrings.SORT_DUE_ASC),
    ShopNo(ShopStrings.SORT_SHOP_NO),
    Name(ShopStrings.SORT_NAME),
    Owner(ShopStrings.SORT_OWNER)
}

/** Chicken Shops: totals, search / filter / sort, and a card per shop. */
@Composable
fun ShopsScreen(
    state: AppUiState,
    viewModel: AppViewModel,
    onOpenHistory: (String) -> Unit
) {
    val context = LocalContext.current
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(ShopFilter.All) }
    var sort by rememberSaveable { mutableStateOf(ShopSort.DueDesc) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Shop?>(null) }
    var deleting by remember { mutableStateOf<Shop?>(null) }
    var paying by remember { mutableStateOf<ShopSummary?>(null) }

    val data = state.data
    val summaries = remember(data) { data.shops.map { data.summaryOf(it) } }
    val totalDue = summaries.sumOf { if (it.due > 0) it.due else 0.0 }
    val pendingCount = summaries.count { it.due > 0 }
    val settledCount = summaries.count { it.due <= 0 }

    val visible = remember(summaries, search, filter, sort) {
        val q = search.trim().lowercase()
        summaries
            .filter { s ->
                val shop = s.shop
                q.isEmpty() || shop.shopNo.toString() == q || "#${shop.shopNo}".contains(q) ||
                    shop.name.lowercase().contains(q) || shop.owner.lowercase().contains(q) ||
                    shop.phone.contains(q) || shop.location.lowercase().contains(q)
            }
            .filter {
                when (filter) {
                    ShopFilter.All -> true
                    ShopFilter.HasDue -> it.due > 0
                    ShopFilter.FullyPaid -> it.due <= 0
                }
            }
            .let { list ->
                when (sort) {
                    ShopSort.DueDesc -> list.sortedByDescending { it.due }
                    ShopSort.DueAsc -> list.sortedBy { it.due }
                    ShopSort.ShopNo -> list.sortedBy { it.shop.shopNo }
                    ShopSort.Name -> list.sortedBy { it.shop.name.lowercase() }
                    ShopSort.Owner -> list.sortedBy { it.shop.owner.lowercase() }
                }
            }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") { ScreenSubtitle(ShopStrings.SUBTITLE) }

        item(key = "actions") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppButton(
                    text = AppStrings.ADD_SHOP,
                    onClick = { editing = null; showForm = true },
                    icon = Icons.Outlined.AddBusiness,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    text = AppStrings.EXCEL,
                    onClick = {
                        val rows = listOf(ShopStrings.CSV_HEADER) + summaries.mapIndexed { i, s ->
                            listOf(
                                (i + 1).toString(), s.shop.name, s.shop.location, s.shop.owner, s.shop.phone,
                                formatPlain(s.shop.extraRate), formatPlain(s.due)
                            )
                        }
                        ShareUtils.shareCsv(context, ShopStrings.CSV_FILE, rows)
                    },
                    icon = Icons.Outlined.FileDownload,
                    style = ButtonStyle.Outline
                )
            }
        }

        item(key = "kpis") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    label = ShopStrings.BALANCE_TO_GET,
                    value = formatRupeesAbs(totalDue),
                    valueColor = AppColors.Danger,
                    hint = ShopStrings.fromShops(pendingCount),
                    icon = Icons.Outlined.AccountBalanceWallet,
                    iconTint = AppColors.Danger,
                    iconBackground = AppColors.DangerLight,
                    selected = filter == ShopFilter.HasDue,
                    onClick = { filter = if (filter == ShopFilter.HasDue) ShopFilter.All else ShopFilter.HasDue }
                )
                Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        label = ShopStrings.TOTAL_SHOPS,
                        value = data.shops.size.toString(),
                        icon = Icons.Outlined.Storefront,
                        iconTint = AppColors.Primary,
                        iconBackground = AppColors.PrimaryLight,
                        selected = filter == ShopFilter.All,
                        onClick = { filter = ShopFilter.All },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    KpiCard(
                        label = ShopStrings.NO_BALANCE,
                        value = settledCount.toString(),
                        valueColor = AppColors.Success,
                        hint = ShopStrings.PAID_FULL,
                        icon = Icons.Outlined.CheckCircle,
                        iconTint = AppColors.Success,
                        iconBackground = AppColors.SuccessLight,
                        selected = filter == ShopFilter.FullyPaid,
                        onClick = { filter = if (filter == ShopFilter.FullyPaid) ShopFilter.All else ShopFilter.FullyPaid },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }

        item(key = "filters") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SearchField(value = search, onValueChange = { search = it }, placeholder = ShopStrings.SEARCH_HINT)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectField(
                        options = ShopFilter.entries.map {
                            val count = when (it) {
                                ShopFilter.All -> data.shops.size
                                ShopFilter.HasDue -> pendingCount
                                ShopFilter.FullyPaid -> settledCount
                            }
                            SelectOption(it, "${it.label} ($count)")
                        },
                        selected = filter,
                        onSelect = { filter = it },
                        placeholder = ShopStrings.FILTER_TITLE,
                        leadingIcon = Icons.Outlined.FilterList,
                        searchable = false,
                        modifier = Modifier.weight(1f)
                    )
                    SelectField(
                        options = ShopSort.entries.map { SelectOption(it, it.label) },
                        selected = sort,
                        onSelect = { sort = it },
                        placeholder = ShopStrings.SORT_TITLE,
                        leadingIcon = Icons.AutoMirrored.Outlined.Sort,
                        searchable = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (visible.isEmpty()) {
            item(key = "empty") {
                val filtered = search.isNotBlank() || filter != ShopFilter.All
                EmptyState(
                    title = ShopStrings.NO_SHOPS_FOUND,
                    message = if (filtered) ShopStrings.NO_SHOPS_FILTERED else ShopStrings.NO_SHOPS_YET,
                    icon = Icons.Outlined.Storefront,
                    actionText = if (filtered) ShopStrings.SHOW_ALL else ShopStrings.ADD_FIRST,
                    onAction = {
                        if (filtered) { search = ""; filter = ShopFilter.All }
                        else { editing = null; showForm = true }
                    }
                )
            }
        } else {
            items(visible, key = { it.shop.id.ifBlank { it.shop.name } }) { summary ->
                ShopCard(
                    summary = summary,
                    onCall = { ShareUtils.call(context, summary.shop.phone) },
                    onWhatsApp = { sendStatement(context, summary) },
                    onMap = { ShareUtils.openMap(context, summary.shop.location) },
                    onPay = { paying = summary },
                    onHistory = { onOpenHistory(summary.shop.name) },
                    onEdit = { editing = summary.shop; showForm = true },
                    onDelete = { deleting = summary.shop }
                )
            }
        }

        item(key = "bottom_space") { Spacer(Modifier.height(4.dp)) }
    }

    if (showForm) {
        ShopFormDialog(
            editing = editing,
            isSaving = state.isSaving,
            onDismiss = { showForm = false; editing = null },
            onSave = { form -> viewModel.saveShop(form) { showForm = false; editing = null } }
        )
    }
    paying?.let { s ->
        AddPaymentDialog(
            shopName = s.shop.name,
            due = s.due,
            isSaving = state.isSaving,
            onDismiss = { paying = null },
            onSave = { payment -> viewModel.savePayments(listOf(payment)) { paying = null } }
        )
    }
    deleting?.let { shop ->
        ConfirmDialog(
            title = ShopStrings.DELETE_TITLE,
            message = ShopStrings.deleteMessage(shop.name),
            confirmText = ShopStrings.DELETE_BUTTON,
            onConfirm = {
                viewModel.deleteShop(shop)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun ShopCard(
    summary: ShopSummary,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onMap: () -> Unit,
    onPay: () -> Unit,
    onHistory: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val shop = summary.shop
    val hasDue = summary.due > 0
    AppCard {
        // Top: avatar, number, name, status, extra rate
        Row(verticalAlignment = Alignment.CenterVertically) {
            ShopAvatar(shop.name, 42.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShopNoBadge(shop.shopNo)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        shop.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!shop.isActive) {
                        Spacer(Modifier.width(6.dp))
                        Pill(ShopStrings.INACTIVE, AppColors.DangerSoft, AppColors.Danger, borderColor = AppColors.DangerLight, fontSize = 10)
                    }
                }
                Text(shop.owner.ifBlank { AppStrings.NO_OWNER }, fontSize = 12.sp, color = AppColors.TextSecondary)
            }
            if (shop.extraRate > 0) {
                Pill(ShopStrings.extraRate(formatPlain(shop.extraRate)), AppColors.WarningLight, AppColors.Warning)
            }
        }

        // Contact links
        if (shop.phone.isNotBlank() || shop.location.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (shop.phone.isNotBlank()) {
                    LinkChip(shop.phone, Icons.Outlined.Phone, AppColors.Bank, AppColors.BankLight, onCall)
                    LinkChip(ShopStrings.STATEMENT, Icons.AutoMirrored.Outlined.Chat, AppColors.Success, AppColors.SuccessLight, onWhatsApp)
                }
                if (shop.location.isNotBlank()) {
                    LinkChip(AppStrings.MAP, Icons.Outlined.LocationOn, AppColors.Danger, AppColors.DangerSoft, onMap)
                }
            }
        }

        // Balance
        Spacer(Modifier.height(10.dp))
        InfoBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ShopStrings.CURRENT_BALANCE, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary)
                    Spacer(Modifier.height(3.dp))
                    when {
                        summary.due > 0 -> Pill(
                            formatRupeesAbs(summary.due) + "  " + ShopStrings.DUE,
                            AppColors.DangerLight, AppColors.Danger, fontSize = 13
                        )
                        summary.due < 0 -> Pill(
                            formatRupeesAbs(summary.due) + "  " + ShopStrings.ADVANCE,
                            AppColors.BankLight, AppColors.Advance, fontSize = 13
                        )
                        else -> Pill(ShopStrings.PAID_FULL, AppColors.SuccessLight, AppColors.Success, icon = Icons.Outlined.CheckCircle, fontSize = 13)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(ShopStrings.BILL_LABEL + formatRupeesAbs(summary.totalBill), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                    Text(ShopStrings.PAID_LABEL + formatRupeesAbs(summary.totalPaid), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Success)
                }
            }
        }

        // Actions
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AppButton(
                text = AppStrings.ADD_PAYMENT,
                onClick = onPay,
                icon = Icons.Outlined.Payments,
                style = ButtonStyle.Success,
                height = 38.dp,
                modifier = Modifier.weight(1f)
            )
            RowIconButton(Icons.Outlined.History, AppStrings.HISTORY, onHistory, tint = AppColors.Primary, background = AppColors.PrimarySoft, borderColor = AppColors.PrimaryLight)
            RowIconButton(Icons.Outlined.Edit, AppStrings.EDIT, onEdit)
            RowIconButton(
                Icons.Outlined.Delete,
                if (hasDue) ShopStrings.CANNOT_DELETE else AppStrings.DELETE,
                onDelete,
                tint = AppColors.Danger,
                background = AppColors.DangerSoft,
                borderColor = AppColors.DangerLight,
                enabled = !hasDue
            )
        }
    }
}

@Composable
private fun LinkChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    background: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp)) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = background,
            labelColor = color,
            leadingIconContentColor = color
        ),
        border = null
    )
}
