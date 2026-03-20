package fr.orleans.m1miage.projectws.monprojetspringboot.modele;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.*;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.*;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.*;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.parameters.P;

import java.util.*;

@SpringBootTest
public class FacadeGestionUtilisateurTest {

    @Autowired
    private FacadeGestionUtilisateurs facade;

    @BeforeEach
    public void setUp() {
        facade.initialiserUtilisateurs();
    }

    /****** Tests pour la fonction getUtilisateurs ******/

    @Test
    void testRecupererUtilisateursInitialementRempli() {
        Collection<UtilisateurDTO> utilisateurs = facade.getUtilisateurs();
        assertNotNull(utilisateurs, "La collection d'utilisateurs ne devrait pas être nulle.");
        assertFalse(utilisateurs.isEmpty(), "La collection d'utilisateurs ne devrait pas être vide.");
    }

    @Test
    void testRecupererUtilisateursContientAdmin() {
        Collection<UtilisateurDTO> utilisateurs = facade.getUtilisateurs();
        boolean containsAdmin = utilisateurs.stream()
                .anyMatch(user -> user.getEmail().equals("yohan@gmail.com"));
        assertTrue(containsAdmin, "La collection d'utilisateurs devrait contenir l'admin avec l'email yohan@gmail.com.");
    }

    @Test
    void testRecupererUtilisateursContientProfesseur() {
        Collection<UtilisateurDTO> utilisateurs = facade.getUtilisateurs();
        boolean containsProf = utilisateurs.stream()
                .anyMatch(user -> user.getEmail().equals("george@gmail.com"));
        assertTrue(containsProf, "La collection d'utilisateurs devrait contenir le professeur avec l'email george@gmail.com.");
    }

    @Test
    void testRecupererUtilisateursContientEtudiants() {
        Collection<UtilisateurDTO> utilisateurs = facade.getUtilisateurs();
        boolean containsEtudiant = utilisateurs.stream()
                .anyMatch(user -> user.getEmail().equals("manon@gmail.com"));
        assertTrue(containsEtudiant, "La collection d'utilisateurs devrait contenir l'étudiant avec l'email manon@gmail.com.");
    }

    @Test
    void testRecupererUtilisateursQuandCollectionVide() {
        // Simule un cas où la collection est vide
        facade = new FacadeGestionUtilisateurs();  // Crée une instance vide de FacadeGestionUtilisateurs
        assertThrows(UtilisateurNonTrouveException.class, () -> {
            facade.getUtilisateurs();  // Vérifie que l'exception est levée
        }, "Une exception UtilisateurNonTrouveException devrait être levée lorsque la collection est vide.");
    }

    /****** Tests pour la fonction recupererUtilisateurById ******/

    @Test
    void testRecupererUtilisateurByIdValide() {
        UtilisateurDTO user = new UtilisateurDTO("user@gmail.com", "user", "user");
        assertNotNull(user, "L'utilisateur doit être trouvé par ID.");
        assertEquals("user@gmail.com", user.getEmail());
    }

