package com.example.appacademia.data.repository

import com.example.appacademia.data.model.Perfil
import com.example.appacademia.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class PerfilRepository {
    private val client get() = SupabaseProvider.client
    private val colunas = Columns.list("nome", "objetivo", "meta_semanal")

    suspend fun consultar(): Perfil? {
        val id = usuarioId()
        return client.from("perfis").select(colunas) {
            filter { eq("id", id) }
        }.decodeList<Perfil>().singleOrNull()
    }

    suspend fun salvar(perfil: Perfil): Perfil {
        val dados = buildJsonObject {
            put("id", usuarioId())
            put("nome", perfil.nome)
            put("objetivo", perfil.objetivo?.let(::JsonPrimitive) ?: JsonNull)
            put("meta_semanal", perfil.metaSemanal?.let(::JsonPrimitive) ?: JsonNull)
        }
        return client.from("perfis").upsert(dados) {
            onConflict = "id"
            select(colunas)
        }.decodeSingle<Perfil>()
    }

    private fun usuarioId(): String =
        checkNotNull(client.auth.currentUserOrNull()?.id) { "Sessão indisponível." }
}
