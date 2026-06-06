package com.example.projectpam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectpam.model.Kas
import com.example.projectpam.repository.KasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KasViewModel : ViewModel() {

    private val kasRepository = KasRepository()

    // Menggunakan ListUiState yang menampung model Kas asli milikmu
    private val _uiState = MutableStateFlow<ListUiState<Kas>>(ListUiState.Loading)
    val uiState: StateFlow<ListUiState<Kas>> = _uiState.asStateFlow()

    init {
        loadKas()
    }

    fun loadKas() {
        viewModelScope.launch {
            _uiState.value = ListUiState.Loading
            try {
                // Memanggil fungsi fetch data dari KasRepository milikmu
                // Sesuaikan nama fungsi 'getAllKas()' jika di dalam KasRepository kamu menamainya berbeda
                val daftarKas = kasRepository.getAllKas()
                _uiState.value = ListUiState.Success(daftarKas)
            } catch (e: Exception) {
                _uiState.value = ListUiState.Error(e.message ?: "Gagal memuat data kas")
            }
        }
    }
}