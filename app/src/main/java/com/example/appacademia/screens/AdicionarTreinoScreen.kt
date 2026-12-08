package com.example.appacademia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appacademia.data.model.Treino
import com.example.appacademia.data.model.TreinoExercicio
import java.text.Normalizer
import java.util.UUID
import kotlin.Int
import kotlin.String

private val Fundo = Color(0xFF10110F)
private val Verde = Color(0xFFB7F34A)

@Composable
fun AdicionarTreinoScreen(
    onVoltarClick: () -> Unit = {},
    catalogo: CatalogoExerciciosState = CatalogoExerciciosState(carregando = false),
    onRecarregarExercicios: () -> Unit = {},
    onCadastrarExercicio: (String) -> Unit = {},
    onLimparErroExercicio: () -> Unit = {},
    salvandoTreino: Boolean = false,
    erroSalvarTreino: String? = null,
    onSalvarClick: (Treino, List<TreinoExercicio>) -> Unit
) {
    val treinoId = rememberSaveable { UUID.randomUUID().toString() }
    var nome by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("Pernas") }
    val selecionados = rememberSaveable(saver = ExerciciosSelecionadosSaver) {
        mutableStateMapOf<String, CamposExercicio>()
    }
    var duracao by rememberSaveable { mutableStateOf("") }
    var erroFormulario by rememberSaveable { mutableStateOf<String?>(null) }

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
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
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

        CatalogoExercicios(
            estado = catalogo,
            selecionados = selecionados,
            salvandoTreino = salvandoTreino,
            onSelecionar = { id, selecionado ->
                if (selecionado) selecionados[id] = CamposExercicio() else selecionados.remove(id)
            },
            onEditar = { id, campos -> selecionados[id] = campos },
            onRecarregar = onRecarregarExercicios,
            onCadastrar = onCadastrarExercicio,
            onLimparErro = onLimparErroExercicio
        )

        Text(
            "Duração (minutos)",
            color = Color.White
        )

        OutlinedTextField(
            value = duracao,
            onValueChange = { valor -> if (valor.all { it in '0'..'9' }) duracao = valor },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Ex: 50")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Verde,
                unfocusedBorderColor = Color.DarkGray,
                cursorColor = Verde
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        (erroFormulario ?: erroSalvarTreino)?.let { mensagem ->
            Text(mensagem, color = Color(0xFFFF6B6B), modifier = Modifier.padding(bottom = 8.dp))
        }

        Button(
            onClick = {
                val minutos = duracao.toIntOrNull()
                erroFormulario = when {
                    nome.isBlank() -> "Informe o nome do treino."
                    minutos == null || minutos <= 0 -> "Informe uma duração maior que zero."
                    selecionados.values.any { !it.validos() } ->
                        "Use números maiores que zero para séries e repetições, ou deixe em branco."
                    else -> {
                        val vinculos = selecionados.map { (id, campos) ->
                            TreinoExercicio(id, campos.series.toIntOrNull(), campos.repeticoes.toIntOrNull())
                        }
                        onSalvarClick(
                            Treino(
                                id = treinoId,
                                nome = nome.trim(),
                                categoria = categoria,
                                exercicios = vinculos.size,
                                duracaoMinutos = minutos
                            ),
                            vinculos
                        )
                        null
                    }
                }
            },
            enabled = !salvandoTreino && !catalogo.salvando,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde,
                contentColor = Fundo
            )
        ) {
            Text(
                if (salvandoTreino) "SALVANDO…" else "SALVAR TREINO",
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = onVoltarClick,
            enabled = !salvandoTreino,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "VOLTAR",
                color = Color.LightGray
            )
        }
    }
}

