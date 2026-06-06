package com.example.projectpam.viewmodel

sealed class KasirUiState {
    object Idle : KasirUiState()
    object Loading : KasirUiState()

    data class Success(
        val penjualanId: String,
        val total: Double,
        val jumlahBayar: Double,
        val kembalian: Double
    ) : KasirUiState()

    data class Error(
        val message: String
    ) : KasirUiState()
}