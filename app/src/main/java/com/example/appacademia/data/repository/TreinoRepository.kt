package com.example.appacademia.data.repository

import com.example.appacademia.data.model.Treino
import com.example.appacademia.data.model.ExercicioDoTreino
import com.example.appacademia.data.model.TreinoExercicio
import com.example.appacademia.data.remote.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject

class TreinoRepository(private val client: SupabaseClient = SupabaseProvider.client) {
    suspend fun listar(): List<Treino> =
        client.from("treinos").select(
            Columns.list("id", "nome", "categoria", "quantidade_exercicios", "duracao_minutos")
        ) {
            order("criado_em", Order.DESCENDING)
        }.decodeList<Treino>()

    suspend fun salvar(treino: Treino, exercicios: List<TreinoExercicio>) {
        val novoTreino = NovoTreino(
            id = treino.id,
            nome = treino.nome,
            categoria = treino.categoria,
            duracaoMinutos = requireNotNull(treino.duracaoMinutos),
            exercicios = exercicios
        )
        client.postgrest.rpc("salvar_treino_com_exercicios", Json.encodeToJsonElement(novoTreino).jsonObject)
    }

    suspend fun listarExercicios(treinoId: String): List<ExercicioDoTreino> =
        client.from("treino_exercicios")
            .select(Columns.raw("series,repeticoes,exercicio:exercicios!inner(nome)")) {
                filter { eq("treino_id", treinoId) }
            }
            .decodeList<ExercicioDoTreino>()
            .sortedBy { it.exercicio.nome.lowercase() }

    suspend fun excluir(treinoId: String) {
        client.from("treinos").delete { filter { eq("id", treinoId) } }

        // O PostgREST pode responder com sucesso mesmo quando a política impede a exclusão.
        val restantes = client.from("treinos").select(Columns.list("id")) {
            filter { eq("id", treinoId) }
        }.decodeList<IdTreino>()
        check(restantes.isEmpty()) { "O treino continua no banco após a exclusão." }
    }

    @Serializable
    private data class IdTreino(val id: String)

    @Serializable
    private data class NovoTreino(
        @SerialName("p_id") val id: String,
        @SerialName("p_nome") val nome: String,
        @SerialName("p_categoria") val categoria: String,
        @SerialName("p_duracao_minutos") val duracaoMinutos: Int,
        @SerialName("p_exercicios") val exercicios: List<TreinoExercicio>
    )
}
