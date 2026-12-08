package com.example.appacademia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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

private val FundoCadastro = Color(0xFF10110F)
private val VerdeCadastro = Color(0xFFB7F34A)
private val BrancoCadastro = Color.White

@Composable
fun CadastroScreen(
    onCadastrarClick: (String, String, String) -> Unit = { _, _, _ -> },
    onLoginClick: () -> Unit = {},
    enviando: Boolean = false,
    erroRemoto: String? = null,
    aguardandoConfirmacao: Boolean = false
) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoCadastro)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "GYMTRACK",
            color = VerdeCadastro,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "COMECE SUA EVOLUÇÃO.",
            color = BrancoCadastro,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "Crie sua conta!",
            color = BrancoCadastro,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Preencha seus dados para começar.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nome completo") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = BrancoCadastro,
                unfocusedTextColor = BrancoCadastro,
                focusedBorderColor = VerdeCadastro,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = VerdeCadastro,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = VerdeCadastro
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("E-mail") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = BrancoCadastro,
                unfocusedTextColor = BrancoCadastro,
                focusedBorderColor = VerdeCadastro,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = VerdeCadastro,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = VerdeCadastro
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = senha,
            onValueChange = { senha = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Senha") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = BrancoCadastro,
                unfocusedTextColor = BrancoCadastro,
                focusedBorderColor = VerdeCadastro,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = VerdeCadastro,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = VerdeCadastro
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = confirmarSenha,
            onValueChange = { confirmarSenha = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Confirmar senha") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = BrancoCadastro,
                unfocusedTextColor = BrancoCadastro,
                focusedBorderColor = VerdeCadastro,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = VerdeCadastro,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = VerdeCadastro
            )
        )

        val mensagemDeErro = erro.ifEmpty { erroRemoto.orEmpty() }
        if (mensagemDeErro.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = mensagemDeErro,
                color = Color(0xFFFF6B6B),
                fontSize = 13.sp
            )
        }

        if (aguardandoConfirmacao) {
            Text(
                text = "Confira seu e-mail para confirmar a conta. Depois, toque em Entrar.",
                color = VerdeCadastro,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                erro = when {
                    nome.isBlank() || email.isBlank() ||
                            senha.isBlank() || confirmarSenha.isBlank() ->
                        "Preencha todos os campos."

                    !email.contains("@") ->
                        "Digite um e-mail válido."

                    senha.length < 6 ->
                        "A senha deve ter pelo menos 6 caracteres."

                    senha != confirmarSenha ->
                        "As senhas não coincidem."

                    else -> ""
                }

                if (erro.isEmpty()) {
                    onCadastrarClick(nome, email, senha)
                }
            },
            enabled = !enviando && !aguardandoConfirmacao,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VerdeCadastro,
                contentColor = FundoCadastro
            )
        ) {
            Text(
                text = if (enviando) "CRIANDO CONTA…" else "CRIAR CONTA",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Já possui uma conta?",
                color = Color.LightGray,
                fontSize = 13.sp
            )

            TextButton(onClick = onLoginClick, enabled = !enviando) {
                Text(
                    text = "Entrar",
                    color = VerdeCadastro,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
