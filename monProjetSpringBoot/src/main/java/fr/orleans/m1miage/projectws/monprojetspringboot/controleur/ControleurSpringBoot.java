package fr.orleans.m1miage.projectws.monprojetspringboot.controleur;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.*;
import fr.orleans.m1miage.projectws.monprojetspringboot.modele.FacadeGestionReunions;
import fr.orleans.m1miage.projectws.monprojetspringboot.modele.FacadeGestionUtilisateurs;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

@RestController
@RequestMapping("/api")
public class ControleurSpringBoot {

    private final FacadeGestionUtilisateurs facadeGestionUtilisateurs;
    private final FacadeGestionReunions facadeGestionReunions;
    private final PasswordEncoder passwordEncoder;

    private static final String TOKEN_PREFIX = "Bearer ";
    Function<UtilisateurDTO, String> genereToken;

    public ControleurSpringBoot(@Autowired FacadeGestionUtilisateurs facadeGestionUtilisateurs,
                                @Autowired FacadeGestionReunions facadeGestionReunions,
                                @Autowired PasswordEncoder passwordEncoder,
                                Function<UtilisateurDTO,String> genereToken) {
        this.facadeGestionUtilisateurs = facadeGestionUtilisateurs;
        this.facadeGestionReunions = facadeGestionReunions;
        this.passwordEncoder = passwordEncoder;
        this.genereToken = genereToken;
    }

