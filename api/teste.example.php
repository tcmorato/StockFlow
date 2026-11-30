<?php

$host = "localhost";
$banco = "stockflow";
$port = "3307";
$usuario = "SEU_USUARIO";
$senha = "SUA_SENHA";

try {
    $pdo = new PDO(
        "mysql:host=$host;port=$port;dbname=$banco",
        $usuario,
        $senha,
        [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION
        ]
    );

    echo "CONECTOU";

} catch (PDOException $e) {
    echo "FALHOU: " . $e->getMessage();
}