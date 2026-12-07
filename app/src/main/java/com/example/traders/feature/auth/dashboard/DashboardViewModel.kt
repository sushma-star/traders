package com.example.traders.feature.auth.dashboard

import androidx.lifecycle.ViewModel
import com.example.traders.data.model.TransactionDto
import com.example.traders.data.model.respository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
data class ShopBalance(
    val shopName: String,
    val owner: String,
    val phone: String,
    val location: String,
    val balance: Long
)
data class DashboardUiState(
    val isLoading: Boolean = false,
    val error: String? = null,

    val totalPending: Long = 0,
    val todayCollections: Long = 0,
    val todayBoxes: Int = 0,
    val todayWeight: Double = 0.0,

    val todayRate: Int? = null,

    val shopBalances: List<ShopBalance> = emptyList(),
    val recentPayments: List<TransactionDto> = emptyList()
)
class DashboardViewModel(
    private val repository: DashboardRepository
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(DashboardUiState())

    val uiState: StateFlow<DashboardUiState> =
        _uiState.asStateFlow()
    init {
        refreshDashboard()
    }
    fun refreshDashboard() {

        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {

                // Call all four APIs

                val data = repository.getDashboardData()
                val today = LocalDate.now().toString()
                // Today's Transactions
                val todayTransactions =
                    data.transactions.filter {
                        it.tx_date == today
                    }
                val todayCollections =
                    todayTransactions.sumOf {
                        it.amount
                    }
                // Today's Orders
                val todayOrders =
                    data.orders.filter {
                        it.order_date == today
                    }
                val todayBoxes =
                    todayOrders.sumOf {
                        it.boxes
                    }
                val todayWeight =
                    todayOrders.sumOf {
                        it.weight
                    }
                // Total Transactions by Shop
                val paymentsByShop =
                    data.transactions.groupBy {
                        it.point_name
                    }.mapValues { entry ->
                        entry.value.sumOf {
                            it.amount
                        }
                    }
                // Total Orders by Shop
                val ordersByShop =
                    data.orders.groupBy {
                        it.point_name
                    }.mapValues { entry ->
                        entry.value.sumOf {
                            it.total_bill
                        }
                    }
                // Calculate Shop Balances
                val shopBalances =
                    data.deliveryPoints.map { point ->
                        val totalOrders =
                            ordersByShop[point.name] ?: 0L
                        val totalPayments =
                            paymentsByShop[point.name] ?: 0L
                        val balance =
                            (totalOrders - totalPayments)
                                .coerceAtLeast(0L)
                        ShopBalance(
                            shopName = point.name,
                            owner = point.owner,
                            phone = point.phone,
                            location = point.location,
                            balance = balance
                        )

                    }
                        .filter { it.balance > 0 }
                        .sortedByDescending {
                            it.balance
                        }

                // Total Pending

                val totalPending =
                    shopBalances.sumOf {
                        it.balance
                    }

                // Latest Daily Rate

                val latestRate =
                    data.dailyRates.maxByOrNull {
                        it.rate_date
                    }?.rate

                // Recent Payments

                val recentPayments =
                    data.transactions
                        .sortedByDescending {
                            it.created_at
                        }
                        .take(5)

                // Update UI

                _uiState.value = DashboardUiState(

                    isLoading = false,

                    totalPending = totalPending,

                    todayCollections = todayCollections,

                    todayBoxes = todayBoxes,

                    todayWeight = todayWeight,

                    todayRate = latestRate,

                    shopBalances = shopBalances,

                    recentPayments = recentPayments
                )

            } catch (e: Exception) {

                _uiState.value =
                    _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                            ?: "Something went wrong"
                    )
            }
        }
    }
}
