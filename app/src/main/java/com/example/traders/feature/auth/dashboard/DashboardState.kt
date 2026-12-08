package com.example.traders.feature.auth.dashboard

import com.example.traders.core.util.DateUtils
import com.example.traders.data.model.AppData
import com.example.traders.data.model.Payment
import com.example.traders.data.model.Shop
import com.example.traders.feature.auth.dashboard.constants.DashboardStrings
import kotlin.math.max
import kotlin.math.roundToInt

data class ShopDue(val shop: Shop, val due: Double, val barPercent: Int)

data class WeighingProgress(val total: Int = 0, val delivered: Int = 0, val pending: Int = 0, val percent: Int = 0)

data class DashboardState(
    val today: String,
    val totalDue: Double,
    val todayCollection: Double,
    val todayLoadBoxes: Int,
    val weighing: WeighingProgress,
    val topDueShops: List<ShopDue>,
    val pendingShopsCount: Int,
    val recentPayments: List<Payment>
)

/** Same calculations as the web portal's Home page. */
fun buildDashboardState(data: AppData): DashboardState {
    val today = DateUtils.todayIso()
    val todayOrders = data.orders.filter { it.date == today }
    val delivered = todayOrders.count { it.isWeighed }

    val dueShops = data.shops
        .map { it to data.dueOf(it.name) }
        .filter { (_, due) -> due > 0 }
        .sortedByDescending { (_, due) -> due }
    val maxDue = dueShops.firstOrNull()?.second ?: 1.0

    return DashboardState(
        today = today,
        totalDue = data.orders.sumOf { it.totalBill } - data.payments.sumOf { it.amount },
        todayCollection = data.payments.filter { it.date == today }.sumOf { it.amount },
        todayLoadBoxes = todayOrders.sumOf { it.boxes },
        weighing = WeighingProgress(
            total = todayOrders.size,
            delivered = delivered,
            pending = todayOrders.size - delivered,
            percent = if (todayOrders.isEmpty()) 0 else (delivered * 100.0 / todayOrders.size).roundToInt()
        ),
        topDueShops = dueShops.take(DashboardStrings.TOP_SHOPS_LIMIT).map { (shop, due) ->
            ShopDue(shop, due, max(12, (due / maxDue * 100).roundToInt()))
        },
        pendingShopsCount = dueShops.size,
        // API returns newest first
        recentPayments = data.payments.take(DashboardStrings.RECENT_PAYMENTS_LIMIT)
    )
}
