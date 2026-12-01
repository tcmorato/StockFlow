package com.example.stockflow.ui.viewmodel

import com.example.stockflow.data.remote.model.Produto

data class ProdutoState(
    val carregando: Boolean = false,
    val cadastrando: Boolean = false,
    val produtos: List<Produto> = emptyList(),
    val mensagem: String? = null,
    val cadastroSucesso: Boolean = false
)