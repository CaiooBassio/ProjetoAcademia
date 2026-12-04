package com.example.appacademia.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.appacademia.ui.theme.AppAcademiaTheme

@Composable
fun SobreAcademiaScreen(
    nome: String = "Academia",
    descricao: String = "",
    endereco: String = "",
    horarios: String = "",
    contato: String = ""
) {
    PaginaGymTrack("Sobre a academia") {
        CartaoGymTrack(nome) {
            DadoGymTrack("Sobre o espaço", descricao.ifBlank { "Descrição indisponível" })
        }
        CartaoGymTrack("Informações da unidade") {
            DadoGymTrack("Endereço", endereco.ifBlank { "Endereço indisponível" })
            DadoGymTrack("Horários de funcionamento", horarios.ifBlank { "Horários indisponíveis" })
            DadoGymTrack("Contato", contato.ifBlank { "Contato indisponível" })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SobreAcademiaScreenPreview() {
    AppAcademiaTheme {
        SobreAcademiaScreen(
            nome = "Academia Exemplo",
            descricao = "Espaço para musculação e treino funcional.",
            endereco = "Rua Exemplo, 100",
            horarios = "Segunda a sexta, das 6h às 22h\nSábado, das 8h às 14h",
            contato = "contato@example.com"
        )
    }
}
