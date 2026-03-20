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
    <title>Modification Utilisateur</title>
</head>
<body class="bg-gray-100">
<%@ include file="navbar.jsp" %>
<!-- Contenu principal -->
<div class="w-full pt-8 px-6 md:px-24">
    <h2 class="text-2xl font-semibold mb-6">Modifier les informations de la reunions ${reunion.sujet}</h2>

    <form method="post" action="/altmeeting/modifier-reunion?id=${reunion.id}" class="bg-white p-6 rounded shadow-md">
        <!-- Sujet -->
        <div class="mb-4">
            <label for="sujet" class="block text-sm font-medium text-gray-700">Sujet</label>
            <input type="text" id="sujet" name="sujet" value="${reunion.sujet}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500" required>
        </div>

        <!-- Commentaire -->
        <div class="mb-4">
            <label for="commentaire" class="block text-sm font-medium text-gray-700">Commentaire</label>
            <input type="text" id="commentaire" name="commentaire" value="${reunion.commentaire}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500" required>
        </div>

        <!-- Lieux -->
        <div class="mb-4">
            <label for="lieu" class="block text-sm font-medium text-gray-700">Lieu</label>
            <input type="text" id="lieu" name="lieu" value="${reunion.lieu}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500" required>
        </div>

        <!-- Boutons d'action -->
        <div class="flex justify-end mt-4 gap-2">
            <button type="submit" class="bg-[#639DF4] hover:bg-[#507fc2] text-white py-2 px-4 rounded shadow">
                Modifier
            </button>
            <button type="button" onclick="window.history.back()" class="bg-gray-500 hover:bg-gray-600 text-white py-2 px-4 rounded shadow">
                Annuler
            </button>
        </div>
    </form>
</div>

</body>
</html>
