<?php

require_once "conexao.php";
require_once "utils/respostas.php";

try {

    if ($_SERVER["REQUEST_METHOD"] !== "PUT") {
        responder(false, "Método não permitido", null, 405);
    }

    //mesmo padrao do create só que id ja vai existir
    $dados = json_decode(file_get_contents("php://input"), true);

    if (!$dados) {
        responder(false, "Dados inválidos", null, 400);
    }

    //verifica se já possui id e os campos do create
    if (!isset($dados["id"])) {
        responder(false, "ID do produto não informado", null, 400);
    }

    $campos = [
        "nome",
        "descricao",
        "quantidade",
        "preco",
        "categoria_id",
        "fornecedor_id"
    ];

    foreach ($campos as $campo) {
        if (!isset($dados[$campo])) {
            responder(false, "Campo obrigatório ausente: $campo", null, 400);
        }
    }

    //validação dos dados
    if (
        !is_numeric($dados["quantidade"]) ||
        $dados["quantidade"] < 0
    ) {
        responder(false, "Quantidade inválida", null, 400);
    }

    if (
        !is_numeric($dados["preco"]) ||
        $dados["preco"] < 0
    ) {
        responder(false, "Preço inválido", null, 400);
    }

    //além da categoria e do fornecedor agora também verifica se o produto existe
    $sql = "SELECT id FROM produtos WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "id" => $dados["id"]
    ]);

    if (!$stmt->fetch()) {
        responder(false, "Produto não encontrado", null, 404);
    }

    $sql = "SELECT id FROM categorias WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "id" => $dados["categoria_id"]
    ]);

    if (!$stmt->fetch()) {
        responder(false, "Categoria não encontrada", null, 404);
    }

    $sql = "SELECT id FROM fornecedores WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "id" => $dados["fornecedor_id"]
    ]);

    if (!$stmt->fetch()) {
        responder(false, "Fornecedor não encontrado", null, 404);
    }

    //passando no banco
    $sql = "UPDATE produtos SET
                nome = :nome,
                descricao = :descricao,
                quantidade = :quantidade,
                preco = :preco,
                categoria_id = :categoria_id,
                fornecedor_id = :fornecedor_id
            WHERE id = :id";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        "nome" => $dados["nome"],
        "descricao" => $dados["descricao"],
        "quantidade" => $dados["quantidade"],
        "preco" => $dados["preco"],
        "categoria_id" => $dados["categoria_id"],
        "fornecedor_id" => $dados["fornecedor_id"],
        "id" => $dados["id"]
    ]);

    responder(true, "Produto atualizado com sucesso");

} catch (PDOException $e) {

    responder(false, "Erro ao atualizar produto", null, 500);

}
