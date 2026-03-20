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
    <title>Créer un Utilisateur</title>
</head>
<body class="bg-gray-100">

<%@ include file="navbar.jsp" %>
<div class="w-full pt-8 px-4">
    <h2 class="text-2xl font-semibold">Créer un Utilisateur</h2>
    <form method="post" action="/altmeeting/enregistrement?who=${who}" class="flex flex-col gap-4" onsubmit="return validateForm()">
        <!-- Champ pour le nom -->
        <div class="flex gap-4 flex-col    md:flex-row">
            <div class="flex flex-col w-full md:w-1/2">
                <div class="flex flex-col">
                    <label for="nom" class="font-semibold">Nom</label>
                    <input type="text" id="nom" name="nom" placeholder="Entrez votre nom" required
                           class="p-2 border rounded" value="${userd.nom}">
                    <small class="text-red-600 hidden" id="nomHelp">Le nom est obligatoire.</small>
                </div>

            </div>

            <div class="flex flex-col w-full md:w-1/2">

                <!-- Champ pour l'email -->
                <div class="flex flex-col">
                    <label for="email" class="font-semibold">Email</label>
                    <input type="email" id="email" name="email" placeholder="Entrez votre email"
                           class="p-2 border rounded" value="${userd.email}">
                    <small class="text-red-600 hidden" id="emailHelp">L'email est obligatoire.</small>
                </div>
                <c:if test="${!empty erreur}">
                <script>
                    alert("Email deja pris");
                </script>
                </c:if>
                <div class="flex flex-col">
                    <label for="motDePasse" class="font-semibold">Mot de passe</label>
                    <div class="relative">
                        <input type="password" id="motDePasse" name="motDePasse" placeholder="Entrez votre mot de passe" required

                               class="p-2 border rounded w-full" value="${userd.motDePasse}">
                        <button type="button" class="absolute right-2 top-2"
                                onclick="togglePassword('motDePasse','toggleIcon')">
                            <i id="toggleIcon" class="fa-solid fa-eye"></i>
                        </button>
                    </div>
                </div>
<c:if test="${who=='etudiant'}">
                <div id="professeurSelect" class="flex flex-col">
                    <label for="professeur" class="font-semibold">Choisissez un Professeur</label>
                    <select id="professeur" name="professeur" required class="p-2 border rounded">
                        <option value="">Sélectionnez un professeur</option>
                        <c:forEach var="prof" items="${professeurs}">
                            <option value="${prof.id}" ${prof.id == userd.professeur.id ? 'selected' : ''}>${prof.nom}</option>
                        </c:forEach>
                    </select>
                </div>

                <!-- Sélection pour le maître (affiché uniquement si le rôle est Étudiant) -->
                <div id="maitreSelect" class="flex flex-col">
                    <label for="mds" class="font-semibold">Choisissez un Maître de Stage</label>
                    <select id="mds" name="mds" required  class="p-2 border rounded">
                        <!-- Remplacer les options par les maîtres passés en paramètres -->
                        <option value="">Sélectionnez un maître de stage</option>
                        <c:forEach var="maitre" items="${mds}">
                            <option value="${maitre.id}" ${maitre.id == userd.maitreDeStage.id ? 'selected' : ''}>${maitre.nom}</option>
                        </c:forEach>
                    </select>
                </div>

</c:if>
<c:if test="${who == 'maitredestage'}">
                <div class="flex flex-col">
                    <label for="entreprise" class="font-semibold">Entreprise</label>
                    <input type="text" id="entreprise" name="entreprise" placeholder="Entrez entreprise" required
                           class="p-2 border rounded" value="${userd.entreprise}">
                    </div>
</c:if>

            </div>
        </div>
        <!-- Bouton de soumission -->
        <div class="flex justify-end mt-4 gap-2">
            <button type="submit" class="bg-blue-500 text-white px-4 py-2 rounded hover:bg-blue-600">
                Enregistrer l'utilisateur
            </button>
            <button type="button" onclick="window.history.back();" class="bg-gray-500 hover:bg-gray-600 text-white py-2 px-4 rounded shadow">
                Annuler
            </button>
        </div>
    </form>
</div>
</body>


<!-- Script pour gérer l'affichage/caché du mot de passe -->
<script>
    function togglePassword(InputId, IconId) {
        var passwordInput = document.getElementById(InputId);
        var toggleIcon = document.getElementById(IconId);
        if (passwordInput.type === "password") {
            passwordInput.type = "text";
            toggleIcon.classList.remove("fa-eye");
            toggleIcon.classList.add("fa-eye-slash");
        } else {
            passwordInput.type = "password";
            toggleIcon.classList.remove("fa-eye-slash");
            toggleIcon.classList.add("fa-eye");
        }
    }
</script>
</html>
