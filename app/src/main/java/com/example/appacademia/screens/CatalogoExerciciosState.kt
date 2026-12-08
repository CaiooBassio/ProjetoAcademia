package com.example.appacademia.screens

import com.example.appacademia.data.model.Exercicio

data class CatalogoExerciciosState(
    val exercicios: List<Exercicio> = emptyList(),
    val carregando: Boolean = true,
    val erroLista: String? = null,
    val salvando: Boolean = false,
    val erroCadastro: String? = null,
    val ultimoCadastro: String? = null
)
