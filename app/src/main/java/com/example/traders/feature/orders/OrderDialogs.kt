package com.example.traders.feature.orders

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.ShareUtils
import com.example.traders.core.util.formatPlain
import com.example.traders.core.util.formatRupees
import com.example.traders.core.util.formatWeight
import com.example.traders.core.util.toAmount
import com.example.traders.data.model.AppData
import com.example.traders.data.model.Order
import com.example.traders.data.model.Shop
import com.example.traders.feature.orders.constants.OrderStrings
import com.example.traders.feature.shops.constants.ShopStrings
import com.example.traders.ui.theme.AppColors
import kotlin.math.roundToLong

/** "4 Boxes (82.5 kg)" or "4 Boxes (Weight pending)". */
fun orderDescription(order: Order): String =
    "${order.boxes} ${AppStrings.boxesLabel(order.boxes)} (" +
        (if (order.isWeighed) "${formatWeight(order.weight)} ${AppStrings.KG}" else ShopStrings.WEIGHT_PENDING) + ")"

/** Sends one order's bill to the shop on WhatsApp. */
fun sendBill(context: Context, order: Order, shop: Shop?) {
    val phone = shop?.phone.orEmpty()
    if (phone.filter { it.isDigit() }.length < 10) {
        Toast.makeText(context, ShopStrings.NO_PHONE, Toast.LENGTH_LONG).show()
        return
    }
    ShareUtils.whatsApp(
        context,
        phone,
        OrderStrings.billMessage(
            shop = order.point,
            date = DateUtils.display(order.date),
            boxes = order.boxes,
            weight = formatWeight(order.weight),
            rate = formatWeight(order.rate),
            total = formatRupees(order.totalBill)
        )
    )
}

/** Small +/- box counter with a typed value in the middle. */
@Composable
fun BoxStepper(value: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RowIconButton(Icons.Outlined.Remove, AppStrings.EMPTY_VALUE, { onChange((value - 1).coerceAtLeast(0)) }, enabled = value > 0)
        OutlinedTextField(
            value = if (value == 0) "" else value.toString(),
            onValueChange = { text -> onChange(text.filter { it.isDigit() }.take(4).toIntOrNull() ?: 0) },
            modifier = Modifier.width(64.dp).padding(horizontal = 6.dp),
            placeholder = { Text(AppStrings.ZERO, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 15.sp),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(10.dp),
            colors = appFieldColors()
        )
        RowIconButton(Icons.Outlined.Add, AppStrings.PLUS, { onChange(value + 1) }, tint = AppColors.Primary, background = AppColors.PrimarySoft, borderColor = AppColors.PrimaryLight)
    }
}

