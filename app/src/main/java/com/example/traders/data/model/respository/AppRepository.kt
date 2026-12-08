package com.example.traders.data.model.respository

import com.example.traders.core.constants.PaymentModes
import com.example.traders.core.network.ApiEndpoints
import com.example.traders.core.network.SupabaseApi
import com.example.traders.core.session.ShopLocalStore
import com.example.traders.data.model.AppData
import com.example.traders.data.model.DeliveryPointDto
import com.example.traders.data.model.NewPayment
import com.example.traders.data.model.Order
import com.example.traders.data.model.OrderDto
import com.example.traders.data.model.Payment
import com.example.traders.data.model.Shop
import com.example.traders.data.model.ShopForm
import com.example.traders.data.model.TransactionDto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import retrofit2.HttpException
import java.util.UUID
import kotlin.math.roundToLong

/** Readable error built from the Supabase error body. */
class ApiException(message: String) : Exception(message)

/**
 * Single source for all Supabase reads and writes.
 * Mirrors the web portal's data service so both apps behave the same.
 */
class AppRepository(
    private val api: SupabaseApi,
    private val localStore: ShopLocalStore
) {

    // ------------------------------------------------------------------ Load

    suspend fun loadAll(): AppData = call {
        coroutineScope {
            val points = async { api.getDeliveryPoints() }
            val orders = async { api.getOrders() }
            val transactions = async { api.getTransactions() }
            val rates = async { api.getDailyRates() }
            AppData(
                shops = mapShops(points.await()),
                orders = orders.await().map { it.toOrder() },
                payments = transactions.await().map { it.toPayment() },
                dailyRates = rates.await().associate { it.rate_date.take(10) to it.rate }
            )
        }
    }

    // ------------------------------------------------------------------ Shops

    suspend fun saveShop(form: ShopForm, existingShops: List<Shop>): Unit = call<Unit> {
        val shopNo = form.shopNo ?: ((existingShops.maxOfOrNull { it.shopNo } ?: 0) + 1)
        localStore.setActive(form.name, form.isActive)
        val base = buildJsonObject {
            put("name", form.name)
            put("owner", form.owner)
            put("phone", form.phone)
            put("location", form.location)
            put("extra_rate", form.extraRate)
        }
        val full = JsonObject(
            base + buildJsonObject {
                put("is_active", form.isActive)
                put("shop_number", shopNo)
            }
        )
        try {
            writeShop(form.id, full, shopNo)
        } catch (e: HttpException) {
            // Older tables may not have the optional columns yet: retry without them.
            val body = e.errorText()
            if (body.contains("is_active") || body.contains("shop_number")) {
                writeShop(form.id, base, shopNo)
            } else {
                throw ApiException(body)
            }
        }
    }

    private suspend fun writeShop(id: String?, body: JsonObject, shopNo: Int) {
        val saved = if (id.isNullOrBlank()) {
            api.insertDeliveryPoint(JsonArray(listOf(body)))
        } else {
            api.updateDeliveryPoint(ApiEndpoints.eq(id), body)
        }
        // Remember the shop number on the phone too (for tables without shop_number)
        saved.firstOrNull()?.id?.takeIf { it.isNotBlank() }?.let { savedId ->
            val numbers = localStore.numbers()
            numbers[savedId] = shopNo
            localStore.saveNumbers(numbers)
        }
    }

    suspend fun deleteShop(shop: Shop): Unit = call<Unit> {
        if (shop.id.isNotBlank()) {
            api.deleteDeliveryPointByIdOrName(ApiEndpoints.idOrName(shop.id, shop.name))
        } else {
            api.deleteDeliveryPointByName(ApiEndpoints.eq(shop.name))
        }
    }

    // ------------------------------------------------------------------ Rates

    /**
     * Saves the company base rate for a date, then calculates bills for every
     * order of that date that is weighed but not billed yet.
     * Returns how many bills were calculated.
     */
    suspend fun saveDailyRate(date: String, rate: Double, data: AppData): Int = call {
        api.upsertDailyRate(
            JsonArray(listOf(buildJsonObject {
                put("rate_date", date)
                put("rate", rate)
            }))
        )
        val pending = data.orders.filter { it.date == date && it.weight > 0 && it.totalBill <= 0 }
        if (pending.isNotEmpty()) {
            val updated = pending.map { order ->
                val extra = data.shopByName(order.point)?.extraRate ?: 0.0
                val finalRate = rate + extra
                order.copy(rate = finalRate, totalBill = (order.weight * finalRate).roundToLong().toDouble())
            }
            api.upsertOrders(JsonArray(updated.map { it.toJson() }))
        }
        pending.size
    }

    // ------------------------------------------------------------------ Orders

    /**
     * Saves box orders for many shops at once. If a shop already has an order
     * on that date the boxes are added to it. Returns how many were merged.
     */
    suspend fun saveOrdersBulk(date: String, boxesByShop: Map<String, Int>, existing: List<Order>): Int = call {
        val sameDay = existing.filter { it.date == date }.associateBy { it.point }
        var merged = 0
        val rows = boxesByShop.filter { it.value > 0 }.map { (point, boxes) ->
            val old = sameDay[point]
            if (old != null && old.id.isNotBlank()) {
                merged++
                old.copy(boxes = old.boxes + boxes)
            } else {
                Order(
                    id = UUID.randomUUID().toString(),
                    date = date,
                    point = point,
                    boxes = boxes,
                    weight = 0.0,
                    rate = 0.0,
                    totalBill = 0.0
                )
            }
        }
        api.upsertOrders(JsonArray(rows.map { it.toJson() }))
        merged
    }

    /** Updates an existing order (date, shop, boxes, weight, rate and bill). */
    suspend fun updateOrder(order: Order): Unit = call<Unit> {
        api.updateOrder(ApiEndpoints.eq(order.id), order.toJson(includeId = false))
    }

    suspend fun deleteOrders(orders: List<Order>): Unit = call<Unit> {
        val ids = orders.map { it.id }.filter { it.isNotBlank() }
        if (ids.isEmpty()) throw ApiException("Order ID is required to delete.")
        api.deleteOrders(ApiEndpoints.inList(ids))
    }

    // ------------------------------------------------------------------ Payments

    suspend fun savePayments(payments: List<NewPayment>): Unit = call<Unit> {
        if (payments.isEmpty()) return@call
        api.insertTransactions(
            JsonArray(payments.map {
                buildJsonObject {
                    put("tx_date", it.date)
                    put("point_name", it.point)
                    put("amount", it.amount)
                    put("mode", it.mode)
                }
            })
        )
        Unit
    }

    suspend fun deletePayment(payment: Payment): Unit = call<Unit> {
        if (payment.id.isBlank()) throw ApiException("Transaction ID is required to delete.")
        api.deleteTransaction(ApiEndpoints.eq(payment.id))
    }

    // ------------------------------------------------------------------ Mapping

    /**
     * Shop number: shop_number column, else the number saved on the phone, else the next free one.
     * Active: is_active column, else the status saved on the phone, else active.
     */
    private fun mapShops(points: List<DeliveryPointDto>): List<Shop> {
        val numbers = localStore.numbers()
        val active = localStore.activeMap()
        var maxNo = (points.mapNotNull { it.shop_number } + numbers.values).maxOrNull() ?: 0
        var changed = false
        val shops = points.map { p ->
            val number = p.shop_number ?: numbers[p.id] ?: run {
                maxNo += 1
                numbers[p.id] = maxNo
                changed = true
                maxNo
            }
            Shop(
                id = p.id,
                shopNo = number,
                name = p.name,
                owner = p.owner.orEmpty(),
                phone = p.phone.orEmpty(),
                location = p.location.orEmpty(),
                extraRate = p.extra_rate,
                isActive = p.is_active ?: active[p.name] ?: true
            )
        }
        if (changed) localStore.saveNumbers(numbers)
        return shops
    }

    private fun OrderDto.toOrder() = Order(
        id = id,
        date = order_date.take(10),
        point = point_name,
        boxes = boxes.toInt(),
        weight = weight,
        rate = rate,
        totalBill = total_bill
    )

    private fun TransactionDto.toPayment() = Payment(
        id = id,
        date = tx_date.take(10),
        point = point_name,
        amount = amount,
        mode = mode?.takeIf { it.isNotBlank() } ?: PaymentModes.CASH
    )

    private fun Order.toJson(includeId: Boolean = true): JsonObject = buildJsonObject {
        if (includeId) put("id", id)
        put("order_date", date)
        put("point_name", point)
        put("boxes", boxes)
        put("weight", weight)
        put("rate", rate)
        put("total_bill", totalBill)
    }

    // ------------------------------------------------------------------ Errors

    private suspend fun <T> call(block: suspend () -> T): T = try {
        block()
    } catch (e: HttpException) {
        throw ApiException(e.errorText().ifBlank { "HTTP ${e.code()}" })
    }

    private fun HttpException.errorText(): String {
        val raw = runCatching { response()?.errorBody()?.string() }.getOrNull().orEmpty()
        val message = runCatching {
            Json.parseToJsonElement(raw).jsonObject["message"]?.jsonPrimitive?.content
        }.getOrNull()
        return message ?: raw.ifBlank { "HTTP ${code()}" }
    }
}
