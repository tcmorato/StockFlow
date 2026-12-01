package com.example.stockflow.data.repository

import com.example.stockflow.data.remote.ApiService
import com.example.stockflow.data.remote.RetrofitClient
import com.example.stockflow.data.remote.model.CadastrarProdutoRequest
import com.example.stockflow.data.remote.model.OperacaoResponse
import com.example.stockflow.data.remote.model.ProdutoResponse
import com.google.gson.Gson
import retrofit2.Response

class ProdutoRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun listarProdutos(): ProdutoResponse {
        return api.listarProdutos()
    }

    suspend fun cadastrarProduto(produto: CadastrarProdutoRequest): OperacaoResponse {
        return extrairResposta(api.cadastrarProduto(produto))
    }

    suspend fun atualizarProduto(produto: CadastrarProdutoRequest): OperacaoResponse {
        return extrairResposta(api.atualizarProduto(produto))
    }

    suspend fun excluirProduto(id: Int): OperacaoResponse {
        return extrairResposta(api.excluirProduto(id))
    }

    private fun extrairResposta(response: Response<OperacaoResponse>): OperacaoResponse {
        if (response.isSuccessful && response.body() != null) {
            return response.body()!!
        }

        val erroJson = response.errorBody()?.string()
        if (!erroJson.isNullOrBlank()) {
            try {
                return Gson().fromJson(erroJson, OperacaoResponse::class.java)
            } catch (_: Exception) {
            }
        }

        return OperacaoResponse(
            sucesso = false,
            mensagem = "Erro na operação (Código HTTP ${response.code()})"
        )
    }
}