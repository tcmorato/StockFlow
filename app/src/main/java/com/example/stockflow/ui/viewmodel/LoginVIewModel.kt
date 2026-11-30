package com.example.stockflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.data.repository.LoginRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

class LoginViewModel(
    private val repository: LoginRepository = LoginRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginState())

    val estado: StateFlow<LoginState> = _estado.asStateFlow()

    fun login(usuario: String, senha: String) {

        if (usuario.isBlank() || senha.isBlank()) {
            _estado.value = LoginState(
                mensagem = "Preencha todos os campos."
            )
            return
        }

        viewModelScope.launch {

            _estado.value = LoginState(
                carregando = true
            )

            try {

                val resposta = repository.login(
                    usuario = usuario,
                    senha = senha
                )

                if (resposta.sucesso && resposta.dados != null) {

                    _estado.value = LoginState(
                        sucesso = true,
                        mensagem = resposta.mensagem,
                        usuarioId = resposta.dados.id,
                        nomeUsuario = resposta.dados.nome
                    )

                } else {

                    _estado.value = LoginState(
                        mensagem = resposta.mensagem
                    )

                }

            } catch (e: IOException) {

                _estado.value = LoginState(
                    mensagem = "Não foi possível conectar ao servidor."
                )

            } catch (e: HttpException) {

                _estado.value = LoginState(
                    mensagem = "Erro HTTP: ${e.code()}"
                )

            } catch (e: Exception) {

                _estado.value = LoginState(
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

    fun resetarEstado() {
        _estado.value = LoginState()
    }
}