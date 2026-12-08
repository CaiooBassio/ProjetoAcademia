package com.example.appacademia.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.appacademia.data.model.Academia
import com.example.appacademia.ui.theme.AppAcademiaTheme

sealed interface AcademiasState {
    data object Carregando : AcademiasState
    data object Erro : AcademiasState
    data class Conteudo(val academias: List<Academia>) : AcademiasState
}

@Composable
fun SobreAcademiaScreen(
    estado: AcademiasState,
    onRecarregar: () -> Unit = {},
    onVoltarClick: (() -> Unit)? = null
) {
    PaginaGymTrack("Sobre a academia", onVoltarClick) {
        when (estado) {
            AcademiasState.Carregando -> {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = VerdeGymTrack)
                Text("Carregando informações da academia…", color = Color.LightGray)
            }
            AcademiasState.Erro -> {
                Text("Não foi possível carregar as informações da academia.", color = Color.LightGray)
                TextButton(onClick = onRecarregar) {
                    Text("Tentar novamente", color = VerdeGymTrack)
                }
            }
            is AcademiasState.Conteudo -> {
                if (estado.academias.isEmpty()) {
                    Text("Nenhuma academia cadastrada.", color = Color.LightGray)
                }
                estado.academias.forEach { academia ->
                    CartaoGymTrack(academia.nome) {
                        val informacoes = listOf(
                            "Sobre o espaço" to academia.descricao,
                            "Endereço" to academia.endereco,
                            "Horários de funcionamento" to academia.horarios,
                            "Contato" to academia.contato
                        ).filterNot { it.second.isNullOrBlank() }

                        if (informacoes.isEmpty()) {
                            Text("Informações da unidade ainda não cadastradas.", color = Color.LightGray)
                        }
                        informacoes.forEach { (rotulo, valor) -> DadoGymTrack(rotulo, valor.orEmpty()) }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SobreAcademiaScreenPreview() {
    AppAcademiaTheme {
        SobreAcademiaScreen(
            estado = AcademiasState.Conteudo(
                listOf(
                    Academia(
                        nome = "Academia Exemplo",
                        descricao = "Espaço para musculação e treino funcional.",
                        endereco = "Rua Exemplo, 100",
                        horarios = "Segunda a sexta, das 6h às 22h\nSábado, das 8h às 14h",
                        contato = "contato@example.com"
                    )
                )
            )
        )
    }
}
