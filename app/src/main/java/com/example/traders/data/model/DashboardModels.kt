package com.example.traders.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DeliveryPointDto(
    val id:String,
    val name:String,
    val owner:String,
    val phone:String,
    val extra_rate:Int,
    val created: String,
    val location:String
)

@Serializable
data class TransactionDto(
    val id:String,
    val tx_data:String,
    val point_name:String,
    val amount:Long,
    val mode:String,
    val created_at:String
)

@Serializable
data class OrderDto(
    val id: String,
    val order_date: String,
    val point_name: String,
    val boxes: Int,
    val weight: Double,
    val rate: Int,
    val total_bill: Long,
    val created_at: String
)

@Serializable
data class DailyRateDto(
    val id: String,
    val rate_date: String,
    val rate: Int,
    val created_at: String
)