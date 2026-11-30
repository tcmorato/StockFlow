<?php

$host = "localhost";
$port = 3307
$banco = "stockflow";
$usuario = "SEU_USUARIO";
$senha = "SUA_SENHA";

$pdo = new PDO(
    "mysql:host=$host;port=$port;dbname=$banco",
    $usuario,
    $senha,
    [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC
    ]
);