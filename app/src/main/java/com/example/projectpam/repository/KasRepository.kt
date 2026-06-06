package com.example.projectpam.repository

import com.example.projectpam.data.SupabaseClientProvider
import com.example.projectpam.model.Kas
import io.github.jan.supabase.postgrest.from

class KasRepository {
    private val supabase = SupabaseClientProvider.client

    // Fungsi untuk mengambil semua data dari tabel "kas"
    suspend fun getAllKas(): List<Kas> {
        return supabase
            .from("kas")
            .select()
            .decodeList<Kas>()
    }
}