<?php

require_once "conexao.php";
require_once "utils/respostas.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    responder(false, "Método não permitido.", null, 405);
}

$dados = json_decode(file_get_contents("php://input"), true);

if (!$dados) {
    responder(false, "JSON inválido.", null, 400);
}

$nome = trim($dados["nome"] ?? "");
$usuario = trim($dados["usuario"] ?? "");
$senha = $dados["senha"] ?? "";

if (empty($nome) || empty($usuario) || empty($senha)) {
    responder(false, "Preencha todos os campos.", null, 400);
}

if (strlen($senha) < 6) {
    responder(false, "A senha deve possuir pelo menos 6 caracteres.", null, 400);
}

try {

    $sql = "SELECT id FROM usuarios WHERE usuario = :usuario";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([
        ":usuario" => $usuario
    ]);

    if ($stmt->fetch()) {
        responder(false, "Esse nome de usuário já está cadastrado.", null, 409);
    }

    //gerador de hash da senha e cadstro do usuario
    $senhaHash = password_hash($senha, PASSWORD_DEFAULT);

    $sql = "INSERT INTO usuarios (nome, usuario, senha_hash)
            VALUES (:nome, :usuario, :senha_hash)";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        ":nome" => $nome,
        ":usuario" => $usuario,
        ":senha_hash" => $senhaHash
    ]);

    responder(true, "Usuário cadastrado com sucesso!", [
        "id" => $pdo->lastInsertId(),
        "nome" => $nome,
        "usuario" => $usuario
    ], 201);

} catch (PDOException $e) {

    responder(false, "Erro ao cadastrar usuário.", null, 500);

}
