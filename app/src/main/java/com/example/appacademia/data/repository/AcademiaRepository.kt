package com.example.appacademia.data.repository

import com.example.appacademia.data.model.Academia
import com.example.appacademia.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class AcademiaRepository {
    suspend fun listar(): List<Academia> = SupabaseProvider.client.from("academias")
        .select(Columns.list("nome", "descricao", "endereco", "horarios", "contato")) {
            order("nome", Order.ASCENDING)
        }.decodeList<Academia>()
}