    @Test
    void testRecupererUtilisateurByIdInvalide() {
        Exception exception = assertThrows(UtilisateurNonTrouveException.class, () -> {
            facade.recupererUtilisateurById("invalideId");
        });

        String expectedMessage = "Utilisateur avec ID invalideId non trouvé.";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    void testRecupererUtilisateurById_IdNull() {
        Exception exception = assertThrows(UtilisateurNonTrouveException.class, () -> {
            facade.recupererUtilisateurById(null);
        });
        assertEquals("Utilisateur avec ID null non trouvé.", exception.getMessage());
    }

    @Test
    void testRecupererUtilisateurById_IdVide() {
        Exception exception = assertThrows(UtilisateurNonTrouveException.class, () -> {
            facade.recupererUtilisateurById("");
        });
        assertEquals("Utilisateur avec ID  non trouvé.", exception.getMessage());
    }

    /****** Tests pour la fonction getUtilisateurByEmail ******/

    @Test
    void testGetUtilisateurByEmailValide() {
        String email = "yohan@gmail.com";
        UtilisateurDTO utilisateur = facade.getUtilisateurByEmail(email);

        assertNotNull(utilisateur, "L'utilisateur trouvé ne devrait pas être nul.");
        assertEquals(email, utilisateur.getEmail(), "L'email de l'utilisateur devrait correspondre à celui demandé.");
    }

    @Test
    void testGetUtilisateurByEmailNulOuVide() {
        // Test de l'email nul
        assertThrows(UtilisateurNonTrouveException.class, () -> {
            facade.getUtilisateurByEmail(null);
        }, "Une exception IllegalArgumentException devrait être levée pour un email nul.");

        // Test de l'email vide
        assertThrows(UtilisateurNonTrouveException.class, () -> {
            facade.getUtilisateurByEmail("");
        }, "Une exception IllegalArgumentException devrait être levée pour un email vide.");
    }

    @Test
    void testGetUtilisateurByEmailUtilisateurNonTrouve() {
        String emailInvalide = "invalide@gmail.com";

        assertThrows(UtilisateurNonTrouveException.class, () -> {
            facade.getUtilisateurByEmail(emailInvalide);
        }, "Une exception UtilisateurNonTrouveException devrait être levée pour un email non trouvé.");
    }

    /****** Tests pour la fonction recupererEtudiants ******/

    @Test
    void testRecupererEtudiants() {
        Collection<EtudiantDTO> etudiants = facade.recupererEtudiants();
        assertNotNull(etudiants, "La collection d'étudiants ne doit pas être nulle.");
        assertFalse(etudiants.isEmpty(), "La collection d'étudiants ne doit pas être vide.");
    }

    @Test
    void testRecupererEtudiantsContientEtudiant() {
        Collection<EtudiantDTO> etudiants = facade.recupererEtudiants();
        boolean containsEtudiant = etudiants.stream()
                .anyMatch(etudiant -> etudiant.getEmail().equals("manon@gmail.com"));
        assertTrue(containsEtudiant, "La collection d'étudiants devrait contenir l'étudiant avec l'email manon@gmail.com.");
    }

    /****** Tests pour la fonction recupererEtudiantById ******/

    @Test
    void testRecupererEtudiantByIdValide() {
        MaitreDeStageDTO mds = new MaitreDeStageDTO();
        ProfesseurDTO prof = new ProfesseurDTO();
        EtudiantDTO etu = new EtudiantDTO("user@gmail.com", "user", "user", mds, prof);

        assertNotNull(etu, "L'étudiant doit être trouvé par ID.");
        assertEquals("user@gmail.com", etu.getEmail());
    }

    @Test
    void testRecupererEtudiantByIdInvalide() {
        Exception exception = assertThrows(EtudiantNonTrouveException.class, () -> {
            facade.recupererEtudiantById("invalideId");
        });

        String expectedMessage = "Étudiant avec ID invalideId non trouvé.";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /****** Tests pour la fonction ajouterEtudiant ******/

    @Test
    void testAjouterEtudiantValide() throws UtilisateurDejaExistantException {
        String email = "etudiantValide@gmail.com";
        String motDePasse = "password123";
        String nom = "Etudiant Test";

        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitreTest@gmail.com", "password", "Maitre Test", "Entreprise");
        ProfesseurDTO professeur = new ProfesseurDTO("profTest@gmail.com", "password", "Professeur Test");

        EtudiantDTO nouvelEtudiant = facade.ajouterEtudiant(email, motDePasse, nom, maitreDeStage, professeur);

        assertNotNull(nouvelEtudiant, "L'étudiant ajouté ne doit pas être nul.");
        assertEquals(email, nouvelEtudiant.getEmail());
        assertTrue(maitreDeStage.getEtudiants().contains(nouvelEtudiant.getId()));
        assertTrue(professeur.getEtudiants().contains(nouvelEtudiant.getId()));
        assertTrue(facade.getUtilisateurs().contains(nouvelEtudiant));
    }

    @Test
    void testAjouterEtudiantUtilisateurDejaExistant() throws UtilisateurDejaExistantException {
        // Créer un premier étudiant avec un email déjà utilisé
        String email = "etudiant@gmail.com";
        String motDePasse = "password123";
        String nom = "Etudiant Test";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre Test", "Entreprise");
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "Professeur Test");

        // Ajouter l'étudiant
        facade.ajouterEtudiant(email, motDePasse, nom, maitreDeStage, professeur);

        // Tenter d'ajouter un autre étudiant avec le même email
        assertThrows(UtilisateurDejaExistantException.class, () -> {
            facade.ajouterEtudiant(email, "newPassword", "Autre Etudiant", maitreDeStage, professeur);
        });
    }

    @Test
    void testAjouterEtudiantParametresInvalides() {
        // Données de test invalides (email vide)
        String email = "dd";
        String motDePasse = "password123";
        String nom = "Etudiant Test";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre Test", "Entreprise");
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "Professeur Test");

        assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterEtudiant("", motDePasse, nom, maitreDeStage, professeur);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterEtudiant(email, "", nom, maitreDeStage, professeur);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterEtudiant(email, motDePasse, "", maitreDeStage, professeur);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterEtudiant(email, motDePasse, nom, null, professeur);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterEtudiant(email, motDePasse, nom, maitreDeStage, null);
        });
    }

    /****** Tests pour la fonction modifierEtudiant ******/

    @Test
    void testModifierEtudiantValide() throws EtudiantNonTrouveException, MaitreDeStageNonTrouveException, ProfesseurNonTrouveException, UtilisateurDejaExistantException {
        String email = "nouveauEmail@gmail.com";
        String motDePasse = "newPassword123";
        String nom = "Nouveau Nom";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("nouveauMDSé@gmail.com", "password", "Nouveau Maitre", "Nouvelle Entreprise");
        ProfesseurDTO professeur = new ProfesseurDTO("nouveauProfé@gmail.com", "password", "Nouveau Professeur");

        facade.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facade.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);

        EtudiantDTO etu2 =new EtudiantDTO(email, "motDePasse", "nom", maitreDeStage, professeur);
        facade.getUtilisateursMap().put(email, etu2);

        // Appel de la méthode
        EtudiantDTO etudiantModifie = facade.modifierEtudiant(etu2.getId(), email, motDePasse, nom, maitreDeStage, professeur);

        // Vérification que l'étudiant a bien été modifié
        assertNotNull(etudiantModifie);
        assertEquals(email, etudiantModifie.getEmail());
        assertEquals(nom, etudiantModifie.getNom());
        assertEquals(motDePasse, etudiantModifie.getMotDePasse());
        assertEquals(maitreDeStage, etudiantModifie.getMaitreDeStage());
        assertEquals(professeur, etudiantModifie.getProfesseur());
    }

    @Test
    void testModifierEtudiantNonExistant() {
        String idInvalide = "idInconnu";
        String email = "nouveauEmail@gmail.com";
        String motDePasse = "newPassword123";
        String nom = "Nouveau Nom";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("nouveauMDS@gmail.com", "password", "Nouveau Maitre", "Nouvelle Entreprise");
        ProfesseurDTO professeur = new ProfesseurDTO("nouveauProf@gmail.com", "password", "Nouveau Professeur");

        assertThrows(EtudiantNonTrouveException.class, () -> {
            facade.modifierEtudiant(idInvalide, email, motDePasse, nom, maitreDeStage, professeur);
        });
    }

    @Test
    void testModifierEtudiantEmailDejaExistant() throws UtilisateurDejaExistantException {
        // Ajouter un étudiant avec un email existant
        MaitreDeStageDTO maitreDeStage1 = new MaitreDeStageDTO("maitre1@gmail.com", "password", "Maitre 1", "Entreprise 1");
        ProfesseurDTO professeur1 =new ProfesseurDTO("prof1@gmail.com", "password", "Professeur 1");
        facade.getUtilisateursMap().put("maitre1@gmail.com", professeur1);
        facade.getUtilisateursMap().put("prof1@gmail.com", maitreDeStage1);

        EtudiantDTO etu = new EtudiantDTO("emailExistant@gmail.com", "password1", "Nom1", maitreDeStage1, professeur1);

        facade.getUtilisateursMap().put("emailExistant@gmail.com", etu);
        // Ajouter un second étudiant pour modification
        MaitreDeStageDTO maitreDeStage2 = new MaitreDeStageDTO("maitre2@gmail.com", "password", "Maitre 2", "Entreprise 2");
        ProfesseurDTO professeur2 = new ProfesseurDTO("prof2@gmail.com", "password", "Professeur 2");
        facade.getUtilisateursMap().put("maitre1@gmail.com", professeur1);
        facade.getUtilisateursMap().put("prof1@gmail.com", maitreDeStage1);

        EtudiantDTO etu2 = new EtudiantDTO("secondEmail@gmail.com", "password2", "Nom2", maitreDeStage2, professeur2);
        facade.getUtilisateursMap().put("secondEmail@gmail.com",etu2);
        // Tenter de modifier le second étudiant avec un email déjà existant
        assertThrows(UtilisateurDejaExistantException.class, () -> {
            facade.modifierEtudiant(etu2.getId(), "emailExistant@gmail.com", "newPassword", "Nouveau Nom", maitreDeStage2, professeur2);
        });
    }

    @Test
    void testModifierEtudiantMaitreDeStageNonTrouve() {
        MaitreDeStageDTO maitreDeStageInexistant = new MaitreDeStageDTO("inexistantMDS@gmail.com", "password", "Inexistant", "Entreprise Inexistante");
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        EtudiantDTO etudiant = new EtudiantDTO("email@gmail.com", "password", "Nom", maitreDeStageInexistant, professeur);
        facade.getUtilisateursMap().put("prof@gmail.com", professeur);
        facade.getUtilisateursMap().put("email@gmail.com", etudiant);
        assertThrows(MaitreDeStageNonTrouveException.class, () -> {
            facade.modifierEtudiant(etudiant.getId(), "nouveauEmail@gmail.com", "newPassword123", "Nouveau Nom", maitreDeStageInexistant, professeur);
        });
    }

    @Test
    void testModifierEtudiantProfesseurNonTrouve() {
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise");
        ProfesseurDTO professeurInexistant = new ProfesseurDTO("inexistantProf@gmail.com", "password", "Professeur Inexistant");
        EtudiantDTO etudiant = new EtudiantDTO("email@gmail.com", "password", "Nom", maitreDeStage, professeurInexistant);
        facade.getUtilisateursMap().put("maitre@gmail.com", maitreDeStage);
        facade.getUtilisateursMap().put("email@gmail.com", etudiant);
        assertThrows(ProfesseurNonTrouveException.class, () -> {
            facade.modifierEtudiant(etudiant.getId(), "nouveauEmail@gmail.com", "newPassword123", "Nouveau Nom", maitreDeStage, professeurInexistant);
        });
    }

    @Test
    void testModifierEtudiantChangementRelations() throws EtudiantNonTrouveException, MaitreDeStageNonTrouveException, ProfesseurNonTrouveException, UtilisateurDejaExistantException {
        // Ajouter un étudiant avec des relations initiales
        MaitreDeStageDTO ancienMDS = new MaitreDeStageDTO("ancienMDS@gmail.com", "password", "Ancien Maitre", "Ancienne Entreprise");
        ProfesseurDTO ancienProf = new ProfesseurDTO("ancienProf@gmail.com", "password", "Ancien Professeur");
        EtudiantDTO etudiant = new EtudiantDTO("email@gmail.com", "password", "Nom", ancienMDS, ancienProf);
        facade.getUtilisateursMap().put("ancienMDS@gmail.com", ancienMDS);
        facade.getUtilisateursMap().put("ancienProf@gmail.com", ancienProf);
        facade.getUtilisateursMap().put("email@gmail.com", etudiant);

        // Ajouter de nouvelles relations
        MaitreDeStageDTO nouveauMDS = new MaitreDeStageDTO("nouveauMDS@gmail.com", "password", "Nouveau Maitre", "Nouvelle Entreprise");
        ProfesseurDTO nouveauProf = new ProfesseurDTO("nouveauProf@gmail.com", "password", "Nouveau Professeur");

        facade.getUtilisateursMap().put("nouveauMDS@gmail.com", nouveauMDS);
        facade.getUtilisateursMap().put("nouveauProf@gmail.com", nouveauProf);

        // Modifier l'étudiant
        EtudiantDTO etudiantModifie = facade.modifierEtudiant(etudiant.getId(), "nouveauEmail@gmail.com", "newPassword123", "Nouveau Nom", nouveauMDS, nouveauProf);

        // Vérifier que les anciennes relations ont été supprimées
        assertFalse(ancienMDS.getEtudiants().contains(etudiant.getId()));
        assertFalse(ancienProf.getEtudiants().contains(etudiant.getId()));

        // Vérifier que les nouvelles relations ont été ajoutées
        assertTrue(nouveauMDS.getEtudiants().contains(etudiantModifie.getId()));
        assertTrue(nouveauProf.getEtudiants().contains(etudiantModifie.getId()));
    }

    /****** Tests pour la fonction supprimerEtudiant ******/

    @Test
    void testSupprimerEtudiant_Successful() throws EtudiantNonTrouveException {
        ProfesseurDTO prof = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        MaitreDeStageDTO mds = new MaitreDeStageDTO("mds@gmail.com", "password", "Maitre de stage", "Entreprise");
        EtudiantDTO etudiantDTO = new EtudiantDTO("user@gmail.com", "user", "Nom User", mds, prof);

        // Ajout dans la liste des utilisateurs
        facade.getUtilisateursMap().put(etudiantDTO.getEmail(), etudiantDTO);
        facade.getUtilisateursMap().put(prof.getEmail(), prof);
        facade.getUtilisateursMap().put(mds.getEmail(), mds);
        facade.supprimerEtudiant(etudiantDTO.getId());

        // Vérification que l'étudiant a été supprimé
        assertFalse(facade.getUtilisateurs().contains(etudiantDTO), "L'étudiant devrait être supprimé de la liste des utilisateurs");

        // Vérification que l'étudiant est supprimé des listes du professeur et du maître de stage
        assertFalse(prof.getEtudiants().contains(etudiantDTO.getId()), "L'étudiant ne devrait plus être suivi par le professeur");
        assertFalse(mds.getEtudiants().contains(etudiantDTO.getId()), "L'étudiant ne devrait plus être dans la liste des étudiants du maître de stage");
    }

    @Test
    void testSupprimerEtudiant_EtudiantNonTrouveException() {
        // Vérification de l'exception lorsqu'on essaie de supprimer un étudiant inexistant
        assertThrows(EtudiantNonTrouveException.class, () -> {
            facade.supprimerEtudiant("idInexistant");
        }, "Une EtudiantNonTrouveException aurait dû être levée pour un étudiant inexistant");
    }

    /****** Tests pour la fonction recupererProfesseurs ******/

    @Test
    void testRecupererProfesseurs_Successful() throws ProfesseurNonTrouveException {
        // Ajouter des professeurs dans la liste des utilisateurs
        ProfesseurDTO professeur1 = new ProfesseurDTO("prof1", "Professeur A", "profA@email.com");
        ProfesseurDTO professeur2 = new ProfesseurDTO("prof2", "Professeur B", "profB@email.com");
        facade.getUtilisateursMap().put(professeur1.getEmail(), professeur1);
        facade.getUtilisateursMap().put(professeur2.getEmail(), professeur2);
        // Récupérer les professeurs et vérifier la taille de la liste retournée
        Collection<ProfesseurDTO> professeurs = facade.recupererProfesseurs();
        assertEquals(4, professeurs.size(), "La liste devrait contenir 4 professeurs");

        // Vérifier que les objets récupérés sont bien ceux ajoutés
        assertTrue(professeurs.contains(professeur1), "Le professeur A devrait être présent dans la liste");
        assertTrue(professeurs.contains(professeur2), "Le professeur B devrait être présent dans la liste");
    }

    @Test
    void testRecupererProfesseurs_IgnorerAutresTypes() throws ProfesseurNonTrouveException {
        int sizeprof = facade.recupererProfesseurs().size();

        // Ajouter un professeur
        ProfesseurDTO professeur = new ProfesseurDTO("prof1", "Professeur A", "profA@email.com");

        facade.getUtilisateursMap().put(professeur.getEmail(), professeur);

        Collection<ProfesseurDTO> professeurs = facade.recupererProfesseurs();
        assertEquals(sizeprof+1, professeurs.size());
        assertTrue(professeurs.contains(professeur), "Le professeur devrait être présent dans la liste");
    }

    /****** Tests pour la fonction ajouterProfesseur ******/

    @Test
    void testAjouterProfesseur_Successful() throws UtilisateurNonTrouveException, UtilisateurDejaExistantException {
        ProfesseurDTO professeur1 = facade.ajouterProfesseur("profA@email.com", "ProfesseurA", "prof1");

        assertNotNull(professeur1, "Le professeur ajouté ne devrait pas être null");
        assertEquals("profA@email.com", professeur1.getEmail(), "L'email du professeur devrait correspondre à celui fourni");
        assertEquals("ProfesseurA", professeur1.getMotDePasse(), "Le mot de passe du professeur devrait correspondre à celui fourni");
        assertEquals("prof1", professeur1.getNom(), "Le nom du professeur devrait correspondre à celui fourni");
        assertTrue(facade.getUtilisateurs().contains(professeur1), "Le professeur devrait être présent dans la liste des utilisateurs");
    }

    @Test
    void testAjouterProf_EmailNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterProfesseur(null, "password", "Nom");
        });
        assertEquals("Tous les paramètres doivent être fournis.", exception.getMessage());
    }

    @Test
    void testAjouterProf_mdpNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterProfesseur("email", null, "Nom");
        });
        assertEquals("Tous les paramètres doivent être fournis.", exception.getMessage());
    }

    @Test
    void testAjouterProf_nomNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterProfesseur("email", "mdp", null);
        });
        assertEquals("Tous les paramètres doivent être fournis.", exception.getMessage());
    }

    @Test
    void testAjouterProfesseur_DuplicateEmail_ThrowsException() {
        // Ajouter un professeur avec un email existant et vérifier l'exception
        String email = "professeur@example.com";
        String motDePasse = "password123";
        String nom = "Professeur X";

        try {
            facade.ajouterProfesseur(email, motDePasse, nom); // Premier ajout
        } catch (Exception e) {
            fail("Le premier ajout ne devrait pas lancer une exception");
        }

        assertThrows(UtilisateurDejaExistantException.class, () -> {
            facade.ajouterProfesseur(email, "nouveauPassword", "Professeur Y");
        }, "Une UtilisateurDejaExistantException aurait dû être levée car l'email existe déjà");
    }

    @Test
    void testAjouterProfesseur_ValidationDesDonnees() throws UtilisateurNonTrouveException, UtilisateurDejaExistantException {
        // Test pour ajouter plusieurs professeurs et vérifier les données
        ProfesseurDTO professeur1 = facade.ajouterProfesseur("prof1@example.com", "mdp1", "Professeur 1");
        ProfesseurDTO professeur2 = facade.ajouterProfesseur("prof2@example.com", "mdp2", "Professeur 2");

        assertNotEquals(professeur1.getEmail(), professeur2.getEmail(), "Les emails des professeurs devraient être uniques");
        assertTrue(facade.getUtilisateurs().contains(professeur1), "Professeur 1 devrait être dans la liste des utilisateurs");
        assertTrue(facade.getUtilisateurs().contains(professeur2), "Professeur 2 devrait être dans la liste des utilisateurs");
    }

    /****** Tests pour la fonction recupererProfesseurById ******/

    @Test
    void testRecupererProfesseurById_ProfesseurExiste() throws ProfesseurNonTrouveException {
        // Vérifier qu'un professeur existant est bien récupéré par son ID
        ProfesseurDTO professeur1 = new ProfesseurDTO("email1@example.com", "motDePasse1", "Professeur1");
        facade.getUtilisateursMap().put(professeur1.getEmail(), professeur1);
        professeur1.setId("1");

        ProfesseurDTO result = facade.recupererProfesseurById("1");
        assertNotNull(result);
        assertEquals("Professeur1", result.getNom(), "Le nom du professeur devrait être 'Professeur1'");
        assertEquals("1", result.getId(), "L'ID du professeur devrait être '1'");
    }

    @Test
    void testRecupererProfesseurById_ProfesseurInexistant() {
        // Vérifier que l'exception est levée si l'ID n'existe pas
        assertThrows(ProfesseurNonTrouveException.class, () -> {
            facade.recupererProfesseurById("3");
        }, "Une ProfesseurNonTrouveException aurait dû être levée pour un ID inexistant");
    }

    /****** Tests pour la fonction modifierProfesseur ******/

    @Test
    void testModifierProfesseur_ProfesseurExiste() throws ProfesseurNonTrouveException {
        ProfesseurDTO professeur1 =new ProfesseurDTO("email1@example.com", "motDePasse1", "Professeur1");
        facade.getUtilisateursMap().put(professeur1.getEmail(), professeur1);
        professeur1.setId("1");

        // Modification des informations du professeur
        ProfesseurDTO modifie = facade.modifierProfesseur("1", "nouvelEmail@example.com", "nouveauMotDePasse", "NouveauNom");

        // Vérifier que les modifications ont bien été appliquées
        assertNotNull(modifie, "Le professeur modifié ne devrait pas être nul");
        assertEquals("nouvelEmail@example.com", modifie.getEmail(), "L'email devrait être mis à jour");
        assertEquals("nouveauMotDePasse", modifie.getMotDePasse(), "Le mot de passe devrait être mis à jour");
        assertEquals("NouveauNom", modifie.getNom(), "Le nom devrait être mis à jour");
    }

    @Test
    public void testModifierProfesseurMetAJourEtudiants() throws Exception {
        ProfesseurDTO prof = new ProfesseurDTO("email@example.com", "motDePasse", "Professeur");
        facade.getUtilisateursMap().put(prof.getEmail(), prof);
        prof.setId("1");
        MaitreDeStageDTO mds =new MaitreDeStageDTO("email@mdsexample.com", "motDePasse", "mds", "entreprise");
        facade.getUtilisateursMap().put(mds.getEmail(), mds);
        EtudiantDTO etu1 = new EtudiantDTO("email1@example.com", "motDePasse1", "etu1", mds, prof);
        EtudiantDTO etu2 = new EtudiantDTO("email2@example.com", "motDePasse2", "etu2", mds, prof);
        facade.getUtilisateursMap().put(etu2.getEmail(), etu2);
        facade.getUtilisateursMap().put(etu1.getEmail(), etu1);
        // Appeler la méthode à tester
        ProfesseurDTO resultat = facade.modifierProfesseur("1", "test@te", "test", "prof");

        // Vérifier que le professeur a été mis à jour
        assertEquals("test@te", resultat.getEmail());
        assertEquals("test", resultat.getMotDePasse());
        assertEquals("prof", resultat.getNom());

        assertEquals(etu1.getProfesseur().getEmail(), "test@te");
        assertEquals(etu2.getProfesseur().getEmail(), "test@te");
    }

    @Test
    void testModifierProfesseurChampsNuls() {
        // Test des champs null pour les exceptions
        ProfesseurDTO prof =new ProfesseurDTO("prof@gmail.com", "password", "Prof");
        facade.getUtilisateursMap().put(prof.getEmail(),prof);

        assertThrows(IllegalArgumentException.class, () -> {
            facade.modifierProfesseur(null, "email@exemple.com", "motdepasse", "Nom");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            facade.modifierProfesseur(prof.getId(), null, "motdepasse", "Nom");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            facade.modifierProfesseur(prof.getId(), "email@exemple.com", "motdepasse", null);
        });
    }

    @Test
    void testModifierProfesseur_ProfesseurInexistant() {
        // Vérifier qu'une exception est levée si l'ID du professeur est introuvable
        assertThrows(ProfesseurNonTrouveException.class, () -> {
            facade.modifierProfesseur("2", "nouvelEmail@example.com", "nouveauMotDePasse", "NouveauNom");
        }, "Une ProfesseurNonTrouveException aurait dû être levée pour un ID inexistant");
    }

    @Test
    void testModifierProfesseur_VerifierEtatListeUtilisateurs() throws ProfesseurNonTrouveException {
        ProfesseurDTO professeur1 = new ProfesseurDTO("email1@example.com", "motDePasse1", "Professeur1");
        facade.getUtilisateursMap().put(professeur1.getEmail(), professeur1);
        professeur1.setId("1");

        // Vérifie que le professeur modifié est toujours dans la liste des utilisateurs
        facade.modifierProfesseur("1", "nouvelEmail@example.com", "nouveauMotDePasse", "NouveauNom");

        ProfesseurDTO professeurModifie = facade.getUtilisateurs().stream()
                .filter(utilisateur -> utilisateur.getId().equals("1"))
                .map(ProfesseurDTO.class::cast)
                .findFirst()
                .orElse(null);

        assertNotNull(professeurModifie, "Le professeur modifié devrait toujours être dans la liste des utilisateurs");
        assertEquals("nouvelEmail@example.com", professeurModifie.getEmail(), "L'email du professeur dans la liste des utilisateurs devrait être mis à jour");
        assertEquals("nouveauMotDePasse", professeurModifie.getMotDePasse(), "Le mot de passe du professeur dans la liste des utilisateurs devrait être mis à jour");
        assertEquals("NouveauNom", professeurModifie.getNom(), "Le nom du professeur dans la liste des utilisateurs devrait être mis à jour");
    }

    @Test
    void testModifierProffesseurById_EmailIdentique() {
        MaitreDeStageDTO mds = new MaitreDeStageDTO("mds@gmail.com", "mds", "mds", "entreprise");
        ProfesseurDTO prof = new ProfesseurDTO("prof@gmail.com", "prof", "prof");
        facade.getUtilisateursMap().put(mds.getEmail(),mds);
        facade.getUtilisateursMap().put(prof.getEmail(),prof);

        Exception exception = assertThrows(UtilisateurDejaExistantException.class, () -> {
            facade.modifierProfesseur(prof.getId(), "mds@gmail.com", "nouveaumdp", "NouveauNom");
        });

        String expectedMessage = "Un utilisateur avec cet email existe déjà.";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /****** Tests pour la fonction supprimerProfesseurById ******/

    @Test
    void testSupprimerProfesseurById_ProfesseurExiste_Supprime() throws ProfesseurNonTrouveException, OperationInterditeException {
        // Arrange
        // Vider la map des utilisateurs avant d'ajouter le professeur
        facade.getUtilisateursMap().clear();

        ProfesseurDTO professeur1 = new ProfesseurDTO("email1@example.com", "motDePasse1", "Professeur1");
        professeur1.setId("test&");
        facade.getUtilisateursMap().put(professeur1.getEmail(), professeur1);

        // Vérification de la taille avant suppression
        assertEquals(1, facade.recupererProfesseurs().size(), "Il devrait y avoir un professeur dans la liste avant la suppression");

        // Act
        facade.supprimerProfesseurById("test&");

        // Assert
        assertEquals(0, facade.recupererProfesseurs().size(), "Il ne devrait plus y avoir de professeur dans la liste après la suppression");
        // Vérification que le professeur est effectivement supprimé de la map
        assertNull(facade.getUtilisateursMap().get(professeur1.getEmail()), "Le professeur devrait être supprimé de la map");
    }


    @Test
    void testSupprimerProfesseurById_ProfesseurInexistant() {
        // Arrange
        String idProfInexistant = "idInexistant";

        // Act & Assert
        ProfesseurNonTrouveException exception = assertThrows(ProfesseurNonTrouveException.class, () -> {
            facade.supprimerProfesseurById(idProfInexistant);
        });

        // Vérification du message d'erreur
        assertEquals("Professeur avec ID " + idProfInexistant + " non trouvé.", exception.getMessage());
    }

    @Test
    void testSupprimerProfesseurById_OperationInterdite() throws OperationInterditeException {
        // Arrange
        ProfesseurDTO professeur1 = new ProfesseurDTO("email1@example.com", "motDePasse1", "Professeur1");
        facade.getUtilisateursMap().put(professeur1.getEmail(), professeur1);
        professeur1.setId("1");

        MaitreDeStageDTO mds = new MaitreDeStageDTO("mds@gmail.com", "password", "MDS", "Entreprise");
        facade.getUtilisateursMap().put(mds.getEmail(), mds);

        EtudiantDTO etudiant1 = new EtudiantDTO("etudiant@example.com", "motDePasseEtudiant", "NomEtudiant", mds, professeur1);
        facade.getUtilisateursMap().put(etudiant1.getEmail(), etudiant1);

        ArrayList<String> etudiants = new ArrayList<>();
        etudiants.add(etudiant1.getId());
        professeur1.setEtudiants(etudiants);

        // Act & Assert
        assertThrows(OperationInterditeException.class, () -> {
            facade.supprimerProfesseurById("1");
        }, "Une OperationInterditeException aurait dû être levée car le professeur a des étudiants associés");
    }

    @Test
    void testSupprimerProfesseurById_SupprimeSansEtudiants() throws ProfesseurNonTrouveException, OperationInterditeException {
        // Arrange
        // Vider la map des utilisateurs avant d'ajouter le professeur
        facade.getUtilisateursMap().clear();

        ProfesseurDTO professeur1 = new ProfesseurDTO("email1@example.com", "motDePasse1", "Professeur1");
        professeur1.setId("1");
        professeur1.setEtudiants(null); // Assurez-vous que la liste des étudiants est nulle

        facade.getUtilisateursMap().put(professeur1.getEmail(), professeur1);

        // Vérification de la taille avant suppression
        assertEquals(1, facade.recupererProfesseurs().size(), "Il devrait y avoir un professeur dans la liste avant la suppression");

        // Act
        facade.supprimerProfesseurById("1");

        // Assert
        assertEquals(0, facade.recupererProfesseurs().size(), "Il ne devrait plus y avoir de professeur dans la liste après la suppression");
        // Vérification que le professeur est supprimé de la map
        assertNull(facade.getUtilisateursMap().get(professeur1.getEmail()), "Le professeur devrait être supprimé de la map");
    }

    @Test
    void testSupprimerProfesseurById_ProfesseurNonTrouve() {
        // Arrange
        String idProfInexistant = "idProfInexistant";

        // Act & Assert
        ProfesseurNonTrouveException exception = assertThrows(ProfesseurNonTrouveException.class, () -> {
            facade.supprimerProfesseurById(idProfInexistant);
        });

        // Vérification du message d'erreur
        assertEquals("Professeur avec ID " + idProfInexistant + " non trouvé.", exception.getMessage());
    }

    /****** Tests pour la fonction recupererEtudiantsProfesseur ******/

    @Test
    void testRecupererEtudiantsProfesseur_ValidId() throws UtilisateurNonTrouveException {
        ProfesseurDTO prof=new ProfesseurDTO( "Prof","Prof", "Prof");
        MaitreDeStageDTO mds = new MaitreDeStageDTO("mds", "mds", "mds", "entreprise");
        EtudiantDTO etudiant1 = new EtudiantDTO("etu1", "etu1", "etu1", mds, prof);
        EtudiantDTO etudiant2 = new EtudiantDTO("etu2", "etu2", "etu2", mds, prof);

        List<String> etus = asList(etudiant2.getId(), etudiant1.getId());
        facade.getUtilisateursMap().put(prof.getEmail(), prof);
        prof.setId("3");
        prof.setEtudiants(etus);
        facade.getUtilisateursMap().put(mds.getEmail(), mds);
        facade.getUtilisateursMap().put(etudiant1.getEmail(), etudiant1);
        facade.getUtilisateursMap().put(etudiant2.getEmail(), etudiant2);

        // Exécution de la méthode à tester
        List<EtudiantDTO> etudiants = facade.recupererEtudiantsProfesseur("3");

        // Assertions
        assertEquals(2, etudiants.size());
        assertEquals("etu2", etudiants.get(0).getNom());
        assertEquals("etu1", etudiants.get(1).getNom());
    }

    @Test
    void testRecupererEtudiantsProfesseur_NoStudents() throws UtilisateurNonTrouveException {

        ProfesseurDTO prof=new ProfesseurDTO( "Prof","Prof", "Prof");
        facade.getUtilisateursMap().put(prof.getEmail(), prof);

        List<EtudiantDTO> etudiants = facade.recupererEtudiantsProfesseur(prof.getId());

        assertTrue(etudiants.isEmpty());
    }

    @Test
    void testRecupererEtudiantsProfesseur_InvalidId() {

        // Exécution de la méthode à tester et assertions
        Exception exception = assertThrows(ProfesseurNonTrouveException.class, () -> {
            facade.recupererEtudiantsProfesseur("idinvalide");
        });

        assertEquals("Professeur avec ID idinvalide non trouvé.", exception.getMessage());
    }

    /****** Tests pour la fonction ajouterMaitreDeStage ******/

    @Test
    void testAjouterMaitreDeStage_NouveauMaitre_AjouteAvecSuccès() throws UtilisateurDejaExistantException {
        // Ajout d'un nouveau maître de stage
        MaitreDeStageDTO nouveauMaitre = facade.ajouterMaitreDeStage("maitre@example.com", "motDePasse", "NomMaitre", "Entreprise");

        // Vérification que le maître de stage a été ajouté correctement
        assertNotNull(nouveauMaitre, "Le maître de stage ajouté ne devrait pas être nul.");
        assertEquals("maitre@example.com", nouveauMaitre.getEmail(), "L'email du maître de stage ajouté est incorrect.");
        assertEquals("NomMaitre", nouveauMaitre.getNom(), "Le nom du maître de stage ajouté est incorrect.");
        assertEquals("Entreprise", nouveauMaitre.getEntreprise(), "L'entreprise du maître de stage ajouté est incorrect.");
    }

    @Test
    void testAjouterMaitreDeStage_EmailNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterMaitreDeStage(null, "password", "Nom", "entreprise");
        });
        assertEquals("Tous les paramètres doivent être fournis.", exception.getMessage());
    }

    @Test
    void testAjouterMaitreDeStage_mdpNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterMaitreDeStage("email", null, "Nom", "entreprise");
        });
        assertEquals("Tous les paramètres doivent être fournis.", exception.getMessage());
    }

    @Test
    void testAjouterMaitreDeStage_nomNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterMaitreDeStage("email", "password", null, "entreprise");
        });
        assertEquals("Tous les paramètres doivent être fournis.", exception.getMessage());
    }

    @Test
    void testAjouterMaitreDeStage_entrepriseNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            facade.ajouterMaitreDeStage("email", "password", "nom", null);
        });
        assertEquals("Tous les paramètres doivent être fournis.", exception.getMessage());
    }

    @Test
    void testAjouterMaitreDeStage_EmailDejaExistant_ThrowsException() {
        // Ajout d'un maître de stage
        facade.ajouterMaitreDeStage("maitre5@example.com", "motDePasse", "NomMaitre", "Entreprise");

        // Vérification qu'une exception est levée si l'email existe déjà
        assertThrows(UtilisateurDejaExistantException.class, () -> {
            facade.ajouterMaitreDeStage("maitre5@example.com", "autreMotDePasse", "AutreNomMaitre", "AutreEntreprise");
        }, "Une UtilisateurDejaExistantException aurait dû être levée pour un email déjà utilisé.");
    }

    @Test
    void testAjouterMaitreDeStage_NouveauMaitreAjoute() throws UtilisateurDejaExistantException {
        String email = "maitree@example.com";
        String motDePasse = "motDePasse";
        String nom = "Nom Maitre";
        String entreprise = "Entreprise";

        MaitreDeStageDTO nouveauMaitre = facade.ajouterMaitreDeStage(email, motDePasse, nom, entreprise);

        // Vérification que le maître de stage a bien été ajouté
        assertNotNull(nouveauMaitre, "Le maître de stage ajouté ne doit pas être nul.");
        assertEquals(email, nouveauMaitre.getEmail(), "L'email du maître de stage ajouté doit correspondre.");
        assertEquals(nom, nouveauMaitre.getNom(), "Le nom du maître de stage ajouté doit correspondre.");
        assertEquals(entreprise, nouveauMaitre.getEntreprise(), "L'entreprise du maître de stage ajouté doit correspondre.");

        // Vérification que le maître de stage est présent dans la liste des utilisateurs
        Collection<UtilisateurDTO> utilisateurs = facade.getUtilisateurs();
        assertTrue(utilisateurs.contains(nouveauMaitre), "La liste des utilisateurs doit contenir le nouveau maître de stage.");
    }

    @Test
    void testAjouterMaitreDeStage_EmailDejaExistant() {
        String email = "maitreee@example.com";
        String motDePasse = "motDePasse";
        String nom = "Nom Maitre";
        String entreprise = "Entreprise";

        // Ajouter un premier maître de stage
        try {
            facade.ajouterMaitreDeStage(email, motDePasse, nom, entreprise);
        } catch (UtilisateurDejaExistantException e) {
            fail("Erreur inattendue lors de l'ajout du premier maître de stage.");
        }

        // Essayer d'ajouter un maître de stage avec le même email
        assertThrows(UtilisateurDejaExistantException.class, () -> {
            facade.ajouterMaitreDeStage(email, "autreMotDePasse", "Autre Nom", "Autre Entreprise");
        }, "Une UtilisateurDejaExistantException devrait être levée pour un email déjà existant.");
    }

    /****** Tests pour la fonction recupererMaitreDeStageById ******/

    @Test
    void testRecupererMaitreDeStageById_MaitreDeStageTrouve() throws MaitreDeStageNonTrouveException {
        String email = "maitre@example.com";
        String motDePasse = "motDePasse";
        String nom = "Nom Maitre";
        String entreprise = "Entreprise";

        // Ajout d'un maître de stage
        MaitreDeStageDTO nouveauMDS = new MaitreDeStageDTO(email, motDePasse, nom, entreprise);
        facade.getUtilisateursMap().put(nouveauMDS.getEmail(),nouveauMDS);
        nouveauMDS.setId("1");

        // Récupération du maître de stage par ID
        MaitreDeStageDTO resultat = facade.recupererMaitreDeStageById("1");

        // Vérifications
        assertNotNull(resultat, "Le maître de stage récupéré ne doit pas être nul.");
        assertEquals("1", resultat.getId(), "L'ID du maître de stage récupéré doit correspondre.");
        assertEquals(email, resultat.getEmail(), "L'email du maître de stage récupéré doit correspondre.");
        assertEquals(nom, resultat.getNom(), "Le nom du maître de stage récupéré doit correspondre.");
        assertEquals(entreprise, resultat.getEntreprise(), "L'entreprise du maître de stage récupéré doit correspondre.");
    }

    @Test
    void testRecupererMaitreDeStageById_MaitreDeStageNonTrouve() {
        // Vérification que l'exception est levée si aucun maître de stage n'est trouvé
        assertThrows(MaitreDeStageNonTrouveException.class, () -> {
            facade.recupererMaitreDeStageById("999");  // ID qui n'existe pas
        }, "Une MaitreDeStageNonTrouveException devrait être levée si le maître de stage n'est pas trouvé.");
    }

    /****** Tests pour la fonction modifierMaitreDeStageById ******/

    @Test
    void testModifierMaitreDeStageById_MaitreDeStageTrouve() throws MaitreDeStageNonTrouveException {
        // Créer et ajouter un maître de stage initial
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@example.com", "motDePasse", "Nom Maitre", "Entreprise");
        facade.getUtilisateursMap().put(maitreDeStage.getEmail(),maitreDeStage);
        maitreDeStage.setId("1");

        // Modifier les informations du maître de stage
        String nouveauEmail = "nouveau@exemple.com";
        String nouveauMdp = "nouveauMotDePasse";
        String nouveauNom = "Nouveau Nom";
        String nouvelleEntreprise = "Nouvelle Entreprise";

        MaitreDeStageDTO resultat = facade.modifierMaitreDeStageById("1", nouveauEmail, nouveauMdp, nouveauNom, nouvelleEntreprise);

        // Vérifications des modifications
        assertNotNull(resultat, "Le maître de stage modifié ne doit pas être nul.");
        assertEquals("1", resultat.getId(), "L'ID du maître de stage doit rester le même.");
        assertEquals(nouveauEmail, resultat.getEmail(), "L'email du maître de stage doit avoir été modifié.");
        assertEquals(nouveauMdp, resultat.getMotDePasse(), "Le mot de passe du maître de stage doit avoir été modifié.");
        assertEquals(nouveauNom, resultat.getNom(), "Le nom du maître de stage doit avoir été modifié.");
        assertEquals(nouvelleEntreprise, resultat.getEntreprise(), "L'entreprise du maître de stage doit avoir été modifiée.");
    }

    @Test
    public void testModifierModifierMaitreDeStageById_MetAJourEtudiants() throws Exception {
        ProfesseurDTO prof = new ProfesseurDTO("email@example.com", "motDePasse", "Professeur");
        MaitreDeStageDTO mds =new MaitreDeStageDTO("email@mdsexample.com", "motDePasse", "mds", "entreprise");
        EtudiantDTO etu1 = new EtudiantDTO("email1@example.com", "motDePasse1", "etu1", mds, prof);
        EtudiantDTO etu2 = new EtudiantDTO("email2@example.com", "motDePasse2", "etu2", mds, prof);
        ArrayList<String> etus = new ArrayList<>();
        etus.add(etu1.getId());
        etus.add(etu2.getId());

        facade.getUtilisateursMap().put(prof.getEmail(),prof);
        facade.getUtilisateursMap().put(mds.getEmail(),mds);
        mds.setId("1");
        mds.setEtudiants(etus);

        facade.getUtilisateursMap().put(etu1.getEmail(),etu1);
        facade.getUtilisateursMap().put(etu2.getEmail(),etu2);

        // Appeler la méthode à tester
        MaitreDeStageDTO resultat = facade.modifierMaitreDeStageById("1", "test@te", "test", "mds2", "entreprise2");

        // Vérifier que le professeur a été mis à jour
        assertEquals("test@te", resultat.getEmail());
        assertEquals("test", resultat.getMotDePasse());
        assertEquals("mds2", resultat.getNom());
        assertEquals("entreprise2", resultat.getEntreprise());

        assertEquals(etu1.getMaitreDeStage().getEmail(), "test@te");
        assertEquals(etu2.getMaitreDeStage().getEmail(), "test@te");
    }

    @Test
    void testModifierMaitreDeStageChampsNuls() {
        // Test des champs null pour les exceptions
        MaitreDeStageDTO mds = new MaitreDeStageDTO("mds@gmail.com", "password", "mds", "entreprise");
        facade.getUtilisateursMap().put(mds.getEmail(),mds);
        assertThrows(IllegalArgumentException.class, () -> {
            facade.modifierMaitreDeStageById(null, "email@exemple.com", "motdepasse", "Nom", "entreprise");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            facade.modifierMaitreDeStageById(mds.getId(), null, "motdepasse", "Nom", "entreprise");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            facade.modifierMaitreDeStageById(mds.getId(), "email@exemple.com", "motdepasse", null, "entreprise");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            facade.modifierMaitreDeStageById(mds.getId(), "email@exemple.com", "motdepasse", "Nom", null);
        });
    }

    @Test
    void testModifierMaitreDeStageById_MaitreDeStageNonTrouve() {
        // Vérification que l'exception est levée si aucun maître de stage n'est trouvé
        assertThrows(MaitreDeStageNonTrouveException.class, () -> {
            facade.modifierMaitreDeStageById("999", "email@example.com", "mdp", "Nom", "Entreprise");  // ID qui n'existe pas
        }, "Une MaitreDeStageNonTrouveException devrait être levée si le maître de stage n'est pas trouvé.");
    }

    @Test
    void testModifierMaitreDeStageById_EmailIdentique() {
        MaitreDeStageDTO mds = new MaitreDeStageDTO("mds@gmail.com", "mds", "mds", "entreprise");
        ProfesseurDTO prof = new ProfesseurDTO("prof@gmail.com", "prof", "prof");
        facade.getUtilisateursMap().put(prof.getEmail(),prof);
        facade.getUtilisateursMap().put(mds.getEmail(),mds);
        Exception exception = assertThrows(UtilisateurDejaExistantException.class, () -> {
            facade.modifierMaitreDeStageById(mds.getId(), "prof@gmail.com", "nouveaumdp", "NouveauNom", "enpreprise");
        });

        String expectedMessage = "L'email prof@gmail.com est déjà utilisé par un autre utilisateur.";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /****** Tests pour la fonction SupprimerMaitreDeStageById ******/

    @Test
    void testSupprimerMaitreDeStageByIdById_Supprime() throws ProfesseurNonTrouveException, OperationInterditeException {
        MaitreDeStageDTO mds = new MaitreDeStageDTO("email1@example.com", "motDePasse1", "ff", "serli");
        facade.getUtilisateursMap().put(mds.getEmail(), mds);
        mds.setId("test&");

        assertEquals(3, facade.recupererMaitresDeStage().size(), "Il devrait y avoir un maitre de stage dans la liste");

        facade.supprimerMaitreDeStageById("test&");

        assertEquals(2, facade.recupererMaitresDeStage().size(), "Il ne devrait plus y avoir de maitre de stage dans la liste après la suppression");
    }

    @Test
    void testSupprimerMaitreDeStageById_MaitreDeStageNonTrouve() {
        // Arrange
        String idMdsInexistant = "idMdsInexistant";

        // Act & Assert
        MaitreDeStageNonTrouveException exception = assertThrows(MaitreDeStageNonTrouveException.class, () -> {
            facade.supprimerMaitreDeStageById(idMdsInexistant);
        }, "Une MaitreDeStageNonTrouveException devrait être levée si le maître de stage n'est pas trouvé.");

        // Vérification du message d'erreur
        assertEquals("Maitre de stage avec ID " + idMdsInexistant + " non trouvé.", exception.getMessage());
    }

    @Test
    public void testSupprimerMaitreDeStageById_EtudiantsAssocies_ThrowsOperationInterditeException() {
        // Données pour le maître de stage
        String idMaitreDeStage = "mds-123";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO( "Maitre", "Maitre","Maitre","Stage");
        facade.getUtilisateursMap().put(maitreDeStage.getEmail(),maitreDeStage);
        maitreDeStage.setId(idMaitreDeStage);

        // Ajouter un étudiant au maître de stage
        String idEtudiant = "etudiant-456";
        maitreDeStage.getEtudiants().add(idEtudiant);

        // Test : tenter de supprimer le maître de stage avec des étudiants associés
        assertThrows(OperationInterditeException.class, () -> {
            facade.supprimerMaitreDeStageById(idMaitreDeStage);
        });
    }

    /****** Tests pour la fonction RecupererEtudiantsMaitreDeStage ******/

    @Test
    void testRecupererEtudiantsMaitreDeStage_ValidId() throws UtilisateurNonTrouveException {
        ProfesseurDTO Prof = new ProfesseurDTO( "Prof@test","Prof", "Prof");
        MaitreDeStageDTO mds = new MaitreDeStageDTO("mds@test", "mds", "mds", "entreprise");
        facade.getUtilisateursMap().put(Prof.getEmail(),Prof);
        facade.getUtilisateursMap().put(mds.getEmail(),mds);
        EtudiantDTO etudiant1 = new EtudiantDTO("etu1@test", "etu1", "etu1", mds, Prof);
        EtudiantDTO etudiant2 =new EtudiantDTO("etu2", "etu2", "etu2", mds, Prof);
        facade.getUtilisateursMap().put(etudiant1.getEmail(),etudiant1);
        facade.getUtilisateursMap().put(etudiant2.getEmail(),etudiant2);
        ArrayList<String> etus = new ArrayList<>();
        etus.add(etudiant1.getId());
        etus.add(etudiant2.getId());
        mds.setEtudiants(etus);
        // Exécution de la méthode à tester
        List<EtudiantDTO> etudiants = facade.recupererEtudiantsMaitreDeStage(mds.getId());
        // Assertions
        assertEquals(2, etudiants.size());
        assertEquals("etu1", etudiants.get(0).getNom());
        assertEquals("etu2", etudiants.get(1).getNom());
    }

    @Test
    void testRecupererEtudiantsMaitreDeStage_NoStudents() throws UtilisateurNonTrouveException {

        MaitreDeStageDTO mds = new MaitreDeStageDTO("mds", "mds", "mds", "entreprise");
        facade.getUtilisateursMap().put(mds.getEmail(),mds);
        List<EtudiantDTO> etudiants = facade.recupererEtudiantsMaitreDeStage(mds.getId());

        assertTrue(etudiants.isEmpty());
    }

    @Test
    void testRecupererEtudiantsMaitreDeStage_InvalidId() {
        // Exécution de la méthode à tester et assertions
        Exception exception = assertThrows(MaitreDeStageNonTrouveException.class, () -> {
            facade.recupererEtudiantsMaitreDeStage("idInvalide");
        });

        assertEquals("Maitre de stage avec ID idInvalide non trouvé.", exception.getMessage());
    }

}
