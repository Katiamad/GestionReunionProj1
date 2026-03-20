package fr.orleans.m1miage.projectws.monprojetspringboot.modele;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.EtudiantDTO;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.ProfesseurDTO;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.ProfesseurNonTrouveException;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.*;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.*;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class FacadeGestionReunions {

    private final Map<String, ReunionDTO> reunions;

    @Autowired
    private FacadeGestionUtilisateurs facadeGestionUtilisateurs;

    public FacadeGestionReunions() {
        this.reunions = new HashMap<>();
    }

    @PostConstruct
    public void initReunions() {

        // Réunions pour George
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");
        EtudiantDTO kenzo = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("kenzo@gmail.com");

        // Réunion validée
        ReunionDTO reu1George = new ReunionDTO(
                "Réunion pour discuter de l'avancement du projet de stage de l'étudiant, des difficultés rencontrées et des objectifs restants.",
                "Évaluation du projet de stage - Mi-parcours",
                george,
                bob,
                "Salle 09 - Batiment IIIA"
        );
        reu1George.setEtat(EtatReunion.VALIDEE);
        reu1George.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2025, 6, 15, 10, 0))));
        reunions.put("reu1George", reu1George);

        // Réunion en attente de créneaux
        ReunionDTO reu2George = new ReunionDTO(
                "Discussion des éléments clés à inclure dans la présentation finale et des recommandations pour la soutenance.",
                "Préparation de la soutenance finale de stage",
                george,
                kenzo,
                "Salle 07 - Batiment IIIA"
        );
        reunions.put("reu2George", reu2George);

        // Réunion en attente de validation
        ReunionDTO reu3George = new ReunionDTO(
                "Identification et résolution des problèmes techniques ou logistiques rencontrés par l'élève.",
                "Difficultés rencontrées pendant le stage",
                george,
                bob,
                "Salle 09 - Batiment IIIA"
        );
        reu3George.setCreneaux(Arrays.asList(
                new CreneauDTO(LocalDateTime.of(2025, 1, 25, 10, 0)),
                new CreneauDTO(LocalDateTime.of(2025, 1, 15, 9, 0)),
                new CreneauDTO(LocalDateTime.of(2025, 1, 17, 8, 0))
        ));
        reu3George.setEtat(EtatReunion.ATTENTE_VALIDATION);
        reunions.put("reu3George", reu3George);

        // Réunion passée
        ReunionDTO reu4George = new ReunionDTO(
                "Revue des compétences techniques et professionnelles développées par l'élève.",
                "Compétences acquises durant le stage",
                george,
                kenzo,
                "Salle 09 - Batiment IIIA"
        );
        reu4George.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 10, 15, 10, 0))));
        reu4George.setEtat(EtatReunion.PASSEE);
        reunions.put("reu4George", reu4George);

        // Réunions pour Yohan
        ResponsableAnneeDTO yohan = (ResponsableAnneeDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("yohan@gmail.com");
        EtudiantDTO peter = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("peter@gmail.com");
        EtudiantDTO manon = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("manon@gmail.com");

        // Réunion validée
        ReunionDTO reu1Yohan = new ReunionDTO(
                "Évaluation de l'avancement du projet de recherche, identification des besoins et points bloquants.",
                "Évaluation du projet de recherche",
                yohan,
                peter,
                "Salle 12 - Batiment IIB"
        );
        reu1Yohan.setEtat(EtatReunion.VALIDEE);
        reu1Yohan.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2025, 6, 15, 10, 0))));
        reunions.put("reu1Yohan", reu1Yohan);

        // Réunion en attente de créneaux
        ReunionDTO reu2Yohan = new ReunionDTO(
                "Discussion des éléments clés à inclure dans la présentation finale et des recommandations pour la soutenance.",
                "Préparation de la soutenance finale de stage",
                yohan,
                manon,
                "Salle 07 - Batiment IIIA"
        );
        reunions.put("reu2Yohan", reu2Yohan);

        // Réunion en attente de validation
        ReunionDTO reu3Yohan = new ReunionDTO(
                "Identification et résolution des problèmes techniques ou logistiques rencontrés par l'élève.",
                "Difficultés rencontrées pendant le stage",
                yohan,
                peter,
                "Salle 09 - Batiment IIIA"
        );
        reu3Yohan.setCreneaux(Arrays.asList(
                new CreneauDTO(LocalDateTime.of(2025, 1, 25, 10, 0)),
                new CreneauDTO(LocalDateTime.of(2025, 1, 15, 9, 0)),
                new CreneauDTO(LocalDateTime.of(2025, 1, 17, 8, 0))
        ));
        reu3Yohan.setEtat(EtatReunion.ATTENTE_VALIDATION);
        reunions.put("reu3Yohan", reu3Yohan);

        // Réunion passée
        ReunionDTO reu4Yohan = new ReunionDTO(
                "Revue des compétences techniques et professionnelles développées par l'élève.",
                "Compétences acquises durant le stage",
                yohan,
                manon,
                "Salle 09 - Batiment IIIA"
        );
        reu4Yohan.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 10, 15, 10, 0))));
        reu4Yohan.setEtat(EtatReunion.PASSEE);
        reunions.put("reu4Yohan", reu4Yohan);
    }

    public Collection<ReunionDTO> getReunions() {
        return reunions.values();
    }

    public Map<String, ReunionDTO> getReunionsMap() {
        return reunions;
    }

    public Collection<ReunionDTO> recupereReunionsPlanifiees(String id) throws UtilisateurNonTrouveException {
        UtilisateurDTO utilisateur = facadeGestionUtilisateurs.recupererUtilisateurById(id);
        return reunions.values().stream()
                .filter(reunion -> reunion.getEtat() == EtatReunion.VALIDEE &&
                        (reunion.getProfesseur().getId().equals(utilisateur.getId()) || reunion.getEtudiant().getId().equals(utilisateur.getId()) || reunion.getMaitreDeStage().getId().equals(utilisateur.getId())))
                .toList();
    }

    public Collection<ReunionDTO> recupereReunionsEnAttente(String id) throws UtilisateurNonTrouveException {
        UtilisateurDTO utilisateur = facadeGestionUtilisateurs.recupererUtilisateurById(id);
        return reunions.values().stream()
                .filter(reunion -> reunion.getEtat() != EtatReunion.VALIDEE && reunion.getEtat() != EtatReunion.PASSEE &&
                        (reunion.getProfesseur().getId().equals(utilisateur.getId()) || reunion.getEtudiant().getId().equals(utilisateur.getId()) || reunion.getMaitreDeStage().getId().equals(utilisateur.getId())))
                .toList();
    }

    public Collection<ReunionDTO> recupereHistoriqueReunions(String id) throws UtilisateurNonTrouveException {
        UtilisateurDTO utilisateur = facadeGestionUtilisateurs.recupererUtilisateurById(id);
        return reunions.values().stream()
                .filter(reunion -> reunion.getEtat() == EtatReunion.PASSEE &&
                        (reunion.getProfesseur().getId().equals(utilisateur.getId()) || reunion.getEtudiant().getId().equals(utilisateur.getId()) || reunion.getMaitreDeStage().getId().equals(utilisateur.getId())))
                .toList();
    }

    // Méthode utilitaire pour vérifier si une chaîne est nulle ou vide
    private static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    // Vérifie si une réunion existe déjà pour un étudiant avec le même sujet
    public boolean reunionExiste(String sujet, EtudiantDTO etudiant) {
        return reunions.values().stream()
                .anyMatch(reunion -> reunion.getSujet().equals(sujet) && reunion.getEtudiant().equals(etudiant));
    }

    public ReunionDTO creerReunion(String commentaire, String sujet, ProfesseurDTO professeur, EtudiantDTO etudiant, String lieu) throws IllegalArgumentException, EtudiantNonTrouveException, MaitreDeStageNonTrouveException, ProfesseurNonTrouveException, ReunionDejaExistantException {

        if (isNullOrEmpty(commentaire)) {
            throw new IllegalArgumentException("Le commentaire ne doit pas être null ou vide.");
        }
        if (isNullOrEmpty(sujet)) {
            throw new IllegalArgumentException("Le sujet ne doit pas être null ou vide.");
        }
        if (isNullOrEmpty(lieu)) {
            throw new IllegalArgumentException("Le lieu ne doit pas être null ou vide.");
        }

        if (reunionExiste(sujet, etudiant)) {
            throw new ReunionDejaExistantException("Une réunion avec le même sujet pour cet étudiant existe déjà.");
        }

        ReunionDTO nouvelleReunion = new ReunionDTO(commentaire, sujet, professeur, etudiant, lieu);
        reunions.put(nouvelleReunion.getId(), nouvelleReunion);
        return nouvelleReunion;
    }

    public ReunionDTO getReunionById(String id) throws ReunionNonTrouveException {
        if (isNullOrEmpty(id)) {
            throw new ReunionNonTrouveException("L'ID fourni est vide ou nul.");
        }

        // Parcourir les valeurs de la map pour trouver l'ID correspondant
        return reunions.values().stream()
                .filter(reunion -> id.equals(reunion.getId()))
                .findFirst()
                .orElseThrow(() -> new ReunionNonTrouveException("Réunion introuvable avec cet ID."));

    }

    public ReunionDTO ajouterCreneauReunion(String id, List<CreneauDTO> nouveauxCreneaux) throws CreneauDejaExistantException, ReunionNonTrouveException, CreneauDansLePasseException {
        // Vérifiez si l'ID est valide
        if (isNullOrEmpty(id)) {
            throw new ReunionNonTrouveException("L'ID fourni est vide ou nul.");
        }
        // Récupérer la réunion
        ReunionDTO reunion = getReunionById(id);
        // Vérifier les doublons dans la liste des nouveaux créneaux
        Set<LocalDateTime> debutCreneauxNouveaux = new HashSet<>();
        for (CreneauDTO creneau : nouveauxCreneaux) {
            if (!debutCreneauxNouveaux.add(creneau.getDebut())) {
                throw new CreneauDejaExistantException("La liste contient des créneaux en doublon : " + creneau.getDebut());
            }

            // Vérification si le créneau est dans le passé
            if (creneau.getDebut().isBefore(LocalDateTime.now())) {
                throw new CreneauDansLePasseException("Le créneau est déjà passé.");
            }
        }

        // Récupérer les créneaux existants
        List<CreneauDTO> creneauxExistants = new ArrayList<>(reunion.getCreneaux()); // Créer une liste modifiable

        reunion.setEtat(EtatReunion.ATTENTE_VALIDATION);
        creneauxExistants.addAll(nouveauxCreneaux);
        reunion.setCreneaux(creneauxExistants);
        return reunion;
    }

    public ReunionDTO validerCreneau(String id, RoleDTO role, List<CreneauDTO> creneaux) {
        ReunionDTO reunion = getReunionById(id);
        if (creneaux.isEmpty()) {
            reunion.setEtat(EtatReunion.ATTENTE_CRENEAUX);
            reunion.getCreneaux().clear();
            reunion.getChoixMds().clear();
            reunion.getChoixProf().clear();
        } else {
            if (role.equals(RoleDTO.PROFESSEUR) || role.equals(RoleDTO.ADMIN) ) {
                reunion.setChoixProf(creneaux);
            } else if(role.equals(RoleDTO.MAITRE_DE_STAGE)) {
                reunion.setChoixMds(creneaux);
            }
            if (!reunion.getChoixMds().isEmpty() && !reunion.getChoixProf().isEmpty()) {
                for (CreneauDTO creneauprof : reunion.getChoixProf()) {
                    for (CreneauDTO creneaumds : reunion.getChoixMds()) {
                        if (creneauprof.getDebut().equals(creneaumds.getDebut())) {
                            reunion.setEtat(EtatReunion.VALIDEE);
                            reunion.getCreneaux().clear();
                            reunion.getCreneaux().add(creneaumds);
                            break;
                        }
                    }
                }

                // Si aucune correspondance de créneau n'a été trouvée
                if (reunion.getEtat().equals(EtatReunion.ATTENTE_VALIDATION)) {
                    reunion.setEtat(EtatReunion.ATTENTE_CRENEAUX);
                    reunion.getCreneaux().clear();
                    reunion.getChoixProf().clear();
                    reunion.getChoixMds().clear();
                }
            }
        }
        return reunion;
    }

    public ReunionDTO modifierReunion(String id, ReunionDTO reunionDTO) throws ReunionNonTrouveException, IllegalArgumentException {
        // Récupérer la réunion par son ID
        ReunionDTO reunion = getReunionById(id);

        // Mettre à jour les propriétés de la réunion avec les nouvelles valeurs
        if (isNullOrEmpty(reunionDTO.getCommentaire()) || isNullOrEmpty(reunionDTO.getSujet()) || isNullOrEmpty(reunionDTO.getLieu())) {
            throw new IllegalArgumentException("Les champs commentaire, sujet et lieu sont obligatoires.");
        }

        reunion.setCommentaire(reunionDTO.getCommentaire());
        reunion.setSujet(reunionDTO.getSujet());
        reunion.setLieu(reunionDTO.getLieu());

        // Retourner la réunion modifiée
        return reunion;
    }

    public void supprimerReunion(String id) throws ReunionNonTrouveException {
        ReunionDTO reunion = reunions.get(id);
        // Vérifier si la réunion existe
        if (reunion == null) {
            throw new ReunionNonTrouveException("Réunion introuvable");
        }
        // Supprimer la réunion de la collection
        reunions.remove(id);
    }


    public void mettreAJourCreneaux() {
        LocalDateTime maintenant = LocalDateTime.now();
        List<ReunionDTO> reunionsAttente = reunions.values().stream()
                .filter(reu -> reu.getEtat().equals(EtatReunion.ATTENTE_VALIDATION))
                .collect(Collectors.toList());

        for (ReunionDTO reunion : reunionsAttente) {
            List<CreneauDTO> creneaux = new ArrayList<>(reunion.getCreneaux());
            creneaux.removeIf(creneau -> creneau.getDebut().isBefore(maintenant));
            reunion.setCreneaux(creneaux);

            List<CreneauDTO> choixProf = new ArrayList<>(reunion.getChoixProf());
            choixProf.removeIf(creneau -> creneau.getDebut().isBefore(maintenant));
            reunion.setChoixProf(choixProf);

            List<CreneauDTO> choixMds = new ArrayList<>(reunion.getChoixMds());
            choixMds.removeIf(creneau -> creneau.getDebut().isBefore(maintenant));
            reunion.setChoixMds(choixMds);

            if (reunion.getCreneaux().isEmpty()) {
                reunion.setEtat(EtatReunion.ATTENTE_CRENEAUX);
                reunion.getChoixProf().clear();
                reunion.getChoixMds().clear();
            }
        }
    }

    // Méthode pour mettre à jour les réunions dont le créneau est passé et qui sont validées.
    public void mettreAJourReunionsPassees() {
        System.out.println("Mise à jour !");
        LocalDateTime maintenant = LocalDateTime.now();
        for (ReunionDTO reunion : reunions.values()) {
            if (reunion.getEtat() == EtatReunion.VALIDEE) {
                // Vérifier si tous les créneaux sont passés
                boolean tousCreneauxPasses = reunion.getCreneaux()
                        .stream()
                        .allMatch(creneau -> creneau.getDebut().isBefore(maintenant)); // Utilisation de getDebut()
                if (tousCreneauxPasses) {
                    reunion.setEtat(EtatReunion.PASSEE);
                }
            }
        }
    }

    public void supprimerReunionAvecUtilisateurSupprime() {
        Collection<UtilisateurDTO> utilisateurs = facadeGestionUtilisateurs.getUtilisateurs();
        Collection<String> emails = utilisateurs.stream().map(UtilisateurDTO::getEmail).toList();

        Iterator<Map.Entry<String, ReunionDTO>> iterator = reunions.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, ReunionDTO> entry = iterator.next();
            ReunionDTO reunion = entry.getValue();

            boolean utilisateurTrouve = true;

            if (!emails.contains(reunion.getEtudiant().getEmail())) {
                System.out.println("je passe ici");
                utilisateurTrouve = false;
            }

            if ( !emails.contains(reunion.getEtudiant().getMaitreDeStage().getEmail())) {
                System.out.println("je passe ou");
                utilisateurTrouve = false;
            }

            if ( !emails.contains(reunion.getProfesseur().getEmail())) {
                System.out.println("je passe la");
                utilisateurTrouve = false;
            }

            if (!reunion.getProfesseur().getEmail().equals(reunion.getEtudiant().getProfesseur().getEmail())) {
                utilisateurTrouve = false;
            }

            if (!utilisateurTrouve) {
                iterator.remove();
            }
        }
    }

    @Scheduled(fixedRate = 60000) // Toutes les 60 secondes
    public void verifierReunionsPassees() {
        mettreAJourReunionsPassees();
        mettreAJourCreneaux();
        supprimerReunionAvecUtilisateurSupprime();
    }
}
