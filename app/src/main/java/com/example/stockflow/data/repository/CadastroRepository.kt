package com.example.stockflow.data.repository

import com.example.stockflow.data.remote.ApiService
import com.example.stockflow.data.remote.RetrofitClient
import com.example.stockflow.data.remote.model.CadastrarUsuarioRequest
import com.example.stockflow.data.remote.model.OperacaoResponse
import com.google.gson.Gson
import retrofit2.Response

class CadastroRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun cadastrarUsuario(
        nome: String,
        usuario: String,
        senha: String
    ): OperacaoResponse {
        val response = api.cadastrarUsuario(
            CadastrarUsuarioRequest(
                nome = nome,
                usuario = usuario,
                senha = senha
            )
        )
        return extrairResposta(response)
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
            mensagem = "Erro ao cadastrar usuário (Código HTTP ${response.code()})"
        )
    }
}