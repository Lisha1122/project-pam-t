package com.example.projectpam.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PenjualanItemInsert(

    @SerialName("penjualan_id")
    val penjualanId: String,

    @SerialName("produk_id")
    val produkId: String,

    @SerialName("nama_produk")
    val namaProduk: String,

    @SerialName("harga_satuan")
    val hargaSatuan: Double,

    val qty: Double,

    val subtotal: Double
)