package com.example.stockflow.data.remote

import com.example.stockflow.data.remote.model.CadastrarProdutoRequest
import com.example.stockflow.data.remote.model.CadastrarUsuarioRequest
import com.example.stockflow.data.remote.model.CategoriaRequest
import com.example.stockflow.data.remote.model.CategoriaResponse
import com.example.stockflow.data.remote.model.FornecedorRequest
import com.example.stockflow.data.remote.model.FornecedorResponse
import com.example.stockflow.data.remote.model.LoginRequest
import com.example.stockflow.data.remote.model.LoginResponse
import com.example.stockflow.data.remote.model.MovimentacaoResponse
import com.example.stockflow.data.remote.model.OperacaoResponse
import com.example.stockflow.data.remote.model.ProdutoResponse
import com.example.stockflow.data.remote.model.RegistrarMovimentacaoRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiService {

    //usuarios
    @POST("login.php")
    suspend fun login(
        @Body dados: LoginRequest
    ): LoginResponse

    @POST("cadastrar_usuario.php")
    suspend fun cadastrarUsuario(
        @Body dados: CadastrarUsuarioRequest
    ): Response<OperacaoResponse>

    //produtos
    @GET("listar_produtos.php")
    suspend fun listarProdutos(): ProdutoResponse

    @POST("cadastrar_produto.php")
    suspend fun cadastrarProduto(
        @Body dados: CadastrarProdutoRequest
    ): Response<OperacaoResponse>

    @PUT("atualizar_produto.php")
    suspend fun atualizarProduto(
        @Body dados: CadastrarProdutoRequest
    ): Response<OperacaoResponse>

    @DELETE("excluir_produto.php")
    suspend fun excluirProduto(
        @Query("id") id: Int
    ): Response<OperacaoResponse>

    //fornecedores
    @GET("listar_fornecedores.php")
    suspend fun listarFornecedores(): FornecedorResponse

    @POST("cadastrar_fornecedor.php")
    suspend fun cadastrarFornecedor(
        @Body dados: FornecedorRequest
    ): Response<OperacaoResponse>

    @PUT("atualizar_fornecedor.php")
    suspend fun atualizarFornecedor(
        @Body dados: FornecedorRequest
    ): Response<OperacaoResponse>

    @DELETE("excluir_fornecedor.php")
    suspend fun excluirFornecedor(
        @Query("id") id: Int
    ): Response<OperacaoResponse>

    //categorias
    @GET("listar_categorias.php")
    suspend fun listarCategorias(): CategoriaResponse

    @POST("cadastrar_categoria.php")
    suspend fun cadastrarCategoria(
        @Body dados: CategoriaRequest
    ): Response<OperacaoResponse>

    @PUT("atualizar_categoria.php")
    suspend fun atualizarCategoria(
        @Body dados: CategoriaRequest
    ): Response<OperacaoResponse>

    @DELETE("excluir_categoria.php")
    suspend fun excluirCategoria(
        @Query("id") id: Int
    ): Response<OperacaoResponse>

    //movimentacoes
    @GET("listar_movimentacoes.php")
    suspend fun listarMovimentacoes(): MovimentacaoResponse

    @POST("registrar_movimentacao.php")
    suspend fun registrarMovimentacao(
        @Body dados: RegistrarMovimentacaoRequest
    ): Response<OperacaoResponse>
}