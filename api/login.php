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

$usuario = trim($dados["usuario"] ?? "");
$senha = $dados["senha"] ?? "";

if (empty($usuario) || empty($senha)) {
    responder(false, "Informe usuário e senha.", null, 400);
}

try {

    //validação geral do usuario(existe no banco, senha corresponde...)
    $sql = "SELECT id, nome, usuario, senha_hash
            FROM usuarios
            WHERE usuario = :usuario";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        ":usuario" => $usuario
    ]);

    $usuarioBanco = $stmt->fetch(PDO::FETCH_ASSOC);

    //NÃO DESCRIPTOGRAFA O HASH DA SENHA PRA VERIFICAR
    if (!$usuarioBanco || !password_verify($senha, $usuarioBanco["senha_hash"])) {
        responder(false, "Usuário ou senha incorretos.", null, 401);
    }

    responder(true, "Login realizado com sucesso!", [
        "id" => $usuarioBanco["id"],
        "nome" => $usuarioBanco["nome"],
        "usuario" => $usuarioBanco["usuario"]
    ]);

} catch (PDOException $e) {

    responder(false, "Erro ao realizar login.", null, 500);

}
