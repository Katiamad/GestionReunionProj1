<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion - AltMeeting</title>
    <style>
        body, html {
            margin: 0;
            padding: 0;
            font-family: Arial, sans-serif;
        }

        .container {
            display: flex;
            height: 100vh;
        }

        /* Left Panel */
        .left-panel {
            background-color: #eaf0ff;
            flex: 1;
            display: flex;
            justify-content: center;
            align-items: center;
            flex-direction: column;
        }

        .left-panel img {
            width: 100%; /* Change here */
            height: auto; /* Keeps the aspect ratio */
            max-height: 100%; /* Ensure it doesn't exceed the panel height */
        }

        .left-panel h3 {
            font-size: 22px;
            margin-top: 15px;
            color: #2c3e50;
            font-weight: normal;
        }

        /* Right Panel */
        .right-panel {
            flex: 1;
            display: flex;
            justify-content: center;
            align-items: center;
            background-color: #fff;
        }

        /* Login Form */
        .login-form {
            width: 300px;
            padding: 30px;
            background-color: #f7f9fc;
            border-radius: 8px;
            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
        }

        .login-form h2 {
            margin-bottom: 20px;
            color: #2c3e50;
        }

        .login-form label {
            display: block;
            margin-bottom: 8px;
            color: #2c3e50;
        }

        .login-form input[type="text"],
        .login-form input[type="password"] {
            width: 100%;
            padding: 10px;
            margin-bottom: 15px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }

        .login-form button {
            width: 100%;
            padding: 10px;
            background-color: #3498db;
            color: #fff;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }

        .login-form button:hover {
            background-color: #2980b9;
        }

        .login-form a {
            text-decoration: none;
            color: #3498db;
            display: block;
            text-align: right;
            margin-top: 10px;
        }

        .brand-title {
            font-size: 32px;
            font-weight: bold;
            color: #3498db;
            margin-bottom: 10px;
        }

    </style>
</head>
<body>
<div class="container">
    <!-- Panel de gauche -->
    <div class="left-panel">
        <img src="https://i.pinimg.com/564x/4c/37/a4/4c37a49ce5575c948061fe57cf76029c.jpg" >

    </div>

    <!-- Panel de droite -->
    <div class="right-panel">
        <div class="login-form">
            <h2>Bienvenue à <span style="color:#3498db;">AltMeeting</span></h2>
            <form method="post" action="/altmeeting/home">
                <label for="email">Email</label>
                <input name="email" id="email" type="text" placeholder="mail@abc.com" required>

                <label for="password">Mot de passe</label>
                <input name="password" id="password" type="password" placeholder="Mot de passe" required>

                <button type="submit">Login</button>
            </form>
            <c:if test="${!empty erreur}">
                <span style="color: red;">Erreur d'identifiants</span>
            </c:if>
        </div>
    </div>
</div>
</body>
</html>
