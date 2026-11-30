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
        responder(false, "ID do fornecedor não informado", null, 400);
    }

    if (!isset($dados["nome"]) || trim($dados["nome"]) === "") {
        responder(false, "Nome do fornecedor é obrigatório", null, 400);
    }

    $id = $dados["id"];
    $nome = trim($dados["nome"]);
    $telefone = $dados["telefone"] ?? null;
    $email = $dados["email"] ?? null;

    if (!filter_var($id, FILTER_VALIDATE_INT) || $id <= 0) {
        responder(false, "ID inválido", null, 400);
    }

    // Valida o e-mail, caso tenha sido informado
    if ($email !== null && $email !== "") {

        if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
            responder(false, "E-mail inválido", null, 400);
        }

    }

    $sql = "SELECT id FROM fornecedores WHERE id = :id";

    $stmt = $pdo->prepare($sql);
    $stmt->execute(["id" => $id]);

    if (!$stmt->fetch()) {
        responder(false, "Fornecedor não encontrado", null, 404);
    }

    $sql = "UPDATE fornecedores
            SET nome = :nome,
                telefone = :telefone,
                email = :email
            WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "nome" => $nome,
        "telefone" => $telefone,
        "email" => $email,
        "id" => $id
    ]);

    responder(true, "Fornecedor atualizado com sucesso");

} catch (PDOException $e) {

    responder(false, "Erro ao atualizar fornecedor", null, 500);

}