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
    <title>Page responsable d'année</title>
    <style>
        /* Rend la liste d'utilisateurs scrollable */
        .user-list {
            max-height: 60vh;
            overflow-y: auto;
        }

        /* Positionne le bouton Ajouter en bas */
        .fixed-bottom {
            position: fixed;
            bottom: 0;
            right: 20px;
            left: 20px;
        }
    </style>
</head>
<body class="bg-gray-100">

<script>
    const token = "<%= session.getAttribute("token") %>";

    document.addEventListener("DOMContentLoaded", function () {
        const dialogBox = document.getElementById("dialog-box");
        const overlay = document.getElementById("overlay");
        const closeDialog = document.getElementById("close-dialog");

        // Ferme la modale et la superposition
        closeDialog.addEventListener("click", () => {
            dialogBox.classList.add("hidden");
            overlay.classList.add("hidden");
        });
    });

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

    function deleteEtudiant(userId) {
        console.log("token :"+ token)
        // Vérifiez que le token est défini
        if (!token || token === "null") {
            console.error("Le token est introuvable ou invalide !");
            return;
        }
        if (confirm("Êtes-vous sûr de vouloir supprimer cet étudiant ?")) {
            fetch("http://localhost:8081/api/etudiant/"+ userId, {
                method: "DELETE",
                headers: {"Authorization": token}
            })
                .then((response) => {
                    if (response.ok) {
                        // Rechargez la page après suppression
                        window.location.reload();
                    } else {
                        console.error("Erreur lors de la suppression :", response.status, response.statusText);
                    }
                })
                .catch((error) => {
                    console.error("Erreur réseau :", error);
                });

        }
    }

        // Fonction pour supprimer un professeur avec vérification des étudiants associés
        function deleteProf(userId) {
            if (confirm("Êtes-vous sûr de vouloir supprimer ce professeur ?")) {
            fetch("http://localhost:8081/api/professeur/" + userId, {
                method: "DELETE",
                headers: {"Authorization": token}
            })
                .then((response) => {
                    if (response.status === 200) {
                        window.location.reload();
                    } else if (response.status === 403) {
                        // Afficher un message d'alerte si le professeur a encore des étudiants associés
                        document.getElementById('alert-message').innerText =
                            "Ce professeur a encore des étudiants associés, vous ne pouvez pas le supprimer.";
                        document.getElementById('alert-modal').classList.remove('hidden');
                    }
                })
                .catch(console.error);
        }}

    function deleteMds(userId) {
        if (confirm("Êtes-vous sûr de vouloir supprimer ce maitre de stage ?")) {
        fetch("http://localhost:8081/api/maitre-de-stage/" + userId, {
            method: "DELETE",
            headers: {"Authorization": token}
        })
            .then((response) => {
                if (response.status === 200) {
                    window.location.reload();
                } else if (response.status === 403) {
                    // Afficher un message d'alerte si le professeur a encore des étudiants associés
                    document.getElementById('alert-message').innerText =
                        "Ce maitre de stage a encore des étudiants associés, vous ne pouvez pas le supprimer.";
                    document.getElementById('alert-modal').classList.remove('hidden');
                }
            })
            .catch(console.error);
    }}

</script>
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
            <div id="dropdownMenu" class="hidden fixed top-[48px] right-0 w-[250px] h-[calc(40vh-48px)] bg-white shadow-lg z-50 flex flex-col items-center justify-center">
                <a href="/altmeeting/home?admin=false"
                   class="w-3/4 text-center px-4 py-2 text-white bg-[#3498db] rounded hover:bg-[#2980b9] transition mb-4">
                    Passer en mode utilisateur
                </a>
                <button class="w-3/4 text-center px-4 py-2 text-white bg-[#e74c3c] rounded hover:bg-[#c0392b] transition"
                        onclick="window.location.href='/altmeeting/connexion'">
                    Déconnexion
                </button>
            </div>
        </div>
    </div>
</nav>

<style>
    /* Style pour le menu déroulant */
    #dropdownMenu button {
        font-weight: bold;
        border: none;
        cursor: pointer;
        transition: background-color 0.3s;
    }
</style>

