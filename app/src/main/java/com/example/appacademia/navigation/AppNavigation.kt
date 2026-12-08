package com.example.appacademia.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appacademia.data.repository.AuthRepository
import com.example.appacademia.data.repository.ExercicioRepository
import com.example.appacademia.data.remote.ConfiguracaoSupabaseAusente
import com.example.appacademia.data.repository.ResultadoCadastro
import com.example.appacademia.data.repository.TreinoRepository
import com.example.appacademia.data.repository.RotinaRepository
import com.example.appacademia.data.model.Perfil as DadosPerfil
import com.example.appacademia.data.repository.PerfilRepository
import com.example.appacademia.screens.RotinaState
import java.time.LocalDate
import com.example.appacademia.screens.AdicionarTreinoScreen
import com.example.appacademia.screens.CadastroScreen
import com.example.appacademia.screens.CatalogoExerciciosState
import com.example.appacademia.screens.EvolucaoScreen
import com.example.appacademia.screens.HomeScreen
import com.example.appacademia.screens.LoginScreen
import com.example.appacademia.screens.PerfilScreen
import com.example.appacademia.screens.SobreAcademiaScreen
import com.example.appacademia.screens.AcademiasState
import com.example.appacademia.data.repository.AcademiaRepository
import com.example.appacademia.data.model.Treino
import com.example.appacademia.screens.DetalhesTreinoDialog
import com.example.appacademia.screens.DetalhesTreinoState
import com.example.appacademia.data.model.TreinoExercicio
import com.example.appacademia.screens.TreinosScreen
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class AppNavigationState : ViewModel() {
    var autenticado by mutableStateOf(false)
        private set
    var nome by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var treinos by mutableStateOf(emptyList<Treino>())
        private set
    var carregandoTreinos by mutableStateOf(true)
        private set
    var erroTreinos by mutableStateOf<String?>(null)
        private set
    var salvandoTreino by mutableStateOf(false)
        private set
    var erroSalvarTreino by mutableStateOf<String?>(null)
        private set
    var treinoSalvo by mutableStateOf(false)
        private set
    var detalhesTreino by mutableStateOf<DetalhesTreinoState?>(null)
        private set
    var rotina by mutableStateOf(RotinaState())
        private set
    var salvandoRotina by mutableStateOf(false)
        private set
    var retornoRotina by mutableStateOf<String?>(null)
        private set
    var perfil by mutableStateOf<DadosPerfil?>(null)
        private set
    var carregandoPerfil by mutableStateOf(false)
        private set
    var salvandoPerfil by mutableStateOf(false)
        private set
    var erroPerfil by mutableStateOf<String?>(null)
        private set
    var perfilSalvo by mutableStateOf(false)
        private set
    var academias by mutableStateOf<AcademiasState>(AcademiasState.Carregando)
        private set

    var enviando by mutableStateOf(false)
        private set
    var erroAutenticacao by mutableStateOf<String?>(null)
        private set
    var aguardandoConfirmacao by mutableStateOf(false)
        private set

    private val authRepository by lazy { AuthRepository() }
    private val exercicioRepository by lazy { ExercicioRepository() }
    private val treinoRepository by lazy { TreinoRepository() }
    private val rotinaRepository = RotinaRepository()
    private val perfilRepository = PerfilRepository()
    private val academiaRepository = AcademiaRepository()
    private var consultaAcademias: Job? = null
    private var consultaRotina: Job? = null
    private var consultaExercicios: Job? = null
    private var consultaTreinos: Job? = null
    private var consultaDetalhes: Job? = null

    var catalogoExercicios by mutableStateOf(CatalogoExerciciosState())
        private set

    fun cadastrar(nome: String, email: String, senha: String) {
        executarAutenticacao("Não foi possível criar a conta. Confira os dados e tente novamente.") {
            when (authRepository.cadastrar(nome, email, senha)) {
                ResultadoCadastro.SESSAO_ATIVA -> autenticar(nome.trim(), email.trim())
                ResultadoCadastro.AGUARDANDO_CONFIRMACAO -> aguardandoConfirmacao = true
            }
        }
    }

    fun entrar(email: String, senha: String) {
        executarAutenticacao("Não foi possível entrar. Tente novamente.") {
            val nome = authRepository.entrar(email, senha)
            autenticar(nome?.takeIf { it.isNotBlank() } ?: "Usuário", email.trim())
        }
    }

    fun limparRetornoAutenticacao() {
        erroAutenticacao = null
        aguardandoConfirmacao = false
    }

    private fun executarAutenticacao(mensagemDeErro: String, acao: suspend () -> Unit) {
        if (enviando) return
        limparRetornoAutenticacao()
        enviando = true
        viewModelScope.launch {
            try {
                acao()
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (configuracao: ConfiguracaoSupabaseAusente) {
                erroAutenticacao = configuracao.message
            } catch (erro: AuthRestException) {
                erroAutenticacao = when (erro.error) {
                    "invalid_credentials" -> "E-mail ou senha incorretos."
                    "email_not_confirmed" -> "Esta conta ainda precisa confirmar o e-mail."
                    "user_banned" -> "Esta conta está bloqueada."
                    "over_request_rate_limit", "over_email_send_rate_limit" ->
                        "Muitas tentativas. Aguarde um pouco e tente novamente."
                    else -> mensagemDeErro
                }
            } catch (_: HttpRequestException) {
                erroAutenticacao = "Não foi possível conectar ao Supabase. Verifique a internet e tente novamente."
            } catch (_: IOException) {
                erroAutenticacao = "Não foi possível conectar ao Supabase. Verifique a internet e tente novamente."
            } catch (_: Exception) {
                erroAutenticacao = mensagemDeErro
            } finally {
                enviando = false
            }
        }
    }

    private fun autenticar(nome: String, email: String) {
        this.nome = nome
        this.email = email
        autenticado = true
        carregarPerfil()
    }

    fun carregarAcademias() {
        if (consultaAcademias?.isActive == true) return
        academias = AcademiasState.Carregando
        consultaAcademias = viewModelScope.launch {
            try {
                academias = AcademiasState.Conteudo(academiaRepository.listar())
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                academias = AcademiasState.Erro
            }
        }
    }

    fun carregarPerfil() {
        if (carregandoPerfil || salvandoPerfil) return
        carregandoPerfil = true
        erroPerfil = null
        viewModelScope.launch {
            try {
                val dados = perfilRepository.consultar() ?: DadosPerfil(nome, null, null)
                perfil = dados
                nome = dados.nome
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                erroPerfil = "Não foi possível carregar seu perfil."
            } finally {
                carregandoPerfil = false
            }
        }
    }

    fun salvarPerfil(dados: DadosPerfil) {
        if (perfil == null || carregandoPerfil || salvandoPerfil) return
        salvandoPerfil = true
        erroPerfil = null
        perfilSalvo = false
        viewModelScope.launch {
            try {
                val salvo = perfilRepository.salvar(dados)
                perfil = salvo
                nome = salvo.nome
                rotina = rotina.copy(meta = salvo.metaSemanal)
                perfilSalvo = true
                carregarRotina(forcar = true)
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                erroPerfil = "Não foi possível salvar seu perfil. Tente novamente."
            } finally {
                salvandoPerfil = false
            }
        }
    }

    fun limparRetornoPerfil() {
        if (perfil != null && !salvandoPerfil) {
            erroPerfil = null
            perfilSalvo = false
        }
    }

    fun carregarTreinos() {
        if (consultaTreinos?.isActive == true) return
        carregandoTreinos = true
        erroTreinos = null
        consultaTreinos = viewModelScope.launch {
            try {
                treinos = treinoRepository.listar()
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                erroTreinos = "Não foi possível carregar os treinos."
            } finally {
                carregandoTreinos = false
            }
        }
    }

    fun carregarRotina(forcar: Boolean = false) {
        if (consultaRotina?.isActive == true && !forcar) return
        consultaRotina?.cancel()
        val hoje = LocalDate.now()
        val inicio = hoje.minusDays((hoje.dayOfWeek.value - 1).toLong()).minusWeeks(2)
        rotina = rotina.copy(hoje = hoje, carregando = true, erro = null)
        consultaRotina = viewModelScope.launch {
            try {
                rotina = RotinaState(
                    hoje = hoje,
                    dias = rotinaRepository.listarDias(),
                    concluidos = rotinaRepository.listarConclusoes(inicio, hoje),
                    meta = rotinaRepository.consultarMeta(),
                    carregando = false
                )
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                rotina = rotina.copy(carregando = false, erro = "Não foi possível carregar a rotina.")
            }
        }
    }

    fun salvarDias(treinoId: String, dias: Set<Int>) {
        alterarRotina("Dias da rotina salvos.") { rotinaRepository.salvarDias(treinoId, dias) }
    }

    fun concluirTreino(treinoId: String) {
        alterarRotina("Treino concluído.") { rotinaRepository.concluir(treinoId, LocalDate.now()) }
    }

    private fun alterarRotina(mensagem: String, acao: suspend () -> Unit) {
        if (salvandoRotina) return
        salvandoRotina = true
        retornoRotina = null
        viewModelScope.launch {
            try {
                acao()
                retornoRotina = mensagem
                carregarRotina(forcar = true)
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                retornoRotina = "Não foi possível atualizar a rotina. Tente novamente."
            } finally {
                salvandoRotina = false
            }
        }
    }

    fun prepararNovoTreino() {
        erroSalvarTreino = null
        treinoSalvo = false
    }

    fun abrirTreino(treino: Treino) {
        if (detalhesTreino?.excluindo == true) return
        consultaDetalhes?.cancel()
        val carregando = DetalhesTreinoState(treino)
        retornoRotina = null
        detalhesTreino = carregando
        consultaDetalhes = viewModelScope.launch {
            try {
                val exercicios = treinoRepository.listarExercicios(treino.id)
                detalhesTreino = carregando.copy(carregando = false, exercicios = exercicios)
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                detalhesTreino = carregando.copy(
                    carregando = false,
                    erroConsulta = "Não foi possível carregar os exercícios do treino."
                )
            }
        }
    }

    fun fecharTreino() {
        if (detalhesTreino?.excluindo == true || salvandoRotina) return
        consultaDetalhes?.cancel()
        detalhesTreino = null
    }

    fun excluirTreino() {
        val detalhes = detalhesTreino ?: return
        if (detalhes.excluindo || detalhes.carregando) return
        detalhesTreino = detalhes.copy(excluindo = true, erroExclusao = null)
        viewModelScope.launch {
            try {
                treinoRepository.excluir(detalhes.treino.id)
                consultaTreinos?.cancel()
                treinos = treinos.filterNot { it.id == detalhes.treino.id }
                detalhesTreino = null
                carregarRotina(forcar = true)
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                detalhesTreino = detalhes.copy(
                    erroExclusao = "Não foi possível excluir o treino. Tente novamente."
                )
            }
        }
    }

    fun adicionarTreino(treino: Treino, exercicios: List<TreinoExercicio>) {
        if (salvandoTreino) return
        erroSalvarTreino = null
        salvandoTreino = true
        viewModelScope.launch {
            try {
                treinoRepository.salvar(treino, exercicios)
                treinos = listOf(treino) + treinos.filterNot { it.id == treino.id }
                treinoSalvo = true
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                erroSalvarTreino = "Não foi possível salvar o treino. Tente novamente."
            } finally {
                salvandoTreino = false
            }
        }
    }

    fun carregarExercicios() {
        if (catalogoExercicios.salvando || consultaExercicios?.isActive == true) return
        catalogoExercicios = catalogoExercicios.copy(carregando = true, erroLista = null)
        consultaExercicios = viewModelScope.launch {
            try {
                val exercicios = exercicioRepository.listar().sortedBy { it.nome.lowercase() }
                catalogoExercicios = catalogoExercicios.copy(exercicios = exercicios)
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                catalogoExercicios = catalogoExercicios.copy(
                    erroLista = "Não foi possível carregar seus exercícios."
                )
            } finally {
                catalogoExercicios = catalogoExercicios.copy(carregando = false)
            }
        }
    }

    fun cadastrarExercicio(nome: String) {
        if (nome.isBlank() || catalogoExercicios.salvando || catalogoExercicios.carregando) return
        if (catalogoExercicios.exercicios.any { it.nome.equals(nome.trim(), ignoreCase = true) }) {
            catalogoExercicios = catalogoExercicios.copy(erroCadastro = "Você já tem um exercício com esse nome.")
            return
        }
        catalogoExercicios = catalogoExercicios.copy(salvando = true, erroCadastro = null)
        viewModelScope.launch {
            try {
                val novo = exercicioRepository.cadastrar(nome)
                catalogoExercicios = catalogoExercicios.copy(
                    exercicios = (catalogoExercicios.exercicios + novo).sortedBy { it.nome.lowercase() },
                    ultimoCadastro = novo.id
                )
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (_: Exception) {
                catalogoExercicios = catalogoExercicios.copy(
                    erroCadastro = "Não foi possível salvar o exercício. Tente novamente."
                )
            } finally {
                catalogoExercicios = catalogoExercicios.copy(salvando = false)
            }
        }
    }

    fun limparErroCadastroExercicio() {
        catalogoExercicios = catalogoExercicios.copy(erroCadastro = null)
    }
}

@Composable
internal fun AppNavigation(state: AppNavigationState) {
    val autenticado = state.autenticado
    // A pilha do login é descartada ao entrar na área autenticada.
    key(autenticado) {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = if (autenticado) Home else Login
        ) {
            if (autenticado) {
                composable<Home> {
                    LaunchedEffect(Unit) { state.carregarRotina() }
                    HomeScreen(
                        nomeUsuario = state.nome,
                        rotina = state.rotina,
                        onRecarregarRotina = { state.carregarRotina() },
                        onTreinosClick = { navController.navigate(Treinos) },
                        onEvolucaoClick = { navController.navigate(Evolucao) },
                        onPerfilClick = { navController.navigate(Perfil) },
                        onSobreAcademiaClick = { navController.navigate(SobreAcademia) }
                    )
                }
                composable<Treinos> {
                    LaunchedEffect(Unit) { state.carregarTreinos() }
                    LaunchedEffect(Unit) { state.carregarRotina() }
                    TreinosScreen(
                        treinos = state.treinos,
                        rotina = state.rotina,
                        onRecarregarRotina = { state.carregarRotina() },
                        carregando = state.carregandoTreinos,
                        erro = state.erroTreinos,
                        onRecarregarClick = state::carregarTreinos,
                        onTreinoClick = state::abrirTreino,
                        onVoltarClick = { navController.popBackStack() },
                        onAdicionarTreinoClick = {
                            state.prepararNovoTreino()
                            navController.navigate(AdicionarTreino)
                        }
                    )
                    state.detalhesTreino?.let { detalhes ->
                        key(detalhes.treino.id) {
                            DetalhesTreinoDialog(
                                estado = detalhes,
                                rotina = state.rotina,
                                salvandoRotina = state.salvandoRotina,
                                retornoRotina = state.retornoRotina,
                                onSalvarDias = { dias -> state.salvarDias(detalhes.treino.id, dias) },
                                onConcluir = { state.concluirTreino(detalhes.treino.id) },
                                onFechar = state::fecharTreino,
                                onRecarregar = { state.abrirTreino(detalhes.treino) },
                                onExcluir = state::excluirTreino
                            )
                        }
                    }
                }
                composable<AdicionarTreino> {
                    LaunchedEffect(Unit) { state.carregarExercicios() }
                    LaunchedEffect(state.treinoSalvo) {
                        if (state.treinoSalvo) {
                            if (navController.popBackStack()) state.prepararNovoTreino()
                        }
                    }
                    BackHandler(enabled = state.salvandoTreino || state.treinoSalvo) {}
                    AdicionarTreinoScreen(
                        onVoltarClick = { navController.popBackStack() },
                        catalogo = state.catalogoExercicios,
                        onRecarregarExercicios = state::carregarExercicios,
                        onCadastrarExercicio = state::cadastrarExercicio,
                        onLimparErroExercicio = state::limparErroCadastroExercicio,
                        salvandoTreino = state.salvandoTreino || state.treinoSalvo,
                        erroSalvarTreino = state.erroSalvarTreino,
                        onSalvarClick = state::adicionarTreino
                    )
                }
                composable<Evolucao> {
                    LaunchedEffect(Unit) { state.carregarRotina() }
                    EvolucaoScreen(
                        rotina = state.rotina,
                        onRecarregar = { state.carregarRotina() },
                        onVoltarClick = { navController.popBackStack() }
                    )
                }
                composable<Perfil> {
                    BackHandler(enabled = state.salvandoPerfil) {}
                    PerfilScreen(
                        perfil = state.perfil,
                        email = state.email,
                        carregando = state.carregandoPerfil,
                        salvando = state.salvandoPerfil,
                        erro = state.erroPerfil,
                        salvo = state.perfilSalvo,
                        onRecarregar = state::carregarPerfil,
                        onSalvar = state::salvarPerfil,
                        onEditar = state::limparRetornoPerfil,
                        onVoltarClick = {
                            state.limparRetornoPerfil()
                            navController.popBackStack()
                        }
                    )
                }
                composable<SobreAcademia> {
                    LaunchedEffect(Unit) { state.carregarAcademias() }
                    SobreAcademiaScreen(
                        estado = state.academias,
                        onRecarregar = state::carregarAcademias,
                        onVoltarClick = { navController.popBackStack() }
                    )
                }
            } else {
                composable<Login> {
                    LoginScreen(
                        onLoginClick = state::entrar,
                        onCadastroClick = {
                            state.limparRetornoAutenticacao()
                            navController.navigate(Cadastro)
                        },
                        enviando = state.enviando,
                        erroRemoto = state.erroAutenticacao
                    )
                }
                composable<Cadastro> {
                    BackHandler(enabled = state.enviando || state.erroAutenticacao != null ||
                        state.aguardandoConfirmacao) {
                        if (!state.enviando) {
                            state.limparRetornoAutenticacao()
                            navController.popBackStack()
                        }
                    }
                    CadastroScreen(
                        onCadastrarClick = state::cadastrar,
                        onLoginClick = {
                            state.limparRetornoAutenticacao()
                            navController.popBackStack()
                        },
                        enviando = state.enviando,
                        erroRemoto = state.erroAutenticacao,
                        aguardandoConfirmacao = state.aguardandoConfirmacao
                    )
                }
            }
        }
    }
}
