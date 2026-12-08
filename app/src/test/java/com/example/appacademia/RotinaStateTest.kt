package com.example.appacademia

import com.example.appacademia.data.repository.TreinoRealizado
import com.example.appacademia.screens.RotinaState
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RotinaStateTest {
    @Test
    fun separaTreinosDeSegundaADomingoMesmoNaViradaDoAno() {
        val rotina = RotinaState(
            hoje = LocalDate.of(2027, 1, 3),
            concluidos = listOf(
                TreinoRealizado("1", "Semana anterior", "2026-12-27"),
                TreinoRealizado("2", "Segunda", "2026-12-28"),
                TreinoRealizado(null, "Treino excluído", "2027-01-03"),
                TreinoRealizado("3", "Segunda seguinte", "2027-01-04")
            )
        )

        assertEquals(LocalDate.of(2026, 12, 28), rotina.inicioSemana)
        assertEquals(listOf("Segunda", "Treino excluído"), rotina.daSemana().map { it.nomeTreino })
        assertEquals(listOf("Semana anterior"), rotina.daSemana(1).map { it.nomeTreino })
    }
}