@Composable
private fun CatalogoExercicios(
    estado: CatalogoExerciciosState,
    selecionados: Map<String, CamposExercicio>,
    salvandoTreino: Boolean,
    onSelecionar: (String, Boolean) -> Unit,
    onEditar: (String, CamposExercicio) -> Unit,
    onRecarregar: () -> Unit,
    onCadastrar: (String) -> Unit,
    onLimparErro: () -> Unit
) {
    var dialogoAberto by rememberSaveable { mutableStateOf(false) }
    var seletorAberto by rememberSaveable { mutableStateOf(false) }
    var nome by rememberSaveable { mutableStateOf("") }
    var cadastroAoAbrir by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(estado.ultimoCadastro) {
        if (dialogoAberto && estado.ultimoCadastro != cadastroAoAbrir) {
            dialogoAberto = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Exercícios do treino (${selecionados.size})", color = Color.White, fontWeight = FontWeight.Bold)
        OutlinedButton(
            onClick = { seletorAberto = true },
            enabled = !salvandoTreino,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Verde)
        ) {
            Text("Selecionar exercícios")
        }

        TextButton(
            onClick = {
                nome = ""
                cadastroAoAbrir = estado.ultimoCadastro
                onLimparErro()
                dialogoAberto = true
            },
            enabled = !estado.carregando && !estado.salvando && !salvandoTreino
        ) {
            Text("Novo exercício", color = Verde)
        }
    }

    if (seletorAberto) {
        SeletorExercicios(
            estado = estado,
            selecionados = selecionados,
            onSelecionar = onSelecionar,
            onEditar = onEditar,
            onRecarregar = onRecarregar,
            onFechar = { seletorAberto = false }
        )
    }

    if (dialogoAberto) {
        AlertDialog(
            onDismissRequest = { if (!estado.salvando) dialogoAberto = false },
            title = { Text("Novo exercício") },
            text = {
                OutlinedTextField(
                    value = nome,
                    onValueChange = {
                        nome = it
                        onLimparErro()
                    },
                    label = { Text("Nome do exercício") },
                    singleLine = true,
                    enabled = !estado.salvando,
                    isError = estado.erroCadastro != null,
                    supportingText = estado.erroCadastro?.let { erro -> { Text(erro) } }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { onCadastrar(nome.trim()) },
                    enabled = nome.isNotBlank() && !estado.salvando && !estado.carregando
                ) {
                    Text(if (estado.salvando) "Salvando…" else "Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogoAberto = false }, enabled = !estado.salvando) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SeletorExercicios(
    estado: CatalogoExerciciosState,
    selecionados: Map<String, CamposExercicio>,
    onSelecionar: (String, Boolean) -> Unit,
    onEditar: (String, CamposExercicio) -> Unit,
    onRecarregar: () -> Unit,
    onFechar: () -> Unit
) {
    var pesquisa by rememberSaveable { mutableStateOf("") }
    val exercicios = remember(estado.exercicios, pesquisa) {
        val termo = pesquisa.trim().semAcentos()
        estado.exercicios.filter { it.nome.semAcentos().contains(termo, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text("Selecionar exercícios") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pesquisa,
                    onValueChange = { pesquisa = it },
                    label = { Text("Pesquisar exercício") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                when {
                    estado.carregando -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    estado.erroLista != null -> {
                        Text(estado.erroLista)
                        TextButton(onClick = onRecarregar) { Text("Tentar novamente") }
                    }
                    estado.exercicios.isEmpty() -> Text("Você ainda não cadastrou exercícios.")
                    exercicios.isEmpty() -> Text("Nenhum exercício corresponde à busca.")
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(exercicios, key = { it.id }) { exercicio ->
                            val campos = selecionados[exercicio.id]
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .toggleable(
                                            value = campos != null,
                                            role = Role.Checkbox,
                                            onValueChange = { onSelecionar(exercicio.id, it) }
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Checkbox(checked = campos != null, onCheckedChange = null)
                                    Text(exercicio.nome)
                                }
                                if (campos != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CampoQuantidade("Séries", campos.series, Modifier.weight(1f)) {
                                            onEditar(exercicio.id, campos.copy(series = it))
                                        }
                                        CampoQuantidade("Repetições", campos.repeticoes, Modifier.weight(1f)) {
                                            onEditar(exercicio.id, campos.copy(repeticoes = it))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onFechar) { Text("Concluir (${selecionados.size})") }
        }
    )
}

private val Acentos = Regex("\\p{M}+")

private fun String.semAcentos(): String = Normalizer.normalize(this, Normalizer.Form.NFD)
    .replace(Acentos, "")

private data class CamposExercicio(val series: String = "", val repeticoes: String = "") {
    fun validos(): Boolean = listOf(series, repeticoes).all {
        it.isEmpty() || (it.toIntOrNull() ?: 0) > 0
    }
}

private val ExerciciosSelecionadosSaver = listSaver<SnapshotStateMap<String, CamposExercicio>, String>(
    save = { mapa -> mapa.flatMap { (id, campos) -> listOf(id, campos.series, campos.repeticoes) } },
    restore = { valores ->
        mutableStateMapOf<String, CamposExercicio>().apply {
            valores.chunked(3).forEach { (id, series, repeticoes) ->
                put(id, CamposExercicio(series, repeticoes))
            }
        }
    }
)

@Composable
private fun CampoQuantidade(
    rotulo: String,
    valor: String,
    modifier: Modifier,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { novo -> if (novo.all { it in '0'..'9' }) onValueChange(novo) },
        label = { Text(rotulo) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
