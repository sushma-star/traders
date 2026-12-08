package com.example.traders.feature.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.*
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.formatRupees
import com.example.traders.core.util.formatWeight
import com.example.traders.data.model.Order
import com.example.traders.data.model.Shop
import com.example.traders.feature.orders.constants.OrderStrings
import com.example.traders.ui.theme.AppColors

/** Delete confirmation for one or many orders. */
@Composable
fun DeleteOrdersDialog(orders: List<Order>, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val many = orders.size > 1
    ConfirmDialog(
        title = if (many) OrderStrings.deleteOrdersTitle(orders.size) else OrderStrings.DELETE_ORDER_TITLE,
        message = if (many) OrderStrings.deleteOrdersMessage(orders.size)
        else OrderStrings.deleteOrderMessage(orders.first().point, DateUtils.display(orders.first().date)),
        confirmText = if (many) OrderStrings.deleteOrdersTitle(orders.size) else OrderStrings.DELETE_ORDER_TITLE,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

/**
 * Order card used by Today's Load and Past Orders (one shared implementation).
 * [selectable] shows a checkbox for multi-delete.
 */
@Composable
fun OrderCard(
    order: Order,
    shop: Shop?,
    showDate: Boolean,
    onWeigh: () -> Unit,
    onSendBill: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    index: Int? = null,
    selectable: Boolean = false,
    selected: Boolean = false,
    onToggleSelect: () -> Unit = {}
) {
    AppCard(
        color = if (selected) AppColors.PrimarySoft else AppColors.Surface,
        borderColor = if (selected) AppColors.Primary else AppColors.Border,
        padding = 12.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selectable) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = { onToggleSelect() },
                    colors = CheckboxDefaults.colors(checkedColor = AppColors.Primary),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            ShopAvatar(order.point, 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (shop != null) {
                        ShopNoBadge(shop.shopNo)
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = (index?.let { "$it. " } ?: "") + order.point,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = (if (showDate) DateUtils.display(order.date) + AppStrings.DOT_SEPARATOR else "") +
                        "${order.boxes} ${AppStrings.boxesLabel(order.boxes)}",
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
            }
            when {
                order.isBilled -> Pill(AppStrings.BILLED, AppColors.SuccessLight, AppColors.Success, icon = Icons.Outlined.CheckCircle)
                order.isWeighed -> Pill(OrderStrings.WAITING_RATE, AppColors.WarningLight, AppColors.Warning, icon = Icons.Outlined.Schedule)
                else -> Pill(AppStrings.PENDING, AppColors.OrangeLight, AppColors.Orange, icon = Icons.Outlined.Schedule)
            }
        }

        Spacer(Modifier.height(10.dp))
        InfoBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (order.isWeighed) {
                    Text(
                        text = OrderStrings.WEIGHT_PREFIX + formatWeight(order.weight) + " " + AppStrings.KG +
                            (if (order.isBilled) "  " + OrderStrings.AT + formatRupees(order.rate) + AppStrings.PER_KG else ""),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Text(
                        OrderStrings.WEIGHT_NOT_ADDED,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.Orange,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = if (order.isBilled) formatRupees(order.totalBill) else AppStrings.DASH,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (order.isBilled) AppColors.Success else AppColors.TextHint
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AppButton(
                text = if (order.isWeighed) OrderStrings.EDIT_WEIGHT else OrderStrings.ADD_WEIGHT,
                onClick = onWeigh,
                icon = Icons.Outlined.Scale,
                style = if (order.isWeighed) ButtonStyle.Soft else ButtonStyle.Primary,
                height = 38.dp,
                modifier = Modifier.weight(1f)
            )
            if (order.isBilled) {
                AppButton(
                    text = OrderStrings.SEND_BILL,
                    onClick = onSendBill,
                    icon = Icons.AutoMirrored.Outlined.Send,
                    style = ButtonStyle.Outline,
                    height = 38.dp,
                    modifier = Modifier.weight(1f)
                )
            }
            RowIconButton(Icons.Outlined.Edit, OrderStrings.EDIT_BOX_COUNT, onEdit)
            RowIconButton(
                Icons.Outlined.Delete, AppStrings.DELETE, onDelete,
                tint = AppColors.Danger, background = AppColors.DangerSoft, borderColor = AppColors.DangerLight
            )
        }
    }
}
