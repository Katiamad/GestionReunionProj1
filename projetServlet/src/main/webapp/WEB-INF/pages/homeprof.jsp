<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="fr">
<c:if test="${not empty messageSuccess}">
    <div class="alert alert-success">
            ${messageSuccess}
    </div>
</c:if>
<c:if test="${not empty messageErreur}">
    <div class="alert alert-danger">
            ${messageErreur}
    </div>
</c:if>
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
            <c:if test="${utilisateur.role == 'ADMIN'}">
            <div id="dropdownMenu"
                 class="hidden fixed top-[48px] right-0 w-[250px] h-[calc(40vh-48px)] bg-white shadow-lg z-50 flex flex-col items-center justify-center">

                <a href="/altmeeting/home?admin=true"
                   class="w-3/4 text-center px-4 py-2 text-white bg-[#3498db] rounded hover:bg-[#2980b9] transition mb-4">
                    Passer en mode admin
                </a>
                </c:if>
                <c:if test="${utilisateur.role == 'PROFESSEUR'}">
                <div id="dropdownMenu"
                     class="hidden fixed top-[48px] right-0 w-[250px] h-[calc(20vh-48px)] bg-white shadow-lg z-50 flex flex-col items-center justify-center">
                    </c:if>

                    <button class="w-3/4 text-center px-4 py-2 text-white bg-[#e74c3c] rounded hover:bg-[#c0392b] transition"
                            onclick="window.location.href='/altmeeting/connexion'">
                        Déconnexion
                    </button>
                </div>
            </div>
        </div>
    </div>
</nav>

<script>
    // Récupérer le token depuis la session
    const token = "<%= session.getAttribute("token") %>";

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

    function afficherFormulaire() {
        // Récupère le formulaire par son ID
        const formulaire = document.getElementById("formulaire-modification");

        // Vérifie si le formulaire est caché ou visible, puis ajuste
        if (formulaire.style.display === "none" || formulaire.style.display === "") {
            formulaire.style.display = "block"; // Affiche le formulaire
        } else {
            formulaire.style.display = "none"; // Cache le formulaire
        }
    }

    // Fonction pour supprimer une réunion
    function deleteReunion(reunionId) {
        if (confirm("Êtes-vous sûr de vouloir supprimer cette réunion ?")) {
            fetch("http://localhost:8081/api/reunion/" + reunionId, {
                method: "DELETE",
                headers: {"Authorization": token}
            })
                .then((response) => {
                if (response.status === 204) {
                    alert("Réunion supprimée avec succès");
                    window.location.reload();
                } else if (response.status === 404) {
                    alert("Une erreur est survenue lors de la suppression");
                }
            })
                .catch(console.error);
        }
    }

    function filterReunions(sec) {
        const searchQuery = document.getElementById("searchBar"+sec).value.toLowerCase();
        const etatFilter = document.getElementById("etatFilter")?document.getElementById("etatFilter").value.toLowerCase():'';
        const etudiantFilter = document.getElementById("etudiantFilter"+sec).value.toLowerCase();
        const reunionItems = document.querySelectorAll(".reunion-item");
        let noResultsFound = true;

        reunionItems.forEach(function (item) {
            const sujet = item.querySelector(".sujet").textContent.toLowerCase();
            const etat = item.querySelector(".etat").textContent.toLowerCase();
            const etudiant = item.querySelector(".etudiant").textContent.toLowerCase();

            const matchesSearch = sujet.includes(searchQuery)
            const matchesEtat = etatFilter ? etat.includes(etatFilter.toLowerCase()) : true;
            const matchesEtudiant = etudiantFilter ? etudiant.includes(etudiantFilter.toLowerCase()) : true;

            if (matchesSearch && matchesEtat && matchesEtudiant) {
                item.style.display = "flex"; // Afficher l'élément si il correspond
                noResultsFound = false;     // Il y a des résultats
            } else {
                item.style.display = "none"; // Masquer l'élément si il ne correspond pas
            }
        });

        // Afficher ou masquer le message "Aucune réunion ne correspond à votre recherche"
        const noResultsMessage = document.getElementById("noResultsMessage"+ sec);
        if (noResultsFound) {
            noResultsMessage.style.display = "block";
        } else {
            noResultsMessage.style.display = "none";
        }
    }
</script>

<style>
    #dropdownMenu button {
        font-weight: bold;
        border: none;
        cursor: pointer;
        transition: background-color 0.3s;
    }
</style>

