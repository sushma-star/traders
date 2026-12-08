package com.example.traders.feature.shops

import android.content.Context
import android.widget.Toast
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.util.ShareUtils
import com.example.traders.core.util.formatRupeesAbs
import com.example.traders.core.util.formatWeight
import com.example.traders.data.model.AppData
import com.example.traders.data.model.Shop
import com.example.traders.feature.shops.constants.ShopStrings

/** Account totals for one shop. */
data class ShopSummary(
    val shop: Shop,
    val totalBill: Double,
    val totalPaid: Double,
    val due: Double,
    val ordersCount: Int,
    val totalBoxes: Int,
    val totalWeight: Double
)

fun AppData.summaryOf(shop: Shop): ShopSummary {
    val shopOrders = orders.filter { it.point == shop.name }
    val bill = shopOrders.sumOf { it.totalBill }
    val paid = payments.filter { it.point == shop.name }.sumOf { it.amount }
    return ShopSummary(
        shop = shop,
        totalBill = bill,
        totalPaid = paid,
        due = bill - paid,
        ordersCount = shopOrders.size,
        totalBoxes = shopOrders.sumOf { it.boxes },
        totalWeight = shopOrders.sumOf { it.weight }
    )
}

/** Opens WhatsApp with the shop's account summary. */
fun sendStatement(context: Context, summary: ShopSummary) {
    val shop = summary.shop
    if (shop.phone.filter { it.isDigit() }.length < 10) {
        Toast.makeText(context, ShopStrings.NO_PHONE, Toast.LENGTH_LONG).show()
        return
    }
    ShareUtils.whatsApp(
        context,
        shop.phone,
        ShopStrings.statement(
            name = shop.name,
            owner = shop.owner.ifBlank { AppStrings.NOT_AVAILABLE },
            totalBill = formatRupeesAbs(summary.totalBill),
            totalPaid = formatRupeesAbs(summary.totalPaid),
            due = formatRupeesAbs(summary.due),
            orders = summary.ordersCount,
            boxes = summary.totalBoxes,
            weight = formatWeight(summary.totalWeight)
        )
    )
}
