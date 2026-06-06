package com.example.projectpam.repository

import com.example.projectpam.data.SupabaseClientProvider
import com.example.projectpam.model.Barang
import io.github.jan.supabase.postgrest.from

class BarangRepository {
    private val supabase = SupabaseClientProvider.client

    // Fungsi untuk mengambil semua data dari tabel "produk"
    suspend fun getAllBarang(): List<Barang> {
        return supabase
            .from("produk")
            .select()
            .decodeList<Barang>()
    }
}