package com.example.appacademia.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Perfil(
    val nome: String,
    val objetivo: String?,
    @SerialName("meta_semanal") val metaSemanal: Int?
)
