package com.example.appacademia.data.repository

import com.example.appacademia.data.remote.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.put

enum class ResultadoCadastro {
    SESSAO_ATIVA,
    AGUARDANDO_CONFIRMACAO
}

class AuthRepository(private val client: SupabaseClient = SupabaseProvider.client) {
    suspend fun cadastrar(nome: String, email: String, senha: String): ResultadoCadastro {
        val usuarioSemSessao = client.auth.signUpWith(Email) {
            this.email = email.trim()
            password = senha
            data = buildJsonObject {
                put("nome", nome.trim())
            }
        }

        return if (usuarioSemSessao == null) {
            ResultadoCadastro.SESSAO_ATIVA
        } else {
            ResultadoCadastro.AGUARDANDO_CONFIRMACAO
        }
    }

    suspend fun entrar(email: String, senha: String): String? {
        client.auth.signInWith(Email) {
            this.email = email.trim()
            password = senha
        }
        return (client.auth.currentUserOrNull()?.userMetadata?.get("nome") as? JsonPrimitive)
            ?.contentOrNull
    }

    suspend fun sair() {
        client.auth.signOut()
    }
}
