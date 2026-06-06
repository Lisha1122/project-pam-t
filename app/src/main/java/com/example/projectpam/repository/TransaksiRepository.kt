package com.example.projectpam.repository

import com.example.projectpam.model.PenjualanInsert
import com.example.projectpam.model.PenjualanItemInsert
import com.example.projectpam.model.PenjualanResponse
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TransaksiRepository(private val supabaseClient: SupabaseClient) {

    suspend fun checkoutTransaksi(
        penjualan: PenjualanInsert,
        items: List<ParamItemMenebus>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. Insert ke tabel sales untuk mendapatkan ID transaksi utama
            val response = supabaseClient.postgrest.from("sales")
                .insert(penjualan) {
                    select()
                }
                .decodeSingle<PenjualanResponse>()

            // 2. Petakan item keranjang sesuai parameter model asli bahasa Indonesia kamu
            val penjualanItems = items.map {
                PenjualanItemInsert(
                    penjualanId = response.id,
                    produkId = it.productId,
                    namaProduk = it.namaProduk,
                    hargaSatuan = it.priceAtSale,
                    qty = it.quantity, // Tetap gunakan properti Double jika model kamu meminta Double
                    subtotal = it.quantity * it.priceAtSale
                )
            }

            // 3. Bulk insert detail item ke tabel sales_items
            supabaseClient.postgrest.from("sales_items").insert(penjualanItems)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class ParamItemMenebus(
    val productId: String,
    val namaProduk: String,
    val quantity: Double, // Ubah ke Double agar seragam dengan tipe data 'qty' dan 'stok' barang kamu
    val priceAtSale: Double
)