package com.example.appacademia.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TreinoExercicio(
    @SerialName("exercicio_id") val exercicioId: String,
    val series: Int?,
    val repeticoes: Int?
)
