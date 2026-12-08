package com.example.appacademia

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import com.example.appacademia.screens.AdicionarTreinoScreen
import com.example.appacademia.screens.CatalogoExerciciosState
import com.example.appacademia.data.model.Exercicio
import com.example.appacademia.screens.LoginScreen
import com.example.appacademia.screens.TreinosScreen
import com.example.appacademia.ui.theme.AppAcademiaTheme
import org.junit.Rule
import org.junit.Test

class ScreenScrollingTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun loginCanScrollToSignUp() {
        compose.setContent {
            AppAcademiaTheme {
                Box(Modifier.fillMaxWidth().height(320.dp)) { LoginScreen() }
            }
        }

        compose.onNodeWithText("Cadastre-se").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun weeklyWorkoutsCanScrollToAddWorkout() {
        compose.setContent {
            AppAcademiaTheme {
                Box(Modifier.fillMaxWidth().height(320.dp)) {
                    TreinosScreen(treinos = emptyList())
                }
            }
        }

        compose.onNode(hasScrollAction()).performScrollToNode(hasText("+ Adicionar treino"))
        compose.onNodeWithText("+ Adicionar treino").assertIsDisplayed()
    }

    @Test
    fun addWorkoutCanScrollToSave() {
        compose.setContent {
            AppAcademiaTheme {
                Box(Modifier.fillMaxWidth().height(320.dp)) {
                    AdicionarTreinoScreen(onSalvarClick = { _, _ -> })
                }
            }
        }

        compose.onNodeWithText("SALVAR TREINO").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun workoutExercisePickerFiltersAndKeepsSelectionAcrossSearches() {
        compose.setContent {
            AppAcademiaTheme {
                AdicionarTreinoScreen(
                    catalogo = CatalogoExerciciosState(
                        exercicios = listOf(Exercicio("1", "Búlgaro"), Exercicio("2", "Supino")),
                        carregando = false
                    ),
                    onSalvarClick = { _, _ -> }
                )
            }
        }

        compose.onNodeWithText("Búlgaro").assertDoesNotExist()
        compose.onNodeWithText("Selecionar exercícios").performScrollTo().performClick()
        val pesquisa = compose.onNodeWithText("Pesquisar exercício")
        pesquisa.performTextReplacement("bulgaro")
        compose.onNodeWithText("Supino").assertDoesNotExist()
        compose.onNodeWithText("Búlgaro").performClick()
        pesquisa.performTextReplacement("supino")
        compose.onNodeWithText("Supino").performClick()
        compose.onNodeWithText("Concluir (2)").performClick()

        compose.onNodeWithText("Exercícios do treino (2)").assertExists()
    }
}
