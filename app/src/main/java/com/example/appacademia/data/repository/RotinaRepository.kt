package com.example.appacademia.data.repository

import com.example.appacademia.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import java.time.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class DiaPlanejado(
    @SerialName("treino_id") val treinoId: String,
    @SerialName("dia_da_semana") val diaDaSemana: Int,
    val treino: NomeTreino
) {
    @Serializable
    data class NomeTreino(val nome: String)
}

@Serializable
data class TreinoRealizado(
    @SerialName("treino_id") val treinoId: String?,
    @SerialName("nome_treino") val nomeTreino: String,
    val dia: String
)

class RotinaRepository {
    private val client get() = SupabaseProvider.client

    suspend fun listarDias(): List<DiaPlanejado> = client.from("rotina_treinos")
        .select(Columns.raw("treino_id,dia_da_semana,treino:treinos!inner(nome)"))
        .decodeList<DiaPlanejado>()
        .sortedBy { it.treino.nome.lowercase() }

    suspend fun listarConclusoes(inicio: LocalDate, fim: LocalDate): List<TreinoRealizado> =
        client.from("treinos_realizados").select(Columns.list("treino_id", "nome_treino", "dia")) {
            filter {
                gte("dia", inicio.toString())
                lte("dia", fim.toString())
            }
        }.decodeList<TreinoRealizado>()

    suspend fun consultarMeta(): Int? = client.from("perfis").select(Columns.list("meta_semanal"))
        .decodeList<MetaSemanal>().firstOrNull()?.meta?.takeIf { it > 0 }

    suspend fun salvarDias(treinoId: String, dias: Set<Int>) {
        client.postgrest.rpc("salvar_dias_do_treino", buildJsonObject {
            put("p_treino_id", treinoId)
            put("p_dias", JsonArray(dias.sorted().map { JsonPrimitive(it) }))
        })
    }

    suspend fun concluir(treinoId: String, dia: LocalDate) {
        client.postgrest.rpc("concluir_treino", buildJsonObject {
            put("p_treino_id", treinoId)
            put("p_dia", dia.toString())
        })
    }

    @Serializable
    private data class MetaSemanal(@SerialName("meta_semanal") val meta: Int?)
}
