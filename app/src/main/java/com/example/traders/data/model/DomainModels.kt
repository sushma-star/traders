package com.example.traders.data.model

/** A chicken shop / delivery point. */
data class Shop(
    val id: String,
    val shopNo: Int,
    val name: String,
    val owner: String,
    val phone: String,
    val location: String,
    val extraRate: Double,
    val isActive: Boolean
)

/** A box order for one shop on one date. Billed once weight is entered and a rate exists. */
data class Order(
    val id: String,
    val date: String,
    val point: String,
    val boxes: Int,
    val weight: Double,
    val rate: Double,
    val totalBill: Double
) {
    val isWeighed: Boolean get() = weight > 0
    val isBilled: Boolean get() = totalBill > 0
}

/** A payment received from a shop. */
data class Payment(
    val id: String,
    val date: String,
    val point: String,
    val amount: Double,
    val mode: String
)

/** Values entered in the Add / Edit Shop form. */
data class ShopForm(
    val id: String?,
    val shopNo: Int?,
    val name: String,
    val owner: String,
    val phone: String,
    val location: String,
    val extraRate: Double,
    val isActive: Boolean
)

/** A payment to be saved. */
data class NewPayment(
    val date: String,
    val point: String,
    val amount: Double,
    val mode: String
)

/** Everything the app shows, loaded from the four Supabase tables. */
data class AppData(
    val shops: List<Shop> = emptyList(),
    val orders: List<Order> = emptyList(),
    val payments: List<Payment> = emptyList(),
    val dailyRates: Map<String, Double> = emptyMap()
) {
    fun totalBillOf(shopName: String) = orders.filter { it.point == shopName }.sumOf { it.totalBill }
    fun totalPaidOf(shopName: String) = payments.filter { it.point == shopName }.sumOf { it.amount }
    fun dueOf(shopName: String) = totalBillOf(shopName) - totalPaidOf(shopName)
    fun shopByName(name: String) = shops.firstOrNull { it.name == name }

    /** Balance per shop name (bills − payments), for every shop. */
    fun balances(): Map<String, Double> {
        val map = HashMap<String, Double>()
        shops.forEach { map[it.name] = 0.0 }
        orders.forEach { map[it.point] = (map[it.point] ?: 0.0) + it.totalBill }
        payments.forEach { map[it.point] = (map[it.point] ?: 0.0) - it.amount }
        return map
    }
}
