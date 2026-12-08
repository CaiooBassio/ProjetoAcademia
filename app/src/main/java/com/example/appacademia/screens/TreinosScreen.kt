package com.example.appacademia.screens

import com.example.appacademia.data.model.Treino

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
    treinos: List<Treino>,
    rotina: RotinaState? = null,
    onRecarregarRotina: () -> Unit = {},
    carregando: Boolean = false,
    erro: String? = null,
    onRecarregarClick: () -> Unit = {},
    onTreinoClick: (Treino) -> Unit = {},
    onVoltarClick: () -> Unit = {},
    onAdicionarTreinoClick: () -> Unit = {}
) {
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .safeDrawingPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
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
            }
        }

        if (rotina != null) {
            item {
                if (rotina.carregando || rotina.erro != null) {
                    Column { EstadoDaRotina(rotina, onRecarregarRotina) }
                } else {
                    val abrirTreinoPlanejado: ((String) -> Unit)? = if (carregando || erro != null) {
                        null
                    } else {
                        { id -> treinos.firstOrNull { it.id == id }?.let(onTreinoClick) }
                    }
                    RotinaDaSemana(rotina, abrirTreinoPlanejado)
                }
            }
        }

        item {
            Column {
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
            }
        }

        if (carregando) {
            item {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Verde)
                Text("Carregando treinos…", color = Color.LightGray)
            }
        } else if (erro != null) {
            item {
                Text(erro, color = Color.LightGray)
                TextButton(onClick = onRecarregarClick) { Text("Tentar novamente", color = Verde) }
            }
        } else if (treinosFiltrados.isEmpty()) {
            item {
                Text(
                    text = "Nenhum treino encontrado.",
                    color = Color.LightGray,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        items(treinosFiltrados, key = { it.id }) { treino ->
            Card(
                onClick = { onTreinoClick(treino) },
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
                        text = "${treino.exercicios} exercícios  •  " +
                            (treino.duracaoMinutos?.let { "$it min" } ?: "Duração indisponível"),
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }
            }
        }

        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                    onClick = onVoltarClick
                ) {
                    Text("Voltar", color = Color.LightGray)
                }
            }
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
