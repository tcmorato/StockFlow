package com.example.stockflow.data.repository

import com.example.stockflow.data.remote.ApiService
import com.example.stockflow.data.remote.RetrofitClient
import com.example.stockflow.data.remote.model.CategoriaRequest
import com.example.stockflow.data.remote.model.CategoriaResponse
import com.example.stockflow.data.remote.model.OperacaoResponse
import com.google.gson.Gson
import retrofit2.Response

class CategoriaRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun listarCategorias(): CategoriaResponse {
        return api.listarCategorias()
    }

    suspend fun cadastrarCategoria(dados: CategoriaRequest): OperacaoResponse {
        return extrairResposta(api.cadastrarCategoria(dados))
    }

    suspend fun atualizarCategoria(dados: CategoriaRequest): OperacaoResponse {
        return extrairResposta(api.atualizarCategoria(dados))
    }

    suspend fun excluirCategoria(id: Int): OperacaoResponse {
        return extrairResposta(api.excluirCategoria(id))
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