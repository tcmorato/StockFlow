<?php

require_once "conexao.php";
require_once "utils/respostas.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    responder(false, "Método não permitido.", null, 405);
}

$dados = json_decode(file_get_contents("php://input"), true);

if (!is_array($dados)) {
    responder(false, "JSON inválido.", null, 400);
}

$produtoId = $dados["produto_id"] ?? null;
$usuarioId = $dados["usuario_id"] ?? null;
$tipo = strtoupper(trim($dados["tipo"] ?? ""));
$quantidade = $dados["quantidade"] ?? null;

// Validação dos campos
if (
    !filter_var($produtoId, FILTER_VALIDATE_INT) ||
    !filter_var($usuarioId, FILTER_VALIDATE_INT) ||
    !filter_var($quantidade, FILTER_VALIDATE_INT)
) {
    responder(false, "IDs e quantidade devem ser números inteiros válidos.", null, 400);
}

$produtoId = (int) $produtoId;
$usuarioId = (int) $usuarioId;
$quantidade = (int) $quantidade;

if ($produtoId <= 0 || $usuarioId <= 0) {
    responder(false, "IDs inválidos.", null, 400);
}

if ($quantidade <= 0) {
    responder(false, "A quantidade deve ser maior que zero.", null, 400);
}

if ($tipo !== "ENTRADA" && $tipo !== "SAIDA") {
    responder(false, "Tipo deve ser ENTRADA ou SAIDA.", null, 400);
}

try {

    // Inicia a transação
    $pdo->beginTransaction();

    // Verifica se o usuário existe
    $sql = "SELECT id FROM usuarios WHERE id = :id";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([
        ":id" => $usuarioId
    ]);

    if (!$stmt->fetch()) {
        $pdo->rollBack();
        responder(false, "Usuário não encontrado.", null, 404);
    }

    // Busca o produto e bloqueia sua linha durante a transação
    $sql = "SELECT id, nome, quantidade
            FROM produtos
            WHERE id = :id
            FOR UPDATE";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([
        ":id" => $produtoId
    ]);

    $produto = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$produto) {
        $pdo->rollBack();
        responder(false, "Produto não encontrado.", null, 404);
    }

    $estoqueAtual = (int) $produto["quantidade"];

    // Calcula o novo estoque
    if ($tipo === "ENTRADA") {

        $novoEstoque = $estoqueAtual + $quantidade;

    } else {

        if ($quantidade > $estoqueAtual) {
            $pdo->rollBack();

            responder(false, "Estoque insuficiente para realizar a saída.", [
                "estoque_atual" => $estoqueAtual,
                "quantidade_solicitada" => $quantidade
            ], 409);
        }

        $novoEstoque = $estoqueAtual - $quantidade;
    }

    // Atualiza o estoque do produto
    $sql = "UPDATE produtos
            SET quantidade = :quantidade
            WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        ":quantidade" => $novoEstoque,
        ":id" => $produtoId
    ]);

    // Registra a movimentação
    $sql = "INSERT INTO movimentacoes
            (produto_id, usuario_id, tipo, quantidade)
            VALUES (:produto_id, :usuario_id, :tipo, :quantidade)";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        ":produto_id" => $produtoId,
        ":usuario_id" => $usuarioId,
        ":tipo" => $tipo,
        ":quantidade" => $quantidade
    ]);

    $movimentacaoId = $pdo->lastInsertId();

    // Confirma todas as operações
    $pdo->commit();

    responder(true, "Movimentação registrada com sucesso!", [
        "movimentacao_id" => $movimentacaoId,
        "produto" => $produto["nome"],
        "tipo" => $tipo,
        "quantidade" => $quantidade,
        "estoque_anterior" => $estoqueAtual,
        "estoque_atual" => $novoEstoque,
        "produto_id" => $produtoId,
        "usuario_id" => $usuarioId
    ], 201);

} catch (PDOException $e) {

    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    responder(false, "Erro ao registrar movimentação.", null, 500);

}
