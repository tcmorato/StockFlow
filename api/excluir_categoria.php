<?php

require_once "conexao.php";
require_once "utils/respostas.php";

try {

    if ($_SERVER["REQUEST_METHOD"] !== "DELETE") {
        responder(false, "Método não permitido", null, 405);
    }

    $id = $_GET["id"] ?? null;

    if (!$id) {
        responder(false, "ID da categoria não informado", null, 400);
    }

    if (!filter_var($id, FILTER_VALIDATE_INT) || $id <= 0) {
        responder(false, "ID inválido", null, 400);
    }

    $sql = "SELECT id FROM categorias WHERE id = :id";

    $stmt = $pdo->prepare($sql);
    $stmt->execute(["id" => $id]);

    if (!$stmt->fetch()) {
        responder(false, "Categoria não encontrada", null, 404);
    }

    $sql = "SELECT COUNT(*) FROM produtos
            WHERE categoria_id = :id";

    $stmt = $pdo->prepare($sql);
    $stmt->execute(["id" => $id]);

    $quantidadeProdutos = $stmt->fetchColumn();

    if ($quantidadeProdutos > 0) {
        responder(
            false,
            "Não é possível excluir: existem produtos vinculados a esta categoria",
            null,
            409
        );
    }

    $sql = "DELETE FROM categorias WHERE id = :id";

    $stmt = $pdo->prepare($sql);
    $stmt->execute(["id" => $id]);

    responder(true, "Categoria excluída com sucesso");

} catch (PDOException $e) {

    responder(false, "Erro ao excluir categoria", null, 500);

}