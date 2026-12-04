package com.example.appacademia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.appacademia.screens.LoginScreen
import com.example.appacademia.screens.CadastroScreen
import com.example.appacademia.screens.HomeScreen
import com.example.appacademia.screens.TreinosScreen
import com.example.appacademia.screens.Treino
import com.example.appacademia.screens.AdicionarTreinoScreen
import com.example.appacademia.ui.theme.AppAcademiaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppAcademiaTheme {

                var telaAtual by remember {
                    mutableStateOf("login")
                }

                var nomeCadastrado by remember {
                    mutableStateOf("")
                }

                var emailCadastrado by remember {
                    mutableStateOf("")
                }

                var senhaCadastrada by remember {
                    mutableStateOf("")
                }

                // Lista que armazena os treinos
                var listaTreinos by remember {
                    mutableStateOf(listOf<Treino>())
                }

                when (telaAtual) {

                    "login" -> {
                        LoginScreen(
                            onLoginClick = { email, senha ->

                                val acessoPermitido =
                                    email.trim().lowercase() == emailCadastrado &&
                                            senha == senhaCadastrada &&
                                            emailCadastrado.isNotEmpty()

                                if (acessoPermitido) {
                                    telaAtual = "home"
                                }

                                acessoPermitido
                            },
                            onCadastroClick = {
                                telaAtual = "cadastro"
                            }
                        )
                    }

                    "cadastro" -> {
                        CadastroScreen(
                            onCadastrarClick = { nome, email, senha ->

                                nomeCadastrado = nome
                                emailCadastrado = email.trim().lowercase()
                                senhaCadastrada = senha

                                telaAtual = "home"
                            },
                            onLoginClick = {
                                telaAtual = "login"
                            }
                        )
                    }

                    "home" -> {
                        HomeScreen(
                            nomeUsuario = nomeCadastrado,
                            onTreinosClick = {
                                telaAtual = "treinos"
                            }
                        )
                    }

                    "treinos" -> {
                        TreinosScreen(
                            treinosTemporarios = listaTreinos,

                            onVoltarClick = {
                                telaAtual = "home"
                            },

                            onAdicionarTreinoClick = {
                                telaAtual = "adicionarTreino"
                            }
                        )
                    }

                    "adicionarTreino" -> {
                        AdicionarTreinoScreen(

                            onVoltarClick = {
                                telaAtual = "treinos"
                            },

                            onSalvarClick = { novoTreino ->

                                // Adiciona o novo treino à lista
                                listaTreinos = listaTreinos + novoTreino

                                // Volta para a tela de treinos
                                telaAtual = "treinos"
                            }
                        )
                    }
                }
            }
        }
    }
}
