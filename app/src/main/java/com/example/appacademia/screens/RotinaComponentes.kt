package com.example.appacademia.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

internal val DiasDaSemana = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")

internal fun Int.comoTreinos(): String = if (this == 1) "1 treino" else "$this treinos"

@Composable
internal fun EstadoDaRotina(rotina: RotinaState, onRecarregar: () -> Unit) {
    if (rotina.carregando) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = VerdeGymTrack)
        Text("Carregando rotina…", color = Color.LightGray)
    } else if (rotina.erro != null) {
        Text(rotina.erro, color = Color.LightGray)
        TextButton(onClick = onRecarregar) { Text("Tentar novamente", color = VerdeGymTrack) }
    }
}

@Composable
internal fun ResumoSemanal(rotina: RotinaState) {
    val total = rotina.daSemana().size
    CartaoGymTrack("Resumo semanal") {
        val meta = rotina.meta
        if (meta == null) {
            DadoGymTrack("Treinos concluídos", total.comoTreinos())
            Text("Meta semanal ainda não definida.", color = Color.LightGray)
        } else {
            DadoGymTrack("Treinos concluídos", "$total de $meta")
            LinearProgressIndicator(
                progress = { (total.toFloat() / meta).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = VerdeGymTrack,
                trackColor = Color(0xFF4A4E42)
            )
        }
    }
}

@Composable
internal fun RotinaDaSemana(rotina: RotinaState, onTreinoClick: ((String) -> Unit)? = null) {
    val concluidos = rotina.daSemana().groupBy { it.dia }
    CartaoGymTrack("Rotina da semana") {
        DiasDaSemana.forEachIndexed { indice, rotulo ->
            val data = rotina.inicioSemana.plusDays(indice.toLong())
            val feitos = concluidos[data.toString()].orEmpty()
            val planejados = rotina.dias.filter { it.diaDaSemana == indice + 1 }
            val resumo = when {
                feitos.size == 1 -> "1 treino concluído"
                feitos.isNotEmpty() -> "${feitos.size} treinos concluídos"
                planejados.size == 1 -> "1 treino planejado"
                planejados.isNotEmpty() -> "${planejados.size} treinos planejados"
                else -> "Sem treino planejado"
            }
            DadoGymTrack(
                rotulo + if (data == rotina.hoje) " • Hoje" else "",
                resumo
            )
            planejados.forEach { item ->
                val nome = item.treino.nome + if (feitos.any { it.treinoId == item.treinoId }) " • Concluído" else ""
                if (onTreinoClick == null) {
                    Text(nome, color = Color.LightGray)
                } else {
                    TextButton(onClick = { onTreinoClick(item.treinoId) }) { Text(nome, color = VerdeGymTrack) }
                }
            }
            feitos.filter { realizado -> planejados.none { it.treinoId == realizado.treinoId } }
                .forEach { Text(it.nomeTreino, color = Color.LightGray) }
        }
    }
}
