package com.example.stockflow.ui.screens.categorias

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockflow.data.remote.model.Categoria
import com.example.stockflow.ui.viewmodel.CategoriaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasScreen(
    onVoltar: () -> Unit,
    categoriaViewModel: CategoriaViewModel = viewModel()
) {
    val estado by categoriaViewModel.estado.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var exibirFormulario by remember { mutableStateOf(false) }
    var categoriaEmEdicao by remember { mutableStateOf<Categoria?>(null) }
    var categoriaParaExcluir by remember { mutableStateOf<Categoria?>(null) }

    LaunchedEffect(Unit) {
        categoriaViewModel.carregarCategorias()
    }

    LaunchedEffect(estado.operacaoSucesso) {
        if (estado.operacaoSucesso) {
            exibirFormulario = false
            categoriaEmEdicao = null
            estado.mensagem?.let { snackbarHostState.showSnackbar(it) }
            categoriaViewModel.resetarOperacaoSucesso()
        }
    }

    LaunchedEffect(estado.mensagem) {
        if (!estado.operacaoSucesso && estado.mensagem != null && estado.categorias.isNotEmpty()) {
            snackbarHostState.showSnackbar(estado.mensagem!!)
            categoriaViewModel.limparMensagem()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Categorias") },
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
                    categoriaEmEdicao = null
                    exibirFormulario = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Nova categoria"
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
                estado.carregando && estado.categorias.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Carregando categorias...")
                    }
                }

                estado.mensagem != null && estado.categorias.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = estado.mensagem ?: "Erro ao carregar categorias",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { categoriaViewModel.carregarCategorias() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Tentar novamente"
                            )
                            Text("Tentar novamente")
                        }
                    }
                }

                estado.categorias.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Nenhuma categoria cadastrada.")
                    }
                }

                else -> {
                    Text(
                        text = "${estado.categorias.size} categorias cadastradas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = estado.categorias,
                            key = { categoria -> categoria.id }
                        ) { categoria ->
                            CategoriaCard(
                                categoria = categoria,
                                onEditar = {
                                    categoriaEmEdicao = categoria
                                    exibirFormulario = true
                                },
                                onExcluir = {
                                    categoriaParaExcluir = categoria
                                }
                            )
                        }
                    }
                }
            }
        }

        if (exibirFormulario) {
            CategoriaFormDialog(
                categoria = categoriaEmEdicao,
                salvando = estado.salvando,
                erroServidor = if (!estado.operacaoSucesso) estado.mensagem else null,
                onDismiss = {
                    if (!estado.salvando) {
                        exibirFormulario = false
                        categoriaEmEdicao = null
                        categoriaViewModel.limparMensagem()
                    }
                },
                onConfirmar = { nome, descricao ->
                    categoriaViewModel.salvarCategoria(
                        id = categoriaEmEdicao?.id,
                        nome = nome,
                        descricao = descricao
                    )
                }
            )
        }

        categoriaParaExcluir?.let { categoria ->
            AlertDialog(
                onDismissRequest = { categoriaParaExcluir = null },
                title = { Text("Excluir categoria") },
                text = {
                    Text("Deseja realmente excluir a categoria \"${categoria.nome}\"?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            categoriaViewModel.excluirCategoria(categoria.id)
                            categoriaParaExcluir = null
                        }
                    ) {
                        Text("Excluir")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { categoriaParaExcluir = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun CategoriaCard(
    categoria: Categoria,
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
                    text = categoria.nome,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = categoria.descricao ?: "Sem descrição"
                )
            }

            IconButton(onClick = onEditar) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar categoria",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onExcluir) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Excluir categoria",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun CategoriaFormDialog(
    categoria: Categoria?,
    salvando: Boolean,
    erroServidor: String?,
    onDismiss: () -> Unit,
    onConfirmar: (String, String) -> Unit
) {
    var nome by remember { mutableStateOf(categoria?.nome ?: "") }
    var descricao by remember { mutableStateOf(categoria?.descricao ?: "") }
    var erroNome by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (categoria == null) "Nova Categoria" else "Editar Categoria")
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
                        text = "O nome da categoria é obrigatório.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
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
                        onConfirmar(nome, descricao)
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