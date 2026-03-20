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
    <h2 class="text-2xl font-semibold mb-6">Modifier les informations de ${user.nom}</h2>

    <form method="post" action="/altmeeting/admin/modifier?id=${user.id}?role=${user.role}" class="bg-white p-6 rounded shadow-md">
        <!-- Nom -->
        <div class="mb-4">
            <label for="nom" class="block text-sm font-medium text-gray-700">Nom</label>
            <input type="text" id="nom" name="nom" value="${user.nom}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500" required>
        </div>

        <!-- Email -->
        <div class="mb-4">
            <label for="email" class="block text-sm font-medium text-gray-700">Email</label>
            <input type="email" id="email" name="email" value="${user.email}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500" required>
        </div>

        <!-- Mot de passe -->
        <div class="mb-4">
            <label for="motDePasse" class="block text-sm font-medium text-gray-700">Nouveau Mot de passe</label>
            <input type="text" id="motDePasse" name="motDePasse" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500" >
        </div>

        <!-- Si l'utilisateur est un étudiant -->
        <c:if test="${role == 'ETUDIANT'}">
            <div class="mb-4">
                <label for="professeur" class="block text-sm font-medium text-gray-700">Tuteur</label>
                <select id="professeur" name="profId" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500">
                    <c:forEach var="professeur" items="${profs}">
                        <option value="${professeur.id}" ${professeur.id == user.professeur.id ? 'selected' : ''}>
                                ${professeur.nom}
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="mb-4">
                <label for="mds" class="block text-sm font-medium text-gray-700">Maître de Stage</label>
                <select id="mds" name="mdsId" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500">
                    <c:forEach var="m" items="${mds}">
                        <option value="${m.id}" ${m.id == user.maitreDeStage.id ? 'selected' : ''}>
                                ${m.nom}
                        </option>
                    </c:forEach>
                </select>
            </div>
        </c:if>

        <!-- Si l'utilisateur est un maître de stage -->
        <c:if test="${role == 'MAITRE_DE_STAGE'}">
            <div class="mb-4">
                <label for="entreprise" class="block text-sm font-medium text-gray-700">Entreprise</label>
                <input type="text" id="entreprise" name="entreprise" value="${user.entreprise}" class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring focus:ring-blue-500" required>
            </div>
            <c:forEach var="etu" items="${etusmds}">
                <option >
                        ${etu.nom}
                </option>
            </c:forEach>
        </c:if>

        <!-- Boutons d'action -->
        <div class="flex justify-end mt-4 gap-2">
            <button type="submit" class="bg-[#639DF4] hover:bg-[#507fc2] text-white py-2 px-4 rounded shadow">
                Modifier
            </button>
            <button type="button" onclick="window.history.back();" class="bg-gray-500 hover:bg-gray-600 text-white py-2 px-4 rounded shadow">
                Annuler
            </button>
        </div>
    </form>
</div>

</body>
</html>
