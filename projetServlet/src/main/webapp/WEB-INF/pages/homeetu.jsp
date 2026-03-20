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
    <title>Page Étudiant</title>
</head>
<body class="bg-gray-100">

<%@ include file="navbar.jsp" %>
<script>
    function filterReunions() {
        const searchQuery = document.getElementById("searchBar").value.toLowerCase();
        const etatFilter = document.getElementById("etatFilter").value.toLowerCase();
        const reunionItems = document.querySelectorAll(".reunion-item");
        let noResultsFound = true;

        reunionItems.forEach(function (item) {
            const sujet = item.querySelector(".sujet").textContent.toLowerCase();
            const etat = item.querySelector(".etat").textContent.toLowerCase();

            const matchesSearch = sujet.includes(searchQuery);
            const matchesEtat = etatFilter ? etat.includes(etatFilter.toLowerCase()) : true;

            if (matchesSearch && matchesEtat) {
                item.style.display = "flex";  // Afficher l'élément si il correspond
                noResultsFound = false;      // Il y a des résultats
            } else {
                item.style.display = "none";  // Masquer l'élément si il ne correspond pas
            }
        });

        // Afficher ou masquer le message "Aucune réunion ne correspond à votre recherche"
        const noResultsMessage = document.getElementById("noResultsMessage");
        if (noResultsFound) {
            noResultsMessage.style.display = "block";
        } else {
            noResultsMessage.style.display = "none";
        }
    }
</script>

<div class="w-full pt-8 px-4">
    <div class="flex justify-center items-center gap-8 px-4">
        <form method="get" action="/altmeeting/tableau-de-bord" class="flex gap-8 w-full">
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
            <p><b>Professeur :</b> ${profreu}</p>
            <p><b>Maitre de Stage :</b> ${mdsreu}</p>
            <p><b>Sujet :</b> ${modalereu.sujet}</p>
            <p><b>Lieu :</b> ${modalereu.lieu}</p>
            <p><b>Commentaire :</b> ${modalereu.commentaire}</p>
            <c:if test="${param.who=='reunions-planifiees' || param.who=='historique-reunions' }">
                <p><b>Date :</b> ${modalereu.creneaux[0].debut}</p>
            </c:if>
            <c:if test="${param.who=='reunions-en-attente' && not empty modalereu.creneaux}">
                <p><b>Les créneaux que vous avez proposé pour cette réunion : </b></p>

                <c:forEach var="creneau" items="${modalereu.creneaux}">
                    <li>${creneau.debut}</li>
                </c:forEach>
            </c:if>
            <!-- Bouton Fermer -->
            <button id="close-dialog-reu" class="mt-4 bg-red-500 text-white py-2 px-4 rounded">Fermer</button>
        </div>
    </div>
</c:if>

<!-- Section liste reunions en attente -->
<c:if test="${!empty reunionsEnAttente}">
    <!-- Barre de recherche et filtres -->
    <div class="mt-8 px-4 flex gap-6 items-center">
        <!-- Barre de recherche -->
        <input type="text" id="searchBar"
               class="p-3 w-full sm:w-72 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 placeholder-gray-400 text-gray-800"
               placeholder="Rechercher..."
               onkeyup="filterReunions()">

        <!-- Filtre par état -->
        <select id="etatFilter"
                class="p-3 border-2 border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-gray-800" onchange="filterReunions()">
            <option value="">Filtrer par état</option>
            <option value="En attente de créneaux">En attente de créneaux</option>
            <option value="En attente de validation">En attente de validation</option>
        </select>
    </div>

    <div class="mt-8 px-4 h-80 overflow-y-auto flex flex-col gap-1">
        <c:forEach var="user" items="${reunionsEnAttente}">
            <div class="p-4 bg-white hover:bg-sky-100 rounded-lg shadow-md border border-gray-200 flex justify-between items-center reunion-item">
                <!-- Détails de la réunion -->
                <div class="flex flex-col space-y-1">
                    <p class="text-lg font-semibold text-gray-800 sujet">${user.sujet}</p>

                    <c:if test="${user.etat == 'ATTENTE_CRENEAUX'}">
                        <p class="text-sm text-gray-500 etat">En attente de créneaux</p>
                    </c:if>

                    <c:if test="${user.etat == 'ATTENTE_VALIDATION'}">
                        <p class="text-sm text-gray-500 etat">En attente de validation</p>
                    </c:if>
                </div>
                <div class="flex items-center gap-8">
                    <!-- Actions -->
                    <div class="flex items-center gap-6">
                        <!-- Bouton de consultation -->
                        <a href="/altmeeting/modale-reunion?id=${user.id}&who=reunions-en-attente" class="open-modal"
                           aria-label="Consulter" title="Consulter">
                            <i class="fa-solid fa-eye scale-125"></i>
                        </a>

                        <c:if test="${user.etat == 'ATTENTE_CRENEAUX'}">
                            <a href="/altmeeting/reunion/creneau?id=${user.id}" class="bg-[#639DF4] text-white p-2 rounded-full shadow hover:bg-[#507fc2] flex items-center gap-1">
                                Ajouter des créneaux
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

<c:if test="${empty reunionsEnAttente && param.who == 'reunions-en-attente' && empty modalereu}">
    <div class="mt-16 px-4">
        <h2 class="text-xl font-semibold">Vous n'avez pas encore de réunions en attente.</h2>
        <div class="mt-8 flex flex-col gap-2 h-[300px] overflow-y-auto">
        </div>
    </div>
</c:if>

<!-- Section liste reunion planifiées -->
<c:if test="${!empty reunionsPlanifiees}">
    <div class="mt-16 px-4 h-64 overflow-y-auto flex flex-col gap-2">
        <c:forEach var="user" items="${reunionsPlanifiees}">
            <div class="p-4 bg-white hover:bg-sky-100 rounded-lg shadow-md border border-gray-200 flex justify-between items-center reunion-item">
                <!-- Détails de la réunion -->
                <div class="flex flex-col space-y-1">
                    <p class="text-lg font-semibold text-gray-800 sujet">${user.sujet}</p>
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
                    </div>
                </div>
            </div>
        </c:forEach>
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
                    <!-- Actions -->
                    <div class="flex items-center gap-6">
                        <!-- Bouton de consultation -->
                        <a href="/altmeeting/modale-reunion?id=${user.id}&who=historique-reunions" class="open-modal"
                           aria-label="Consulter" title="Consulter">
                            <i class="fa-solid fa-eye scale-125"></i>
                        </a>
                    </div>
                </div>
            </div>
        </c:forEach>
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
</script>
</html>

