package com.example.appacademia.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.appacademia.data.model.Perfil
import com.example.appacademia.ui.theme.AppAcademiaTheme

@Composable
fun PerfilScreen(
    perfil: Perfil?,
    email: String = "",
    carregando: Boolean = false,
    salvando: Boolean = false,
    erro: String? = null,
    salvo: Boolean = false,
    onRecarregar: () -> Unit = {},
    onSalvar: (Perfil) -> Unit = {},
    onEditar: () -> Unit = {},
    onVoltarClick: (() -> Unit)? = null
) {
    PaginaGymTrack("Perfil", onVoltarClick.takeUnless { salvando }) {
        if (perfil != null) {
            FormularioPerfil(perfil, email, salvando, erro, salvo, onEditar, onSalvar)
        } else if (carregando) {
            LinearProgressIndicator(Modifier.fillMaxWidth(), color = VerdeGymTrack)
            Text("Carregando perfil…", color = Color.LightGray)
        } else {
            Text(erro ?: "Perfil indisponível.", color = Color.LightGray)
            TextButton(onClick = onRecarregar) { Text("Tentar novamente", color = VerdeGymTrack) }
        }
    }
}

@Composable
private fun FormularioPerfil(
    perfil: Perfil,
    email: String,
    salvando: Boolean,
    erro: String?,
    salvo: Boolean,
    onEditar: () -> Unit,
    onSalvar: (Perfil) -> Unit
) {
    var nome by rememberSaveable(perfil) { mutableStateOf(perfil.nome) }
    var objetivo by rememberSaveable(perfil) { mutableStateOf(perfil.objetivo.orEmpty()) }
    var meta by rememberSaveable(perfil) { mutableStateOf(perfil.metaSemanal?.toString().orEmpty()) }
    var erroFormulario by rememberSaveable { mutableStateOf<String?>(null) }

    val campos = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = VerdeGymTrack,
        unfocusedLabelColor = Color.LightGray,
        cursorColor = VerdeGymTrack,
        focusedBorderColor = VerdeGymTrack
    )

    CartaoGymTrack("Dados pessoais") {
        OutlinedTextField(
            value = nome,
            onValueChange = {
                nome = it
                erroFormulario = null
                onEditar()
            },
            label = { Text("Nome") },
            singleLine = true,
            enabled = !salvando,
            modifier = Modifier.fillMaxWidth(),
            colors = campos
        )
        DadoGymTrack("E-mail da conta", email.ifBlank { "Não informado" })
    }

    CartaoGymTrack("Minha rotina") {
        OutlinedTextField(
            value = objetivo,
            onValueChange = {
                objetivo = it
                erroFormulario = null
                onEditar()
            },
            label = { Text("Objetivo") },
            enabled = !salvando,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
            colors = campos
        )
        OutlinedTextField(
            value = meta,
            onValueChange = { novo ->
                if (novo.all { it in '0'..'9' }) {
                    meta = novo
                    erroFormulario = null
                    onEditar()
                }
            },
            label = { Text("Treinos por semana") },
            singleLine = true,
            enabled = !salvando,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = { Text("Deixe em branco para ficar sem meta.", color = Color.LightGray) },
            colors = campos
        )
    }

    (erroFormulario ?: erro)?.let { Text(it, color = Color(0xFFFF8A80)) }
    if (salvo) Text("Perfil atualizado.", color = VerdeGymTrack)

    Button(
        onClick = {
            val metaSemanal = meta.toIntOrNull()
            erroFormulario = when {
                nome.isBlank() -> "Informe seu nome."
                meta.isNotEmpty() && (metaSemanal == null || metaSemanal <= 0) ->
                    "Informe uma meta semanal maior que zero."
                else -> null
            }
            if (erroFormulario == null) {
                onSalvar(Perfil(nome.trim(), objetivo.trim().ifEmpty { null }, metaSemanal))
            }
        },
        enabled = !salvando,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = VerdeGymTrack, contentColor = Color(0xFF10110F))
    ) {
        Text(if (salvando) "Salvando…" else "Salvar alterações")
    }
}

@Preview(showBackground = true)
@Composable
private fun PerfilScreenPreview() {
    AppAcademiaTheme {
        PerfilScreen(
            perfil = Perfil("Mariana Costa", "Ganhar força", 5),
            email = "mariana@example.com"
        )
    }
}
