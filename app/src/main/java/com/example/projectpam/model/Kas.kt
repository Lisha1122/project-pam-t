package com.example.projectpam.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Kas(
    val id: String,
    val nama: String,
    val saldo: Double,

    @SerialName("is_active")
    val isActive: Boolean
)