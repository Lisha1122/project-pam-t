package com.example.projectpam.model

data class PenjualanItem(
    val produkId: String,
    val namaProduk: String,
    val hargaSatuan: Double,
    val qty: Int,
    val stokTersedia: Int
) {
    val subtotal: Double
        get() = hargaSatuan * qty
}