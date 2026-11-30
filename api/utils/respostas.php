<?php

function responder($sucesso, $mensagem, $dados = null, $status = 200) {

    http_response_code($status);

    header("Content-Type: application/json; charset=UTF-8");

    echo json_encode([
        "sucesso" => $sucesso,
        "mensagem" => $mensagem,
        "dados" => $dados
    ], JSON_UNESCAPED_UNICODE);

    exit;
}