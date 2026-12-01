package com.example.stockflow.ui.screens.fornecedores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockflow.data.remote.model.Fornecedor
import com.example.stockflow.ui.viewmodel.FornecedorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FornecedoresScreen(
    onVoltar: () -> Unit,
    fornecedorViewModel: FornecedorViewModel = viewModel()
) {
    val estado by fornecedorViewModel.estado.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var exibirFormulario by remember { mutableStateOf(false) }
    var fornecedorEmEdicao by remember { mutableStateOf<Fornecedor?>(null) }
    var fornecedorParaExcluir by remember { mutableStateOf<Fornecedor?>(null) }

    LaunchedEffect(Unit) {
        fornecedorViewModel.carregarFornecedores()
    }

    LaunchedEffect(estado.operacaoSucesso) {
        if (estado.operacaoSucesso) {
            exibirFormulario = false
            fornecedorEmEdicao = null
            estado.mensagem?.let { snackbarHostState.showSnackbar(it) }
            fornecedorViewModel.resetarOperacaoSucesso()
        }
    }

    LaunchedEffect(estado.mensagem) {
        if (!estado.operacaoSucesso && estado.mensagem != null && estado.fornecedores.isNotEmpty()) {
            snackbarHostState.showSnackbar(estado.mensagem!!)
            fornecedorViewModel.limparMensagem()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fornecedores") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    fornecedorEmEdicao = null
                    exibirFormulario = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Novo fornecedor"
                )
            }
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            when {
                estado.carregando && estado.fornecedores.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Carregando fornecedores...")
                    }
                }

                estado.mensagem != null && estado.fornecedores.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = estado.mensagem ?: "Erro ao carregar fornecedores",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { fornecedorViewModel.carregarFornecedores() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Tentar novamente"
                            )
                            Text("Tentar novamente")
                        }
                    }
                }

                estado.fornecedores.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Nenhum fornecedor cadastrado.")
                    }
                }

                else -> {
                    Text(
                        text = "${estado.fornecedores.size} fornecedores cadastrados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = estado.fornecedores,
                            key = { fornecedor -> fornecedor.id }
                        ) { fornecedor ->
                            FornecedorCard(
                                fornecedor = fornecedor,
                                onEditar = {
                                    fornecedorEmEdicao = fornecedor
                                    exibirFormulario = true
                                },
                                onExcluir = {
                                    fornecedorParaExcluir = fornecedor
                                }
                            )
                        }
                    }
                }
            }
        }

        if (exibirFormulario) {
            FornecedorFormDialog(
                fornecedor = fornecedorEmEdicao,
                salvando = estado.salvando,
                erroServidor = if (!estado.operacaoSucesso) estado.mensagem else null,
                onDismiss = {
                    if (!estado.salvando) {
                        exibirFormulario = false
                        fornecedorEmEdicao = null
                        fornecedorViewModel.limparMensagem()
                    }
                },
                onConfirmar = { nome, telefone, email ->
                    fornecedorViewModel.salvarFornecedor(
                        id = fornecedorEmEdicao?.id,
                        nome = nome,
                        telefone = telefone,
                        email = email
                    )
                }
            )
        }

        fornecedorParaExcluir?.let { fornecedor ->
            AlertDialog(
                onDismissRequest = { fornecedorParaExcluir = null },
                title = { Text("Excluir fornecedor") },
                text = {
                    Text("Deseja realmente excluir o fornecedor \"${fornecedor.nome}\"?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            fornecedorViewModel.excluirFornecedor(fornecedor.id)
                            fornecedorParaExcluir = null
                        }
                    ) {
                        Text("Excluir")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { fornecedorParaExcluir = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun FornecedorCard(
    fornecedor: Fornecedor,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fornecedor.nome,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Telefone: ${fornecedor.telefone ?: "Não informado"}"
                )

                Text(
                    text = "E-mail: ${fornecedor.email ?: "Não informado"}"
                )
            }

            IconButton(onClick = onEditar) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar fornecedor",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onExcluir) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Excluir fornecedor",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun FornecedorFormDialog(
    fornecedor: Fornecedor?,
    salvando: Boolean,
    erroServidor: String?,
    onDismiss: () -> Unit,
    onConfirmar: (String, String, String) -> Unit
) {
    var nome by remember { mutableStateOf(fornecedor?.nome ?: "") }
    var telefone by remember { mutableStateOf(fornecedor?.telefone ?: "") }
    var email by remember { mutableStateOf(fornecedor?.email ?: "") }
    var erroNome by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (fornecedor == null) "Novo Fornecedor" else "Editar Fornecedor")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = {
                        nome = it
                        if (it.isNotBlank()) erroNome = false
                    },
                    label = { Text("Nome *") },
                    isError = erroNome,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (erroNome) {
                    Text(
                        text = "O nome do fornecedor é obrigatório.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = telefone,
                    onValueChange = { telefone = it },
                    label = { Text("Telefone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!erroServidor.isNullOrBlank()) {
                    Text(
                        text = erroServidor,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !salvando,
                onClick = {
                    if (nome.isBlank()) {
                        erroNome = true
                    } else {
                        onConfirmar(nome, telefone, email)
                    }
                }
            ) {
                Text(if (salvando) "Salvando..." else "Salvar")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !salvando,
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}