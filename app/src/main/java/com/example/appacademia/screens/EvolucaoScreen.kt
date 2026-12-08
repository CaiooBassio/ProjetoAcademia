package com.example.appacademia.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.appacademia.ui.theme.AppAcademiaTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun EvolucaoScreen(
    onVoltarClick: (() -> Unit)? = null,
    rotina: RotinaState = RotinaState(),
    onRecarregar: () -> Unit = {}
) {
    PaginaGymTrack("Evolução", onVoltarClick) {
        if (rotina.carregando || rotina.erro != null) {
            EstadoDaRotina(rotina, onRecarregar)
        } else {
            ResumoSemanal(rotina)

            CartaoGymTrack("Treinos por semana") {
                listOf("Semana atual", "Semana anterior", "Duas semanas atrás")
                    .forEachIndexed { indice, rotulo ->
                        DadoGymTrack(rotulo, rotina.daSemana(indice.toLong()).size.comoTreinos())
                    }
            }

            CartaoGymTrack("Histórico das últimas três semanas") {
                if (rotina.concluidos.isEmpty()) Text("Nenhum treino concluído nesse período.")
                rotina.concluidos.sortedByDescending { it.dia }.forEach { concluido ->
                    DadoGymTrack(
                        LocalDate.parse(concluido.dia).format(FormatoDiaMes),
                        concluido.nomeTreino
                    )
                }
            }
        }
    }
}

private val FormatoDiaMes = DateTimeFormatter.ofPattern("dd/MM")

@Preview(showBackground = true)
@Composable
private fun EvolucaoScreenPreview() {
    AppAcademiaTheme {
        EvolucaoScreen(rotina = RotinaState(carregando = false))
    }
}
