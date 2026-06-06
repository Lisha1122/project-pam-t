package com.example.projectpam.viewmodel

sealed interface ListUiState<out T> {
    object Loading : ListUiState<Nothing>
    data class Success<out T>(val data: List<T>) : ListUiState<T>
    data class Error(val message: String) : ListUiState<Nothing>
}