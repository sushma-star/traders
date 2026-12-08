package com.example.traders.data.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

/*
 * Response models for the Supabase tables.
 * Numeric columns are read as Double because Postgres "numeric" can return decimals.
 */

@Serializable
data class DeliveryPointDto(
    val id: String = "",
    val name: String = "",
    val owner: String? = null,
    val phone: String? = null,
    val location: String? = null,
    val extra_rate: Double = 0.0,
    val shop_number: Int? = null,
    val is_active: Boolean? = null,
    val created_at: String = ""
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class TransactionDto(
    val id: String = "",
    @JsonNames("tx_data")
    val tx_date: String = "",
    val point_name: String = "",
    val amount: Double = 0.0,
    val mode: String? = null,
    val created_at: String = ""
)

@Serializable
data class OrderDto(
    val id: String = "",
    val order_date: String = "",
    val point_name: String = "",
    val boxes: Double = 0.0,
    val weight: Double = 0.0,
    val rate: Double = 0.0,
    val total_bill: Double = 0.0,
    val created_at: String = ""
)

@Serializable
data class DailyRateDto(
    val id: String = "",
    val rate_date: String = "",
    val rate: Double = 0.0,
    val created_at: String = ""
)