/** "Take Orders (All Shops)": enter boxes for every active shop and save at once. */
@Composable
fun TakeOrdersDialog(
    data: AppData,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (date: String, boxesByShop: Map<String, Int>) -> Unit
) {
    val today = remember { DateUtils.todayIso() }
    var date by remember { mutableStateOf(today) }
    var previousDay by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    val boxes = remember { mutableStateMapOf<String, Int>() }
    var error by remember { mutableStateOf<String?>(null) }

    // Boxes already ordered on the selected date, per shop
    val already = remember(data, date) {
        data.orders.filter { it.date == date }.groupBy { it.point }.mapValues { (_, l) -> l.sumOf { it.boxes } }
    }
    val shops = remember(data, search, already) {
        val q = search.trim().lowercase()
        data.shops.filter { it.isActive }
            .filter {
                q.isEmpty() || it.shopNo.toString() == q || "#${it.shopNo}".contains(q) ||
                    it.name.lowercase().contains(q) || it.owner.lowercase().contains(q) || it.location.lowercase().contains(q)
            }
            .sortedBy { if ((already[it.name] ?: 0) > 0) 1 else 0 }
    }
    val selectedShops = boxes.count { it.value > 0 }
    val totalBoxes = boxes.values.sum()

    AppDialog(
        title = OrderStrings.TAKE_TITLE,
        subtitle = OrderStrings.TAKE_SUBTITLE,
        onDismiss = onDismiss,
        scrollable = false,
        footer = {
            Column(modifier = Modifier.weight(1f)) {
                Text(OrderStrings.stores(selectedShops), fontSize = 12.sp, color = AppColors.TextSecondary)
                Text("$totalBoxes ${AppStrings.BOXES}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Primary)
            }
            if (totalBoxes > 0) {
                TextButton(onClick = { boxes.clear() }) { Text(AppStrings.CLEAR, color = AppColors.TextSecondary) }
            }
            AppButton(
                text = OrderStrings.saveOrders(selectedShops),
                onClick = {
                    error = when {
                        date.isBlank() -> OrderStrings.ERR_DATE
                        !previousDay && date < today -> OrderStrings.ERR_PAST_DATE
                        totalBoxes == 0 -> OrderStrings.ERR_NO_BOXES
                        else -> null
                    }
                    if (error == null) onSave(date, boxes.filterValues { it > 0 })
                },
                loading = isSaving,
                enabled = totalBoxes > 0
            )
        }
    ) {
        DateField(
            value = date,
            onValueChange = { date = it; error = null },
            minDate = if (previousDay) null else today,
            modifier = Modifier.fillMaxWidth()
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (previousDay) AppColors.WarningLight else AppColors.SurfaceMuted,
            border = BorderStroke(1.dp, if (previousDay) AppColors.Warning else AppColors.Border)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = previousDay,
                    onCheckedChange = {
                        previousDay = it
                        error = null
                        date = if (it) DateUtils.yesterdayIso() else today
                    },
                    colors = CheckboxDefaults.colors(checkedColor = AppColors.Warning)
                )
                Text(OrderStrings.PREVIOUS_DAY, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
            }
        }
        SearchField(value = search, onValueChange = { search = it }, placeholder = OrderStrings.FILTER_STORES)
        error?.let { ErrorBanner(it) }

        if (shops.isEmpty()) {
            EmptyState(
                title = AppStrings.NO_MATCHES,
                message = if (data.shops.isEmpty()) OrderStrings.NO_STORES else OrderStrings.NO_STORES_MATCH
            )
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shops, key = { it.id.ifBlank { it.name } }) { shop ->
                    val count = boxes[shop.name] ?: 0
                    val old = already[shop.name] ?: 0
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (count > 0) AppColors.PrimarySoft else AppColors.Surface,
                        border = BorderStroke(1.5.dp, if (count > 0) AppColors.Primary else AppColors.Border)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            ShopAvatar(shop.name, 34.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ShopNoBadge(shop.shopNo)
                                    Spacer(Modifier.width(5.dp))
                                    Text(shop.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    shop.owner.ifBlank { AppStrings.NO_OWNER } + (if (shop.location.isNotBlank()) AppStrings.DOT_SEPARATOR + shop.location else ""),
                                    fontSize = 11.5.sp, color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                if (old > 0) {
                                    Spacer(Modifier.height(3.dp))
                                    Pill(
                                        text = OrderStrings.ALREADY + old + " " + AppStrings.boxesLabel(old) + (if (count > 0) " (+$count = ${old + count})" else ""),
                                        background = AppColors.PrimarySoft,
                                        content = AppColors.PrimaryDark,
                                        borderColor = AppColors.PrimaryLight,
                                        fontSize = 10
                                    )
                                }
                            }
                            BoxStepper(value = count, onChange = { boxes[shop.name] = it; error = null })
                        }
                    }
                }
            }
        }
    }
}

