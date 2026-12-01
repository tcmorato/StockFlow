package com.example.stockflow.ui.screens.cadastro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockflow.ui.viewmodel.CadastroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroScreen(
    onCadastroConcluido: () -> Unit,
    onVoltarLogin: () -> Unit,
    cadastroViewModel: CadastroViewModel = viewModel()
) {
    val estado by cadastroViewModel.estado.collectAsStateWithLifecycle()

    var nome by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var erroValidacao by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(estado.cadastroSucesso) {
        if (estado.cadastroSucesso) {
            onCadastroConcluido()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Criar Conta") },
                navigationIcon = {
                    IconButton(onClick = onVoltarLogin) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar para o login"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Novo Usuário",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Preencha os dados para acessar o StockFlow",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nome,
                onValueChange = {
                    nome = it
                    erroValidacao = null
                },
                label = { Text("Nome completo *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = usuario,
                onValueChange = {
                    usuario = it
                    erroValidacao = null
                },
                label = { Text("Usuário *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = senha,
                onValueChange = {
                    senha = it
                    erroValidacao = null
                },
                label = { Text("Senha (mín. 6 caracteres) *") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmarSenha,
                onValueChange = {
                    confirmarSenha = it
                    erroValidacao = null
                },
                label = { Text("Confirmar senha *") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val mensagemErro = erroValidacao ?: if (!estado.cadastroSucesso) estado.mensagem else null
            if (!mensagemErro.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = mensagemErro,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                enabled = !estado.carregando,
                onClick = {
                    val nomeLimpo = nome.trim()
                    val usuarioLimpo = usuario.trim()

                    when {
                        nomeLimpo.isEmpty() || usuarioLimpo.isEmpty() || senha.isEmpty() -> {
                            erroValidacao = "Preencha todos os campos."
                        }
                        senha.length < 6 -> {
                            erroValidacao = "A senha deve possuir pelo menos 6 caracteres."
                        }
                        senha != confirmarSenha -> {
                            erroValidacao = "As senhas não coincidem."
                        }
                        else -> {
                            cadastroViewModel.limparMensagem()
                            cadastroViewModel.cadastrar(
                                nome = nomeLimpo,
                                usuario = usuarioLimpo,
                                senha = senha
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.carregando) {
                    CircularProgressIndicator()
                } else {
                    Text("Cadastrar")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                enabled = !estado.carregando,
                onClick = onVoltarLogin
            ) {
                Text("Já tenho conta — Voltar ao Login")
            }
        }
    }
}