<!DOCTYPE html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>

<body class="bg-gray-100">

<%@ include file="navbar.jsp" %>
<div class="container mx-auto mt-10 p-6 bg-white shadow-md rounded">
    <h2 class="text-xl font-semibold mb-4">Proposer des créneaux horaires pour la réunion</h2>

    <form action="/altmeeting/creneau" method="POST">
        <div class="mb-4">
            <label for="prof" class="block text-gray-700 font-semibold">Professeur :</label>
            <p class="text-gray-800" id="prof">${prof}</p>

        </div>

        <div class="mb-4">
            <label for="mds" class="block text-gray-700 font-semibold">Maître de stage :</label>
            <p class="text-gray-800" id="mds">${mds}</p>

        </div>

        <!-- Proposition des créneaux horaires -->
        <div class="mb-4">
            <label for="creneau1" class="block text-gray-700 font-semibold">Créneau 1 :</label>
            <input type="datetime-local" id="creneau1" name="creneau1" required
                   class="w-full p-2 border border-gray-300 rounded mb-2">
        </div>

        <div class="mb-4">
            <label for="creneau2" class="block text-gray-700 font-semibold">Créneau 2 :</label>
            <input type="datetime-local" id="creneau2" name="creneau2" required
                   class="w-full p-2 border border-gray-300 rounded mb-2">
        </div>

        <div class="mb-4">
            <label for="creneau3" class="block text-gray-700 font-semibold">Créneau 3 :</label>
            <input type="datetime-local" id="creneau3" name="creneau3" required
                   class="w-full p-2 border border-gray-300 rounded mb-2">
        </div>

        <!-- Boutons Valider et Annuler -->
        <div class="flex justify-end gap-4">
            <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Valider</button>
            <button type="button" class="px-4 py-2 bg-gray-300 text-gray-700 rounded hover:bg-gray-400"
                    onclick="window.location.href='/altmeeting/tableau-de-bord?who=reunions-en-attente'">Annuler
            </button>
        </div>
    </form>
</div>
<script>
    function toggleDropdown() {
        const dropdownMenu = document.getElementById('dropdownMenu');
        dropdownMenu.classList.toggle('hidden');
    }

    const form = document.querySelector('form');
    form.addEventListener('submit', function (event) {
        const creneau1 = document.getElementById('creneau1').value;
        const creneau2 = document.getElementById('creneau2').value;
        const creneau3 = document.getElementById('creneau3').value;
        const now = new Date().toISOString().slice(0, 16); // Format YYYY-MM-DDTHH:MM

        // Vérification que les créneaux ne sont pas dans le passé
        if (creneau1 < now || creneau2 < now || creneau3 < now) {
            alert('Les créneaux horaires ne peuvent pas être avant aujourd\'hui.');
            event.preventDefault(); // Empêche l'envoi du formulaire
            return;
        }

        // Vérification que les créneaux sont différents
        if (creneau1 === creneau2 || creneau1 === creneau3 || creneau2 === creneau3) {
            alert('Les créneaux horaires doivent être différents.');
            event.preventDefault(); // Empêche l'envoi du formulaire si les créneaux sont identiques
            return;
        }
    });

</script>
</body>


</html>