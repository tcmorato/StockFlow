<?php

require_once "conexao.php";
require_once "utils/respostas.php";


try {

    if ($_SERVER["REQUEST_METHOD"] !== "GET") {
        responder(false, "Método não permitido", null, 405);
    }

    $sql = "SELECT
                p.id,
                p.nome,
                p.descricao,
                p.quantidade,
                p.preco,
                c.nome AS categoria,
                f.nome AS fornecedor

            FROM produtos p

            INNER JOIN categorias c
                ON p.categoria_id = c.id

            INNER JOIN fornecedores f
                ON p.fornecedor_id = f.id

            ORDER BY p.id ASC";

    $stmt = $pdo->prepare($sql);

    $stmt->execute();

    $produtos = $stmt->fetchAll(PDO::FETCH_ASSOC);

    responder(
        true,
        "Produtos encontrados",
        $produtos
    );

} catch (PDOException $e) {

    responder(
        false,
        "Erro ao consultar produtos",
        null,
        500
    );

}