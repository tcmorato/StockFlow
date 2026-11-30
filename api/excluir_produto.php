
<?php

require_once "conexao.php";
require_once "utils/respostas.php";

try {

    if ($_SERVER["REQUEST_METHOD"] !== "DELETE") {
        responder(false, "Método não permitido", null, 405);
    }

    $id = $_GET["id"] ?? null;

    if (!$id) {
        responder(false, "ID do produto não informado", null, 400);
    }

    if (!filter_var($id, FILTER_VALIDATE_INT) || $id <= 0) {
        responder(false, "ID inválido", null, 400);
    }

    $sql = "SELECT id FROM produtos WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "id" => $id
    ]);

    if (!$stmt->fetch()) {
        responder(false, "Produto não encontrado", null, 404);
    }

    $sql = "DELETE FROM produtos WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "id" => $id
    ]);

    responder(true, "Produto excluído com sucesso");

} catch (PDOException $e) {

    responder(false, "Erro ao excluir produto", null, 500);

}
