package com.example.appacademia.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.appacademia.ui.theme.AppAcademiaTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun EvolucaoScreen() {
    PaginaGymTrack("Evolução") {
        Text("Dados de exemplo", color = Color.LightGray)
        CartaoGymTrack("Meta semanal") {
            DadoGymTrack("Treinos concluídos", "3 de 5")
            LinearProgressIndicator(
                progress = { 3f / 5f },
                modifier = Modifier.fillMaxWidth(),
                color = VerdeGymTrack,
                trackColor = Color(0xFF4A4E42)
            )
        }
        CartaoGymTrack("Treinos nas últimas semanas") {
            DadoGymTrack("Semana atual", "3 treinos")
            DadoGymTrack("Semana anterior", "4 treinos")
            DadoGymTrack("Duas semanas atrás", "2 treinos")
        }
        CartaoGymTrack("Evolução de carga") {
            DadoGymTrack("Supino reto", "30 kg → 35 kg")
            DadoGymTrack("Agachamento livre", "40 kg → 45 kg")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EvolucaoScreenPreview() {
    AppAcademiaTheme {
        EvolucaoScreen()
    }
}
