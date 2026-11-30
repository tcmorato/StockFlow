<?php

require_once "conexao.php";
require_once "utils/respostas.php";

try {

    if ($_SERVER["REQUEST_METHOD"] !== "GET") {
        responder(false, "Método não permitido", null, 405);
    }

    $sql = "SELECT * FROM fornecedores ORDER BY nome";

    $stmt = $pdo->prepare($sql);
    $stmt->execute();

    $fornecedores = $stmt->fetchAll(PDO::FETCH_ASSOC);

    responder(true, "Fornecedores encontrados", $fornecedores);

} catch (PDOException $e) {

    responder(false, "Erro ao listar fornecedores", null, 500);

}