<?php

require_once "conexao.php";
require_once "utils/respostas.php";

if ($_SERVER["REQUEST_METHOD"] !== "GET") {
    responder(false, "Método não permitido.", null, 405);
}

try {

    $sql = "SELECT
                m.id,
                m.produto_id,
                p.nome AS produto,
                m.usuario_id,
                u.nome AS usuario,
                m.tipo,
                m.quantidade,
                m.data

            FROM movimentacoes m

            INNER JOIN produtos p
                ON m.produto_id = p.id

            INNER JOIN usuarios u
                ON m.usuario_id = u.id

            ORDER BY m.data DESC, m.id DESC";

    $stmt = $pdo->prepare($sql);
    $stmt->execute();

    $movimentacoes = $stmt->fetchAll(PDO::FETCH_ASSOC);

    responder(true, "Movimentações listadas com sucesso.", $movimentacoes);

} catch (PDOException $e) {

    responder(false, "Erro ao listar movimentações.", null, 500);

}
