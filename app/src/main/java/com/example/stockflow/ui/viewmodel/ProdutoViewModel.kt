package com.example.stockflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.data.repository.ProdutoRepository
import com.example.stockflow.data.remote.model.CadastrarProdutoRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

class ProdutoViewModel(
    private val repository: ProdutoRepository = ProdutoRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(ProdutoState())

    val estado: StateFlow<ProdutoState> = _estado.asStateFlow()

    fun carregarProdutos() {

        viewModelScope.launch {

            _estado.value = _estado.value.copy(
                carregando = true,
                mensagem = null
            )

            try {

                val resposta = repository.listarProdutos()

                if (resposta.sucesso && resposta.dados != null) {

                    _estado.value = _estado.value.copy(
                        carregando = false,
                        produtos = resposta.dados,
                        mensagem = null
                    )

                } else {

                    _estado.value = _estado.value.copy(
                        carregando = false,
                        mensagem = resposta.mensagem
                    )
                }

            } catch (e: IOException) {

                _estado.value = _estado.value.copy(
                    carregando = false,
                    mensagem = "Não foi possível conectar ao servidor."
                )

            } catch (e: HttpException) {

                _estado.value = _estado.value.copy(
                    carregando = false,
                    mensagem = "Erro HTTP: ${e.code()}"
                )

            } catch (e: Exception) {

                _estado.value = _estado.value.copy(
                    carregando = false,
                    mensagem = "Erro inesperado: ${e.localizedMessage}"
                )
            }
        }
    }

    fun cadastrarProduto(produto: CadastrarProdutoRequest) {

        viewModelScope.launch {

            _estado.value = _estado.value.copy(
                cadastrando = true,
                cadastroSucesso = false,
                mensagem = null
            )

            try {

                val resposta = repository.cadastrarProduto(produto)

                if (resposta.sucesso) {

                    val listaAtualizada = repository.listarProdutos()

                    _estado.value = _estado.value.copy(
                        cadastrando = false,
                        cadastroSucesso = true,
                        mensagem = resposta.mensagem,
                        produtos = listaAtualizada.dados ?: _estado.value.produtos
                    )

                } else {

                    _estado.value = _estado.value.copy(
                        cadastrando = false,
                        cadastroSucesso = false,
                        mensagem = resposta.mensagem
                    )
                }

            } catch (e: IOException) {

                _estado.value = _estado.value.copy(
                    cadastrando = false,
                    cadastroSucesso = false,
                    mensagem = "Não foi possível conectar ao servidor."
                )

            } catch (e: HttpException) {

                _estado.value = _estado.value.copy(
                    cadastrando = false,
                    cadastroSucesso = false,
                    mensagem = "Erro HTTP: ${e.code()}"
                )

            } catch (e: Exception) {

                _estado.value = _estado.value.copy(
                    cadastrando = false,
                    cadastroSucesso = false,
                    mensagem = "Erro inesperado: ${e.localizedMessage}"
                )
            }
        }
    }

    fun limparMensagem() {

        _estado.value = _estado.value.copy(
            mensagem = null
        )
    }

    fun resetarCadastroSucesso() {

        _estado.value = _estado.value.copy(
            cadastroSucesso = false,
            mensagem = null
        )
    }
}