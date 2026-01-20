package com.example.invictus_shubham.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.invictus_shubham.data.repository.OrderRepository
import com.example.invictus_shubham.domain.model.Order
import com.example.invictus_shubham.domain.model.OrderStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {
    fun orders(userId: String) = orderRepository.getOrdersForUser(userId).asLiveData()
    fun ordersByStatus(userId: String, status: OrderStatus) = orderRepository.getOrdersForUserByStatus(userId, status).asLiveData()
    fun searchOrders(userId: String, keyword: String) = orderRepository.searchOrders(userId, keyword).asLiveData()
    fun orderHistory(orderId: String) = orderRepository.history(orderId).asLiveData()

    private val _orderState = MutableLiveData(UiState<Order>())
    val orderState: LiveData<UiState<Order>> = _orderState

    fun createOrder(bookId: String, buyerId: String, sellerId: String, quantity: Int, expectedPriceCents: Long?) {
        _orderState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = orderRepository.createOrder(bookId, buyerId, sellerId, quantity, expectedPriceCents)
            _orderState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "CREATE_ORDER_FAILED") }
            )
        }
    }

    fun updateStatus(orderId: String, status: OrderStatus) {
        _orderState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = orderRepository.updateStatus(orderId, status)
            _orderState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "UPDATE_ORDER_FAILED") }
            )
        }
    }

    fun payOrder(orderId: String, buyerId: String, paymentMethod: String) {
        _orderState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = orderRepository.payOrder(orderId, buyerId, paymentMethod)
            _orderState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "PAY_ORDER_FAILED") }
            )
        }
    }

    fun cancelOrder(orderId: String, userId: String) {
        _orderState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = orderRepository.cancelOrder(orderId, userId)
            _orderState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "CANCEL_ORDER_FAILED") }
            )
        }
    }

    fun loadOrder(orderId: String) {
        _orderState.value = UiState(loading = true)
        viewModelScope.launch {
            val order = orderRepository.getOrder(orderId)
            _orderState.value = if (order != null) {
                UiState(data = order)
            } else {
                UiState(error = "ORDER_NOT_FOUND")
            }
        }
    }
}
