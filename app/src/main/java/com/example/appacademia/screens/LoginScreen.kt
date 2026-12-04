package com.example.appacademia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Fundo = Color(0xFF10110F)
private val Verde = Color(0xFFB7F34A)
private val Branco = Color(0xFFFFFFFF)

@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Boolean = { _, _ -> false },
    onCadastroClick: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "GYMTRACK",
            color = Verde,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "SEU TREINO. SUA EVOLUÇÃO.",
            color = Branco,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Bem-vindo de volta!",
            color = Branco,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Entre na sua conta para continuar.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                erro = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("E-mail") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Branco,
                unfocusedTextColor = Branco,
                focusedBorderColor = Verde,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Verde,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = Verde
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = senha,
            onValueChange = {
                senha = it
                erro = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Senha") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Branco,
                unfocusedTextColor = Branco,
                focusedBorderColor = Verde,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Verde,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = Verde
            )
        )

        if (erro.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = erro,
                color = Color(0xFFFF6B6B),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                erro = when {
                    email.isBlank() || senha.isBlank() ->
                        "Preencha todos os campos."

                    !email.contains("@") ->
                        "Digite um e-mail válido."

                    !onLoginClick(email.trim(), senha) ->
                        "Conta não encontrada ou dados incorretos."

                    else -> ""
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde,
                contentColor = Fundo
            )
        ) {
            Text(
                text = "ENTRAR",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ainda não tem uma conta?",
                color = Color.LightGray,
                fontSize = 13.sp
            )

            TextButton(onClick = onCadastroClick) {
                Text(
                    text = "Cadastre-se",
                    color = Verde,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