<c:if test="${not empty modal}">
    <!-- Superposition pour désactiver les interactions avec le fond -->
    <div id="overlay" class="fixed inset-0 bg-black bg-opacity-50 z-40"></div>

    <!-- Contenu de la modale -->
    <div id="dialog-box" class="fixed inset-0 flex items-center justify-center z-50">
        <div class="bg-white p-6 rounded shadow-lg w-96">
            <h2 class="text-xl font-semibold">Détails de l'utilisateur</h2>
            <p><b>Nom :</b> ${modal.nom}</p>
            <p><b>Email :</b> ${modal.email}</p>
            <c:if test="${not empty etum}">
                <p><b>Professeur :</b> ${etum.professeur.nom}</p>
                <p><b>Maitre De Stage :</b> ${etum.maitreDeStage.nom}</p>
            </c:if>
            <c:if test="${not empty mdsm}">
                <p><b>Entreprise :</b> ${mdsm.entreprise}</p>
                <p><b>Étudiants :</b></p>
                <c:forEach var="usert" items="${etusmdsm}">
                    <li>${usert.nom} - ${usert.email}</li>
                </c:forEach>
            </c:if>
            <c:if test="${not empty profm}">
                <p><b>Étudiants :</b></p>
                <c:forEach var="userr" items="${etusprofm}">
                    <li>${userr.nom} - ${userr.email}</li>
                </c:forEach>
            </c:if>

            <!-- Bouton Fermer -->
            <button id="close-dialog" class="mt-4 bg-red-500 text-white py-2 px-4 rounded">Fermer</button>
        </div>
    </div>
</c:if>

