package com.example.appacademia.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appacademia.data.model.ExercicioDoTreino
import com.example.appacademia.data.model.Treino

internal data class DetalhesTreinoState(
    val treino: Treino,
    val exercicios: List<ExercicioDoTreino> = emptyList(),
    val carregando: Boolean = true,
    val erroConsulta: String? = null,
    val excluindo: Boolean = false,
    val erroExclusao: String? = null
)

@Composable
internal fun DetalhesTreinoDialog(
    estado: DetalhesTreinoState,
    rotina: RotinaState,
    salvandoRotina: Boolean,
    retornoRotina: String?,
    onSalvarDias: (Set<Int>) -> Unit,
    onConcluir: () -> Unit,
    onFechar: () -> Unit,
    onRecarregar: () -> Unit,
    onExcluir: () -> Unit
) {
    var confirmando by rememberSaveable { mutableStateOf(false) }
    val treino = estado.treino

    if (confirmando) {
        AlertDialog(
            onDismissRequest = { if (!estado.excluindo) confirmando = false },
            title = { Text("Excluir treino?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("O treino \"${treino.nome}\" será excluído. Seus exercícios continuam no catálogo.")
                    estado.erroExclusao?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = onExcluir, enabled = !estado.excluindo) {
                    Text(if (estado.excluindo) "Excluindo…" else "Excluir treino", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmando = false }, enabled = !estado.excluindo) {
                    Text("Cancelar")
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(treino.nome) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(treino.categoria + (treino.duracaoMinutos?.let { " • $it min" } ?: ""))
                RotinaDoTreino(
                    treino = treino,
                    rotina = rotina,
                    salvando = salvandoRotina,
                    retorno = retornoRotina,
                    onSalvarDias = onSalvarDias,
                    onConcluir = onConcluir
                )
                Text("Exercícios", style = MaterialTheme.typography.titleSmall)
                when {
                    estado.carregando -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    estado.erroConsulta != null -> {
                        Text(estado.erroConsulta, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = onRecarregar) { Text("Tentar novamente") }
                    }
                    estado.exercicios.isEmpty() -> Text("Nenhum exercício vinculado.")
                    else -> {
                        estado.exercicios.forEach { vinculo ->
                            Column {
                                Text(vinculo.exercicio.nome, style = MaterialTheme.typography.bodyLarge)
                                val valores = listOfNotNull(
                                    vinculo.series?.let { if (it == 1) "1 série" else "$it séries" },
                                    vinculo.repeticoes?.let { if (it == 1) "1 repetição" else "$it repetições" }
                                )
                                if (valores.isNotEmpty()) Text(valores.joinToString(" • "))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onFechar, enabled = !salvandoRotina) { Text("Fechar") }
        },
        dismissButton = {
            TextButton(onClick = { confirmando = true }, enabled = !estado.carregando && !salvandoRotina) {
                Text("Excluir treino", color = MaterialTheme.colorScheme.error)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RotinaDoTreino(
    treino: Treino,
    rotina: RotinaState,
    salvando: Boolean,
    retorno: String?,
    onSalvarDias: (Set<Int>) -> Unit,
    onConcluir: () -> Unit
) {
    val diasSalvos = rotina.dias.filter { it.treinoId == treino.id }
        .map { it.diaDaSemana }.sorted()
    var dias by rememberSaveable(treino.id, diasSalvos) { mutableStateOf(ArrayList(diasSalvos)) }
    val disponivel = !rotina.carregando && rotina.erro == null && !salvando
    val concluidoHoje = rotina.daSemana().any {
        it.treinoId == treino.id && it.dia == rotina.hoje.toString()
    }

    Text("Dias da rotina", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        DiasDaSemana.forEachIndexed { indice, dia ->
            val numero = indice + 1
            FilterChip(
                selected = numero in dias,
                enabled = disponivel,
                onClick = {
                    dias = ArrayList(if (numero in dias) dias - numero else dias + numero)
                },
                label = { Text(dia) }
            )
        }
    }
    TextButton(
        onClick = { onSalvarDias(dias.toSet()) },
        enabled = disponivel && dias.toSet() != diasSalvos.toSet()
    ) { Text("Salvar dias") }
    TextButton(onClick = onConcluir, enabled = disponivel && !concluidoHoje) {
        Text(if (concluidoHoje) "Concluído hoje" else "Concluir treino hoje")
    }
    if (salvando || rotina.carregando) LinearProgressIndicator(Modifier.fillMaxWidth())
    (rotina.erro ?: retorno)?.let { Text(it) }
}
