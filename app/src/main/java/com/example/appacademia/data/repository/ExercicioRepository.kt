package com.example.appacademia.data.repository

import com.example.appacademia.data.model.Exercicio
import com.example.appacademia.data.remote.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable

class ExercicioRepository(private val client: SupabaseClient = SupabaseProvider.client) {
    suspend fun listar(): List<Exercicio> =
        client.from("exercicios").select(Columns.list("id", "nome")).decodeList<Exercicio>()

    suspend fun cadastrar(nome: String): Exercicio =
        client.from("exercicios").insert(NovoExercicio(nome.trim())) {
            select(Columns.list("id", "nome"))
        }.decodeSingle<Exercicio>()

    @Serializable
    private data class NovoExercicio(val nome: String)
}
