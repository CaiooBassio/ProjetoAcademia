package com.example.appacademia.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.appacademia.ui.theme.AppAcademiaTheme

@Composable
fun PerfilScreen(
    nome: String = "",
    email: String = "",
    objetivo: String = "",
    metaSemanal: Int? = null
) {
    PaginaGymTrack("Perfil") {
        CartaoGymTrack("Dados pessoais") {
            DadoGymTrack("Nome", nome.ifBlank { "Não informado" })
            DadoGymTrack("E-mail", email.ifBlank { "Não informado" })
        }
        CartaoGymTrack("Minha rotina") {
            DadoGymTrack("Objetivo", objetivo.ifBlank { "Não definido" })
            val meta = when (metaSemanal) {
                null -> "Não definida"
                1 -> "1 treino por semana"
                else -> "$metaSemanal treinos por semana"
            }
            DadoGymTrack("Meta semanal", meta)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PerfilScreenPreview() {
    AppAcademiaTheme {
        PerfilScreen(
            nome = "Mariana Costa",
            email = "mariana@example.com",
            objetivo = "Ganhar força",
            metaSemanal = 5
        )
    }
}
