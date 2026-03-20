<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.6.0/css/all.min.css"
          integrity="sha512-Kc323vGBEqzTmouAECnVceyQqyqdsSiqLQISBL29aUW4U/M7pSPA/gEUZQqv1cwx4OnYxTxve5UMg5GT6L4JJg=="
          crossorigin="anonymous"
          referrerpolicy="no-referrer">
    <title>Page Professeur</title>
</head>
<body class="bg-gray-100">
<%@ include file="navbar.jsp" %>
<!-- Formulaire de création de réunion -->
<div class="container mx-auto mt-12 p-10 bg-white shadow-xl rounded-xl max-w-lg border border-gray-300">
    <h2 class="text-3xl font-extrabold mb-8 text-gray-800">Créer une Réunion</h2>

    <form action="/altmeeting/reunion" method="post" class="space-y-6">
        <!-- Étudiant -->
        <div>
            <label class="block text-gray-700 font-semibold mb-1">Étudiant :</label>
            <p class="text-gray-900 font-semibold">${etu.nom}</p>
            <input type="hidden" name="idetu" id="idetu" value="${etu.id}">
        </div>

        <!-- Maître de stage -->
        <div>
            <label class="block text-gray-700 font-semibold mb-1">Maître de stage concerné :</label>
            <p class="text-gray-900 font-semibold">${mdsetu.nom}</p>
        </div>

        <!-- Sujet -->
        <div>
            <label for="sujet" class="block text-gray-700 font-semibold mb-1">Sujet :</label>
            <input type="text" id="sujet" name="sujet" required class="w-full p-3 border border-gray-300 rounded-md focus:outline-none focus:border-blue-500 focus:ring focus:ring-blue-200">
        </div>

        <!-- Commentaire -->
        <div>
            <label for="commentaire" class="block text-gray-700 font-semibold mb-1">Commentaire :</label>
            <textarea id="commentaire" name="commentaire" required class="w-full p-3 border border-gray-300 rounded-md focus:outline-none focus:border-blue-500 focus:ring focus:ring-blue-200"></textarea>
        </div>

        <!-- Lieu -->
        <div>
            <label for="lieu" class="block text-gray-700 font-semibold mb-1">Lieu :</label>
            <input type="text" id="lieu" name="lieu" required class="w-full p-3 border border-gray-300 rounded-md focus:outline-none focus:border-blue-500 focus:ring focus:ring-blue-200">
        </div>

        <!-- Boutons Valider et Annuler -->
        <div class="flex justify-end gap-4 pt-6">
            <button type="submit" class="px-6 py-2 bg-blue-600 text-white font-semibold rounded-md hover:bg-blue-700 transition ease-in-out duration-150 shadow-md hover:shadow-lg">
                Valider
            </button>
            <button type="button" class="px-6 py-2 bg-gray-200 text-gray-700 font-semibold rounded-md hover:bg-gray-300 transition ease-in-out duration-150 shadow-md hover:shadow-lg" onclick="window.history.back()">
                Annuler
            </button>
        </div>
    </form>
</div>

</body>
</html>
