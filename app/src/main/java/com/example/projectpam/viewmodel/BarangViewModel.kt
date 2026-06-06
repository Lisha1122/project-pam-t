package com.example.projectpam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectpam.model.Barang
import com.example.projectpam.repository.BarangRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BarangViewModel : ViewModel() {
    private val repository = BarangRepository()

    private val _uiState = MutableStateFlow<ListUiState<Barang>>(ListUiState.Loading)
    val uiState: StateFlow<ListUiState<Barang>> = _uiState.asStateFlow()

    init {
        loadBarang()
    }

    // Fungsi ini dipanggil dari Screen untuk mengambil data produk
    fun loadBarang() {
        viewModelScope.launch {
            try {
                _uiState.value = ListUiState.Loading
                val data = repository.getAllBarang()
                _uiState.value = ListUiState.Success(data)
            } catch (e: Exception) {
                _uiState.value = ListUiState.Error(e.message ?: "Gagal memuat data barang")
            }
        }
    }
}