<div class="w-full pt-8 px-4">
    <div class="flex justify-center items-center gap-8 px-4">
        <form method="get" action="/altmeeting/tableau-de-bord" class="flex gap-8 w-full">
            <button type="submit" name="who" value="etudiant"
                    class="flex-1 p-4 text-black rounded shadow text-center
                <c:if test='${param.who == "etudiant"}'>bg-[#639DF4]</c:if>
                <c:if test='${param.who != "etudiant"}'>bg-[#D4D9E4] hover:bg-[#B0B5C3]</c:if>">
                Étudiants
            </button>
            <button type="submit" name="who" value="reunions-en-attente"
                    class="flex-1 p-4 text-black rounded shadow text-center
                <c:if test='${param.who == "reunions-en-attente"}'>bg-[#639DF4]</c:if>
                <c:if test='${param.who != "reunions-en-attente"}'>bg-[#D4D9E4] hover:bg-[#B0B5C3]</c:if>">
                Réunions en attente
            </button>
            <button type="submit" name="who" value="reunions-planifiees"
                    class="flex-1 p-2 text-black rounded shadow text-center
                <c:if test='${param.who == "reunions-planifiees"}'>bg-[#639DF4]</c:if>
                <c:if test='${param.who != "reunions-planifiees"}'>bg-[#D4D9E4] hover:bg-[#B0B5C3]</c:if>">
                Réunions Planifiées
            </button>
            <button type="submit" name="who" value="historique-reunions"
                    class="flex-1 p-4 text-black rounded shadow text-center
                <c:if test='${param.who == "historique-reunions"}'>bg-[#639DF4]</c:if>
                <c:if test='${param.who != "historique-reunions"}'>bg-[#D4D9E4] hover:bg-[#B0B5C3]</c:if>">
                Historique des reunions
            </button>
        </form>
    </div>
</div>

<!--modale consultation -->

<c:if test="${not empty modalereu}">
    <!-- Superposition pour désactiver les interactions avec le fond -->
    <div id="overlay" class="fixed inset-0 bg-black bg-opacity-50 z-40"></div>

    <!-- Contenu de la modale -->
    <div id="dialog-box-reu" class="fixed inset-0 flex items-center justify-center z-50">
        <div class="bg-white p-6 rounded shadow-lg w-96">
            <h2 class="text-xl font-semibold">Détails de la réunion</h2>
            <p><b>Etudiant :</b> ${etureu}</p>
            <p><b>Maitre de Stage :</b> ${mdsreu}</p>
            <p><b>Sujet :</b> ${modalereu.sujet}</p>
            <p><b>Lieu :</b> ${modalereu.lieu}</p>
            <p><b>Commentaire :</b> ${modalereu.commentaire}</p>
            <c:if test="${param.who=='reunions-planifiees' || param.who=='historique-reunions' }">
                <p><b>Date :</b> ${modalereu.creneaux[0].debut}</p>
            </c:if>
            <c:if test="${not empty choixcreneauxprof}">
                <p><b>Les créneaux que vous avez choisi pour cette réunion : </b></p>

                <c:forEach var="choixcreneau" items="${choixcreneauxprof}">
                    <li>${choixcreneau.debut}</li>
                </c:forEach>
            </c:if>
            <c:if test="${empty choixcreneauxprof && param.who=='reunions-en-attente'}">
                <p><b>Vous n'avez pas encore choisi de créneaux pour cette réunion </b></p>

            </c:if>
            <!-- Bouton Fermer -->
            <button id="close-dialog-reu" class="mt-4 bg-red-500 text-white py-2 px-4 rounded">Fermer</button>
        </div>
    </div>
</c:if>


<!-- Affichage de la modale des creneaux-->
<c:if test="${not empty creneaux}">
    <div id="dialog-box" class="fixed inset-0 flex items-center justify-center bg-black bg-opacity-50">
        <div class="bg-white p-6 rounded shadow-lg w-96" id="dialog-box2">
            <h2 class="text-xl font-semibold">Créneaux Proposés pour la reunion</h2>
            <p><b>Sujet:</b> ${reunion.sujet}</p>
            <form action="/altmeeting/choix-creneau" method="POST">
                <c:set var="idCounter" value="0"/>
                <c:forEach var="creneau" items="${creneaux}">

                    <li>
                        <input type="checkbox" id="${idCounter}" name="options" value="${idCounter}">
                        <label for="${idCounter}" class="text-gray-700">${creneau}</label>
                    </li>
                    <c:set var="idCounter" value="${idCounter + 1}"/>
                </c:forEach>
                <li>
                    <input type="checkbox" id="3" name="options" value="3">
                    <label for="3" class="text-gray-700">Indisponible</label>
                </li>
                <button class="mt-4 bg-green-500 text-white py-2 px-4 rounded" type="submit">
                    Enregistrer
                </button>

            </form>
            <button id="close-dialog" class="mt-4 bg-red-500 text-white py-2 px-4 rounded">Fermer</button>
        </div>
    </div>
</c:if>

<!-- Section liste d'étudiants -->
<c:if test="${!empty etus}">
    <div class="mt-16 px-4 h-64 overflow-y-auto flex flex-col gap-2">
        <c:forEach var="user" items="${etus}">
            <div class="p-4 bg-white hover:bg-sky-100 rounded-lg shadow-md border border-gray-200 flex justify-between items-center reunion-item">
                <div class="flex flex-col space-y-1">
                    <p class="text-lg font-semibold text-gray-800 sujet">${user.nom}</p>
                    <p class="text-sm text-gray-900 etudiant">Email : ${user.email}</p>
                    <p class="text-sm text-gray-500 etat">Maitre de stage : ${user.maitreDeStage.nom}</p>
                </div>
                <div class="flex items-center gap-8">
                    <div class="flex items-center gap-6">

                        <a href="/altmeeting/reunion?id=${user.id}"
                           class="bg-[#639DF4] text-white p-2 rounded-full shadow hover:bg-[#507fc2] flex items-center gap-1">
                            Créer une réunion
                        </a>
                    </div>
                </div>
            </div>

        </c:forEach>
    </div>
</c:if>

<c:if test="${empty etus && param.who == 'etudiant'}">
    <div class="mt-16 px-4">
        <h2 class="text-xl font-semibold">Vous n'avez pas encore d'étudiants.</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
        </div>
    </div>
</c:if>

<!-- Section liste reunions en attente -->
<c:if test="${!empty reunionsEnAttente}">
    <div class="mt-8 px-4 flex gap-6 items-center">
        <!-- Barre de recherche -->
        <input type="text" id="searchBar"
               class="p-3 w-full sm:w-72 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 placeholder-gray-400 text-gray-800"
               placeholder="Rechercher dans le sujet..."
               onkeyup="filterReunions('')">

        <!-- Filtre par état -->
        <select id="etatFilter"
                class="p-3 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-gray-800"
                onchange="filterReunions('')">
            <option value="">Filtrer par état</option>
            <option value="En attente de créneaux">En attente de créneaux</option>
            <option value="En attente de validation">En attente de validation</option>
        </select>

        <!-- Filtre par étudiant -->
        <select id="etudiantFilter"
                class="p-3 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-gray-800"
                onchange="filterReunions('')">
            <option value="">Filtrer par étudiant</option>
            <c:forEach var="etudiant" items="${etudiants}">
                <option value="${etudiant.nom}">${etudiant.nom}</option>
            </c:forEach>
        </select>
    </div>
    <div class="mt-8 px-4 h-80 overflow-y-auto flex flex-col gap-1">
        <c:forEach var="reunion" items="${reunionsEnAttente}">
            <div class="p-4 bg-white hover:bg-sky-100 rounded-lg shadow-md border border-gray-200 flex justify-between items-center reunion-item">
                <!-- Détails de la réunion -->
                <div class="flex flex-col space-y-1">
                    <p class="text-lg font-semibold text-gray-800 sujet">${reunion.sujet}</p>
                    <p class="text-sm text-gray-900 etudiant">Étudiant : ${reunion.etudiant.nom}</p>

                    <c:if test="${reunion.etat == 'ATTENTE_CRENEAUX'}">
                        <p class="text-sm text-gray-500 etat">En attente de créneaux</p>
                    </c:if>

                    <c:if test="${reunion.etat == 'ATTENTE_VALIDATION'}">
                        <p class="text-sm text-gray-500 etat">En attente de validation</p>
                    </c:if>

                    <c:if test="${not empty reunion.choixProf}">
                        <p class="text-sm text-gray-500 etat">Vous avez déjà fait votre choix mais vous pouvez le modifier</p>
                    </c:if>

                </div>
                <div class="flex items-center gap-8">
                    <div class="flex items-center gap-6">
                        <!-- Bouton de consultation -->
                        <a href="/altmeeting/modale-reunion?id=${reunion.id}&who=reunions-en-attente" class="open-modal"
                           aria-label="Consulter" title="Consulter">
                            <i class="fa-solid fa-eye scale-125"></i>
                        </a>

                        <!-- Bouton de modification -->
                        <a href="/altmeeting/modifier-reunion?id=${reunion.id}"
                           class="text-yellow-500 hover:text-yellow-700"
                           aria-label="Modifier" title="Modifier">
                            <i class="fa-solid fa-pencil scale-110"></i>
                        </a>

                        <!-- Bouton de suppression -->
                        <button aria-label="Supprimer" title="Supprimer" onsubmit="return confirm('Êtes-vous sûr de voulvouloir supprimer cette réunion ?')" onclick="deleteReunion('${reunion.id}')">
                            <i class="fa-solid fa-trash scale-125 text-red-600"></i>
                        </button>

                        <c:if test="${reunion.etat == 'ATTENTE_VALIDATION'}">
                            <a href="/altmeeting/choix-creneau?id=${reunion.id}"
                               class="bg-[#639DF4] text-white p-2 rounded-full shadow hover:bg-[#507fc2] flex items-center gap-1"
                               aria-label="Choisir créneaux" title="Choisir créneaux">
                                Choisir créneaux
                            </a>
                        </c:if>
                    </div>

                </div>
            </div>
        </c:forEach>
    </div>

    <div id="noResultsMessage" class="mt-8 text-center text-gray-500 hidden">
        Aucune réunion ne correspond à votre recherche
    </div>
</c:if>

<c:if test="${empty reunionsEnAttente && param.who == 'reunions-en-attente'&& empty modalereu}">
    <div class="mt-16 px-4">
        <h2 class="text-xl font-semibold">Vous n'avez pas encore de réunions en attente.</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
        </div>
    </div>
</c:if>

<!-- Section liste reunion planifiées -->
<c:if test="${!empty reunionsPlanifiees}">
    <!-- Barre de recherche et filtres pour les réunions planifiées -->
    <div class="mt-8 px-4 flex gap-6 items-center">
        <!-- Barre de recherche -->
        <input type="text" id="searchBar1"
               class="p-3 w-full sm:w-72 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 placeholder-gray-400 text-gray-800"
               placeholder="Rechercher dans le sujet..."
               onkeyup="filterReunions('1')">

        <!-- Filtre par étudiant -->
        <select id="etudiantFilter1"
                class="p-3 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-gray-800"
                onchange="filterReunions('1')">
            <option value="">Filtrer par étudiant</option>
            <c:forEach var="etudiant" items="${etudiants}">
                <option value="${etudiant.nom}">${etudiant.nom}</option>
            </c:forEach>
        </select>
    </div>
    <div class="mt-16 px-4 h-64 overflow-y-auto flex flex-col gap-2">
        <c:forEach var="user" items="${reunionsPlanifiees}">
            <div class="p-4 bg-white hover:bg-sky-100 rounded-lg shadow-md border border-gray-200 flex justify-between items-center reunion-item">
                <!-- Détails de la réunion -->
                <div class="flex flex-col space-y-1">
                    <p class="text-lg font-semibold text-gray-800 sujet">${user.sujet}</p>
                    <p class="text-sm text-gray-900 etudiant">Étudiant : ${user.etudiant.nom}</p>
                    <p class="text-sm text-gray-500 etat">Date : ${user.creneaux[0].debut}</p>
                </div>
                <div class="flex items-center gap-8">
                    <!-- Actions -->
                    <div class="flex items-center gap-6">
                        <!-- Bouton de consultation -->
                        <a href="/altmeeting/modale-reunion?id=${user.id}&who=reunions-planifiees" class="open-modal"
                           aria-label="Consulter" title="Consulter">
                            <i class="fa-solid fa-eye scale-125"></i>
                        </a>

                        <!-- Bouton de modification -->
                        <a href="/altmeeting/modifier-reunion?id=${user.id}"
                           class="text-yellow-500 hover:text-yellow-700"
                           aria-label="Modifier" title="Modifier">
                            <i class="fa-solid fa-pencil scale-110"></i>
                        </a>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>
    <div id="noResultsMessage1" class="mt-8 text-center text-gray-500 hidden">
        Aucune réunion ne correspond à votre recherche
    </div>
</c:if>

<c:if test="${empty reunionsPlanifiees && param.who == 'reunions-planifiees' && empty modalereu}">
    <div class="mt-16 px-4">
        <h2 class="text-xl font-semibold">Vous n’avez pas encore de réunions planifiées.</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
        </div>
    </div>
</c:if>

<!-- Section liste reunion historique -->
<c:if test="${!empty reunionsHistorique}">
    <!-- Barre de recherche et filtres pour les réunions planifiées -->
    <div class="mt-8 px-4 flex gap-6 items-center">
        <!-- Barre de recherche -->
        <input type="text" id="searchBar2"
               class="p-3 w-full sm:w-72 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 placeholder-gray-400 text-gray-800"
               placeholder="Rechercher dans le sujet..."
               onkeyup="filterReunions('2')">

        <!-- Filtre par étudiant -->
        <select id="etudiantFilter2"
                class="p-3 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-gray-800"
                onchange="filterReunions('2')">
            <option value="">Filtrer par étudiant</option>
            <c:forEach var="etudiant" items="${etudiants}">
                <option value="${etudiant.nom}">${etudiant.nom}</option>
            </c:forEach>
        </select>
    </div>
    <div class="mt-16 px-4 h-64 overflow-y-auto flex flex-col gap-2">
        <c:forEach var="user" items="${reunionsHistorique}">
            <div class="p-4 bg-white hover:bg-sky-100 rounded-lg shadow-md border border-gray-200 flex justify-between items-center reunion-item">
                <!-- Détails de la réunion -->
                <div class="flex flex-col space-y-1">
                    <p class="text-lg font-semibold text-gray-800 sujet">${user.sujet}</p>
                    <p class="text-sm text-gray-900 etudiant">Étudiant : ${user.etudiant.nom}</p>
                    <p class="text-sm text-gray-500 etat">Date : ${user.creneaux[0].debut}</p>
                </div>
                <div class="flex items-center gap-8">

                    <a href="/altmeeting/modale-reunion?id=${user.id}&who=historique-reunions" class="open-modal"
                       aria-label="Consulter" title="Consulter">
                        <i class="fa-solid fa-eye scale-125"></i>
                    </a>
                </div>
            </div>
        </c:forEach>
    </div>
    <div id="noResultsMessage2" class="mt-8 text-center text-gray-500 hidden">
        Aucune réunion ne correspond à votre recherche
    </div>
</c:if>

<c:if test="${empty reunionsHistorique && param.who == 'historique-reunions' && empty modalereu}">
    <div class="mt-16 px-4">
        <h2 class="text-xl font-semibold">Votre historique de réunions est vide.</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
        </div>
    </div>
</c:if>

</body>
<script>
    window.onload = function () {
        const showModal = "${not empty creneaux}"; // Vérifie si modal est défini
        if (showModal === "true") {
            document.getElementById('dialog-box').style.display = 'flex'; // Afficher la boîte de dialogue
        }
    };

    // Fermer la boîte de dialogue
    document.getElementById('close-dialog')?.addEventListener('click', function () {
        document.getElementById('dialog-box').style.display = 'none';
        window.location.href = `/altmeeting/tableau-de-bord?who=reunions-en-attente`;

        // Cacher la boîte de dialogue
    });

    window.onload = function () {
        const showModal = "${not empty modalereu}"; // Vérifie si modal est défini
        if (showModal === "true") {
            document.getElementById('dialog-box-reu').style.display = 'flex'; // Afficher la boîte de dialogue
        }
    };

    // Fermer la boîte de dialogue
    document.getElementById('close-dialog-reu')?.addEventListener('click', function () {
        document.getElementById('dialog-box-reu').style.display = 'none';

        // Cacher la boîte de dialogue

        window.location.href = `/altmeeting/tableau-de-bord?who=${param.who}`;

    });

    document.addEventListener('DOMContentLoaded', function () {
        // Sélectionner les cases des créneaux et "Indisponible"
        const creneauxCheckboxes = document.querySelectorAll('input[type="checkbox"][name="options"]');
        const indisponibleCheckbox = document.querySelector('input[type="checkbox"][name="options"][value="3"]');

        creneauxCheckboxes.forEach(checkbox => {
            checkbox.addEventListener('change', function () {
                // Si un des créneaux est sélectionné, désactiver "Indisponible"
                if (this !== indisponibleCheckbox && this.checked) {
                    indisponibleCheckbox.checked = false;
                    indisponibleCheckbox.disabled = true;
                }
                // Si aucun créneau n'est sélectionné, réactiver "Indisponible"
                if (!Array.from(creneauxCheckboxes).some(cb => cb.checked && cb !== indisponibleCheckbox)) {
                    indisponibleCheckbox.disabled = false;
                }
            });
        });

        indisponibleCheckbox.addEventListener('change', function () {
            if (this.checked) {
                creneauxCheckboxes.forEach(cb => {
                    if (cb !== this) {
                        cb.checked = false; // Décocher tous les créneaux
                        cb.disabled = true; // Désactiver tous les créneaux
                    }
                });
            } else {
                creneauxCheckboxes.forEach(cb => {
                    if (cb !== this) {
                        cb.disabled = false; // Réactiver tous les créneaux
                    }
                });
            }
        });
    });
</script>
</html>

