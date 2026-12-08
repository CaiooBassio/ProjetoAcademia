package com.example.appacademia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val VerdeGymTrack = Color(0xFFB7F34A)

@Composable
internal fun PaginaGymTrack(
    titulo: String,
    onVoltarClick: (() -> Unit)? = null,
    conteudo: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10110F))
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("GYMTRACK", color = VerdeGymTrack, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        if (onVoltarClick != null) {
            TextButton(onClick = onVoltarClick) {
                Text("Voltar", color = VerdeGymTrack)
            }
        }
        Text(titulo, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        conteudo()
    }
}

@Composable
internal fun CartaoGymTrack(titulo: String, conteudo: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF242620), contentColor = Color.White)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, color = VerdeGymTrack, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            conteudo()
        }
    }
}

@Composable
internal fun DadoGymTrack(rotulo: String, valor: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(rotulo, color = Color.LightGray, fontSize = 13.sp)
        Text(valor, color = Color.White, fontSize = 16.sp)
    }
}
