package com.example.appacademia.screens

import com.example.appacademia.data.repository.DiaPlanejado
import com.example.appacademia.data.repository.TreinoRealizado
import java.time.LocalDate

data class RotinaState(
    val hoje: LocalDate = LocalDate.now(),
    val dias: List<DiaPlanejado> = emptyList(),
    val concluidos: List<TreinoRealizado> = emptyList(),
    val meta: Int? = null,
    val carregando: Boolean = true,
    val erro: String? = null
) {
    val inicioSemana: LocalDate get() = hoje.minusDays((hoje.dayOfWeek.value - 1).toLong())

    fun daSemana(semanasAtras: Long = 0): List<TreinoRealizado> {
        val inicio = inicioSemana.minusWeeks(semanasAtras)
        val fim = inicio.plusDays(6)
        return concluidos.filter { it.dia >= inicio.toString() && it.dia <= fim.toString() }
    }
}
