package com.example.stockflow.ui.screens.produtos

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import com.example.stockflow.data.remote.model.Categoria
import com.example.stockflow.data.remote.model.Fornecedor
import com.example.stockflow.data.remote.model.Produto
import com.example.stockflow.ui.viewmodel.CategoriaViewModel
import com.example.stockflow.ui.viewmodel.ConfiguracoesViewModel
import com.example.stockflow.ui.viewmodel.FornecedorViewModel
import com.example.stockflow.ui.viewmodel.ProdutoViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdutosScreen(
    onVoltar: () -> Unit,
    produtoViewModel: ProdutoViewModel = viewModel(),
    categoriaViewModel: CategoriaViewModel = viewModel(),
    fornecedorViewModel: FornecedorViewModel = viewModel(),
    configuracoesViewModel: ConfiguracoesViewModel = viewModel()
) {
    val estado by produtoViewModel.estado.collectAsStateWithLifecycle()
    val estadoCategorias by categoriaViewModel.estado.collectAsStateWithLifecycle()
    val estadoFornecedores by fornecedorViewModel.estado.collectAsStateWithLifecycle()
    val prefs by configuracoesViewModel.preferencias.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var exibirFormulario by remember { mutableStateOf(false) }
    var produtoEmEdicao by remember { mutableStateOf<Produto?>(null) }
    var produtoParaExcluir by remember { mutableStateOf<Produto?>(null) }

    LaunchedEffect(Unit) {
        produtoViewModel.carregarProdutos()
        categoriaViewModel.carregarCategorias()
        fornecedorViewModel.carregarFornecedores()
    }

    LaunchedEffect(estado.operacaoSucesso) {
        if (estado.operacaoSucesso) {
            exibirFormulario = false
            produtoEmEdicao = null
            estado.mensagem?.let { snackbarHostState.showSnackbar(it) }
            produtoViewModel.resetarOperacaoSucesso()
        }
    }

    LaunchedEffect(estado.mensagem) {
        if (!estado.operacaoSucesso && estado.mensagem != null && estado.produtos.isNotEmpty()) {
            snackbarHostState.showSnackbar(estado.mensagem!!)
            produtoViewModel.limparMensagem()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Produtos") },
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
                    produtoEmEdicao = null
                    exibirFormulario = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Novo produto"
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
                estado.carregando && estado.produtos.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Carregando produtos...")
                    }
                }

                estado.mensagem != null && estado.produtos.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = estado.mensagem ?: "Erro ao carregar produtos",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { produtoViewModel.carregarProdutos() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Tentar novamente"
                            )
                            Text("Tentar novamente")
                        }
                    }
                }

                estado.produtos.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Nenhum produto cadastrado.")
                    }
                }

                else -> {
                    Text(
                        text = "${estado.produtos.size} produtos cadastrados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = estado.produtos,
                            key = { produto -> produto.id }
                        ) { produto ->
                            ProdutoCard(
                                produto = produto,
                                estoqueMinimo = prefs.estoqueMinimoAlerta,
                                onEditar = {
                                    produtoEmEdicao = produto
                                    exibirFormulario = true
                                },
                                onExcluir = {
                                    produtoParaExcluir = produto
                                }
                            )
                        }
                    }
                }
            }
        }

        if (exibirFormulario) {
            ProdutoFormDialog(
                produto = produtoEmEdicao,
                categorias = estadoCategorias.categorias,
                fornecedores = estadoFornecedores.fornecedores,
                salvando = estado.salvando,
                erroServidor = if (!estado.operacaoSucesso) estado.mensagem else null,
                onDismiss = {
                    if (!estado.salvando) {
                        exibirFormulario = false
                        produtoEmEdicao = null
                        produtoViewModel.limparMensagem()
                    }
                },
                onConfirmar = { nome, descricao, quantidade, preco, categoriaId, fornecedorId ->
                    produtoViewModel.salvarProduto(
                        id = produtoEmEdicao?.id,
                        nome = nome,
                        descricao = descricao,
                        quantidade = quantidade,
                        preco = preco,
                        categoriaId = categoriaId,
                        fornecedorId = fornecedorId
                    )
                }
            )
        }

        produtoParaExcluir?.let { produto ->
            AlertDialog(
                onDismissRequest = { produtoParaExcluir = null },
                title = { Text("Excluir produto") },
                text = {
                    Text("Deseja realmente excluir o produto \"${produto.nome}\"?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            produtoViewModel.excluirProduto(produto.id)
                            produtoParaExcluir = null
                        }
                    ) {
                        Text("Excluir")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { produtoParaExcluir = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun ProdutoCard(
    produto: Produto,
    estoqueMinimo: Int,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    val formatoMoeda = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    val estoqueBaixo = produto.quantidade <= estoqueMinimo

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = produto.nome,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar produto",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onExcluir) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Excluir produto",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = "Categoria: ${produto.categoria}")
            Text(text = "Fornecedor: ${produto.fornecedor}")

            if (!produto.descricao.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = produto.descricao)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (estoqueBaixo) {
                        "Estoque: ${produto.quantidade} un. (Baixo!)"
                    } else {
                        "Estoque: ${produto.quantidade} un."
                    },
                    color = if (estoqueBaixo) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    fontWeight = if (estoqueBaixo) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    text = formatoMoeda.format(produto.preco),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProdutoFormDialog(
    produto: Produto?,
    categorias: List<Categoria>,
    fornecedores: List<Fornecedor>,
    salvando: Boolean,
    erroServidor: String?,
    onDismiss: () -> Unit,
    onConfirmar: (String, String, Int, Double, Int, Int) -> Unit
) {
    var nome by remember { mutableStateOf(produto?.nome ?: "") }
    var descricao by remember { mutableStateOf(produto?.descricao ?: "") }
    var quantidadeTexto by remember { mutableStateOf(produto?.quantidade?.toString() ?: "") }
    var precoTexto by remember { mutableStateOf(produto?.preco?.toString() ?: "") }

    var categoriaSelecionada by remember {
        mutableStateOf(
            if (produto != null) categorias.find { it.nome == produto.categoria }
            else categorias.firstOrNull()
        )
    }
    var expandirCategorias by remember { mutableStateOf(false) }

    var fornecedorSelecionado by remember {
        mutableStateOf(
            if (produto != null) fornecedores.find { it.nome == produto.fornecedor }
            else fornecedores.firstOrNull()
        )
    }
    var expandirFornecedores by remember { mutableStateOf(false) }

    var erroValidacao by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (produto == null) "Novo Produto" else "Editar Produto")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = {
                        nome = it
                        erroValidacao = null
                    },
                    label = { Text("Nome *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantidadeTexto,
                        onValueChange = {
                            quantidadeTexto = it
                            erroValidacao = null
                        },
                        label = { Text("Qtd *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = precoTexto,
                        onValueChange = {
                            precoTexto = it
                            erroValidacao = null
                        },
                        label = { Text("Preço *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = expandirCategorias,
                    onExpandedChange = { expandirCategorias = !expandirCategorias }
                ) {
                    OutlinedTextField(
                        value = categoriaSelecionada?.nome ?: "Selecione uma categoria",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoria *") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirCategorias)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expandirCategorias,
                        onDismissRequest = { expandirCategorias = false }
                    ) {
                        categorias.forEach { categoria ->
                            DropdownMenuItem(
                                text = { Text(categoria.nome) },
                                onClick = {
                                    categoriaSelecionada = categoria
                                    expandirCategorias = false
                                    erroValidacao = null
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = expandirFornecedores,
                    onExpandedChange = { expandirFornecedores = !expandirFornecedores }
                ) {
                    OutlinedTextField(
                        value = fornecedorSelecionado?.nome ?: "Selecione um fornecedor",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fornecedor *") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirFornecedores)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expandirFornecedores,
                        onDismissRequest = { expandirFornecedores = false }
                    ) {
                        fornecedores.forEach { fornecedor ->
                            DropdownMenuItem(
                                text = { Text(fornecedor.nome) },
                                onClick = {
                                    fornecedorSelecionado = fornecedor
                                    expandirFornecedores = false
                                    erroValidacao = null
                                }
                            )
                        }
                    }
                }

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
                enabled = !salvando,
                onClick = {
                    val qtd = quantidadeTexto.trim().toIntOrNull()
                    val preco = precoTexto.trim().replace(",", ".").toDoubleOrNull()

                    when {
                        nome.isBlank() -> {
                            erroValidacao = "O nome do produto é obrigatório."
                        }
                        qtd == null || qtd < 0 -> {
                            erroValidacao = "Informe uma quantidade válida (0 ou maior)."
                        }
                        preco == null || preco < 0.0 -> {
                            erroValidacao = "Informe um preço válido."
                        }
                        categoriaSelecionada == null -> {
                            erroValidacao = "Cadastre ou selecione uma categoria."
                        }
                        fornecedorSelecionado == null -> {
                            erroValidacao = "Cadastre ou selecione um fornecedor."
                        }
                        else -> {
                            onConfirmar(
                                nome,
                                descricao,
                                qtd,
                                preco,
                                categoriaSelecionada!!.id,
                                fornecedorSelecionado!!.id
                            )
                        }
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