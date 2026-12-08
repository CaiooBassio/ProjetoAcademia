package com.example.appacademia.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ExercicioDoTreino(
    val exercicio: NomeExercicio,
    val series: Int?,
    val repeticoes: Int?
) {
    @Serializable
    data class NomeExercicio(val nome: String)
}
