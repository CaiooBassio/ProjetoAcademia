package com.example.appacademia.data.remote

import com.example.appacademia.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

internal class ConfiguracaoSupabaseAusente : IllegalStateException(
    "Configure SUPABASE_URL e SUPABASE_PUBLISHABLE_KEY em local.properties."
)

object SupabaseProvider {
    val client: SupabaseClient by lazy {
        if (BuildConfig.SUPABASE_URL.isBlank() || BuildConfig.SUPABASE_PUBLISHABLE_KEY.isBlank()) {
            throw ConfiguracaoSupabaseAusente()
        }
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth)
            install(Postgrest)
        }
    }
}
