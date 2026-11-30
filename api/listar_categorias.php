<?php

require_once "conexao.php";
require_once "utils/respostas.php";

try {

    if ($_SERVER["REQUEST_METHOD"] !== "GET") {
        responder(false, "Método não permitido", null, 405);
    }

    $sql = "SELECT * FROM categorias ORDER BY nome";

    $stmt = $pdo->prepare($sql);
    $stmt->execute();

    $categorias = $stmt->fetchAll(PDO::FETCH_ASSOC);

    responder(true, "Categorias encontradas", $categorias);

} catch (PDOException $e) {

    responder(false, "Erro ao listar categorias", null, 500);

}