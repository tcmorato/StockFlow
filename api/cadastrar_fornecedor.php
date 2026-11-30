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
        responder(false, "Nome do fornecedor é obrigatório", null, 400);
    }

    $nome = trim($dados["nome"]);
    $telefone = $dados["telefone"] ?? null;
    $email = $dados["email"] ?? null;

    //faz validação de um email se for informado
    if ($email !== null && $email !== "") {

        if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
            responder(false, "E-mail inválido", null, 400);
        }

    }

    $sql = "INSERT INTO fornecedores (nome, telefone, email)
            VALUES (:nome, :telefone, :email)";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "nome" => $nome,
        "telefone" => $telefone,
        "email" => $email
    ]);

    responder(
        true,
        "Fornecedor cadastrado com sucesso",
        ["id" => $pdo->lastInsertId()],
        201
    );

} catch (PDOException $e) {

    responder(false, "Erro ao cadastrar fornecedor", null, 500);

}