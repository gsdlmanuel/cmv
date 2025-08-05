<?php
// This script should be run once from the command line to set up the database table.
// Usage: php setup.php

require_once __DIR__ . '/src/database.php';

try {
    $pdo = get_db_connection();

    // SQL statement to create the users table
    $sql = "
    CREATE TABLE IF NOT EXISTS users (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        username TEXT NOT NULL,
        email TEXT NOT NULL UNIQUE,
        password TEXT NOT NULL,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );";

    // Execute the statement
    $pdo->exec($sql);

    echo "Tabla 'users' creada exitosamente (o ya existía).\n";

} catch (PDOException $e) {
    die("Error al crear la tabla: " . $e->getMessage() . "\n");
}
