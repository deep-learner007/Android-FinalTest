package com.example.invictus_shubham.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.invictus_shubham.data.repository.AuthRepository
import com.example.invictus_shubham.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _authState = MutableLiveData(UiState<User>())
    val authState: LiveData<UiState<User>> = _authState

    private val _profileState = MutableLiveData(UiState<User>())
    val profileState: LiveData<UiState<User>> = _profileState

    fun register(name: String, email: String, password: String) {
        _authState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = authRepository.register(name, email, password)
            _authState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "REGISTER_FAILED") }
            )
        }
    }

    fun login(email: String, password: String) {
        _authState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = authRepository.login(email, password)
            _authState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "LOGIN_FAILED") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    fun loadCurrentUser() {
        _profileState.value = UiState(loading = true)
        viewModelScope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                _profileState.value = UiState(error = "USER_NOT_FOUND")
            } else {
                _profileState.value = UiState(data = user)
            }
        }
    }

    fun updateProfile(name: String?, phone: String?) {
        _profileState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = authRepository.updateProfile(name, phone)
            _profileState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "UPDATE_FAILED") }
            )
        }
    }

    fun currentUserName(): String? = authRepository.currentUserName()
    fun currentUserEmail(): String? = authRepository.currentUserEmail()
    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()
}
