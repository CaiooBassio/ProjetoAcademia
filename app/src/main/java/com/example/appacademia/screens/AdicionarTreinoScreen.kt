package com.example.appacademia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.Int
import kotlin.String

private val Fundo = Color(0xFF10110F)
private val Verde = Color(0xFFB7F34A)

@Composable
fun AdicionarTreinoScreen(
    onVoltarClick: () -> Unit = {},
    onSalvarClick: (Treino) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Pernas") }
    var exercicios by remember { mutableIntStateOf(0) }
    var duracao by remember { mutableStateOf("") }

    val categorias = listOf(
        "Pernas",
        "Braços",
        "Peito",
        "Costas",
        "Abdômen",
        "Corpo todo",
        "Outro"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(20.dp)
    ) {

        Text(
            "GYMTRACK",
            color = Verde,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "Adicionar treino",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Cadastre um novo treino.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            "Nome do treino",
            color = Color.White
        )

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Ex: Treino de pernas")
            },
            singleLine = true,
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
            "Categoria",
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        categorias.forEach { item ->

            Row {
                RadioButton(
                    selected = categoria == item,
                    onClick = {
                        categoria = item
                    },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = Verde,
                        unselectedColor = Color.LightGray
                    )
                )

                Text(
                    item,
                    color = Color.White,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            "Exercicios",
            color = Color.White
        )

        OutlinedTextField(
            value = if (exercicios == 0) "" else exercicios.toString(),
            onValueChange = { novoValor ->
                if (novoValor.isEmpty()) {
                    exercicios = 0
                } else if (
                    novoValor.all { it.isDigit() } &&
                    novoValor.toIntOrNull()?.let { it > 0 } == true
                ) {
                    exercicios = novoValor.toInt()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Ex: 5 exercícios")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Verde,
                unfocusedBorderColor = Color.DarkGray,
                cursorColor = Verde
            )
        )

        Text(
            "Duração",
            color = Color.White
        )

        OutlinedTextField(
            value = duracao,
            onValueChange = { duracao = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Ex: 50 min")
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Verde,
                unfocusedBorderColor = Color.DarkGray,
                cursorColor = Verde
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (nome.isNotBlank()) {

                    onSalvarClick(
                        Treino(
                            nome = nome.trim(),
                            categoria = categoria,
                            exercicios = exercicios,
                            duracao = duracao.trim()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde,
                contentColor = Fundo
            )
        ) {
            Text(
                "SALVAR TREINO",
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = onVoltarClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "VOLTAR",
                color = Color.LightGray
            )
        }
    }
}
