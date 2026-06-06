package com.example.projectpam.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PenjualanInsert(

    @SerialName("kas_id")
    val kasId: String,

    @SerialName("pelanggan_id")
    val pelangganId: String? = null,

    val total: Double,

    @SerialName("jumlah_bayar")
    val jumlahBayar: Double,

    val status: String = "selesai"
)