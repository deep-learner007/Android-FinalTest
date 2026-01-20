package com.example.invictus_shubham.ui.viewmodel

data class UiState<T>(
    val data: T? = null,
    val error: String? = null,
    val loading: Boolean = false
)
