package com.example.projectpam.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Barang(
    val id: String,
    val nama: String,
    val harga: Double,
    val stok: Double,

    @SerialName("is_active")
    val isActive: Boolean
)