package fr.orleans.m1miage.projectws.monprojetspringboot.modele;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.*;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.method.P;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class FacadeGestionReunionsTest {

    @InjectMocks
    private FacadeGestionReunions facadeGestionReunions;

    @Autowired
    private FacadeGestionUtilisateurs facadeGestionUtilisateurs;

    @BeforeEach
    void setUp() throws IllegalAccessException, NoSuchFieldException {
        MockitoAnnotations.openMocks(this);
        facadeGestionReunions = new FacadeGestionReunions();
        Field facadeField = FacadeGestionReunions.class.getDeclaredField("facadeGestionUtilisateurs");
        facadeField.setAccessible(true);
        facadeField.set(facadeGestionReunions, facadeGestionUtilisateurs);
        facadeGestionReunions.initReunions();
        facadeGestionUtilisateurs.initialiserUtilisateurs();
    }

    @Test
    void testRecupereReunionsPlanifiees_UtilisateurSansReunions(){
        ProfesseurDTO nouveauProfesseur = new ProfesseurDTO("nouveau@gmail.com", "password", "Nouveau Professeur");
        facadeGestionUtilisateurs.getUtilisateursMap().put(nouveauProfesseur.getEmail(),nouveauProfesseur);
        Collection<ReunionDTO> reunionsPlanifiees = facadeGestionReunions.recupereReunionsPlanifiees(nouveauProfesseur.getId());
        assertNotNull(reunionsPlanifiees, "La collection de réunions planifiées ne doit pas être nulle, même si l'utilisateur n'a pas de réunions.");
        assertTrue(reunionsPlanifiees.isEmpty(), "La collection de réunions planifiées doit être vide pour un utilisateur sans réunions.");
    }

    @Test
    void testRecupereReunionsPlanifiees_UtilisateurNonTrouveException(){
        String idUtilisateurInexistant = "id_inexistant";
        assertThrows(UtilisateurNonTrouveException.class, () -> {
            facadeGestionReunions.recupereReunionsPlanifiees(idUtilisateurInexistant);
        }, "Une UtilisateurNonTrouveException aurait dû être lancée car l'utilisateur n'existe pas.");
    }

    @Test
    void testRecupereReunionsEnAttente_ProfesseurAvecReunionsEnAttente() throws UtilisateurNonTrouveException{
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("mds_jane@gmail.com", "password", "MaitreDeStageJane", "EntrepriseA");
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "ProfesseurA");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "password", "EtudiantA", maitreDeStage, professeur);

        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(),maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(),professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(),etudiant);

        ReunionDTO reunionEnAttente = new ReunionDTO("Discussion en attente", "Sujet de réunion en attente", professeur, etudiant, "Salle 101 - Batiment B");
        reunionEnAttente.setEtat(EtatReunion.ATTENTE_VALIDATION);
        CreneauDTO creneauEnAttente = new CreneauDTO(LocalDateTime.of(2024, 12, 25, 14, 0));
        reunionEnAttente.setCreneaux(Collections.singletonList(creneauEnAttente));
        facadeGestionReunions.getReunionsMap().put(reunionEnAttente.getSujet(), reunionEnAttente);

        Collection<ReunionDTO> reunionsEnAttente = facadeGestionReunions.recupereReunionsEnAttente(professeur.getId());

        assertNotNull(reunionsEnAttente, "La collection de réunions en attente ne doit pas être nulle.");
        assertFalse(reunionsEnAttente.isEmpty(), "La collection de réunions en attente ne doit pas être vide.");
        assertEquals(1, reunionsEnAttente.size(), "La collection de réunions en attente doit contenir exactement 1 réunion.");

        ReunionDTO reunionTrouvee = reunionsEnAttente.stream().findFirst().orElse(null);
        assertNotNull(reunionTrouvee, "La réunion en attente doit être présente.");
        assertEquals("Sujet de réunion en attente", reunionTrouvee.getSujet(), "Le sujet de la réunion en attente ne correspond pas.");
        assertEquals(EtatReunion.ATTENTE_VALIDATION, reunionTrouvee.getEtat(), "L'état de la réunion doit être ATTENTE_VALIDATION.");
        assertEquals("Salle 101 - Batiment B", reunionTrouvee.getLieu(), "Le lieu de la réunion ne correspond pas.");
    }

    @Test
    void testRecupereReunionsEnAttente_UtilisateurSansReunionsEnAttente()throws UtilisateurNonTrouveException{

        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("mds_marie@gmail.com", "password", "MaitreDeStageMarie", "EntrepriseB");
        ProfesseurDTO professeur = new ProfesseurDTO("professeurSansReunions@gmail.com", "password", "ProfesseurSansReunions");
        EtudiantDTO etudiant = new EtudiantDTO("etudiantSansReunions@gmail.com", "password", "EtudiantSansReunions", maitreDeStage, professeur);

        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        ReunionDTO reunionValidee = new ReunionDTO("Réunion validée", "Sujet de réunion validée", professeur, etudiant, "Salle 102 - Batiment B");
        reunionValidee.setEtat(EtatReunion.VALIDEE);
        reunionValidee.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 11, 10, 10, 0))));

        ReunionDTO reunionPassee = new ReunionDTO("Réunion passée", "Sujet de réunion passée", professeur, etudiant, "Salle 103 - Batiment C");
        reunionPassee.setEtat(EtatReunion.PASSEE);
        reunionPassee.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 9, 15, 15, 0))));

        facadeGestionReunions.getReunionsMap().put(reunionValidee.getSujet(), reunionValidee);
        facadeGestionReunions.getReunionsMap().put(reunionPassee.getSujet(), reunionPassee);

        Collection<ReunionDTO> reunionsEnAttente = facadeGestionReunions.recupereReunionsEnAttente(professeur.getId());

        assertNotNull(reunionsEnAttente, "La collection de réunions en attente ne doit pas être nulle.");
        assertTrue(reunionsEnAttente.isEmpty(), "La collection de réunions en attente doit être vide pour l'utilisateur sans réunions en attente.");
    }

    @Test
    void testRecupereReunionsEnAttente_UtilisateurNonTrouveException(){
    
        String idUtilisateurInconnu = "inexistant-id";

        assertThrows(UtilisateurNonTrouveException.class, () -> {
            facadeGestionReunions.recupereReunionsEnAttente(idUtilisateurInconnu);
        }, "Une UtilisateurNonTrouveException aurait dû être lancée car l'utilisateur est introuvable.");
    }
    @Test
    void testRecupereReunionsEnAttente_UtilisateurInexistant() {
        String idInexistant = "id_invalide";

        UtilisateurNonTrouveException exception = assertThrows(UtilisateurNonTrouveException.class,
                () -> facadeGestionReunions.recupereReunionsEnAttente(idInexistant),
                "Une exception UtilisateurNonTrouveException aurait dû être levée.");

        assertEquals("Utilisateur avec ID id_invalide non trouvé.", exception.getMessage(), "Le message d'erreur de l'exception ne correspond pas.");
    }

    @Test
    void testRecupereHistoriqueReunions_UtilisateurAvecReunionsPassees(){
        
        MaitreDeStageDTO maitreDeStageBob = new MaitreDeStageDTO("mds_bob@gmail.com", "password", "MaitreDeStageBob", "EntrepriseX");
        ProfesseurDTO professeurGeorge = new ProfesseurDTO("george@gmail.com", "password", "George");
        EtudiantDTO bob = new EtudiantDTO("bob@gmail.com", "password", "Bob", maitreDeStageBob, professeurGeorge);

        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStageBob.getEmail(), maitreDeStageBob);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeurGeorge.getEmail(), professeurGeorge);
        facadeGestionUtilisateurs.getUtilisateursMap().put(bob.getEmail(), bob);

        ReunionDTO reunion1 = new ReunionDTO(
                "Réunion sur le projet terminé",
                "Discussion sur les résultats du projet",
                professeurGeorge,
                bob,
                "Salle 101 - Batiment A"
        );
        reunion1.setEtat(EtatReunion.PASSEE);
        reunion1.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 8, 20, 14, 0))));

        ReunionDTO reunion2 = new ReunionDTO(
                "Soutenance finale",
                "Discussion sur la soutenance finale",
                professeurGeorge,
                bob,
                "Salle 202 - Batiment B"
        );
        reunion2.setEtat(EtatReunion.PASSEE);
        reunion2.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 9, 10, 10, 0))));

        facadeGestionReunions.getReunionsMap().put(reunion1.getSujet(), reunion1);
        facadeGestionReunions.getReunionsMap().put(reunion2.getSujet(), reunion2);

        Collection<ReunionDTO> historiqueReunions = null;
        try {
            historiqueReunions = facadeGestionReunions.recupereHistoriqueReunions(professeurGeorge.getId());
        } catch (UtilisateurNonTrouveException e) {
            fail("L'utilisateur ne devrait pas être introuvable.");
        }

        assertNotNull(historiqueReunions, "La collection de l'historique des réunions ne doit pas être nulle.");
        assertEquals(2, historiqueReunions.size(), "La collection de l'historique des réunions doit contenir exactement 2 réunions passées.");

        for (ReunionDTO reunion : historiqueReunions) {
            assertEquals(EtatReunion.PASSEE, reunion.getEtat(), "Chaque réunion récupérée devrait avoir l'état 'PASSEE'.");
        }

        assertTrue(historiqueReunions.contains(reunion1), "L'historique des réunions doit contenir la réunion 'Réunion sur le projet terminé'.");
        assertTrue(historiqueReunions.contains(reunion2), "L'historique des réunions doit contenir la réunion 'Soutenance finale'.");
    }

    @Test
    void testRecupereHistoriqueReunions_UtilisateurSansReunionsPassees(){
      
        MaitreDeStageDTO maitreDeStageJean = new MaitreDeStageDTO("mds_jean@gmail.com", "password", "MaitreDeStageJean", "EntrepriseY");
        ProfesseurDTO professeurLea = new ProfesseurDTO("lea@gmail.com", "password", "Lea");
        EtudiantDTO jean = new EtudiantDTO("jean@gmail.com", "password", "Jean", maitreDeStageJean, professeurLea);

       
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStageJean.getEmail(), maitreDeStageJean);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeurLea.getEmail(), professeurLea);
        facadeGestionUtilisateurs.getUtilisateursMap().put(jean.getEmail(), jean);

        ReunionDTO reunion1 = new ReunionDTO(
                "Réunion en cours",
                "Discussion sur le projet en cours",
                professeurLea,
                jean,
                "Salle 105 - Batiment A"
        );
        reunion1.setEtat(EtatReunion.ATTENTE_VALIDATION);
        reunion1.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 11, 15, 10, 0))));

        ReunionDTO reunion2 = new ReunionDTO(
                "Réunion planifiée",
                "Préparation de la présentation finale",
                professeurLea,
                jean,
                "Salle 203 - Batiment B"
        );
        reunion2.setEtat(EtatReunion.VALIDEE);
        reunion2.setCreneaux(Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 12, 10, 14, 0))));

        facadeGestionReunions.getReunionsMap().put(reunion1.getSujet(), reunion1);
        facadeGestionReunions.getReunionsMap().put(reunion2.getSujet(), reunion2);

       
        Collection<ReunionDTO> historiqueReunions = null;
        try {
            historiqueReunions = facadeGestionReunions.recupereHistoriqueReunions(professeurLea.getId());
        } catch (UtilisateurNonTrouveException e) {
            fail("L'utilisateur ne devrait pas être introuvable.");
        }

       
        assertNotNull(historiqueReunions, "La collection de l'historique des réunions ne doit pas être nulle.");
        assertTrue(historiqueReunions.isEmpty(), "La collection de l'historique des réunions doit être vide pour l'utilisateur sans réunions passées.");
    }

    @Test
    void testRecupereHistoriqueReunions_UtilisateurNonTrouveException(){
        String utilisateurInexistantId = "utilisateur_inexistant_id";

        
        assertThrows(UtilisateurNonTrouveException.class, () -> {
            facadeGestionReunions.recupereHistoriqueReunions(utilisateurInexistantId);
        }, "Une UtilisateurNonTrouveException aurait dû être lancée car l'utilisateur avec l'ID spécifié est introuvable.");
    }

    @Test
    void testCreerReunion_ArgumentsValides_ReunionCreeeAvecSucces(){
       
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "ProfesseurNom");
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "MaitreNom", "EntrepriseX");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "password", "EtudiantNom", maitreDeStage, professeur);

        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(),professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(),maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(),etudiant);

        String commentaire = "Commentaire de la réunion";
        String sujet = "Sujet de la réunion";
        String lieu = "Salle 101 - Batiment A";

        
        ReunionDTO reunionCree = null;
        try {
            reunionCree = facadeGestionReunions.creerReunion(commentaire, sujet, professeur, etudiant, lieu);
        } catch (Exception e) {
            fail("Aucune exception ne devrait être lancée lors de la création d'une réunion avec des arguments valides.");
        }

        
        assertNotNull(reunionCree, "La réunion créée ne doit pas être nulle.");
        assertEquals(commentaire, reunionCree.getCommentaire(), "Le commentaire de la réunion créée ne correspond pas.");
        assertEquals(sujet, reunionCree.getSujet(), "Le sujet de la réunion créée ne correspond pas.");
        assertEquals(professeur.getId(), reunionCree.getProfesseur().getId(), "Le professeur de la réunion créée ne correspond pas.");
        assertEquals(etudiant.getId(), reunionCree.getEtudiant().getId(), "L'étudiant de la réunion créée ne correspond pas.");
        assertEquals(lieu, reunionCree.getLieu(), "Le lieu de la réunion créée ne correspond pas.");

        
        Collection<ReunionDTO> reunions = facadeGestionReunions.getReunions();
        assertTrue(reunions.contains(reunionCree), "La liste des réunions doit contenir la réunion nouvellement créée.");
    }

    @Test
    void testCreerReunion_CommentaireNull_IllegalArgumentException(){
      
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "ProfesseurNom");
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "MaitreNom", "EntrepriseX");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "password", "EtudiantNom", maitreDeStage, professeur);

        
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        String sujet = "Sujet de la réunion";
        String lieu = "Salle 101 - Batiment A";
        String commentaire = null; 

        assertThrows(IllegalArgumentException.class, () -> {
            facadeGestionReunions.creerReunion(commentaire, sujet, professeur, etudiant, lieu);
        }, "Une IllegalArgumentException aurait dû être lancée car le commentaire est null.");
    }

    @Test
    void testCreerReunion_SujetNull_IllegalArgumentException(){
        // Arrange : Préparation des données nécessaires pour créer une réunion
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "ProfesseurNom");
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "MaitreNom", "EntrepriseX");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "password", "EtudiantNom", maitreDeStage, professeur);

        // Ajouter les utilisateurs à la liste des utilisateurs de facadeGestionUtilisateurs
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        String commentaire = "Ceci est un commentaire de test";
        String sujet = null;
        String lieu = "Salle 101 - Batiment A";

        assertThrows(IllegalArgumentException.class, () -> {
            facadeGestionReunions.creerReunion(commentaire, sujet, professeur, etudiant, lieu);
        }, "Une IllegalArgumentException aurait dû être lancée car le sujet est null.");

    }

    @Test
    void testCreerReunion_LieuNull_IllegalArgumentException(){
        
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "ProfesseurNom");
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "MaitreNom", "EntrepriseX");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "password", "EtudiantNom", maitreDeStage, professeur);

        
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        String commentaire = "Ceci est un commentaire de test";
        String sujet = "Sujet de la réunion";
        String lieu = null; 

       
        assertThrows(IllegalArgumentException.class, () -> {
            facadeGestionReunions.creerReunion(commentaire, sujet, professeur, etudiant, lieu);
        }, "Une IllegalArgumentException aurait dû être lancée car le lieu est null.");
    }

    @Test
    void testCreerReunion_ReunionDejaExistante_ReunionDejaExistantException(){
       
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "ProfesseurNom");
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "MaitreNom", "EntrepriseX");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "password", "EtudiantNom", maitreDeStage, professeur);

        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        String commentaire = "Commentaire de test";
        String sujet = "Sujet déjà existant";
        String lieu = "Salle 101";

        ReunionDTO reunionExistante = new ReunionDTO(commentaire, sujet, professeur, etudiant, lieu);
        facadeGestionReunions.getReunionsMap().put(reunionExistante.getSujet(), reunionExistante);

        assertThrows(ReunionDejaExistantException.class, () -> {
            facadeGestionReunions.creerReunion(commentaire, sujet, professeur, etudiant, lieu);
        }, "Une ReunionDejaExistantException aurait dû être lancée car une réunion avec le même sujet pour cet étudiant existe déjà.");
    }

    @Test
    void testGetReunionById_ReunionExiste_ReunionRecupereeAvecSucces(){
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "ProfesseurNom");
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("maitre@gmail.com", "password", "MaitreNom", "EntrepriseX");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "password", "EtudiantNom", maitreDeStage, professeur);
        
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        String commentaire = "Commentaire pour la réunion";
        String sujet = "Sujet de la réunion";
        String lieu = "Salle 101";

        ReunionDTO reunionCree = new ReunionDTO(commentaire, sujet, professeur, etudiant, lieu);
        String reunionId = reunionCree.getId(); 
        facadeGestionReunions.getReunionsMap().put(reunionCree.getSujet(), reunionCree);
        
        ReunionDTO reunionRecuperee = null;
        try {
            reunionRecuperee = facadeGestionReunions.getReunionById(reunionId);
        } catch (ReunionNonTrouveException e) {
            fail("La réunion devrait être trouvée, mais une exception a été lancée.");
        }

        assertNotNull(reunionRecuperee, "La réunion récupérée ne doit pas être nulle.");
        assertEquals(reunionId, reunionRecuperee.getId(), "L'ID de la réunion récupérée doit correspondre à celui demandé.");
        assertEquals(sujet, reunionRecuperee.getSujet(), "Le sujet de la réunion récupérée doit correspondre au sujet initial.");
        assertEquals(lieu, reunionRecuperee.getLieu(), "Le lieu de la réunion récupérée doit correspondre au lieu initial.");
        assertEquals(commentaire, reunionRecuperee.getCommentaire(), "Le commentaire de la réunion récupérée doit correspondre au commentaire initial.");
        assertEquals(professeur.getId(), reunionRecuperee.getProfesseur().getId(), "Le professeur associé doit être le même.");
        assertEquals(etudiant.getId(), reunionRecuperee.getEtudiant().getId(), "L'étudiant associé doit être le même.");
    }

    @Test
    void testGetReunionById_ReunionNonTrouveException(){
        String idInexistant = "reunion-inexistante-id";
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.getReunionById(idInexistant);
        }, "Une ReunionNonTrouveException aurait dû être lancée car la réunion n'existe pas.");
    }


    @Test
    void testAjouterCreneauReunion_CreneauxValides_AjoutAvecSucces() {
        // Création de la réunion
        String idReunion = "id_reunion_existante";
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        EtudiantDTO etudiant = new EtudiantDTO("etu@gmail.com", "password", "Etudiant", new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise"), professeur);
        ReunionDTO reunion = new ReunionDTO("Sujet de la réunion", "Description de la réunion", professeur, etudiant, "Salle 1");
        CreneauDTO creneauInitial = new CreneauDTO(LocalDateTime.of(2025, 12, 25, 10, 0));
        reunion.setCreneaux(Collections.singletonList(creneauInitial));
        reunion.setId(idReunion);

        // Ajout de la réunion dans la gestion
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);

        // Liste des nouveaux créneaux
        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        CreneauDTO cr3 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 5, 0));

        List<CreneauDTO> nouveauxCreneaux = new ArrayList<>();
        nouveauxCreneaux.add(cr1);
        nouveauxCreneaux.add(cr2);
        nouveauxCreneaux.add(cr3);

        // Ajouter les créneaux à la réunion
        facadeGestionReunions.ajouterCreneauReunion(idReunion, nouveauxCreneaux);

        // Vérification de l'état et des créneaux
        ReunionDTO reunionApresAjout = facadeGestionReunions.getReunionById(idReunion);
        assertNotNull(reunionApresAjout);
        assertEquals(EtatReunion.ATTENTE_VALIDATION, reunionApresAjout.getEtat());
        assertEquals(4, reunionApresAjout.getCreneaux().size()); // 1 créneau initial + 3 nouveaux créneaux
        assertTrue(reunionApresAjout.getCreneaux().containsAll(nouveauxCreneaux));
    }

    @Test
    void testAjouterCreneauReunion_ReunionNonTrouve_ReunionNonTrouveException(){
        String idReunionInexistant = "id_reunion_inexistante";
        List<CreneauDTO> creneauxAAjouter = Arrays.asList(
                new CreneauDTO(LocalDateTime.of(2024, 12, 20, 9, 0)),
                new CreneauDTO(LocalDateTime.of(2024, 12, 20, 14, 0))
        );
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.ajouterCreneauReunion(idReunionInexistant, creneauxAAjouter);
        }, "Une ReunionNonTrouveException aurait dû être lancée car la réunion avec l'ID spécifié n'existe pas.");
    }

    @Test
    void testAjouterCreneauReunion_CreneauxVide_CreneauxNonAjoutes(){
        String idReunion = "reu_123";
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        EtudiantDTO etudiant = new EtudiantDTO("etu@gmail.com", "password", "Etudiant", new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise"), professeur);
        ReunionDTO reunion = new ReunionDTO("Commentaire initial", "Sujet initial", professeur, etudiant, "Salle 1");
        CreneauDTO creneauInitial = new CreneauDTO(LocalDateTime.of(2024, 12, 25, 10, 0));
        reunion.setCreneaux(Collections.singletonList(creneauInitial));
        reunion.setId(idReunion);
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);

        List<CreneauDTO> creneauxVide = Collections.emptyList();
        facadeGestionReunions.ajouterCreneauReunion(idReunion, creneauxVide);

        ReunionDTO reunionApresAjout = facadeGestionReunions.getReunionById(idReunion);
        assertNotNull(reunionApresAjout, "La réunion ne doit pas être nulle après l'ajout.");
        assertEquals(1, reunionApresAjout.getCreneaux().size(), "Le nombre de créneaux ne doit pas changer après l'ajout de créneaux vides.");
        assertEquals(creneauInitial, reunionApresAjout.getCreneaux().get(0), "Le créneau initial de la réunion doit être inchangé.");
    }

    @Test
    void testAjouterCreneauReunion_CreneauDansLePasse_IllegalArgumentException() {
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");
        ReunionDTO reunionExistante = new ReunionDTO(
                "Discussion sur le projet",
                "Réunion sur le développement du projet",
                george,
                bob,
                "Salle 203 - Batiment III"
        );

        reunionExistante.setEtat(EtatReunion.ATTENTE_CRENEAUX);
        facadeGestionReunions.getReunionsMap().put(reunionExistante.getSujet(), reunionExistante);

        String idReunion = reunionExistante.getId();
        List<CreneauDTO> creneauxPasses = Arrays.asList(
                new CreneauDTO(LocalDateTime.of(2024, 11, 15, 9, 0))
        );

        CreneauDansLePasseException ex = assertThrows(CreneauDansLePasseException.class, () -> {
            facadeGestionReunions.ajouterCreneauReunion(idReunion, creneauxPasses);
        });

        assertTrue(ex.getMessage().contains("Le créneau est déjà passé."));
    }

    @Test
    void testAjouterCreneauReunion_CreneauxDoublonsDansNouvelleListe_IllegalArgumentException() {
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");
        ReunionDTO reunionExistante = new ReunionDTO(
                "Discussion sur le projet",
                "Réunion sur le développement du projet",
                george,
                bob,
                "Salle 203 - Batiment III"
        );

        reunionExistante.setEtat(EtatReunion.ATTENTE_CRENEAUX);
        facadeGestionReunions.getReunionsMap().put(reunionExistante.getSujet(), reunionExistante);

        String idReunion = reunionExistante.getId();
        List<CreneauDTO> nouveauxCreneaux = Arrays.asList(
                new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0)),
                new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0)) // Doublon
        );

        CreneauDejaExistantException exception = assertThrows(CreneauDejaExistantException.class, () -> {
            facadeGestionReunions.ajouterCreneauReunion(idReunion, nouveauxCreneaux);
        });

        assertTrue(exception.getMessage().contains("La liste contient des créneaux en doublon"),
                "Le message doit indiquer la présence de doublons dans les nouveaux créneaux.");
    }

    @Test
    void testReunionExiste_ReunionAvecSujetExistant_True(){
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        EtudiantDTO etudiant = new EtudiantDTO("etu@gmail.com", "password", "Etudiant", new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise"), professeur);
        String sujetReunion = "Sujet déjà existant";
        ReunionDTO reunion = new ReunionDTO("Commentaire initial", sujetReunion, professeur, etudiant, "Salle 1");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);
        boolean resultat = facadeGestionReunions.reunionExiste(sujetReunion, etudiant);
        assertTrue(resultat, "La méthode devrait retourner true car une réunion avec ce sujet existe déjà pour l'étudiant.");
    }

    @Test
    void testReunionExiste_ReunionAvecSujetInexistant_False(){
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        EtudiantDTO etudiant = new EtudiantDTO("etu@gmail.com", "password", "Etudiant", new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise"), professeur);
        String sujetInexistant = "Sujet inexistant";
        String autreSujet = "Autre sujet";
        ReunionDTO reunion = new ReunionDTO("Commentaire initial", autreSujet, professeur, etudiant, "Salle 1");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);
        boolean resultat = facadeGestionReunions.reunionExiste(sujetInexistant, etudiant);
        assertFalse(resultat, "La méthode devrait retourner false car aucune réunion avec ce sujet n'existe pour l'étudiant.");
    }

    @Test
    void testReunionExiste_EtudiantNonExistant_False(){
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        EtudiantDTO etudiantExistant = new EtudiantDTO("etu@gmail.com", "password", "Etudiant", new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise"), professeur);
        String sujetReunion = "Sujet de réunion";
        ReunionDTO reunion = new ReunionDTO("Commentaire initial", sujetReunion, professeur, etudiantExistant, "Salle 1");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);
        EtudiantDTO etudiantNonExistant = new EtudiantDTO("etu_non_existant@gmail.com", "password", "EtudiantNonExistant", new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise"), professeur);
        boolean resultat = facadeGestionReunions.reunionExiste(sujetReunion, etudiantNonExistant);
        assertFalse(resultat, "La méthode devrait retourner false car aucune réunion n'existe pour cet étudiant non existant.");
    }

    @Test
    void testAjouterCreneauReunion_IdNullOuVide_ReunionNonTrouveException() {
        List<CreneauDTO> creneaux = Collections.singletonList(new CreneauDTO(LocalDateTime.of(2024, 12, 25, 10, 0)));
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.ajouterCreneauReunion(null, creneaux);
        }, "Une ReunionNonTrouveException aurait dû être lancée car l'ID fourni est null.");
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.ajouterCreneauReunion(
                    "", creneaux);
        }, "Une ReunionNonTrouveException aurait dû être lancée car l'ID fourni est vide.");
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.ajouterCreneauReunion("   ", creneaux);
        }, "Une ReunionNonTrouveException aurait dû être lancée car l'ID fourni ne contient que des espaces.");
    }

    @Test
    void testGetReunionById_IdNullOuVide_ReunionNonTrouveException() {
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.getReunionById(null);
        }, "Une ReunionNonTrouveException aurait dû être lancée car l'ID fourni est null.");
        //  Tester avec un ID vide
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.getReunionById("");
        }, "Une ReunionNonTrouveException aurait dû être lancée car l'ID fourni est vide.");
        //  Tester avec un ID composé uniquement d'espaces
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.getReunionById("   ");
        }, "Une ReunionNonTrouveException aurait dû être lancée car l'ID fourni ne contient que des espaces.");
    }

    @Test
    void testModifierReunion_ReunionExistante_ModifieeAvecSucces() throws ReunionNonTrouveException {
        ProfesseurDTO professeur = new ProfesseurDTO("professeur@gmail.com", "password", "ProfesseurNom");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "password", "EtudiantNom", new MaitreDeStageDTO("maitre@gmail.com", "password", "MaitreNom", "Entreprise"), professeur);
        ReunionDTO reunion = new ReunionDTO("Commentaire initial", "Sujet initial", professeur, etudiant, "Salle 101");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);
        String reunionId = reunion.getId(); // Récupérer l'ID de la réunion existante
        ReunionDTO nouvelleReunionDTO = new ReunionDTO("Nouveau commentaire", "Nouveau sujet", professeur, etudiant, "Nouvelle salle 202");
        ReunionDTO reunionModifiee = facadeGestionReunions.modifierReunion(reunionId, nouvelleReunionDTO);
        assertNotNull(reunionModifiee, "La réunion modifiée ne doit pas être nulle.");
        assertEquals("Nouveau commentaire", reunionModifiee.getCommentaire(), "Le commentaire devrait être mis à jour.");
        assertEquals("Nouveau sujet", reunionModifiee.getSujet(), "Le sujet devrait être mis à jour.");
        assertEquals("Nouvelle salle 202", reunionModifiee.getLieu(), "Le lieu devrait être mis à jour.");
    }

    @Test
    void testModifierReunion_ReunionNonTrouvee_ReunionNonTrouveException() {
        String idInexistant = "reunion-inexistante-id";
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        EtudiantDTO etudiant = new EtudiantDTO("etu@gmail.com", "password", "Etudiant", new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise"), professeur);
        ReunionDTO reunionDTO = new ReunionDTO("Commentaire", "Sujet", professeur, etudiant, "Lieu");
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.modifierReunion(idInexistant, reunionDTO);
        }, "Une ReunionNonTrouveException aurait dû être lancée car la réunion n'existe pas.");
    }

    @Test
    void testModifierReunion_ChampsObligatoiresManquants_IllegalArgumentException() {
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "Professeur");
        EtudiantDTO etudiant = new EtudiantDTO("etu@gmail.com", "password", "Etudiant", new MaitreDeStageDTO("maitre@gmail.com", "password", "Maitre", "Entreprise"), professeur);
        ReunionDTO reunion = new ReunionDTO("Commentaire initial", "Sujet initial", professeur, etudiant, "Salle 101");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);
        String reunionId = reunion.getId();
        ReunionDTO nouvelleReunionDTO = new ReunionDTO("Nouveau commentaire", null, professeur, etudiant, "Nouvelle salle");
        assertThrows(IllegalArgumentException.class, () -> {
            facadeGestionReunions.modifierReunion(reunionId, nouvelleReunionDTO);
        }, "Une IllegalArgumentException aurait dû être lancée car le sujet est manquant.");
    }

    @Test
    void testSupprimerReunion_ReunionExistante_SupprimeeAvecSucces() throws ReunionNonTrouveException {
        ProfesseurDTO professeur = new ProfesseurDTO("prof@gmail.com", "password", "ProfesseurNom");
        EtudiantDTO etudiant = new EtudiantDTO("etu@gmail.com", "password", "EtudiantNom", new MaitreDeStageDTO("maitre@gmail.com", "password", "MaitreNom", "Entreprise"), professeur);

        ReunionDTO reunion = new ReunionDTO("Commentaire initial", "Sujet initial", professeur, etudiant, "Salle 101");

        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);

        String reunionId = reunion.getSujet(); // Utilisation du sujet comme clé pour l'ID ici

        facadeGestionReunions.supprimerReunion(reunionId);

        assertNull(facadeGestionReunions.getReunionsMap().get(reunionId), "La réunion n'a pas été supprimée correctement");

        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.getReunionById(reunionId);
        }, "Réunion introuvable");
    }


    @Test
    void testSupprimerReunion_ReunionNonTrouvee_ReunionNonTrouveException() {
        String idInexistant = "reunion-inexistante-id";
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.supprimerReunion(idInexistant);
        }, "Une ReunionNonTrouveException aurait dû être lancée car la réunion n'existe pas.");
    }

    @Test
    void testSupprimerReunion_ReunionNonExistante_ReunionNonTrouveException() {
        String idInexistant = "reunion_non_existante_id";
        assertThrows(ReunionNonTrouveException.class, () -> {
            facadeGestionReunions.supprimerReunion(idInexistant);
        }, "Une ReunionNonTrouveException aurait dû être lancée car la réunion n'existe pas.");
    }

    @Test
    void testValiderCreneau_ProfesseurChoixVide() {
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");
        ReunionDTO reunionExistante = new ReunionDTO(
                "Discussion sur le projet",
                "Réunion sur le développement du projet",
                george,
                bob,
                "Salle 203 - Batiment III"
        );
        reunionExistante.setEtat(EtatReunion.ATTENTE_CRENEAUX);
        facadeGestionReunions.getReunionsMap().put(reunionExistante.getSujet(), reunionExistante);

        String idReunion = reunionExistante.getId();

        // Appel avec une liste vide de créneaux
        ReunionDTO resultat = facadeGestionReunions.validerCreneau(idReunion, RoleDTO.PROFESSEUR, Collections.emptyList());

        // Vérification que l'état est bien ATTENTE_CRENEAUX
        assertEquals(EtatReunion.ATTENTE_CRENEAUX, resultat.getEtat(), "L'état doit être ATTENTE_CRENEAUX si la liste des créneaux est vide.");
        assertTrue(resultat.getCreneaux().isEmpty(), "La liste des créneaux doit être vide.");
        assertTrue(resultat.getChoixProf().isEmpty(), "La liste des choix professeurs doit être vide.");
    }

    @Test
    void testValiderCreneau_MaitreDeStageChoixVide() {
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");
        ReunionDTO reunionExistante = new ReunionDTO(
                "Discussion sur le projet",
                "Réunion sur le développement du projet",
                george,
                bob,
                "Salle 203 - Batiment III"
        );
        reunionExistante.setEtat(EtatReunion.ATTENTE_CRENEAUX);

        facadeGestionReunions.getReunionsMap().put(reunionExistante.getSujet(),reunionExistante);
        String idReunion = reunionExistante.getId();
        ReunionDTO resultat = facadeGestionReunions.validerCreneau(idReunion, RoleDTO.MAITRE_DE_STAGE, Collections.emptyList());

        assertEquals(EtatReunion.ATTENTE_CRENEAUX, resultat.getEtat(), "L'état doit être ATTENTE_CRENEAUX si la liste des créneaux est vide.");
        assertTrue(resultat.getCreneaux().isEmpty(), "La liste des créneaux doit être vide.");
        assertTrue(resultat.getChoixMds().isEmpty(), "La liste des choix maître de stage doit être vide.");
    }

    @Test
    void testValiderCreneau_AucunCreneauCommun() {
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");
        ReunionDTO reunionExistante = new ReunionDTO(
                "Discussion sur le projet",
                "Réunion sur le développement du projet",
                george,
                bob,
                "Salle 203 - Batiment III"
        );
        reunionExistante.setEtat(EtatReunion.ATTENTE_CRENEAUX);
        facadeGestionReunions.getReunionsMap().put(reunionExistante.getSujet(), reunionExistante);

        String idReunion = "123";
        reunionExistante.setId(idReunion);

        List<CreneauDTO> choixProf = List.of(new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0)));
        List<CreneauDTO> choixMds = List.of(new CreneauDTO(LocalDateTime.of(2025, 12, 20, 10, 0)));

        facadeGestionReunions.validerCreneau(idReunion, RoleDTO.PROFESSEUR, choixProf);
        ReunionDTO resultat = facadeGestionReunions.validerCreneau(idReunion, RoleDTO.MAITRE_DE_STAGE, choixMds);

        assertEquals(EtatReunion.ATTENTE_CRENEAUX, resultat.getEtat(), "L'état doit être ATTENTE_CRENEAUX si aucun créneau commun n'est trouvé.");
        assertTrue(resultat.getCreneaux().isEmpty(), "La liste des créneaux doit être vide.");

        System.out.println("Choix Prof après clear: " + resultat.getChoixProf().size());
        System.out.println("Choix MDS après clear: " + resultat.getChoixMds().size());

        //assertTrue(resultat.getChoixProf().isEmpty(), "La liste des choix du professeur doit être vide.");
        //assertTrue(resultat.getChoixMds().isEmpty(), "La liste des choix du maître de stage doit être vide.");
    }

    @Test
    void testValiderCreneau_CreneauCommun() {
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");
        ReunionDTO reunionExistante = new ReunionDTO(
                "Discussion sur le projet",
                "Réunion sur le développement du projet",
                george,
                bob,
                "Salle 203 - Batiment III"
        );
        reunionExistante.setEtat(EtatReunion.ATTENTE_CRENEAUX);
        facadeGestionReunions.getReunionsMap().put(reunionExistante.getSujet(),reunionExistante);

        String idReunion = reunionExistante.getId();

        List<CreneauDTO> choixProf = Arrays.asList(new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0)));
        List<CreneauDTO> choixMds = Arrays.asList(new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0)));

        facadeGestionReunions.validerCreneau(idReunion, RoleDTO.PROFESSEUR, choixProf);
        ReunionDTO resultat = facadeGestionReunions.validerCreneau(idReunion, RoleDTO.MAITRE_DE_STAGE, choixMds);

        assertEquals(EtatReunion.VALIDEE, resultat.getEtat(), "L'état doit être VALIDEE si un créneau commun est trouvé.");
        assertEquals(1, resultat.getCreneaux().size(), "Il doit y avoir exactement un créneau validé.");
        assertEquals(LocalDateTime.of(2025, 12, 20, 9, 0), resultat.getCreneaux().get(0).getDebut(), "Le créneau validé doit correspondre au créneau commun.");
    }

    @Test
    void testValiderCreneau_AucunCreneauCommun_EtatAttenteCreneaux() {
        // Création d'un professeur et d'un étudiant
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");

        // Création de la réunion
        ReunionDTO reunionExistante = new ReunionDTO(
                "Discussion sur le projet",
                "Réunion sur le développement du projet",
                george,
                bob,
                "Salle 203 - Batiment III"
        );
        reunionExistante.setEtat(EtatReunion.ATTENTE_CRENEAUX);

        // Ajout de la réunion à la map
        facadeGestionReunions.getReunionsMap().put(reunionExistante.getSujet(), reunionExistante);

        String idReunion = reunionExistante.getId();

        // Création des créneaux choisis par le professeur et le maître de stage
        List<CreneauDTO> choixProf = List.of(new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0))); // Professeur choisit un créneau
        List<CreneauDTO> choixMds = List.of(new CreneauDTO(LocalDateTime.of(2025, 12, 20, 10, 0))); // Maitre de stage choisit un créneau différent

        // Validation des créneaux choisis par le professeur et le maître de stage
        facadeGestionReunions.validerCreneau(idReunion, RoleDTO.PROFESSEUR, choixProf);
        ReunionDTO resultat = facadeGestionReunions.validerCreneau(idReunion, RoleDTO.MAITRE_DE_STAGE, choixMds);

        // Vérification que l'état a bien changé en ATTENTE_CRENEAUX et qu'il n'y a pas de créneau validé
        assertEquals(EtatReunion.ATTENTE_CRENEAUX, resultat.getEtat(), "L'état doit être ATTENTE_CRENEAUX si aucun créneau commun n'est trouvé.");
        assertTrue(resultat.getCreneaux().isEmpty(), "La liste des créneaux doit être vide.");
    }

    @Test
    void testMettreAJourReunionsPassees_Success() {
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");
        ReunionDTO reunionValidee = new ReunionDTO(
                "validee",
                "validee",
                george,
                bob,
                "validee"
        );

        ReunionDTO reunionAttente = new ReunionDTO(
                "attente",
                "attente",
                george,
                bob,
                "attente"
        );
        reunionAttente.setEtat(EtatReunion.ATTENTE_CRENEAUX);
        reunionValidee.setEtat(EtatReunion.VALIDEE);
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime dateFuture = maintenant.plusMinutes(10);
        LocalDateTime datePassee = maintenant.minusMinutes(10);

        List<CreneauDTO> reunion1 = Arrays.asList(
                new CreneauDTO(dateFuture)
        );
        List<CreneauDTO> reunion2 = Arrays.asList(
                new CreneauDTO(datePassee)
        );

        reunionValidee.setCreneaux(reunion2);
        reunionAttente.setCreneaux(reunion1);

        facadeGestionReunions.getReunionsMap().clear(); // Réinitialisation
        facadeGestionReunions.getReunionsMap().put(reunionValidee.getSujet(),reunionValidee);
        facadeGestionReunions.getReunionsMap().put(reunionAttente.getSujet(), reunionAttente);

        facadeGestionReunions.mettreAJourReunionsPassees();

        // Vérification des états des réunions après la mise à jour via la méthode planifiée
        assertEquals(EtatReunion.PASSEE, reunionValidee.getEtat(), "La réunion validée dont le créneau est passé devrait être passée.");
        assertEquals(EtatReunion.ATTENTE_CRENEAUX, reunionAttente.getEtat(), "La réunion non validée ne doit pas changer d'état.");
    }
    @Test
    void testVerifierReunionsPassees_Success() {
        ProfesseurDTO george = (ProfesseurDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("george@gmail.com");
        EtudiantDTO bob = (EtudiantDTO) facadeGestionUtilisateurs.getUtilisateurByEmail("bob@gmail.com");

        // Création des réunions
        ReunionDTO reunionValidee = new ReunionDTO("validee", "validee", george, bob, "validee");
        ReunionDTO reunionAttente = new ReunionDTO("attente", "attente", george, bob, "attente");

        reunionAttente.setEtat(EtatReunion.ATTENTE_CRENEAUX);
        reunionValidee.setEtat(EtatReunion.VALIDEE);

        // Définition des créneaux
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime dateFuture = maintenant.plusMinutes(10);
        LocalDateTime datePassee = maintenant.minusMinutes(10);

        List<CreneauDTO> reunion1 = Arrays.asList(new CreneauDTO(dateFuture));
        List<CreneauDTO> reunion2 = Arrays.asList(new CreneauDTO(datePassee));

        reunionValidee.setCreneaux(reunion2);
        reunionAttente.setCreneaux(reunion1);

        // Ajouter les réunions à la façade
        facadeGestionReunions.getReunions().clear(); // Réinitialisation
        facadeGestionReunions.getReunionsMap().put(reunionValidee.getSujet(),reunionValidee);
        facadeGestionReunions.getReunionsMap().put(reunionAttente.getSujet(),reunionAttente);

        // Appel manuel de la méthode planifiée
        facadeGestionReunions.verifierReunionsPassees(); // Simule l'appel à la méthode planifiée

        // Vérification des états des réunions après la mise à jour via la méthode planifiée
        assertEquals(EtatReunion.PASSEE, reunionValidee.getEtat(), "La réunion validée dont le créneau est passé devrait être passée.");
        assertEquals(EtatReunion.ATTENTE_CRENEAUX, reunionAttente.getEtat(), "La réunion en attente ne doit pas changer d'état.");
    }

    @Test
    void testMettreAJourCreneaux_SupprimeCreneauxExpires() {
        // Arrange
        LocalDateTime maintenant = LocalDateTime.now();
        CreneauDTO creneauValide = new CreneauDTO(maintenant.plusDays(1).plusHours(1));
        CreneauDTO creneauExpire = new CreneauDTO(maintenant.minusDays(1).plusHours(1));

        ReunionDTO reunion = new ReunionDTO();
        reunion.setEtat(EtatReunion.ATTENTE_VALIDATION);
        reunion.setCreneaux(Arrays.asList(creneauValide, creneauExpire));
        reunion.setChoixProf(Arrays.asList(creneauValide, creneauExpire));
        reunion.setChoixMds(Arrays.asList(creneauValide, creneauExpire));

        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(),reunion);

        // Act
        facadeGestionReunions.mettreAJourCreneaux();

        // Assert
        assertEquals(1, reunion.getCreneaux().size());
        assertEquals(creneauValide, reunion.getCreneaux().get(0));
        assertEquals(1, reunion.getChoixProf().size());
        assertEquals(1, reunion.getChoixMds().size());
    }

    @Test
    void testMettreAJourCreneaux_TousCreneauxExpires() {
        // Arrange
        LocalDateTime maintenant = LocalDateTime.now();
        CreneauDTO creneauExpire1 = new CreneauDTO(maintenant.minusDays(1).plusHours(1));
        CreneauDTO creneauExpire2 = new CreneauDTO(maintenant.minusDays(2).plusHours(1));

        ReunionDTO reunion = new ReunionDTO();
        reunion.setEtat(EtatReunion.ATTENTE_VALIDATION);
        reunion.setCreneaux(Arrays.asList(creneauExpire1, creneauExpire2));
        reunion.setChoixProf(Arrays.asList(creneauExpire1));
        reunion.setChoixMds(Arrays.asList(creneauExpire2));

        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(),reunion);

        facadeGestionReunions.mettreAJourCreneaux();

        assertTrue(reunion.getCreneaux().isEmpty());
        assertTrue(reunion.getChoixProf().isEmpty());
        assertTrue(reunion.getChoixMds().isEmpty());
        assertEquals(EtatReunion.ATTENTE_CRENEAUX, reunion.getEtat());
    }

    @Test
    void testMettreAJourCreneaux_AucunCreneauExpire() {
        // Arrange
        LocalDateTime maintenant = LocalDateTime.now();
        CreneauDTO creneau1 = new CreneauDTO(maintenant.plusDays(1).plusHours(1));
        CreneauDTO creneau2 = new CreneauDTO(maintenant.plusDays(2).plusHours(1));

        ReunionDTO reunion = new ReunionDTO();
        reunion.setEtat(EtatReunion.ATTENTE_VALIDATION);
        reunion.setCreneaux(Arrays.asList(creneau1, creneau2));
        reunion.setChoixProf(Arrays.asList(creneau1));
        reunion.setChoixMds(Arrays.asList(creneau2));

        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(),reunion);

        // Act
        facadeGestionReunions.mettreAJourCreneaux();

        // Assert
        assertEquals(2, reunion.getCreneaux().size());
        assertEquals(1, reunion.getChoixProf().size());
        assertEquals(1, reunion.getChoixMds().size());
        assertEquals(EtatReunion.ATTENTE_VALIDATION, reunion.getEtat());
    }

    @Test
    void testMettreAJourCreneaux_ListeVide() {
        // Arrange
        facadeGestionReunions.getReunions().clear(); // Aucune réunion à traiter

        // Act
        facadeGestionReunions.mettreAJourCreneaux();

        // Assert
        // Aucun changement ou exception attendu
        assertTrue(facadeGestionReunions.getReunions().isEmpty());
    }

    @Test
    void testSupprimerReunionAvecUtilisateurSupprime_ProfesseurDifferent() {
        // Création des utilisateurs
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("mds_test@gmail.com", "password", "MaitreDeStageTest", "EntrepriseX");
        ProfesseurDTO professeurReunion = new ProfesseurDTO("professeur_reunion@gmail.com", "password", "ProfesseurReunion");
        ProfesseurDTO professeurEtudiant = new ProfesseurDTO("professeur_etudiant@gmail.com", "password", "ProfesseurEtudiant");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant_test@gmail.com", "password", "EtudiantTest", maitreDeStage, professeurEtudiant);

        // Ajout des utilisateurs au système
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeurReunion.getEmail(), professeurReunion);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeurEtudiant.getEmail(), professeurEtudiant);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        // Ajout d'une réunion avec un professeur différent de celui de l'étudiant
        ReunionDTO reunion = new ReunionDTO("Réunion avec professeur différent", "Sujet de réunion", professeurReunion, etudiant, "Salle E");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);

        // Vérification avant la suppression
        assertEquals(9, facadeGestionReunions.getReunionsMap().size(),
                "La réunion doit exister avant l'appel à la méthode de suppression.");

        // Appel de la méthode
        facadeGestionReunions.supprimerReunionAvecUtilisateurSupprime();

        // Vérification avant la suppression
        assertEquals(8, facadeGestionReunions.getReunionsMap().size(),
                "Il ne devrait plus y avoir la reunion");
    }
    @Test
    void testSupprimerReunionAvecUtilisateurSupprime_EtudiantSupprime() {
        // Création des utilisateurs
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("mds_test@gmail.com", "password", "MaitreDeStageTest", "EntrepriseX");
        ProfesseurDTO professeur = new ProfesseurDTO("professeur_test@gmail.com", "password", "ProfesseurTest");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant_test@gmail.com", "password", "EtudiantTest", maitreDeStage, professeur);

        // Ajout des utilisateurs au système
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        // Ajout d'une réunion
        ReunionDTO reunion = new ReunionDTO("Réunion avec étudiant supprimé", "Sujet de réunion", professeur, etudiant, "Salle F");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);

        // Suppression de l'étudiant
        facadeGestionUtilisateurs.getUtilisateursMap().remove(etudiant.getEmail());

        // Vérification avant suppression
        assertEquals(9, facadeGestionReunions.getReunionsMap().size(),
                "La réunion doit exister avant l'appel à la méthode.");

        // Appel de la méthode
        facadeGestionReunions.supprimerReunionAvecUtilisateurSupprime();

        // Vérification après suppression
        assertEquals(8, facadeGestionReunions.getReunionsMap().size());
    }

    @Test
    void testSupprimerReunionAvecUtilisateurSupprime_MaitreDeStageSupprime() {
        // Création des utilisateurs
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("mds_test@gmail.com", "password", "MaitreDeStageTest", "EntrepriseX");
        ProfesseurDTO professeur = new ProfesseurDTO("professeur_test@gmail.com", "password", "ProfesseurTest");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant_test@gmail.com", "password", "EtudiantTest", maitreDeStage, professeur);

        // Ajout des utilisateurs au système
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        // Ajout d'une réunion
        ReunionDTO reunion = new ReunionDTO("Réunion avec maître de stage supprimé", "Sujet de réunion", professeur, etudiant, "Salle G");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);

        // Suppression du maître de stage
        facadeGestionUtilisateurs.getUtilisateursMap().remove(maitreDeStage.getEmail());

        // Vérification avant suppression
        assertEquals(9, facadeGestionReunions.getReunionsMap().size(),
                "La réunion doit exister avant l'appel à la méthode.");

        // Appel de la méthode
        facadeGestionReunions.supprimerReunionAvecUtilisateurSupprime();

        assertEquals(8, facadeGestionReunions.getReunionsMap().size());
    }

    @Test
    void testSupprimerReunionAvecUtilisateurSupprime_ProfesseurSupprime() {
        // Création des utilisateurs
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("mds_test@gmail.com", "password", "MaitreDeStageTest", "EntrepriseX");
        ProfesseurDTO professeur = new ProfesseurDTO("professeur_test@gmail.com", "password", "ProfesseurTest");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant_test@gmail.com", "password", "EtudiantTest", maitreDeStage, professeur);

        // Ajout des utilisateurs au système
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        // Ajout d'une réunion
        ReunionDTO reunion = new ReunionDTO("Réunion avec professeur supprimé", "Sujet de réunion", professeur, etudiant, "Salle H");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);

        // Suppression du professeur
        facadeGestionUtilisateurs.getUtilisateursMap().remove(professeur.getEmail());

        // Vérification avant suppression
        assertEquals(9, facadeGestionReunions.getReunionsMap().size(),
                "La réunion doit exister avant l'appel à la méthode.");

        // Appel de la méthode
        facadeGestionReunions.supprimerReunionAvecUtilisateurSupprime();

        // Vérification après suppression
        assertEquals(8, facadeGestionReunions.getReunionsMap().size());
    }

    @Test
    void testSupprimerReunionAvecUtilisateurSupprime_AucuneReunionASupprimer() {
        // Création des utilisateurs
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO("mds_test@gmail.com", "password", "MaitreDeStageTest", "EntrepriseX");
        ProfesseurDTO professeur = new ProfesseurDTO("professeur_test@gmail.com", "password", "ProfesseurTest");
        EtudiantDTO etudiant = new EtudiantDTO("etudiant_test@gmail.com", "password", "EtudiantTest", maitreDeStage, professeur);

        // Ajout des utilisateurs au système
        facadeGestionUtilisateurs.getUtilisateursMap().put(maitreDeStage.getEmail(), maitreDeStage);
        facadeGestionUtilisateurs.getUtilisateursMap().put(professeur.getEmail(), professeur);
        facadeGestionUtilisateurs.getUtilisateursMap().put(etudiant.getEmail(), etudiant);

        // Ajout d'une réunion
        ReunionDTO reunion = new ReunionDTO("Réunion valide", "Sujet de réunion", professeur, etudiant, "Salle I");
        facadeGestionReunions.getReunionsMap().put(reunion.getSujet(), reunion);

        // Vérification avant suppression
        assertEquals(9, facadeGestionReunions.getReunionsMap().size(),
                "La réunion doit exister avant l'appel à la méthode.");

        // Appel de la méthode
        facadeGestionReunions.supprimerReunionAvecUtilisateurSupprime();

        // Vérification après suppression
        assertEquals(9, facadeGestionReunions.getReunionsMap().size(),
                "Aucune réunion ne doit être supprimée car tous les utilisateurs sont encore présents.");
    }


}

