package com.example.traders.core.network

//import com.example.traders.data.model.*
import androidx.contentpager.content.Query
import com.example.traders.data.model.DailyRateDto
import com.example.traders.data.model.DeliveryPointDto
import com.example.traders.data.model.OrderDto
import com.example.traders.data.model.TransactionDto
import retrofit2.http.GET
import retrofit2.http.Query

interface SuperbaseApi{
    @GET("rest/v1/delivery_points")
    suspend fun getDeliveryPoints(
        @Query("select") select: String ="*",
        @Query("order") order: String ="created_at.asc,name.asc"
    ): List<DeliveryPointDto>

    @GET("rest/v1/transactions")
    suspend fun getTransactions(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<TransactionDto>


    // 3. Orders API

    @GET("rest/v1/orders")
    suspend fun getOrders(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<OrderDto>


    // 4. Daily Rates API

    @GET("rest/v1/daily_rates")
    suspend fun getDailyRates(
        @Query("select") select: String = "*"
    ): List<DailyRateDto>
}