/** Edit one order's date, shop and boxes. */
@Composable
fun EditOrderDialog(
    order: Order,
    shops: List<Shop>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (Order) -> Unit
) {
    var date by remember { mutableStateOf(order.date) }
    var point by remember { mutableStateOf(order.point) }
    var boxesText by remember { mutableStateOf(order.boxes.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AppDialog(
        title = OrderStrings.EDIT_TITLE,
        subtitle = OrderStrings.EDIT_SUBTITLE,
        onDismiss = onDismiss,
        footer = {
            AppButton(AppStrings.CANCEL, onDismiss, style = ButtonStyle.Outline, modifier = Modifier.weight(1f))
            AppButton(
                text = OrderStrings.SAVE_CHANGES,
                onClick = {
                    val boxes = boxesText.toIntOrNull() ?: 0
                    if (date.isBlank() || point.isBlank() || boxes <= 0) error = OrderStrings.ERR_EDIT
                    else onSave(order.copy(date = date, point = point, boxes = boxes))
                },
                loading = isSaving,
                modifier = Modifier.weight(2f)
            )
        }
    ) {
        Column {
            FieldLabel(OrderStrings.DATE_LABEL, required = true)
            DateField(value = date, onValueChange = { date = it }, modifier = Modifier.fillMaxWidth())
        }
        Column {
            FieldLabel(OrderStrings.POINT_LABEL, required = true)
            SelectField(
                options = shops.map { SelectOption(it.name, it.name, it.location.ifBlank { null }, AppStrings.HASH + it.shopNo) },
                selected = point,
                onSelect = { point = it },
                placeholder = OrderStrings.POINT_HINT,
                leadingIcon = Icons.Outlined.Storefront
            )
        }
        Column {
            FieldLabel(OrderStrings.BOXES_LABEL, required = true)
            AppTextField(
                value = boxesText,
                onValueChange = { boxesText = it.filter { c -> c.isDigit() }.take(4); error = null },
                placeholder = OrderStrings.BOXES_HINT,
                keyboardType = KeyboardType.Number,
                leadingIcon = Icons.Outlined.Inventory2
            )
        }
        error?.let { ErrorBanner(it) }
    }
}

/** "Add Weight & Bill": weight × (company rate + shop extra) = bill. Supports Save & Next. */
@Composable
fun WeightBillDialog(
    order: Order,
    data: AppData,
    isSaving: Boolean,
    hasNext: Boolean,
    onDismiss: () -> Unit,
    onSave: (weight: Double, rate: Double, totalBill: Double, next: Boolean) -> Unit
) {
    var weightText by remember(order.id) { mutableStateOf(if (order.weight > 0) formatPlain(order.weight) else "") }
    var specialText by remember(order.id) { mutableStateOf("") }
    var error by remember(order.id) { mutableStateOf<String?>(null) }

    val extra = data.shopByName(order.point)?.extraRate ?: 0.0
    val baseRate = data.dailyRates[order.date] ?: 0.0
    val special = specialText.toAmount()
    val effectiveBase = if (special > 0) special else baseRate
    val finalRate = if (effectiveBase > 0) effectiveBase + extra else 0.0
    val weight = weightText.toAmount()
    val total = if (weight > 0 && finalRate > 0) (weight * finalRate).roundToLong().toDouble() else 0.0

    fun submit(next: Boolean) {
        if (weight <= 0) {
            error = OrderStrings.ERR_WEIGHT
            return
        }
        onSave(weight, finalRate, total, next)
    }

    AppDialog(
        title = OrderStrings.WEIGHT_TITLE,
        onDismiss = onDismiss,
        footer = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppButton(AppStrings.CANCEL, onDismiss, style = ButtonStyle.Outline, modifier = Modifier.weight(1f))
                    AppButton(
                        text = if (finalRate > 0) OrderStrings.SAVE_BILL else OrderStrings.SAVE_WEIGHT,
                        onClick = { submit(next = false) },
                        icon = Icons.Outlined.Save,
                        loading = isSaving,
                        modifier = Modifier.weight(2f)
                    )
                }
                if (hasNext) {
                    AppButton(
                        text = if (finalRate > 0) OrderStrings.SAVE_NEXT else OrderStrings.SAVE_WEIGHT_NEXT,
                        onClick = { submit(next = true) },
                        icon = Icons.AutoMirrored.Outlined.ArrowForward,
                        style = ButtonStyle.Success,
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) {
        InfoBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.point, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                    Text(OrderStrings.DATE_PREFIX + DateUtils.display(order.date), fontSize = 12.sp, color = AppColors.TextSecondary)
                }
                Pill("${order.boxes} ${AppStrings.boxesLabel(order.boxes)}", AppColors.DangerSoft, AppColors.Danger, borderColor = AppColors.DangerLight, fontSize = 12)
            }
            HorizontalDivider(color = AppColors.Border, modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = if (baseRate > 0) OrderStrings.rateLine(formatPlain(baseRate), formatPlain(extra), formatPlain(baseRate + extra))
                else OrderStrings.NO_RATE_YET,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (baseRate > 0) AppColors.PrimaryDark else AppColors.Warning
            )
        }
        Column {
            FieldLabel(OrderStrings.WEIGHT_LABEL, required = true)
            AppTextField(
                value = weightText,
                onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                placeholder = OrderStrings.WEIGHT_HINT,
                keyboardType = KeyboardType.Decimal,
                leadingIcon = Icons.Outlined.Scale,
                suffix = AppStrings.KG,
                bold = true
            )
        }
        Column {
            FieldLabel(OrderStrings.SPECIAL_RATE_LABEL)
            AppTextField(
                value = specialText,
                onValueChange = { specialText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                placeholder = OrderStrings.SPECIAL_RATE_HINT,
                keyboardType = KeyboardType.Decimal,
                prefix = AppStrings.RUPEE,
                suffix = AppStrings.PER_KG
            )
        }
        InfoBox(background = AppColors.PrimarySoft, borderColor = AppColors.PrimaryLight) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(OrderStrings.TOTAL_BILL_AMOUNT, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary)
                    Text(
                        "${formatWeight(weight)} ${AppStrings.KG} × ${AppStrings.RUPEE}${formatPlain(finalRate)}${AppStrings.PER_KG}",
                        fontSize = 12.5.sp, color = AppColors.TextSecondary
                    )
                }
                Text(formatRupees(total), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Success)
            }
        }
        error?.let { ErrorBanner(it) }
    }
}
