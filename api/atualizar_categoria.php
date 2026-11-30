<?php

require_once "conexao.php";
require_once "utils/respostas.php";

try {

    if ($_SERVER["REQUEST_METHOD"] !== "PUT") {
        responder(false, "Método não permitido", null, 405);
    }

    $dados = json_decode(file_get_contents("php://input"), true);

    if (!$dados) {
        responder(false, "Dados inválidos", null, 400);
    }

    if (!isset($dados["id"])) {
        responder(false, "ID da categoria não informado", null, 400);
    }

    if (!isset($dados["nome"]) || trim($dados["nome"]) === "") {
        responder(false, "Nome da categoria é obrigatório", null, 400);
    }

    $id = $dados["id"];
    $nome = trim($dados["nome"]);
    $descricao = $dados["descricao"] ?? null;

    if (!filter_var($id, FILTER_VALIDATE_INT) || $id <= 0) {
        responder(false, "ID inválido", null, 400);
    }

    $sql = "SELECT id FROM categorias WHERE id = :id";

    $stmt = $pdo->prepare($sql);
    $stmt->execute(["id" => $id]);

    if (!$stmt->fetch()) {
        responder(false, "Categoria não encontrada", null, 404);
    }

    $sql = "UPDATE categorias
            SET nome = :nome,
                descricao = :descricao
            WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "nome" => $nome,
        "descricao" => $descricao,
        "id" => $id
    ]);

    responder(true, "Categoria atualizada com sucesso");

} catch (PDOException $e) {

    responder(false, "Erro ao atualizar categoria", null, 500);

}