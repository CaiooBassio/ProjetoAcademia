package com.example.appacademia.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Treino(
    val id: String,
    val nome: String,
    val categoria: String,
    @SerialName("quantidade_exercicios")
    val exercicios: Int,
    @SerialName("duracao_minutos")
    val duracaoMinutos: Int?
)
