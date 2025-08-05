<?php

require_once __DIR__ . '/database.php';

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    // 1. Get form data
    $username = $_POST['username'];
    $email = $_POST['email'];
    $password = $_POST['password'];

    // 2. Validate data (basic validation)
    if (empty($username) || empty($email) || empty($password)) {
        die("Por favor, completa todos los campos.");
    }

    // 3. Hash the password
    $hashed_password = password_hash($password, PASSWORD_DEFAULT);

    // 4. Get DB connection
    $pdo = get_db_connection();

    // 5. Insert user into the database
    try {
        $sql = "INSERT INTO users (username, email, password) VALUES (:username, :email, :password)";
        $stmt = $pdo->prepare($sql);

        // Bind parameters
        $stmt->bindParam(':username', $username);
        $stmt->bindParam(':email', $email);
        $stmt->bindParam(':password', $hashed_password);

        // Execute the statement
        $stmt->execute();

        // 6. Redirect to login page on success
        header("Location: ../public/login.php?registration=success");
        exit();

    } catch (PDOException $e) {
        // Check for duplicate email error
        if ($e->getCode() == '23000' || str_contains($e->getMessage(), 'UNIQUE constraint failed: users.email')) {
            die("Error: El correo electrónico ya está registrado.");
        } else {
            die("Error al registrar el usuario: " . $e->getMessage());
        }
    }
} else {
    // If not a POST request, redirect to the registration page
    header("Location: ../public/register.php");
    exit();
}
