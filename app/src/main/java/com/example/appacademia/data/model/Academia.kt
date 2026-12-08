package com.example.appacademia.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Academia(
    val nome: String,
    val descricao: String? = null,
    val endereco: String? = null,
    val horarios: String? = null,
    val contato: String? = null
)
