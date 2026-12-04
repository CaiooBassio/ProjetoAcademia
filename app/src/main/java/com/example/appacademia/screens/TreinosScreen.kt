package com.example.appacademia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.collections.listOf

private val Fundo = Color(0xFF10110F)
private val Verde = Color(0xFFB7F34A)
private val Cinza = Color(0xFF1D1F1B)


@Composable
fun TreinosScreen(
    treinosTemporarios: List<Treino>,
    onVoltarClick: () -> Unit = {},
    onAdicionarTreinoClick: () -> Unit = {}
) {
    val treinos = mutableListOf(
        Treino("Treino de pernas", "Pernas", 6, "50 min"),
        Treino("Treino de superiores", "Braços", 5, "45 min"),
        Treino("Treino de peito", "Peito", 4, "40 min"),
        Treino("Treino de costas", "Costas", 5, "45 min"),
        Treino("Treino abdominal", "Abdômen", 4, "20 min")
    )
    treinos.addAll(treinosTemporarios)

    var categoriaSelecionada by remember { mutableStateOf("Todos") }
    var pesquisa by remember { mutableStateOf("") }

    val categorias = listOf(
        "Todos", "Pernas", "Braços", "Peito", "Costas", "Abdômen"
    )

    val treinosFiltrados = treinos.filter { treino ->
        (categoriaSelecionada == "Todos" ||
                treino.categoria == categoriaSelecionada) &&
                treino.nome.contains(pesquisa, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(20.dp)
    ) {

        Text(
            text = "GYMTRACK",
            color = Verde,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Meus treinos",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Organize e acompanhe seus exercícios.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        OutlinedTextField(
            value = pesquisa,
            onValueChange = { pesquisa = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Buscar treino...", color = Color.Gray)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Verde,
                unfocusedBorderColor = Color.DarkGray,
                cursorColor = Verde
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Categorias",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categorias.take(3).forEach { categoria ->
                CategoriaBotao(
                    texto = categoria,
                    selecionada = categoriaSelecionada == categoria,
                    onClick = { categoriaSelecionada = categoria }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categorias.drop(3).forEach { categoria ->
                CategoriaBotao(
                    texto = categoria,
                    selecionada = categoriaSelecionada == categoria,
                    onClick = { categoriaSelecionada = categoria }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Treinos cadastrados",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${treinosFiltrados.size} treinos",
                color = Verde,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (treinosFiltrados.isEmpty()) {
                item {
                    Text(
                        text = "Nenhum treino encontrado.",
                        color = Color.LightGray,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            items(treinosFiltrados) { treino ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Cinza
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = treino.nome,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = treino.categoria,
                            color = Verde,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${treino.exercicios} exercícios  •  ${treino.duracao}",
                            color = Color.LightGray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onAdicionarTreinoClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde,
                contentColor = Fundo
            )
        ) {
            Text(
                text = "+ Adicionar treino",
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = onVoltarClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Voltar", color = Color.LightGray)
        }
    }
}

@Composable
private fun CategoriaBotao(
    texto: String,
    selecionada: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(
            horizontal = 12.dp,
            vertical = 4.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selecionada) Verde else Cinza,
            contentColor = if (selecionada) Fundo else Color.White
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = texto,
            fontSize = 12.sp
        )
    }
}