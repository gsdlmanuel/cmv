<?php
session_start();

require_once __DIR__ . '/database.php';

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    // 1. Get form data
    $email = $_POST['email'];
    $password = $_POST['password'];

    // 2. Validate data
    if (empty($email) || empty($password)) {
        header("Location: ../public/login.php?error=empty_fields");
        exit();
    }

    // 3. Get DB connection
    $pdo = get_db_connection();

    // 4. Find user by email
    try {
        $sql = "SELECT id, username, password FROM users WHERE email = :email";
        $stmt = $pdo->prepare($sql);
        $stmt->bindParam(':email', $email);
        $stmt->execute();

        $user = $stmt->fetch(PDO::FETCH_ASSOC);

        // 5. Verify user and password
        if ($user && password_verify($password, $user['password'])) {
            // Password is correct, start session
            session_regenerate_id(true); // Prevent session fixation
            $_SESSION['user_id'] = $user['id'];
            $_SESSION['username'] = $user['username'];

            // Redirect to dashboard
            header("Location: ../public/dashboard.php");
            exit();
        } else {
            // Invalid credentials
            header("Location: ../public/login.php?error=invalid_credentials");
            exit();
        }

    } catch (PDOException $e) {
        // In a real app, log this error.
        die("Error en la base de datos: " . $e->getMessage());
    }

} else {
    // Not a POST request
    header("Location: ../public/login.php");
    exit();
}
