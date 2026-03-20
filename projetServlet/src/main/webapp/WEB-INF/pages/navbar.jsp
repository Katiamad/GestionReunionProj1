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
<!-- Barre de navigation -->
<nav class="w-full bg-[#93C4D9] p-2 shadow flex justify-between items-center">
    <div>
        <h1 class="text-black text-xl font-semibold">AltMeeting</h1>
    </div>
    <div class="flex items-center gap-4 relative">
        <!-- Adresse email de l'utilisateur -->
        <span class="text-black font-semibold text-sm">${utilisateur.email}</span>

        <!-- Bouton utilisateur avec menu déroulant -->
        <div class="relative">
            <button onclick="toggleDropdown()" class="rounded-full bg-white p-2 shadow flex items-center">
                <i class="fa-solid fa-user text-black"></i>
            </button>

            <!-- Menu déroulant -->
            <div id="dropdownMenu"
                 class="hidden fixed top-[48px] right-0 w-[250px] h-[calc(20vh-48px)] bg-white shadow-lg z-50 flex flex-col items-center justify-center">
                <button class="w-3/4 text-center px-4 py-2 text-white bg-[#e74c3c] rounded hover:bg-[#c0392b] transition"
                        onclick="window.location.href='/altmeeting/connexion'">
                    Déconnexion
                </button>
            </div>
        </div>
    </div>
</nav>

</body>

<script>
    // Fonction pour afficher/masquer le menu déroulant
    function toggleDropdown() {
        const dropdownMenu = document.getElementById("dropdownMenu");
        const isHidden = dropdownMenu.classList.contains("hidden");

        if (isHidden) {
            dropdownMenu.classList.remove("hidden");
            document.addEventListener("click", closeDropdownOnClickOutside); // Ajouter un écouteur global
        } else {
            dropdownMenu.classList.add("hidden");
            document.removeEventListener("click", closeDropdownOnClickOutside); // Retirer l'écouteur global
        }
    }

    // Fonction pour fermer le menu déroulant en cliquant à l'extérieur
    function closeDropdownOnClickOutside(event) {
        const dropdownMenu = document.getElementById("dropdownMenu");
        const button = event.target.closest("button");

        // Si l'élément cliqué n'est pas dans le menu ou le bouton, on cache le menu
        if (!dropdownMenu.contains(event.target) && (!button || !button.onclick)) {
            dropdownMenu.classList.add("hidden");
            document.removeEventListener("click", closeDropdownOnClickOutside); // Retirer l'écouteur global
        }
    }
</script>

<style>
    /* Style pour le menu déroulant */
    #dropdownMenu button {
        font-weight: bold;
        border: none;
        cursor: pointer;
        transition: background-color 0.3s;
    }
</style>

</html>
