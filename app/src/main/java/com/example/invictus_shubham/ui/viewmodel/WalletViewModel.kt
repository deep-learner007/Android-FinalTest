package com.example.invictus_shubham.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.invictus_shubham.data.repository.WalletRepository
import com.example.invictus_shubham.domain.model.Wallet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val walletRepository: WalletRepository
) : ViewModel() {
    fun wallet(userId: String) = walletRepository.wallet(userId).asLiveData()
    fun transactions(userId: String) = walletRepository.transactions(userId).asLiveData()

    private val _walletState = MutableLiveData(UiState<Wallet>())
    val walletState: LiveData<UiState<Wallet>> = _walletState

    fun recharge(userId: String, amountCents: Long, reference: String?) {
        _walletState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = walletRepository.recharge(userId, amountCents, reference)
            _walletState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "RECHARGE_FAILED") }
            )
        }
    }

    fun withdraw(userId: String, amountCents: Long, reference: String?) {
        _walletState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = walletRepository.withdraw(userId, amountCents, reference)
            _walletState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "WITHDRAW_FAILED") }
            )
        }
    }
}
