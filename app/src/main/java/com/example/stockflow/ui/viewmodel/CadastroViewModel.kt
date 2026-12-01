package com.example.stockflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.data.repository.CadastroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class CadastroState(
    val carregando: Boolean = false,
    val cadastroSucesso: Boolean = false,
    val mensagem: String? = null
)

class CadastroViewModel(
    private val repository: CadastroRepository = CadastroRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(CadastroState())
    val estado: StateFlow<CadastroState> = _estado.asStateFlow()

    fun cadastrar(
        nome: String,
        usuario: String,
        senha: String
    ) {
        viewModelScope.launch {
            _estado.value = CadastroState(carregando = true)

            try {
                val resposta = repository.cadastrarUsuario(
                    nome = nome,
                    usuario = usuario,
                    senha = senha
                )

                _estado.value = CadastroState(
                    carregando = false,
                    cadastroSucesso = resposta.sucesso,
                    mensagem = resposta.mensagem
                )
            } catch (e: IOException) {
                _estado.value = CadastroState(
                    carregando = false,
                    mensagem = "Não foi possível conectar ao servidor."
                )
            } catch (e: HttpException) {
                _estado.value = CadastroState(
                    carregando = false,
                    mensagem = "Erro HTTP: ${e.code()}"
                )
            } catch (e: Exception) {
                _estado.value = CadastroState(
                    carregando = false,
                    mensagem = "Erro inesperado: ${e.localizedMessage}"
                )
            }
        }
    }

    fun limparMensagem() {
        _estado.value = _estado.value.copy(mensagem = null)
    }
}