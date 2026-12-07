package com.example.traders.data.model.respository

import com.example.traders.data.model.DailyRateDto
import com.example.traders.data.model.DeliveryPointDto
import com.example.traders.data.model.OrderDto
import com.example.traders.data.model.TransactionDto
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.async

data class  DashboardData(
    val deliveryPoints: List<DeliveryPointDto>,
    val transactions:List<TransactionDto>,
    val orders: List<OrderDto>,
    val dailyRates: List<DailyRateDto>
)
class DashboardRepository(
    private val api : SupabaseApi
){
    suspend fun getDashboardData():DashboardData=
        coroutineScope{
            val points = async {
                api.getDeliveryPoints()
            }

            val transactions = async {
                api.getTransactions()
            }

            val orders = async {
                api.getOrders()
            }

            val rates = async {
                api.getDailyRates()
            }
            DashboardData(
                deliveryPoints = points.await(),
                transactions = transactions.await(),
                orders = orders.await(),
                dailyRates = rates.await()
            )
        }
}