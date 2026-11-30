<?php

require_once "conexao.php";
require_once "utils/respostas.php";

try {

    if ($_SERVER["REQUEST_METHOD"] !== "POST") {
        responder(false, "Método não permitido", null, 405);
    }

    $dados = json_decode(file_get_contents("php://input"), true);

    if (!$dados) {
        responder(false, "Dados inválidos", null, 400);
    }

    if (!isset($dados["nome"]) || trim($dados["nome"]) === "") {
        responder(false, "Nome da categoria é obrigatório", null, 400);
    }

    $nome = trim($dados["nome"]);
    $descricao = $dados["descricao"] ?? null;

    $sql = "INSERT INTO categorias (nome, descricao)
            VALUES (:nome, :descricao)";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "nome" => $nome,
        "descricao" => $descricao
    ]);

    responder(
        true,
        "Categoria cadastrada com sucesso",
        ["id" => $pdo->lastInsertId()],
        201
    );

} catch (PDOException $e) {

    responder(false, "Erro ao cadastrar categoria", null, 500);

}