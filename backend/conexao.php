<?php 

$host = "localhost";
$banco = "stockflow";
$usuario = "root";
$senha = "";

try {
    $pdo = new PDO(
        "mysql:host=$host;dbname=$banco;charset=utf9mb4",
        $usuario,
        $senha
    );

    pdo ->setAttribute(
        PDO::ATTR_ERRMODE,
        PDO::ERRMODE_EXCEPTION
    );
} catch (PDOException $e) {
    http_response_code(500);
    die("Erro na conexão com o banco de dados");
}