package com.example.traders.feature.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.util.formatRupees
import com.example.traders.core.util.formatWeight
import com.example.traders.data.model.AppData
import com.example.traders.data.model.NewPayment
import com.example.traders.data.model.Order
import com.example.traders.data.model.Payment
import com.example.traders.data.model.Shop
import com.example.traders.data.model.ShopForm
import com.example.traders.data.model.respository.AppRepository
import com.example.traders.feature.main.constants.MessageStrings
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val isLoading: Boolean = true,
    val hasLoaded: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val data: AppData = AppData()
)

data class UiMessage(val text: String, val isError: Boolean = false)

/**
 * Shared state for every screen (like the web's AppDataProvider):
 * loads all tables once, performs every save/delete and reloads the
 * affected table so all screens update together.
 */
class AppViewModel(
    private val repository: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    private val _messages = Channel<UiMessage>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private var loadJob: Job? = null
    private val data: AppData get() = _state.value.data

    init {
        refresh()
    }

    fun refresh() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val loaded = repository.loadAll()
                _state.update { it.copy(isLoading = false, hasLoaded = true, data = loaded) }
            } catch (e: Exception) {
                Log.e(TAG, "Load failed", e)
                val text = AppStrings.LOAD_ERROR_PREFIX + (e.message ?: AppStrings.GENERIC_ERROR)
                _state.update { it.copy(isLoading = false, error = text) }
                _messages.send(UiMessage(text, isError = true))
            }
        }
    }

    // ------------------------------------------------------------------ Shops

    fun saveShop(form: ShopForm, onSuccess: () -> Unit) = write(onSuccess) {
        repository.saveShop(form, data.shops)
        MessageStrings.shopSaved(form.name)
    }

    fun deleteShop(shop: Shop) = write {
        repository.deleteShop(shop)
        MessageStrings.shopDeleted(shop.name)
    }

    // ------------------------------------------------------------------ Rates

    fun saveDailyRate(date: String, rate: Double, onSuccess: () -> Unit = {}) = write(onSuccess) {
        val calculated = repository.saveDailyRate(date, rate, data)
        if (calculated > 0) MessageStrings.rateSavedWithBills(rate, calculated)
        else MessageStrings.rateSaved(rate, date)
    }

    // ------------------------------------------------------------------ Orders

    fun saveOrdersBulk(date: String, boxesByShop: Map<String, Int>, onSuccess: () -> Unit) =
        write(onSuccess) {
            val merged = repository.saveOrdersBulk(date, boxesByShop, data.orders)
            val shops = boxesByShop.count { it.value > 0 }
            val boxes = boxesByShop.values.sum()
            MessageStrings.ordersSaved(shops, boxes, merged)
        }

    fun updateOrder(order: Order, onSuccess: () -> Unit) = write(onSuccess) {
        repository.updateOrder(order)
        MessageStrings.ORDER_UPDATED
    }

    /** Saves weight and (if a rate exists) the bill for an order. */
    fun saveWeightBill(order: Order, weight: Double, rate: Double, totalBill: Double, onSuccess: () -> Unit) =
        write(onSuccess) {
            repository.updateOrder(order.copy(weight = weight, rate = rate, totalBill = totalBill))
            if (totalBill > 0) MessageStrings.billSaved(formatRupees(totalBill))
            else MessageStrings.weightSaved(formatWeight(weight), order.point)
        }

    fun deleteOrders(orders: List<Order>, onSuccess: () -> Unit = {}) = write(onSuccess) {
        repository.deleteOrders(orders)
        if (orders.size > 1) MessageStrings.ordersDeleted(orders.size) else MessageStrings.ORDER_DELETED
    }

    // ------------------------------------------------------------------ Payments

    fun savePayments(payments: List<NewPayment>, onSuccess: () -> Unit) = write(onSuccess) {
        repository.savePayments(payments)
        val total = formatRupees(payments.sumOf { it.amount })
        if (payments.size > 1) MessageStrings.paymentsSaved(payments.size, total)
        else MessageStrings.paymentSaved(total)
    }

    fun deletePayment(payment: Payment) = write {
        repository.deletePayment(payment)
        MessageStrings.PAYMENT_DELETED
    }

    // ------------------------------------------------------------------ Helpers

    /** Runs a save, shows the result message, then reloads all data. */
    private fun write(onSuccess: () -> Unit = {}, block: suspend () -> String) {
        if (_state.value.isSaving) return
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                val message = block()
                onSuccess()
                _messages.send(UiMessage(message))
                reloadSilently()
            } catch (e: Exception) {
                Log.e(TAG, "Save failed", e)
                _messages.send(UiMessage(MessageStrings.ERROR_PREFIX + (e.message ?: AppStrings.GENERIC_ERROR), isError = true))
            } finally {
                _state.update { it.copy(isSaving = false) }
            }
        }
    }

    private suspend fun reloadSilently() {
        try {
            val loaded = repository.loadAll()
            _state.update { it.copy(data = loaded, hasLoaded = true, error = null) }
        } catch (e: Exception) {
            Log.e(TAG, "Reload failed", e)
        }
    }

    class Factory(private val repository: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(AppViewModel::class.java)) { "Unknown ViewModel class" }
            return AppViewModel(repository) as T
        }
    }

    private companion object {
        const val TAG = "AppViewModel"
    }
}
