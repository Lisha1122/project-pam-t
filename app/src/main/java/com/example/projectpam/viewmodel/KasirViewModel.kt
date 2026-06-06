package com.example.projectpam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectpam.model.Barang
import com.example.projectpam.model.PenjualanInsert
import com.example.projectpam.model.PenjualanItem
import com.example.projectpam.model.PenjualanItemInsert
import com.example.projectpam.repository.BarangRepository
import com.example.projectpam.repository.KasirRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KasirViewModel : ViewModel() {

    private val kasirRepository = KasirRepository()
    private val barangRepository = BarangRepository()

    // --- State daftar produk (untuk dipilih) ---
    private val _produkList = MutableStateFlow<List<Barang>>(emptyList())
    val produkList: StateFlow<List<Barang>> = _produkList.asStateFlow()

    // --- State keranjang belanja ---
    private val _keranjang = MutableStateFlow<List<PenjualanItem>>(emptyList())
    val keranjang: StateFlow<List<PenjualanItem>> = _keranjang.asStateFlow()

    // --- State input jumlah bayar ---
    private val _jumlahBayar = MutableStateFlow("")
    val jumlahBayar: StateFlow<String> = _jumlahBayar.asStateFlow()

    // --- State kas yang dipilih ---
    private val _kasId = MutableStateFlow("")
    val kasId: StateFlow<String> = _kasId.asStateFlow()

    // --- State proses checkout ---
    private val _kasirUiState = MutableStateFlow<KasirUiState>(KasirUiState.Idle)
    val kasirUiState: StateFlow<KasirUiState> = _kasirUiState.asStateFlow()

    // =================================================================
    // LOGIKA PERHITUNGAN REAL-TIME (Disesuaikan dengan List<PenjualanItem>)
    // =================================================================

    // Total belanja — dihitung real-time menjumlahkan seluruh subtotal item di keranjang
    val totalBelanja: Double
        get() = _keranjang.value.sumOf { it.subtotal }

    // Kembalian — langsung mengkalkulasi selisih nominal begitu uang diinputkan
    val kembalian: Double
        get() {
            val uangMasuk = _jumlahBayar.value.toDoubleOrNull() ?: 0.0
            return if (uangMasuk >= totalBelanja) uangMasuk - totalBelanja else 0.0
        }

    // Muat semua produk aktif saat halaman dibuka
    fun loadProduk() {
        viewModelScope.launch {
            try {
                _produkList.value = barangRepository.getAllBarang()
                    .filter { it.isActive }
            } catch (e: Exception) {
                _kasirUiState.value = KasirUiState.Error("Gagal memuat produk: ${e.message}")
            }
        }
    }

    fun onJumlahBayarChange(value: String) {
        // Hanya terima angka
        if (value.all { it.isDigit() }) _jumlahBayar.value = value
    }

    fun onKasIdChange(value: String) { _kasId.value = value }

    // Tambah produk ke keranjang
    // Kalau sudah ada, tambah qty-nya
    fun tambahKeKeranjang(barang: Barang) {
        val current = _keranjang.value.toMutableList()
        val existing = current.indexOfFirst { it.produkId == barang.id }

        if (existing >= 0) {
            val item = current[existing]
            // Jangan melebihi stok
            if (item.qty < item.stokTersedia) {
                current[existing] = item.copy(qty = item.qty + 1)
            }
        } else {
            if (barang.stok.toInt() > 0) {
                current.add(
                    PenjualanItem(
                        produkId = barang.id,
                        namaProduk = barang.nama,
                        hargaSatuan = barang.harga,
                        qty = 1,
                        stokTersedia = barang.stok.toInt()
                    )
                )
            }
        }
        _keranjang.value = current
    }

    // Kurangi qty item di keranjang, kalau qty jadi 0 hapus dari keranjang
    fun kurangiDariKeranjang(produkId: String) {
        val current = _keranjang.value.toMutableList()
        val idx = current.indexOfFirst { it.produkId == produkId }
        if (idx >= 0) {
            val item = current[idx]
            if (item.qty <= 1) current.removeAt(idx)
            else current[idx] = item.copy(qty = item.qty - 1)
        }
        _keranjang.value = current
    }

    fun hapusDariKeranjang(produkId: String) {
        _keranjang.value = _keranjang.value.filter { it.produkId != produkId }
    }

    fun resetState() {
        _kasirUiState.value = KasirUiState.Idle
    }

    fun resetSemua() {
        _keranjang.value = emptyList()
        _jumlahBayar.value = ""
        _kasirUiState.value = KasirUiState.Idle
    }

    // =============================================
    // ALUR CHECKOUT UTAMA
    // =============================================
    fun checkout() {
        val items = _keranjang.value
        val bayar = _jumlahBayar.value.toDoubleOrNull() ?: 0.0
        val kasIdValue = _kasId.value

        // Validasi sebelum mulai
        if (items.isEmpty()) {
            _kasirUiState.value = KasirUiState.Error("Keranjang masih kosong")
            return
        }
        if (kasIdValue.isBlank()) {
            _kasirUiState.value = KasirUiState.Error("Pilih kas terlebih dahulu")
            return
        }
        if (bayar < totalBelanja) {
            _kasirUiState.value = KasirUiState.Error("Jumlah bayar kurang dari total belanja")
            return
        }

        viewModelScope.launch {
            try {
                _kasirUiState.value = KasirUiState.Loading

                // --- Langkah 1: Hitung total & kembalian ---
                val total = totalBelanja
                val kembalianFinal = bayar - total

                // --- Langkah 2: Insert ke tabel 'penjualan', dapat penjualanId ---
                val penjualanId = kasirRepository.insertPenjualan(
                    PenjualanInsert(
                        kasId = kasIdValue,
                        total = total,
                        jumlahBayar = bayar,
                        status = "selesai"
                    )
                )

                // --- Langkah 3: Mapping & insert ke tabel 'penjualan_item' ---
                val penjualanItems = items.map { item ->
                    PenjualanItemInsert(
                        penjualanId = penjualanId,
                        produkId = item.produkId,
                        namaProduk = item.namaProduk,
                        hargaSatuan = item.hargaSatuan,
                        qty = item.qty.toDouble(),
                        subtotal = item.subtotal
                    )
                }
                kasirRepository.insertPenjualanItems(penjualanItems)

                // --- Langkah 4: Loop perbarui stok tiap produk ---
                items.forEach { item ->
                    kasirRepository.kurangiStokProduk(
                        produkId = item.produkId,
                        qtyTerjual = item.qty
                    )
                }

                // --- Langkah 5: Ubah state ke Success ---
                _kasirUiState.value = KasirUiState.Success(
                    penjualanId = penjualanId,
                    total = total,
                    jumlahBayar = bayar,
                    kembalian = kembalianFinal
                )

            } catch (e: Exception) {
                _kasirUiState.value = KasirUiState.Error(
                    e.message ?: "Terjadi kesalahan saat checkout"
                )
            }
        }
    }
}