    // Authentification pour l'utilisateur
    @PostMapping("/connexion")
    public ResponseEntity<UtilisateurDTO> connexion(@RequestBody UtilisateurDTO userbody) {
        if (userbody.getEmail() == null || userbody.getEmail().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'email ne peut pas être nul ou vide.");
        }
        if (userbody.getMotDePasse() == null || userbody.getMotDePasse().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot de passe ne peut pas être nul ou vide.");
        }
        try {
            System.out.println("emailllllll :" +userbody.getEmail());
            UtilisateurDTO user = facadeGestionUtilisateurs.getUtilisateurByEmail(userbody.getEmail());

            if (passwordEncoder.matches(userbody.getMotDePasse(), user.getMotDePasse())) {
                String token = genereToken.apply(user);
                return ResponseEntity.status(201).header(HttpHeaders.AUTHORIZATION, TOKEN_PREFIX + token).body(user);
            } else {
                throw new MotDePasseIncorrectException("Mot de passe incorrect pour l'utilisateur : " + userbody.getEmail());
            }
        } catch (UtilisateurNonTrouveException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non trouvé avec l'email : " + userbody.getEmail(), e);
        } catch (MotDePasseIncorrectException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mot de passe incorrect", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    /****** Utilisateur ******/

    // Récupérer tous les utilisateurs
    @GetMapping("/utilisateur")
    public ResponseEntity<Collection<UtilisateurDTO>> getUtilisateurs() {
        try {
            Collection<UtilisateurDTO> utilisateurs = facadeGestionUtilisateurs.getUtilisateurs();
            if (utilisateurs.isEmpty()) {
                throw new ListeVideException("Aucun utilisateur trouvé.");
            }
            return ResponseEntity.ok().body(utilisateurs);
        } catch (ListeVideException e) {
            throw new ResponseStatusException(HttpStatus.NO_CONTENT, "La liste des utilisateurs est vide.", e);
        } catch (Exception e) {
            // Gestion d'autres exceptions
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Récupérer un utilisateur par ID
    @GetMapping("/utilisateur/{id}")
    public ResponseEntity<UtilisateurDTO> getUtilisateur(@PathVariable("id") String id, Principal principal) {
        try {
            UtilisateurDTO utilisateur = facadeGestionUtilisateurs.recupererUtilisateurById(id);
            return ResponseEntity.ok(utilisateur);
        } catch (UtilisateurNonTrouveException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur avec l'ID " + id + " non trouvé", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    /****** Étudiant ******/

    // Récupérer tous les étudiants
    @GetMapping("/etudiant")
    public ResponseEntity<Collection<EtudiantDTO>> getEtudiants() {
        try {
            Collection<EtudiantDTO> etudiants = facadeGestionUtilisateurs.recupererEtudiants();
            return ResponseEntity.ok(etudiants);
        } catch (ListeVideException e) {
            // Lever une exception avec un code 204 No Content
            throw new ResponseStatusException(HttpStatus.NO_CONTENT, e.getMessage(), e);
        } catch (Exception e) {
            // Gestion d'autres exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    @GetMapping("/etudiant/{id}")
    public ResponseEntity<EtudiantDTO> getEtudiant(@PathVariable("id") String id, Principal principal) {
        try {
            UtilisateurDTO utilisateurConnecte = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());

            if (utilisateurConnecte.getRole().equals(RoleDTO.ETUDIANT) && !utilisateurConnecte.getId().equals(id)) {
               throw new AccessDeniedException("Access denied");
            }

            EtudiantDTO etudiant = facadeGestionUtilisateurs.recupererEtudiantById(id);
            return ResponseEntity.ok(etudiant);

        } catch (UtilisateurNonTrouveException e) {
            // Exception si l'étudiant n'est pas trouvé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant avec l'ID " + id + " non trouvé", e);
        } catch (IllegalArgumentException e) {
            // Gestion d'un ID invalide
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID d'étudiant invalide", e);
        } catch (AccessDeniedException e) {
            // Erreur interne du serveur
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces interdit", e);
        } catch (Exception e) {
            // Erreur interne du serveur
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Créer un nouvel étudiant
    @PostMapping("/etudiant")
    public ResponseEntity<EtudiantDTO> postEtudiant(@RequestBody EtudiantDTO etudiant) {
        try {
            EtudiantDTO nouvelEtudiant = facadeGestionUtilisateurs.ajouterEtudiant(
                    etudiant.getEmail(),
                   passwordEncoder.encode(etudiant.getMotDePasse()) ,
                    etudiant.getNom(),
                    etudiant.getMaitreDeStage(),
                    etudiant.getProfesseur()
            );
            return ResponseEntity.ok(nouvelEtudiant);
        } catch (UtilisateurDejaExistantException e) {
            // Lever une exception avec un code 409 et un message détaillé
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un étudiant avec cet email existe déjà", e);
        } catch (IllegalArgumentException e) {
            // Lever une exception avec un code 400 pour une mauvaise requête
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données d'étudiant invalides", e);
        } catch (Exception e) {
            // Lever une exception pour d'autres erreurs internes
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Modifier un étudiant par ID
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/etudiant/{id}")
    public ResponseEntity<EtudiantDTO> putEtudiant(@PathVariable("id") String idEtu,
                                                   @RequestBody EtudiantDTO etu) {
        try {
            // Vérifier si le mot de passe est nul, dans ce cas, ne pas le crypter
            String motDePasseCrypte = (etu.getMotDePasse() != "") ? passwordEncoder.encode(etu.getMotDePasse()) : null;
            // Modifier l'étudiant en fonction de l'ID
            EtudiantDTO etudiant = facadeGestionUtilisateurs.modifierEtudiant(idEtu, etu.getEmail(),
                    motDePasseCrypte, etu.getNom(), etu.getMaitreDeStage(), etu.getProfesseur());

            return ResponseEntity.ok(etudiant);
        } catch (EtudiantNonTrouveException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant avec l'ID " + idEtu + " non trouvé", e);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données de l'étudiant invalides", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }


    // Supprimer un étudiant par ID
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/etudiant/{id}")
    public ResponseEntity<Void>  deleteEtudiant(@PathVariable("id") String id) {
        try {
            facadeGestionUtilisateurs.supprimerEtudiant(id);
            return ResponseEntity.noContent().build();
        } catch (UtilisateurNonTrouveException e) {
            // Lever une exception avec un code 404 et un message détaillé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant avec l'ID " + id + " non trouvé", e);
        } catch (Exception e) {
            // Gestion d'autres exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    /****** Professeur ******/

    // Récupérer tous les professeurs
    @GetMapping("/professeur")
    public ResponseEntity<Collection<ProfesseurDTO>> getProfesseurs() {
        try {
            Collection<ProfesseurDTO> professeurs = facadeGestionUtilisateurs.recupererProfesseurs();
            return ResponseEntity.ok().body(professeurs);
        } catch (Exception e) {
            // Gestion des exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Créer un nouveau professeur
    @PostMapping("/professeur")
    public ResponseEntity<ProfesseurDTO> postProfesseur(@RequestBody ProfesseurDTO professeurDTO) {
        try {
            // Ajout du professeur
            ProfesseurDTO nouveauProfesseur = facadeGestionUtilisateurs.ajouterProfesseur(
                    professeurDTO.getEmail(),
                    passwordEncoder.encode(professeurDTO.getMotDePasse()),
                    professeurDTO.getNom()
            );
            return ResponseEntity.ok(nouveauProfesseur);
        } catch (UtilisateurDejaExistantException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le professeur avec cet email existe déjà", e);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données invalides fournies", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/professeur/{id}")
    public ResponseEntity<ProfesseurDTO> putProfesseur(@PathVariable("id") String idProf, @RequestBody ProfesseurDTO professeurModifie) {
        try {
            // Vérifier si le mot de passe est nul, dans ce cas, ne pas le crypter
            String motDePasseCrypte = (professeurModifie.getMotDePasse() != "") ? passwordEncoder.encode(professeurModifie.getMotDePasse()) : null;

            // Modifier le professeur en fonction de l'ID
            ProfesseurDTO professeur = facadeGestionUtilisateurs.modifierProfesseur(
                    idProf,
                    professeurModifie.getEmail(),
                    motDePasseCrypte,
                    professeurModifie.getNom()
            );

            return ResponseEntity.ok(professeur);
        } catch (ProfesseurNonTrouveException e) {
            // Lever une exception avec un code 404 et un message détaillé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur avec l'ID " + idProf + " non trouvé", e);
        } catch (IllegalArgumentException e) {
            // Gestion d'un ID ou des paramètres invalides
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données invalides pour le professeur", e);
        } catch (Exception e) {
            // Gestion d'autres exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }


    // Récupérer un professeur par ID
    @GetMapping("/professeur/{id}")
    public ResponseEntity<ProfesseurDTO> getProfesseur(@PathVariable("id") String id, Principal principal) {
        try {
            UtilisateurDTO utilisateurConnecte = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());

            if (utilisateurConnecte.getRole().equals(RoleDTO.PROFESSEUR) && !utilisateurConnecte.getId().equals(id)) {
                throw new AccessDeniedException("Access denied");
            }

            ProfesseurDTO professeur = facadeGestionUtilisateurs.recupererProfesseurById(id);
            return ResponseEntity.ok(professeur);
        } catch (ProfesseurNonTrouveException e) {
            // Lever une exception avec un code 404 et un message détaillé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur avec ID " + id + " non trouvé.", e);
        } catch (IllegalArgumentException e) {
            // Gestion d'un ID invalide ou d'autres problèmes liés à la requête
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID de professeur invalide", e);
        } catch (AccessDeniedException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces interdit", e);
        } catch (Exception e) {
            // Gestion d'autres exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/professeur/{id}")
    public ResponseEntity<String> deleteProfesseur(@PathVariable("id") String id) {
        try {
            facadeGestionUtilisateurs.supprimerProfesseurById(id);
            return ResponseEntity.ok("Professeur avec l'ID " + id + " supprimé.");
        } catch (ProfesseurNonTrouveException e) {
            // Renvoie une exception 404 avec un message détaillé si le professeur n'est pas trouvé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur avec l'ID " + id + " non trouvé", e);
        } catch (OperationInterditeException e) {
            // Renvoie une exception 403 si des étudiants sont encore associés au professeur
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            // Gestion d'un ID invalide
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID de professeur invalide", e);
        } catch (Exception e) {
            // Gestion d'autres erreurs inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Récupérer les étudiants d'un professeur
    @GetMapping("/professeur/{idProf}/etudiant")
    public ResponseEntity<List<EtudiantDTO>> recupererEtudiantsProfesseur(@PathVariable("idProf") String idProf,
                                                                          Principal principal) {
        try {
            UtilisateurDTO utilisateurConnecte = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());

            if (utilisateurConnecte.getRole().equals(RoleDTO.PROFESSEUR) && !utilisateurConnecte.getId().equals(idProf)) {
                throw new AccessDeniedException("Access denied");
            }

            List<EtudiantDTO> etudiants = facadeGestionUtilisateurs.recupererEtudiantsProfesseur(idProf);
            return ResponseEntity.ok(etudiants);
        } catch (ProfesseurNonTrouveException e) {
            // Lever une exception avec un code 404 et un message détaillé si le professeur n'est pas trouvé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur avec l'ID " + idProf + " non trouvé", e);
        } catch (IllegalArgumentException e) {
            // Gestion d'un ID invalide ou d'autres problèmes liés à la requête
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID de professeur invalide", e);
        } catch (AccessDeniedException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès interdit", e);
        } catch (Exception e) {
            // Gestion d'autres exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    /****** Maitre de stage ******/

    // Récupérer tous les maîtres de stage
    @GetMapping("/maitre-de-stage")
    public ResponseEntity<Collection<MaitreDeStageDTO>> getMaitresDeStage() {
        try{
            Collection<MaitreDeStageDTO> maitresDeStage = facadeGestionUtilisateurs.recupererMaitresDeStage();
            return ResponseEntity.ok().body(maitresDeStage);
        } catch (ListeVideException e) {
            // Lever une exception avec un code 204 No Content
            throw new ResponseStatusException(HttpStatus.NO_CONTENT, e.getMessage(), e);
        } catch (Exception e) {
            // Gestion des exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Créer un nouveau maître de stage
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("/maitre-de-stage")
    public ResponseEntity<MaitreDeStageDTO> postMaitreDeStage(@RequestBody MaitreDeStageDTO maitreDeStageDTO) {
        try {
            MaitreDeStageDTO nouvelMaitreDeStage = facadeGestionUtilisateurs.ajouterMaitreDeStage(
                    maitreDeStageDTO.getEmail(),
                    passwordEncoder.encode(maitreDeStageDTO.getMotDePasse()),
                    maitreDeStageDTO.getNom(),
                    maitreDeStageDTO.getEntreprise()
            );
            return ResponseEntity.ok(nouvelMaitreDeStage);
        } catch (UtilisateurDejaExistantException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le maitre de stage avec cet email existe déjà", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Récupérer un maître de stage par ID
    @GetMapping("/maitre-de-stage/{id}")
    public ResponseEntity<MaitreDeStageDTO> getMaitreDeStage(@PathVariable("id") String id, Principal principal) {
        try {
            UtilisateurDTO utilisateurConnecte = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());

            if (utilisateurConnecte.getRole().equals(RoleDTO.MAITRE_DE_STAGE) && !utilisateurConnecte.getId().equals(id)) {
                throw new AccessDeniedException("Access denied");
            }
            MaitreDeStageDTO maitreDeStage = facadeGestionUtilisateurs.recupererMaitreDeStageById(id);
            return ResponseEntity.ok(maitreDeStage);
        } catch (UtilisateurNonTrouveException e) {
            // Lever une exception avec un code 404 et un message détaillé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Maître de stage avec l'ID " + id + " non trouvé", e);
        } catch (AccessDeniedException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès interdit", e);
        } catch (Exception e) {
            // Gestion d'autres exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/maitre-de-stage/{id}")
    public ResponseEntity<MaitreDeStageDTO> putMaitreDeStage(@PathVariable("id") String idMDS,
                                                             @RequestBody MaitreDeStageDTO mds) {
        try {
            // Vérifier si le mot de passe est nul, dans ce cas, ne pas le crypter
            String motDePasseCrypte = (mds.getMotDePasse() != "") ? passwordEncoder.encode(mds.getMotDePasse()) : null;

            // Modifier le maître de stage en fonction de l'ID
            MaitreDeStageDTO maitreDeStage = facadeGestionUtilisateurs.modifierMaitreDeStageById(
                    idMDS,
                    mds.getEmail(),
                    motDePasseCrypte,
                    mds.getNom(),
                    mds.getEntreprise()
            );

            return ResponseEntity.ok(maitreDeStage);
        } catch (UtilisateurNonTrouveException e) {
            // Lever une exception avec un code 404 et un message détaillé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Maître de stage avec l'ID " + idMDS + " non trouvé", e);
        } catch (IllegalArgumentException e) {
            // Gestion des erreurs de validation des paramètres
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données invalides pour le maître de stage", e);
        } catch (Exception e) {
            // Gestion d'autres exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }


    // Supprimer un maître de stage par ID
    @DeleteMapping("/maitre-de-stage/{id}")
    public ResponseEntity<String> deleteMaitreDeStage(@PathVariable("id") String id) {
        try {
            facadeGestionUtilisateurs.supprimerMaitreDeStageById(id);
            return ResponseEntity.ok("Professeur avec l'ID " + id + " supprimé.");
        } catch (MaitreDeStageNonTrouveException e) {
            // Renvoie une exception 404 avec un message détaillé si le professeur n'est pas trouvé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur avec l'ID " + id + " non trouvé", e);
        } catch (OperationInterditeException e) {
            // Renvoie une exception 403 si des étudiants sont encore associés au professeur
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage(), e);
        } catch (Exception e) {
            // Gestion d'autres erreurs inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Récupérer les étudiants d'un maître de stage
    @GetMapping("/maitre-de-stage/{id}/etudiant")
    public ResponseEntity<List<EtudiantDTO>> getMaitreDeStageEtudiants(@PathVariable("id") String idMDS, Principal principal) {
        try {
            UtilisateurDTO utilisateurConnecte = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());

            if (utilisateurConnecte.getRole().equals(RoleDTO.MAITRE_DE_STAGE) && !utilisateurConnecte.getId().equals(idMDS)) {
                throw new AccessDeniedException("Access denied");
            }

            List<EtudiantDTO> etudiants = facadeGestionUtilisateurs.recupererEtudiantsMaitreDeStage(idMDS);
            return ResponseEntity.ok(etudiants);
        } catch (UtilisateurNonTrouveException e) {
            // Lever une exception avec un code 404 et un message détaillé si le maître de stage n'est pas trouvé
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Maître de stage avec l'ID " + idMDS + " non trouvé", e);
        } catch (IllegalArgumentException e) {
            // Gestion d'un ID invalide ou d'autres problèmes liés à la requête
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID du maître de stage invalide", e);
        } catch (AccessDeniedException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès interdit", e);
        } catch (Exception e) {
            // Gestion d'autres exceptions inattendues
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    /****** Reunions ******/

    // Créer une réunion
    @PostMapping("/reunion")
    public ResponseEntity<ReunionDTO> creerReunion(@RequestBody ReunionDTO reunionDTO) {
        try {
                ReunionDTO reunion = facadeGestionReunions.creerReunion(reunionDTO.getCommentaire(),
                        reunionDTO.getSujet(), reunionDTO.getProfesseur(), reunionDTO.getEtudiant(), reunionDTO.getLieu());
                return new ResponseEntity<>(reunion, HttpStatus.CREATED);
        } catch (ReunionDejaExistantException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une réunion avec le même sujet pour cet étudiant existe déjà.", e);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la création de la réunion", e);
        }
    }

    // Récupérer toutes les réunions planifiées pour un utilisateur spécifique
    @GetMapping("/{idutilisateur}/reunion/valide")
    public ResponseEntity<Collection<ReunionDTO>> getReunionsPlanifiees(@PathVariable("idutilisateur") String idutilisateur, Principal principal) {
        try {
            UtilisateurDTO utcon = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());
            if (!utcon.getId().equals(idutilisateur)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }
            // Récupérer les réunions planifiées pour l'utilisateur
            Collection<ReunionDTO> reunions = facadeGestionReunions.recupereReunionsPlanifiees(idutilisateur);
            return ResponseEntity.ok().body(reunions);

        } catch (ListeVideException e) {
            throw new ResponseStatusException(HttpStatus.NO_CONTENT, "La liste des réunions est vide.", e);
        }  catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Récupérer toutes les réunions en attente pour un utilisateur spécifique
    @GetMapping("/{idutilisateur}/reunion/attente")
    public ResponseEntity<Collection<ReunionDTO>> getReunionsEnAttente(@PathVariable("idutilisateur") String idutilisateur, Principal principal) {
        try {
            UtilisateurDTO utcon = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());
            if (!utcon.getId().equals(idutilisateur)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }
            Collection<ReunionDTO> reunions = facadeGestionReunions.recupereReunionsEnAttente(idutilisateur);
            return ResponseEntity.ok().body(reunions);
        } catch (ListeVideException e) {
            throw new ResponseStatusException(HttpStatus.NO_CONTENT, "La liste des réunions est vide.", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    // Récupérer l'historique des réunions pour un utilisateur spécifique
    @GetMapping("/{idutilisateur}/reunion/historique")
    public ResponseEntity<Collection<ReunionDTO>> getHistoriqueReunions(@PathVariable("idutilisateur") String idutilisateur, Principal principal) {
        try {
            UtilisateurDTO utcon = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());
            if (!utcon.getId().equals(idutilisateur)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }
            Collection<ReunionDTO> reunions = facadeGestionReunions.recupereHistoriqueReunions(idutilisateur);
            return ResponseEntity.ok().body(reunions);
        } catch (ListeVideException e) {
            throw new ResponseStatusException(HttpStatus.NO_CONTENT, "La liste des réunions est vide.", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    @GetMapping("/reunion/{id}")
    public ResponseEntity<ReunionDTO> getReunionById(@PathVariable String id, Principal principal) {
        try {
            String idUtilisateurConnecte = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName()).getId();
            ReunionDTO reu = facadeGestionReunions.getReunionById(id);
            boolean estLieALaReunion = idUtilisateurConnecte.equals(reu.getEtudiant().getId()) || idUtilisateurConnecte.equals(reu.getProfesseur().getId()) || idUtilisateurConnecte.equals(reu.getMaitreDeStage().getId()); // Maître de stage
            if (!estLieALaReunion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null); // Accès interdit
            }

            return ResponseEntity.ok().body(reu);


        } catch (ReunionNonTrouveException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réunion non trouvé.", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", e);
        }
    }

    //modification d'une réunion spécifique
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_PROFESSEUR') ")
    @PutMapping("/reunion/{id}")
    public ResponseEntity<ReunionDTO> modifierReunion(@PathVariable String id, @RequestBody ReunionDTO reunionDTO, Principal principal) {
        try {
            UtilisateurDTO user = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());
            ReunionDTO reu = facadeGestionReunions.getReunionById(id);
                if (reu.getProfesseur().getId().equals(user.getId())) {
                    ReunionDTO updatedReunion = facadeGestionReunions.modifierReunion(id, reunionDTO);
                    return ResponseEntity.ok(updatedReunion);
                } else return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            } catch (ReunionNonTrouveException e) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réunion non trouvée", e);
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données invalides", e);
            } catch (Exception e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la modification de la réunion", e);
            }

    }

    //supression d'une reunion
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_PROFESSEUR')")
    @DeleteMapping("/reunion/{id}")
    public ResponseEntity<Void> supprimerReunion(@PathVariable String id, Principal principal) {
            try {
                UtilisateurDTO user = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());
                ReunionDTO  reunionDTO = facadeGestionReunions.getReunionById(id);
                if (reunionDTO.getProfesseur().getId().equals(user.getId())) {
                    facadeGestionReunions.supprimerReunion(id);
                    return ResponseEntity.noContent().build();
                } else return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            } catch (ReunionNonTrouveException e) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réunion non trouvée", e);
            } catch (Exception e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la suppression de la réunion", e);
            }
    }

    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @PostMapping("/reunion/{id}/creneau")
    public ResponseEntity<ReunionDTO> ajouterCreneauReunion(@PathVariable String id, @RequestBody List<CreneauDTO> creneaux,Principal principal) {
        try {
            UtilisateurDTO user = facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());
            ReunionDTO reu = facadeGestionReunions.ajouterCreneauReunion(id, creneaux);
           if(reu.getEtudiant().getId().equals(user.getId())){
                return ResponseEntity.ok().body(reu);}
           else return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (ReunionNonTrouveException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La réunion avec l'ID fourni n'a pas été trouvée.", e);
        } catch (CreneauDejaExistantException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de l'ajout des créneaux.", e);
        }
    }

    @PreAuthorize("hasRole('ROLE_MAITRE_DE_STAGE') or hasRole('ROLE_ADMIN') or hasRole('ROLE_PROFESSEUR')")
    @PutMapping("/reunion/{idreu}/creneau")
    public ResponseEntity<ReunionDTO> validationCreneau(@PathVariable String idreu, @RequestBody List<CreneauDTO> creneaux, @RequestParam RoleDTO role,Principal principal) {
       try {
           UtilisateurDTO user= facadeGestionUtilisateurs.getUtilisateurByEmail(principal.getName());
           ReunionDTO reu= facadeGestionReunions.getReunionById(idreu);
           if( user.getId().equals(reu.getProfesseur().getId()) || user.getId().equals(reu.getMaitreDeStage().getId())) {
               ReunionDTO reunion = facadeGestionReunions.validerCreneau(idreu, role, creneaux);
               System.out.println("choix prof apres (normalement 0) :"+ reunion.getChoixProf().size());
               System.out.println("choix prof apres (normalement 0) :"+ reunion.getChoixMds().size());
                return ResponseEntity.ok().body(reunion);}
           else return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (ReunionNonTrouveException e) {
           throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réunion non trouvée", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la validation des créneaux.", e);
        }
    }
}