
<?php

require_once "conexao.php";
require_once "utils/respostas.php";

try {

    $id = $_GET["id"] ?? null;

    if ($id === null || !is_numeric($id) || $id <= 0) {

        responder(
            false,
            "ID inválido",
            null,
            400
        );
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

            WHERE p.id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "id" => $id
    ]);

    $produto = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$produto) {

        responder(
            false,
            "Produto não encontrado",
            null,
            404
        );
    }

    responder(
        true,
        "Produto encontrado",
        $produto
    );

} catch (PDOException $e) {

    responder(
        false,
        "Erro ao consultar produto",
        null,
        500
    );

}
