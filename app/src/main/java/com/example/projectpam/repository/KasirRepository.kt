package com.example.projectpam.repository

import com.example.projectpam.data.SupabaseClientProvider
import com.example.projectpam.model.PenjualanInsert
import com.example.projectpam.model.PenjualanItemInsert
import com.example.projectpam.model.PenjualanResponse
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class KasirRepository {

    private val supabase = SupabaseClientProvider.client

    // Insert data induk transaksi penjualan ke tabel Supabase
    suspend fun insertPenjualan(data: PenjualanInsert): String {
        val result = supabase
            .from("penjualan")
            .insert(data) {
                select()
            }
            .decodeSingle<PenjualanResponse>()

        return result.id
    }

    // Bulk insert seluruh item belanjaan kasir ke tabel penjualan_item
    suspend fun insertPenjualanItems(items: List<PenjualanItemInsert>) {
        supabase
            .from("penjualan_item")
            .insert(items)
    }

    // Mengurangi stok barang di database Supabase menggunakan RPC (Stored Procedure)
    suspend fun kurangiStokProduk(produkId: String, qtyTerjual: Int) {
        // Perbaikan: Gunakan .postgrest.rpc atau panggil langsung dari plugin client
        supabase.postgrest.rpc(
            function = "kurangi_stok_produk",
            parameters = buildJsonObject {
                put("p_produk_id", produkId)
                put("p_qty", qtyTerjual)
            }
        )
    }
}