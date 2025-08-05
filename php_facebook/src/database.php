<?php

function get_db_connection() {
    $db_path = __DIR__ . '/../database/faceclon.sqlite';
    try {
        $pdo = new PDO('sqlite:' . $db_path);
        $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        return $pdo;
    } catch (PDOException $e) {
        // In a real application, you would log this error and show a generic error message.
        die("Error de conexión a la base de datos: " . $e->getMessage());
    }
}