<div class="w-full pt-8 px-4">
    <div class="flex justify-center items-center gap-8 px-4">
        <form method="get" action="/altmeeting/affichage" class="flex gap-8 w-full">
            <button type="submit" name="who" value="etudiant"
                    class="flex-1 p-4 text-black rounded shadow text-center
                        <c:if test='${param.who == "etudiants"}'>bg-[#639DF4]</c:if>
                        <c:if test='${param.who != "etudiants"}'>bg-[#D4D9E4] hover:bg-[#B0B5C3]</c:if>">
                Étudiants
            </button>
            <button type="submit" name="who" value="professeur"
                    class="flex-1 p-2 text-black rounded shadow text-center
                        <c:if test='${param.who == "professeurs"}'>bg-[#639DF4]</c:if>
                        <c:if test='${param.who != "professeurs"}'>bg-[#D4D9E4] hover:bg-[#B0B5C3]</c:if>">
                Professeurs
            </button>
            <button type="submit" name="who" value="maitredestage"
                    class="flex-1 p-4 text-black rounded shadow text-center
                        <c:if test='${param.who == "mds"}'>bg-[#639DF4]</c:if>
                        <c:if test='${param.who != "mds"}'>bg-[#D4D9E4] hover:bg-[#B0B5C3]</c:if>">
                Maitres de Stage
            </button>
        </form>
    </div>
</div>
<!-- Section Étudiants -->
<c:if test="${!empty etus}">
    <div class="mt-16 px-4">
        <h2 class="text-2xl font-semibold">Liste des Étudiants</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
            <c:forEach var="user" items="${etus}">
                <div class="p-4 flex justify-between items-center bg-white hover:bg-sky-200 rounded shadow">
                    <div class="flex items-center">
                        <i class="mr-8 scale-125 fa-solid fa-user"></i>
                        <p>${user.nom} - ${user.email}</p>
                    </div>
                    <div class="flex items-center gap-8">
                        <a href="/altmeeting/admin/etudiant/modale?id=${user.id}" data-user-id="${user.id}"
                           data-user-nom="${user.nom}" data-user-email="${user.email}" class="open-modal"
                           aria-label="Consulter" title="Consulter">
                            <i class="fa-solid fa-eye scale-125"></i>
                        </a>
                        <a href="/altmeeting/admin/etudiant/vue?id=${user.id}&role=${user.role}"
                           data-user=${user} aria-label="modifier" title="modifier">
                            <i class="fa-solid fa-pencil-alt scale-125"></i>
                        </a>
                        <button aria-label="Supprimer" title="Supprimer" onclick="deleteEtudiant('${user.id}')">
                            <i class="fa-solid fa-trash scale-125 text-red-600"></i>
                        </button>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
    <div class="flex  p-2 w-full flex-row-reverse ">
        <a href="/altmeeting/creation?who=etudiant" name="who" value="mds"
           class="px-3 w-40 py-2 text-black rounded shadow text-center bg-[#639DF4]">
            Ajouter
        </a>
    </div>
</c:if>

<c:if test="${empty etus && param.who == 'etudiant'}">
    <div class="mt-16 px-4">
        <h2 class="text-xl font-semibold">La liste des étudiants est vide n'hésitez pas à en ajouter !</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
        </div>
        <div class="flex  p-2 w-full flex-row-reverse ">
            <a href="/altmeeting/creation?who=etudiant" name="who" value="mds"
               class="px-3 w-40 py-2 text-black rounded shadow text-center bg-[#639DF4]">
                Ajouter
            </a>
        </div>
    </div>
</c:if>

<!-- Section Professeurs -->
<c:if test="${!empty profs}">
    <div class="mt-16 px-4">
        <h2 class="text-2xl font-semibold">Liste des Professeurs</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
            <c:forEach var="user" items="${profs}">
                <div class="p-4 flex justify-between items-center bg-white hover:bg-sky-200 rounded shadow">
                    <div class="flex items-center">
                        <i class="mr-8 scale-125 fa-solid fa-user"></i>
                        <p>${user.nom} - ${user.email}</p>
                    </div>
                    <div class="flex items-center gap-8">
                        <a href="/altmeeting/admin/professeur/modale?id=${user.id}" data-user-id="${user.id}"
                           data-user-nom="${user.nom}" data-user-email="${user.email}" user-etu="${user.etudiants}"
                           class="open-modal" aria-label="Consulter" title="Consulter">
                            <i class="fa-solid fa-eye scale-125"></i>
                        </a>
                        <a href="/altmeeting/admin/professeur/vue?id=${user.id}&role=${user.role}" data-user-id="${user.id}"
                           data-user-name="${user.nom}" aria-label="modifier" title="modifier">
                            <i class="fa-solid fa-pencil-alt scale-125"></i>
                        </a>
                        <button aria-label="Supprimer" title="Supprimer" onclick="deleteProf('${user.id}')">
                            <i class="fa-solid fa-trash scale-125 text-red-600"></i>
                        </button>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
    <div class="flex  p-2 w-full flex-row-reverse ">
        <a href="/altmeeting/creation?who=professeur" name="who" value="mds"
           class="px-3 w-40 py-2 text-black rounded shadow text-center bg-[#639DF4]">
            Ajouter
        </a>
    </div>
</c:if>

<c:if test="${empty profs && param.who == 'professeur'}">
    <div class="mt-16 px-4">
        <h2 class="text-xl font-semibold">La liste des professeurs est vide n'hésitez pas à en ajouter !</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
        </div>
        <div class="flex  p-2 w-full flex-row-reverse ">
            <a href="/altmeeting/creation?who=professeur" name="who" value="mds"
               class="px-3 w-40 py-2 text-black rounded shadow text-center bg-[#639DF4]">
                Ajouter
            </a>
        </div>
    </div>
</c:if>

<!-- Section Maitres de Stage -->
<c:if test="${!empty mds }">
    <div class="mt-16 px-4">
        <h2 class="text-2xl font-semibold">Liste des Maitres de Stage</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
            <c:forEach var="user" items="${mds}">
                <div class="p-4 flex justify-between items-center bg-white hover:bg-sky-200 rounded shadow">
                    <div class="flex items-center">
                        <i class="mr-8 scale-125 fa-solid fa-user"></i>
                        <p>${user.nom} - ${user.email}</p>
                    </div>
                    <div class="flex items-center gap-8">
                        <a href="/altmeeting/admin/maitredestage/modale?id=${user.id}" class="open-modal" aria-label="Consulter/modifier" title="Consulter / modifier">
                            <i class="fa-solid fa-eye scale-125"></i>
                        </a>
                        <a href="/altmeeting/admin/maitredestage/vue?id=${user.id}"
                           data-user=${user} aria-label="modifier" title="modifier">
                            <i class="fa-solid fa-pencil-alt scale-125"></i>
                        </a>
                        <button aria-label="Supprimer" title="Supprimer" onclick="deleteMds('${user.id}')">
                            <i class="fa-solid fa-trash scale-125 text-red-600"></i>
                        </button>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
    <div class="flex  p-2 w-full flex-row-reverse ">
        <a href="/altmeeting/creation?who=maitredestage" name="who" value="mds"
           class="px-3 w-40 py-2 text-black rounded shadow text-center bg-[#639DF4]">
            Ajouter
        </a>
    </div>
</c:if>

<c:if test="${empty mds && param.who == 'maitredestage'}">
<div class="mt-16 px-4">
    <h2 class="text-xl font-semibold">La liste des maitres de stage est vide n'hésitez pas à en ajouter !</h2>
    <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
    </div>
    <div class="flex  p-2 w-full flex-row-reverse ">
        <a href="/altmeeting/creation?who=maitredestage" name="who" value="mds"
           class="px-3 w-40 py-2 text-black rounded shadow text-center bg-[#639DF4]">
            Ajouter
        </a>
    </div>
</div>
</c:if>

<!-- Modale d'alerte -->
<div id="alert-modal" class="hidden fixed inset-0 flex items-center justify-center bg-black bg-opacity-50">
    <div class="bg-white p-6 rounded shadow-lg w-96">
        <p id="alert-message" class="text-red-600"></p>
        <button onclick="document.getElementById('alert-modal').classList.add('hidden')" class="mt-4 bg-red-500 text-white py-2 px-4 rounded">Fermer</button>
    </div>
</div>

<script>
    // Vérifier si la boîte de dialogue doit être affichée à l'ouverture
    window.onload = function() {
        const showModal = "${not empty modal}"; // Vérifie si modal est défini
        if (showModal === "true") {
            document.getElementById('dialog-box').style.display = 'flex'; // Afficher la boîte de dialogue
        }
    };

    // Fermer la boîte de dialogue
    document.getElementById('close-dialog')?.addEventListener('click', function() {
        document.getElementById('dialog-box').style.display = 'none'; // Cacher la boîte de dialogue
    });
</script>
</body>
</html>
