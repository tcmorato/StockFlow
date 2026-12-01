package com.example.stockflow.data.remote

import com.example.stockflow.data.remote.model.CadastrarProdutoRequest
import com.example.stockflow.data.remote.model.CadastrarProdutoResponse
import com.example.stockflow.data.remote.model.LoginRequest
import com.example.stockflow.data.remote.model.LoginResponse
import com.example.stockflow.data.remote.model.ProdutoResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    //login
    @POST("login.php")
    suspend fun login(
        @Body dados: LoginRequest
    ): LoginResponse

    //produtos
    @GET("listar_produtos.php")
    suspend fun listarProdutos(): ProdutoResponse

    @POST("cadastrar_produto.php")
    suspend fun cadastrarProduto(
        @Body dados: CadastrarProdutoRequest
    ): CadastrarProdutoResponse
}