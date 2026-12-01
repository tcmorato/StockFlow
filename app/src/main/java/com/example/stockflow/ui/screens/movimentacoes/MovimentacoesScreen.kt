package com.example.stockflow.ui.screens.movimentacoes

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockflow.data.remote.model.Movimentacao
import com.example.stockflow.data.remote.model.Produto
import com.example.stockflow.ui.viewmodel.MovimentacaoViewModel
import com.example.stockflow.ui.viewmodel.ProdutoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimentacoesScreen(
    usuarioId: Int,
    onVoltar: () -> Unit,
    movimentacaoViewModel: MovimentacaoViewModel = viewModel(),
    produtoViewModel: ProdutoViewModel = viewModel()
) {
    val estado by movimentacaoViewModel.estado.collectAsStateWithLifecycle()
    val estadoProdutos by produtoViewModel.estado.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var exibirFormulario by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        movimentacaoViewModel.carregarMovimentacoes()
        produtoViewModel.carregarProdutos()
    }

    LaunchedEffect(estado.operacaoSucesso) {
        if (estado.operacaoSucesso) {
            exibirFormulario = false
            produtoViewModel.carregarProdutos()
            estado.mensagem?.let { snackbarHostState.showSnackbar(it) }
            movimentacaoViewModel.resetarOperacaoSucesso()
        }
    }

    LaunchedEffect(estado.mensagem) {
        if (!estado.operacaoSucesso && estado.mensagem != null && estado.movimentacoes.isNotEmpty() && !exibirFormulario) {
            snackbarHostState.showSnackbar(estado.mensagem!!)
            movimentacaoViewModel.limparMensagem()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movimentações") },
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
                    movimentacaoViewModel.limparMensagem()
                    exibirFormulario = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Nova movimentação"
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
                estado.carregando && estado.movimentacoes.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Carregando movimentações...")
                    }
                }

                estado.mensagem != null && estado.movimentacoes.isEmpty() && !exibirFormulario -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = estado.mensagem ?: "Erro ao carregar movimentações",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { movimentacaoViewModel.carregarMovimentacoes() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Tentar novamente"
                            )
                            Text("Tentar novamente")
                        }
                    }
                }

                estado.movimentacoes.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Nenhuma movimentação registrada.")
                    }
                }

                else -> {
                    Text(
                        text = "${estado.movimentacoes.size} movimentações registradas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = estado.movimentacoes,
                            key = { mov -> mov.id }
                        ) { mov ->
                            MovimentacaoCard(movimentacao = mov)
                        }
                    }
                }
            }
        }

        if (exibirFormulario) {
            MovimentacaoFormDialog(
                produtos = estadoProdutos.produtos,
                registrando = estado.registrando,
                erroServidor = if (!estado.operacaoSucesso) estado.mensagem else null,
                onDismiss = {
                    if (!estado.registrando) {
                        exibirFormulario = false
                        movimentacaoViewModel.limparMensagem()
                    }
                },
                onConfirmar = { produtoId, tipo, quantidade ->
                    movimentacaoViewModel.registrarMovimentacao(
                        produtoId = produtoId,
                        usuarioId = usuarioId,
                        tipo = tipo,
                        quantidade = quantidade
                    )
                }
            )
        }
    }
}

@Composable
private fun MovimentacaoCard(
    movimentacao: Movimentacao
) {
    val isEntrada = movimentacao.tipo.uppercase() == "ENTRADA"
    val corTipo = if (isEntrada) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
    val sinal = if (isEntrada) "+" else "-"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = movimentacao.produto,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${movimentacao.tipo.uppercase()} ($sinal${movimentacao.quantidade})",
                    fontWeight = FontWeight.Bold,
                    color = corTipo
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Responsável: ${movimentacao.usuario}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Data: ${movimentacao.data}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MovimentacaoFormDialog(
    produtos: List<Produto>,
    registrando: Boolean,
    erroServidor: String?,
    onDismiss: () -> Unit,
    onConfirmar: (Int, String, Int) -> Unit
) {
    var produtoSelecionado by remember { mutableStateOf(produtos.firstOrNull()) }
    var expandirProdutos by remember { mutableStateOf(false) }
    var tipoSelecionado by remember { mutableStateOf("ENTRADA") }
    var quantidadeTexto by remember { mutableStateOf("") }
    var erroValidacao by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Movimentação") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expandirProdutos,
                    onExpandedChange = { expandirProdutos = !expandirProdutos }
                ) {
                    OutlinedTextField(
                        value = produtoSelecionado?.let { "${it.nome} (Estoque: ${it.quantidade})" }
                            ?: "Selecione um produto",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Produto *") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirProdutos)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expandirProdutos,
                        onDismissRequest = { expandirProdutos = false }
                    ) {
                        produtos.forEach { produto ->
                            DropdownMenuItem(
                                text = { Text("${produto.nome} (Estoque: ${produto.quantidade})") },
                                onClick = {
                                    produtoSelecionado = produto
                                    expandirProdutos = false
                                    erroValidacao = null
                                }
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = "Tipo de movimentação *",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = tipoSelecionado == "ENTRADA",
                            onClick = {
                                tipoSelecionado = "ENTRADA"
                                erroValidacao = null
                            },
                            label = { Text("ENTRADA") }
                        )
                        FilterChip(
                            selected = tipoSelecionado == "SAIDA",
                            onClick = {
                                tipoSelecionado = "SAIDA"
                                erroValidacao = null
                            },
                            label = { Text("SAÍDA") }
                        )
                    }
                }

                OutlinedTextField(
                    value = quantidadeTexto,
                    onValueChange = {
                        quantidadeTexto = it
                        erroValidacao = null
                    },
                    label = { Text("Quantidade *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val mensagemErro = erroValidacao ?: erroServidor
                if (!mensagemErro.isNullOrBlank()) {
                    Text(
                        text = mensagemErro,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !registrando,
                onClick = {
                    val qtd = quantidadeTexto.trim().toIntOrNull()

                    when {
                        produtoSelecionado == null -> {
                            erroValidacao = "Cadastre ou selecione um produto."
                        }
                        qtd == null || qtd <= 0 -> {
                            erroValidacao = "A quantidade deve ser maior que zero."
                        }
                        else -> {
                            onConfirmar(
                                produtoSelecionado!!.id,
                                tipoSelecionado,
                                qtd
                            )
                        }
                    }
                }
            ) {
                Text(if (registrando) "Registrando..." else "Confirmar")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !registrando,
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}