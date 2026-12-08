package com.example.traders.core.network

import com.example.traders.data.model.DailyRateDto
import com.example.traders.data.model.DeliveryPointDto
import com.example.traders.data.model.OrderDto
import com.example.traders.data.model.TransactionDto
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApi {

    // ---------- Delivery points (shops) ----------
    @GET(ApiEndpoints.DELIVERY_POINTS)
    suspend fun getDeliveryPoints(
        @Query("select") select: String = ApiEndpoints.SELECT_ALL,
        @Query("order") order: String = ApiEndpoints.ORDER_POINTS
    ): List<DeliveryPointDto>

    @Headers(ApiEndpoints.HEADER_RETURN)
    @POST(ApiEndpoints.DELIVERY_POINTS)
    suspend fun insertDeliveryPoint(@Body body: JsonArray): List<DeliveryPointDto>

    @Headers(ApiEndpoints.HEADER_RETURN)
    @PATCH(ApiEndpoints.DELIVERY_POINTS)
    suspend fun updateDeliveryPoint(
        @Query("id") idFilter: String,
        @Body body: JsonObject
    ): List<DeliveryPointDto>

    @DELETE(ApiEndpoints.DELIVERY_POINTS)
    suspend fun deleteDeliveryPointByIdOrName(@Query("or") orFilter: String)

    @DELETE(ApiEndpoints.DELIVERY_POINTS)
    suspend fun deleteDeliveryPointByName(@Query("name") nameFilter: String)

    // ---------- Daily rates ----------
    @GET(ApiEndpoints.DAILY_RATES)
    suspend fun getDailyRates(
        @Query("select") select: String = ApiEndpoints.SELECT_ALL
    ): List<DailyRateDto>

    @Headers(ApiEndpoints.HEADER_UPSERT)
    @POST(ApiEndpoints.DAILY_RATES)
    suspend fun upsertDailyRate(
        @Body body: JsonArray,
        @Query("on_conflict") onConflict: String = ApiEndpoints.CONFLICT_RATE_DATE
    ): List<DailyRateDto>

    // ---------- Orders ----------
    @GET(ApiEndpoints.ORDERS)
    suspend fun getOrders(
        @Query("select") select: String = ApiEndpoints.SELECT_ALL,
        @Query("order") order: String = ApiEndpoints.ORDER_LATEST_FIRST
    ): List<OrderDto>

    @Headers(ApiEndpoints.HEADER_UPSERT)
    @POST(ApiEndpoints.ORDERS)
    suspend fun upsertOrders(
        @Body body: JsonArray,
        @Query("on_conflict") onConflict: String = ApiEndpoints.CONFLICT_ID
    ): List<OrderDto>

    @Headers(ApiEndpoints.HEADER_RETURN)
    @PATCH(ApiEndpoints.ORDERS)
    suspend fun updateOrder(
        @Query("id") idFilter: String,
        @Body body: JsonObject
    ): List<OrderDto>

    @DELETE(ApiEndpoints.ORDERS)
    suspend fun deleteOrders(@Query("id") idFilter: String)

    // ---------- Transactions (payments) ----------
    @GET(ApiEndpoints.TRANSACTIONS)
    suspend fun getTransactions(
        @Query("select") select: String = ApiEndpoints.SELECT_ALL,
        @Query("order") order: String = ApiEndpoints.ORDER_LATEST_FIRST
    ): List<TransactionDto>

    @Headers(ApiEndpoints.HEADER_RETURN)
    @POST(ApiEndpoints.TRANSACTIONS)
    suspend fun insertTransactions(@Body body: JsonArray): List<TransactionDto>

    @DELETE(ApiEndpoints.TRANSACTIONS)
    suspend fun deleteTransaction(@Query("id") idFilter: String)
}
