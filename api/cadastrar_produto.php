<?php

require_once "conexao.php";
require_once "utils/respostas.php";


try {

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    responder(false, "Método não permitido", null, 405);
}

//pega o json da requisicao e converte pra uma array dentro do php
    $json = file_get_contents("php://input");

    $dados = json_decode($json, true);

    if (!is_array($dados)) {

        responder(
            false,
            "JSON inválido",
            null,
            400
        );
    }

    $nome = trim($dados["nome"] ?? "");
    $descricao = trim($dados["descricao"] ?? "");
    $quantidade = $dados["quantidade"] ?? null;
    $preco = $dados["preco"] ?? null;
    $categoria_id = $dados["categoria_id"] ?? null;
    $fornecedor_id = $dados["fornecedor_id"] ?? null;

    //validacao dos dados recebidos
    if ($nome === "") {

        responder(
            false,
            "O nome do produto é obrigatório",
            null,
            400
        );
    }

    if (
        !filter_var($quantidade, FILTER_VALIDATE_INT) &&
        $quantidade !== 0 &&
        $quantidade !== "0"
    ) {

        responder(
            false,
            "Quantidade inválida",
            null,
            400
        );
    }

    if ($quantidade < 0) {

        responder(
            false,
            "A quantidade não pode ser negativa",
            null,
            400
        );
    }

    if (!is_numeric($preco) || $preco < 0) {

        responder(
            false,
            "Preço inválido",
            null,
            400
        );
    }

    if (
        !filter_var($categoria_id, FILTER_VALIDATE_INT) ||
        !filter_var($fornecedor_id, FILTER_VALIDATE_INT) ||
        $categoria_id <= 0 ||
        $fornecedor_id <= 0
    ) {

        responder(
            false,
            "Categoria ou fornecedor inválido",
            null,
            400
        );
    }

    //verifica existencia do fornecedor e da categoria selecionadas
    $stmtCategoria = $pdo->prepare(
        "SELECT id FROM categorias WHERE id = :id"
    );

    $stmtCategoria->execute([
        "id" => $categoria_id
    ]);

    if (!$stmtCategoria->fetch()) {

        responder(
            false,
            "Categoria não encontrada",
            null,
            400
        );
    }

    $stmtFornecedor = $pdo->prepare(
        "SELECT id FROM fornecedores WHERE id = :id"
    );

    $stmtFornecedor->execute([
        "id" => $fornecedor_id
    ]);

    if (!$stmtFornecedor->fetch()) {

        responder(
            false,
            "Fornecedor não encontrado",
            null,
            400
        );
    }

    //depois executa e coloca tudo no banco de dados
    $sql = "INSERT INTO produtos
                (nome, descricao, quantidade, preco, categoria_id, fornecedor_id)
            VALUES
                (:nome, :descricao, :quantidade, :preco, :categoria_id, :fornecedor_id)";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "nome" => $nome,
        "descricao" => $descricao,
        "quantidade" => $quantidade,
        "preco" => $preco,
        "categoria_id" => $categoria_id,
        "fornecedor_id" => $fornecedor_id
    ]);

    $id = $pdo->lastInsertId();

    // Retorna sucesso
    responder(
        true,
        "Produto cadastrado com sucesso",
        [
            "id" => $id
        ],
        201
    );

} catch (PDOException $e) {

    responder(
        false,
        "Erro ao cadastrar produto",
        null,
        500
    );

}