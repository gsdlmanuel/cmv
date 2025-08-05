<?php
session_start();

// Check if the user is logged in, otherwise redirect to login page
if (!isset($_SESSION['user_id'])) {
    header("Location: login.php");
    exit();
}

// Get username from session
$username = $_SESSION['username'];
?>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - FaceClon</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="container">
        <h1>Bienvenido, <?php echo htmlspecialchars($username); ?>!</h1>
        <p>Has iniciado sesión correctamente en FaceClon.</p>
        <p>Este es tu dashboard. Próximamente aquí verás tu feed de noticias.</p>
        <div class="links">
            <a href="../src/logout.php">Cerrar Sesión</a>
        </div>
    </div>
</body>
</html>
