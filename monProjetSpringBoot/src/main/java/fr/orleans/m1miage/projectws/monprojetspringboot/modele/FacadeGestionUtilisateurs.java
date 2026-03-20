package fr.orleans.m1miage.projectws.monprojetspringboot.modele;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.EtudiantDTO;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.ProfesseurDTO;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.UtilisateurDTO;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.ProfesseurNonTrouveException;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.*;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.*;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class FacadeGestionUtilisateurs {

    @Autowired
    PasswordEncoder passwordEncoder;

    private final Map<String, UtilisateurDTO> utilisateurs;

    public FacadeGestionUtilisateurs() {
        this.utilisateurs = new HashMap<>();
    }

    // Méthode utilitaire pour vérifier si une chaîne est nulle ou vide
    private boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    @PostConstruct
    public void initialiserUtilisateurs() {
        // Initialisation des utilisateurs
        ResponsableAnneeDTO adminYohan = new ResponsableAnneeDTO("yohan@gmail.com", passwordEncoder.encode("yohan"), "yohan");
        ProfesseurDTO profGeorge = new ProfesseurDTO("george@gmail.com", passwordEncoder.encode("george"), "george");

        MaitreDeStageDTO mdskarim = new MaitreDeStageDTO("karim@gmail.com", passwordEncoder.encode("karim"), "karim", "SERLI");
        MaitreDeStageDTO mdsmathieu = new MaitreDeStageDTO("mathieu@gmail.com", passwordEncoder.encode("mathieu"), "mathieu", "SOCIETE GENERALE");

        EtudiantDTO etudiantManon = new EtudiantDTO("manon@gmail.com", passwordEncoder.encode("manon"), "manon", mdskarim, adminYohan);
        EtudiantDTO etudiantBob = new EtudiantDTO("bob@gmail.com", passwordEncoder.encode("bob"), "bob", mdskarim, profGeorge);
        EtudiantDTO etudiantPeter = new EtudiantDTO("peter@gmail.com", passwordEncoder.encode("peter"), "peter", mdsmathieu, adminYohan);
        EtudiantDTO etudiantKenzo = new EtudiantDTO("kenzo@gmail.com", passwordEncoder.encode("kenzo"), "kenzo", mdsmathieu, profGeorge);

        // Ajout des étudiants dans les maîtres de stage
        mdskarim.getEtudiants().add(etudiantManon.getId());
        mdskarim.getEtudiants().add(etudiantBob.getId());
        mdsmathieu.getEtudiants().add(etudiantPeter.getId());
        mdsmathieu.getEtudiants().add(etudiantKenzo.getId());

        // Ajout des étudiants dans les responsables
        adminYohan.getEtudiants().add(etudiantPeter.getId());
        adminYohan.getEtudiants().add(etudiantManon.getId());
        profGeorge.getEtudiants().add(etudiantBob.getId());
        profGeorge.getEtudiants().add(etudiantKenzo.getId());

        // Ajout des utilisateurs dans la map
        utilisateurs.put(adminYohan.getEmail(), adminYohan);
        utilisateurs.put(profGeorge.getEmail(), profGeorge);
        utilisateurs.put(mdskarim.getEmail(), mdskarim);
        utilisateurs.put(mdsmathieu.getEmail(), mdsmathieu);
        utilisateurs.put(etudiantManon.getEmail(), etudiantManon);
        utilisateurs.put(etudiantBob.getEmail(), etudiantBob);
        utilisateurs.put(etudiantPeter.getEmail(), etudiantPeter);
        utilisateurs.put(etudiantKenzo.getEmail(), etudiantKenzo);
    }

    /******   Utilisateur   ******/

    public Collection<UtilisateurDTO> getUtilisateurs() {
        if (utilisateurs.isEmpty()) {
            throw new UtilisateurNonTrouveException("Aucun utilisateur trouvé.");
        }
        return utilisateurs.values();
    }

    public Map<String, UtilisateurDTO> getUtilisateursMap() {
        return utilisateurs;
    }

    public UtilisateurDTO getUtilisateurByEmail(String email) throws UtilisateurNonTrouveException {
        return utilisateurs.values().stream()
                .filter(utilisateur -> utilisateur.getEmail().equals(email))
                .findFirst()
                .orElseThrow(() -> new UtilisateurNonTrouveException("Utilisateur non trouvé avec l'email : " + email));
    }

    public UtilisateurDTO recupererUtilisateurById(String id) throws UtilisateurNonTrouveException {
        return utilisateurs.values().stream()
                .filter(utilisateur -> utilisateur.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new UtilisateurNonTrouveException("Utilisateur avec ID " + id + " non trouvé."));
    }

    /******   Etudiant   ******/

    public Collection<EtudiantDTO> recupererEtudiants() throws EtudiantNonTrouveException {
        return utilisateurs.values().stream()
                .filter(EtudiantDTO.class::isInstance)
                .map(EtudiantDTO.class::cast)
                .toList();
    }

    public EtudiantDTO recupererEtudiantById(String id) throws EtudiantNonTrouveException {
        return utilisateurs.values().stream()
                .filter(utilisateur -> utilisateur instanceof EtudiantDTO && utilisateur.getId().equals(id))
                .map(EtudiantDTO.class::cast)
                .findFirst()
                .orElseThrow(() -> new EtudiantNonTrouveException("Étudiant avec ID " + id + " non trouvé."));
    }

    public EtudiantDTO ajouterEtudiant(String email, String motDePasse, String nom, MaitreDeStageDTO maitreDeStage, ProfesseurDTO professeur) throws UtilisateurDejaExistantException {
        if (isNullOrEmpty(email) || isNullOrEmpty(motDePasse) || isNullOrEmpty(nom) || maitreDeStage == null || professeur == null) {
            throw new IllegalArgumentException("Tous les paramètres de l'étudiant doivent être fournis.");
        }

        if (utilisateurs.containsKey(email)) {
            throw new UtilisateurDejaExistantException("Un utilisateur avec cet email existe déjà.");
        }

        EtudiantDTO nouvelEtudiant = new EtudiantDTO(email, motDePasse, nom, maitreDeStage, professeur);

        maitreDeStage.getEtudiants().add(nouvelEtudiant.getId());
        professeur.getEtudiants().add(nouvelEtudiant.getId());

        utilisateurs.put(nouvelEtudiant.getEmail(), nouvelEtudiant);

        return nouvelEtudiant;
    }

    public EtudiantDTO modifierEtudiant(String idEtu, String email, String motDePasse, String nom, MaitreDeStageDTO maitreDeStage, ProfesseurDTO professeur)
            throws EtudiantNonTrouveException, MaitreDeStageNonTrouveException, ProfesseurNonTrouveException, UtilisateurDejaExistantException {
        EtudiantDTO etudiant = recupererEtudiantById(idEtu);

        boolean emailExistant = utilisateurs.values().stream()
                .anyMatch(utilisateur -> utilisateur.getEmail().equals(email) && !utilisateur.getId().equals(idEtu));

        if (emailExistant) {
            throw new UtilisateurDejaExistantException("L'email " + email + " est déjà utilisé par un autre utilisateur.");
        }

        etudiant.setEmail(email);
        etudiant.setNom(nom);

        if (motDePasse != null) {
            etudiant.setMotDePasse(motDePasse);
        }

        MaitreDeStageDTO ancienMDS = recupererMaitreDeStageById(etudiant.getMaitreDeStage().getId());
        ancienMDS.getEtudiants().remove(idEtu);
        MaitreDeStageDTO nouveauMDS = recupererMaitreDeStageById(maitreDeStage.getId());
        nouveauMDS.getEtudiants().add(idEtu);
        etudiant.setMaitreDeStage(maitreDeStage);

        ProfesseurDTO ancienProf = recupererProfesseurById(etudiant.getProfesseur().getId());
        ancienProf.getEtudiants().remove(idEtu);
        ProfesseurDTO nouvProf = recupererProfesseurById(professeur.getId());
        nouvProf.getEtudiants().add(idEtu);
        etudiant.setProfesseur(professeur);

        return etudiant;
    }

    public void supprimerEtudiant(String idEtu) throws EtudiantNonTrouveException {
        EtudiantDTO etudiant = recupererEtudiantById(idEtu);

        ProfesseurDTO prof = recupererProfesseurById(etudiant.getProfesseur().getId());
        prof.getEtudiants().remove(etudiant.getId());

        MaitreDeStageDTO mds = recupererMaitreDeStageById(etudiant.getMaitreDeStage().getId());
        mds.getEtudiants().remove(etudiant.getId());

        utilisateurs.remove(etudiant.getEmail());
    }

    /******   Professeur   ******/

    public Collection<ProfesseurDTO> recupererProfesseurs() throws ProfesseurNonTrouveException {
        return utilisateurs.values().stream()
                .filter(ProfesseurDTO.class::isInstance)
                .map(ProfesseurDTO.class::cast)
                .toList();
    }

    public ProfesseurDTO ajouterProfesseur(String email, String motDePasse, String nom) throws UtilisateurNonTrouveException, IllegalArgumentException {
        if (isNullOrEmpty(email) || isNullOrEmpty(motDePasse) || isNullOrEmpty(nom)) {
            throw new IllegalArgumentException("Tous les paramètres doivent être fournis.");
        }

        if (utilisateurs.containsKey(email)) {
            throw new UtilisateurDejaExistantException("Un professeur avec cet email existe déjà.");
        }

        ProfesseurDTO nouveauProfesseur = new ProfesseurDTO(email, motDePasse, nom);
        utilisateurs.put(nouveauProfesseur.getEmail(), nouveauProfesseur);
        return nouveauProfesseur;
    }

    // Récupérer un professeur par ID
    public ProfesseurDTO recupererProfesseurById(String id) throws ProfesseurNonTrouveException {
        // Parcours des valeurs dans la HashMap pour trouver un ProfesseurDTO avec l'ID donné
        return utilisateurs.values().stream()
                .filter(utilisateur -> utilisateur instanceof ProfesseurDTO && utilisateur.getId().equals(id))
                .map(ProfesseurDTO.class::cast) // Utilisation de la référence de méthode pour le cast
                .findFirst()
                .orElseThrow(() -> new ProfesseurNonTrouveException("Professeur avec ID " + id + " non trouvé."));
    }

    // Modifier un professeur
    public ProfesseurDTO modifierProfesseur(String idProf, String email, String motDePasse, String nom) throws ProfesseurNonTrouveException, IllegalArgumentException {
        boolean emailExistant = utilisateurs.values().stream()
                .anyMatch(utilisateur -> utilisateur.getEmail().equals(email) && !utilisateur.getId().equals(idProf));

        if (isNullOrEmpty(idProf) || isNullOrEmpty(email) || isNullOrEmpty(nom)) {
            throw new IllegalArgumentException("Tous les paramètres doivent être fournis.");
        }

        if (emailExistant) {
            throw new UtilisateurDejaExistantException("Un utilisateur avec cet email existe déjà.");
        }

        ProfesseurDTO professeur = recupererProfesseurById(idProf);
        professeur.setEmail(email);
        professeur.setNom(nom);
        if (motDePasse != null) {
            professeur.setMotDePasse(motDePasse);
        }

        return professeur;
    }

    public void supprimerProfesseurById(String idProf) throws ProfesseurNonTrouveException, OperationInterditeException {
        // Récupérer le professeur à partir de l'ID (ici, l'ID est l'email du professeur)
        ProfesseurDTO professeur = recupererProfesseurById(idProf);  // Utilisation de get() pour récupérer l'objet

        // Vérifier si le professeur a des étudiants associés
        if (professeur.getEtudiants() != null && !professeur.getEtudiants().isEmpty()) {
            throw new OperationInterditeException("La suppression du professeur est interdite car des étudiants lui sont encore associés.");
        }

        // Supprimer le professeur de la liste des utilisateurs
        utilisateurs.remove(professeur.getEmail());  // Suppression en utilisant l'email comme clé
    }


    // Récupérer les étudiants d'un professeur
    public List<EtudiantDTO> recupererEtudiantsProfesseur(String idProf) throws ProfesseurNonTrouveException {
        // Récupérer le professeur à partir de son ID
        ProfesseurDTO professeur = recupererProfesseurById(idProf);

        // Récupérer la liste des étudiants à partir de leurs IDs (qui sont des strings)
        return professeur.getEtudiants().stream()  // La liste contient des IDs d'étudiants
                .map(this::recupererEtudiantById)  // Récupérer chaque étudiant par son ID
                .toList();  // Utilisation de toList() pour une liste immuable
    }

    /******   Maitre de Stage   ******/

    // Récupérer les maîtres de stage
    public Collection<MaitreDeStageDTO> recupererMaitresDeStage() throws MaitreDeStageNonTrouveException {
        return utilisateurs.values().stream()
                .filter(MaitreDeStageDTO.class::isInstance)  // Filtrer les MaitreDeStageDTO
                .map(MaitreDeStageDTO.class::cast)           // Convertir en MaitreDeStageDTO
                .collect(Collectors.toList());              // Collecte dans une liste
    }

    // Ajouter un maître de stage
    public MaitreDeStageDTO ajouterMaitreDeStage(String email, String motDePasse, String nom, String entreprise) throws UtilisateurDejaExistantException, IllegalArgumentException {
        // Vérification des paramètres
        if (isNullOrEmpty(email) || isNullOrEmpty(motDePasse) || isNullOrEmpty(nom) || isNullOrEmpty(entreprise)) {
            throw new IllegalArgumentException("Tous les paramètres doivent être fournis.");
        }

        // Vérifier si un utilisateur avec cet email existe déjà
        if (utilisateurs.containsKey(email)) {
            throw new UtilisateurDejaExistantException("Un utilisateur avec cet email existe déjà.");
        }

        // Créer un nouveau Maître de Stage
        MaitreDeStageDTO nouveauMDS = new MaitreDeStageDTO(email, motDePasse, nom, entreprise);
        utilisateurs.put(email, nouveauMDS);  // Ajouter à la HashMap avec l'email comme clé
        return nouveauMDS;
    }

    // Récupérer un maître de stage par ID
    public MaitreDeStageDTO recupererMaitreDeStageById(String id) throws MaitreDeStageNonTrouveException {
        return utilisateurs.values().stream()
                .filter(utilisateur -> utilisateur instanceof MaitreDeStageDTO && utilisateur.getId().equals(id))
                .map(MaitreDeStageDTO.class::cast)
                .findFirst()
                .orElseThrow(() -> new MaitreDeStageNonTrouveException("Maitre de stage avec ID " + id + " non trouvé."));
    }

    // Modifier un maître de stage par ID
    public MaitreDeStageDTO modifierMaitreDeStageById(String idMDS, String email, String mdp, String nom, String entreprise) throws MaitreDeStageNonTrouveException, IllegalArgumentException {
        // Vérification des paramètres
        if (isNullOrEmpty(idMDS)) {
            throw new IllegalArgumentException("L'ID du maître de stage ne doit pas être null.");
        }
        if (isNullOrEmpty(email) || isNullOrEmpty(nom) || isNullOrEmpty(entreprise)) {
            throw new IllegalArgumentException("Tous les paramètres doivent être fournis.");
        }

        // Vérifier si l'email est déjà pris
        boolean emailExistant = utilisateurs.values().stream()
                .anyMatch(utilisateur -> utilisateur.getEmail().equals(email) && !utilisateur.getId().equals(idMDS));

        if (emailExistant) {
            throw new UtilisateurDejaExistantException("L'email " + email + " est déjà utilisé par un autre utilisateur.");
        }

        // Récupérer le maître de stage à modifier
        MaitreDeStageDTO maitreDeStage = recupererMaitreDeStageById(idMDS);
        maitreDeStage.setEmail(email);
        if (mdp != null) {
            maitreDeStage.setMotDePasse(mdp);
        }
        maitreDeStage.setNom(nom);
        maitreDeStage.setEntreprise(entreprise);

        // Mettre à jour les étudiants associés
        for (EtudiantDTO etudiant : recupererEtudiantsMaitreDeStage(idMDS)) {
            etudiant.setMaitreDeStage(maitreDeStage);
        }

        return maitreDeStage;
    }

    // Supprimer un maitre de stage par ID
    public void supprimerMaitreDeStageById(String idMds) throws MaitreDeStageNonTrouveException, OperationInterditeException {
        // Récupérer le maitre de stage à partir de l'ID
        MaitreDeStageDTO mds = recupererMaitreDeStageById(idMds);

        // Vérifier si le maitre de stage a des étudiants associés
        if ( !mds.getEtudiants().isEmpty()) {
            throw new OperationInterditeException("La suppression du maitre de stage est interdite car des étudiants lui sont encore associés.");
        }

        // Supprimer le maitre de stage de la liste des utilisateurs
        utilisateurs.remove(mds.getEmail());
    }

    // Récupérer les étudiants d'un maître de stage
    public List<EtudiantDTO> recupererEtudiantsMaitreDeStage(String idMDS) throws UtilisateurNonTrouveException {
        // Récupérer le maître de stage à partir de son ID
        MaitreDeStageDTO maitreDeStage = recupererMaitreDeStageById(idMDS);

        // Récupérer la liste des étudiants à partir de leurs IDs
        return maitreDeStage.getEtudiants().stream()
                .map(this::recupererEtudiantById)  // Pour chaque ID d'étudiant, récupérer l'objet correspondant
                .toList();  // Remplacement de collect(Collectors.toList()) par toList()
    }
}
