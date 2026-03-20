package fr.orleans.m1miage.projectws.monprojetspringboot.controleur;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.*;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.*;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.EtudiantNonTrouveException;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.ProfesseurNonTrouveException;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.UtilisateurDejaExistantException;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption.UtilisateurNonTrouveException;
import fr.orleans.m1miage.projectws.monprojetspringboot.MonProjetSpringBootApplication;
import fr.orleans.m1miage.projectws.monprojetspringboot.modele.FacadeGestionReunions;
import fr.orleans.m1miage.projectws.monprojetspringboot.modele.FacadeGestionUtilisateurs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest(classes = MonProjetSpringBootApplication.class)
@AutoConfigureMockMvc
class ControleurSpringBootTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FacadeGestionUtilisateurs facadeGestionUtilisateurs;

    @MockBean
    private FacadeGestionReunions facadeGestionReunions;

    @Autowired
    Function<UtilisateurDTO,String> genereToken;

    @MockBean
    PasswordEncoder passwordEncoder;

    @InjectMocks
    private ControleurSpringBoot controleurSpringBoot;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    /****** Tests pour la fonction Connexion ******/

    @Test
    public void testConnexionSuccess() throws Exception {
        // Données d'entrée
        String email = "user@example.com";
        String motDePasse = "password123";

        ProfesseurDTO utilisateur = new ProfesseurDTO(email, motDePasse, "Utilisateur");
        utilisateur.setId("123");
        utilisateur.setMotDePasse(motDePasse);

        // Mock des comportements
        doReturn(utilisateur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(motDePasse, utilisateur.getMotDePasse());

        // Appel de l'API
        mockMvc.perform(post("/api/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProfesseurDTO(email, motDePasse,"Utilisateur" ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    public void testConnexionEmailNull() throws Exception {
        // Données d'entrée
        String email = null;
        String motDePasse = "password123";

        // Appel de l'API avec un email null
        mockMvc.perform(post("/api/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProfesseurDTO(email, motDePasse, "Utilisateur"))))
                .andExpect(status().isBadRequest()); // Vérifie que le statut est 400 BAD_REQUEST
    }

    @Test
    public void testConnexionMotDePasseNull() throws Exception {
        // Données d'entrée
        String email = "user@example.com";
        String motDePasse = null;

        // Appel de l'API avec un mot de passe null
        mockMvc.perform(post("/api/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProfesseurDTO(email, motDePasse, "Utilisateur"))))
                .andExpect(status().isBadRequest()); // Vérifie que le statut est 400 BAD_REQUEST
    }

    @Test
    public void testConnexionUtilisateurNonTrouve() throws Exception {
        // Données d'entrée
        String email = "user@example.com";
        String motDePasse = "password123";

        // Simulation de l'exception pour un utilisateur non trouvé
        doThrow(new UtilisateurNonTrouveException("Utilisateur non trouvé")).when(facadeGestionUtilisateurs)
                .getUtilisateurByEmail(email);

        // Appel de l'API
        mockMvc.perform(post("/api/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProfesseurDTO(email, motDePasse, "Utilisateur"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testConnexionMotDePasseIncorrect() throws Exception {
        // Données d'entrée
        String email = "user@example.com";
        String motDePasse = "wrongpassword";
        String motDePasseCorrect = "password123";

        ProfesseurDTO utilisateur = new ProfesseurDTO(email, motDePasseCorrect, "Utilisateur");
        utilisateur.setId("123");
        utilisateur.setMotDePasse(motDePasseCorrect);

        // Mock des comportements
        doReturn(utilisateur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(false).when(passwordEncoder).matches(motDePasse, utilisateur.getMotDePasse());

        // Appel de l'API
        mockMvc.perform(post("/api/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProfesseurDTO(email, motDePasse, "Utilisateur"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testConnexionErreurServeur() throws Exception {
        // Données d'entrée
        String email = "user@example.com";
        String motDePasse = "password123";

        // Simulation d'une exception interne
        doThrow(new RuntimeException("Erreur interne du serveur")).when(facadeGestionUtilisateurs)
                .getUtilisateurByEmail(email);

        // Appel de l'API
        mockMvc.perform(post("/api/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProfesseurDTO(email, motDePasse, "Utilisateur"))))
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction GetUtilisateurs ******/

    @Test
    public void testGetUtilisateursSucess() throws Exception {
        // On a besoin de récupérer un token pour l'authentification
        // Notre utilisateur doit être ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "celestine";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // On utilise le générateur de token pour créer des tokens valides
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler la réponse de la facade pour renvoyer une liste d'utilisateurs
        Collection<UtilisateurDTO> utilisateurs = Arrays.asList(
                new ProfesseurDTO("test1@gmail.com", "yohan", "boichut"),
                new UtilisateurDTO("test2@gmail.com", "jacques", "dupond")
        );
        doReturn(utilisateurs).when(facadeGestionUtilisateurs).getUtilisateurs();

        // Effectuer la requête mockée
        mockMvc.perform(get("/api/utilisateur")
                        .header("Authorization", myToken)) // Passer le token d'autorisation dans le header
                .andDo(print())
                .andExpect(status().isOk()) // S'assurer que la réponse a un statut 200
                .andExpect(jsonPath("$").isArray()) // S'assurer que la réponse est un tableau (liste)
                .andExpect(jsonPath("$.length()").value(2)); // S'assurer qu'il y a 2 utilisateurs
    }

    @Test
    public void testGetUtilisateursInternalServerError() throws Exception {
        // On a besoin de récupérer un token pour l'authentification
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "celestine";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // On utilise le générateur de token pour créer des tokens valides
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception interne
        doThrow(new RuntimeException("Erreur serveur")).when(facadeGestionUtilisateurs).getUtilisateurs();

        // Effectuer la requête mockée
        mockMvc.perform(get("/api/utilisateur")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void testGetUtilisateursUnauthorized() throws Exception {
        // Effectuer la requête mockée sans fournir de token
        mockMvc.perform(get("/api/utilisateur"))
                .andDo(print())
                .andExpect(status().isUnauthorized()); // Vérifier que le statut est 401 Unauthorized
    }

    @Test
    public void testGetUtilisateursWithInvalidToken() throws Exception {
        // On effectue la requête avec un token invalide
        String invalidToken = "Bearer invalid-token";

        mockMvc.perform(get("/api/utilisateur")
                        .header("Authorization", invalidToken))
                .andDo(print())
                .andExpect(status().isUnauthorized()); // Vérifier que le statut est 401 Unauthorized
    }

    @Test
    public void testGetUtilisateursForbidden() throws Exception {
        // Créer un utilisateur sans rôle suffisant
        String email = "prof@example.com";
        String password = "prof";
        String nom = "prof";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, password);

        // On utilise le générateur de token pour créer des tokens valides
        String myToken = "Bearer " + genereToken.apply(personne);

        // Effectuer la requête mockée
        mockMvc.perform(get("/api/utilisateur")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isForbidden()); // Vérifier que le statut est 403 Forbidden
    }

    @Test
    public void testGetUtilisateursListeVide() throws Exception {
        // Créer un utilisateur sans rôle suffisant
        String email = "prof@example.com";
        String password = "prof";
        String nom = "prof";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, password);

        // On utilise le générateur de token pour créer des tokens valides
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une liste vide d'utilisateurs
        Collection<UtilisateurDTO> ut = Collections.emptyList();

        doReturn(ut).when(facadeGestionUtilisateurs).getUtilisateurs();
        // Effectuer la requête mockée
        mockMvc.perform(get("/api/utilisateur")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNoContent());
    }

    /****** Tests pour la fonction getUtilisateur ******/

    @Test
    public void testGetUtilisateurSuccess() throws Exception {
        // Création d'un utilisateur connecté
        String email = "utilisateur@gmail.com";
        String nom = "Utilisateur Test";
        String password = "password";
        String passwordEncode = "bb";
        ResponsableAnneeDTO utilisateur = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(utilisateur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(utilisateur).when(facadeGestionUtilisateurs).recupererUtilisateurById("1");
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(utilisateur);

        // Effectuer la requête GET
        mockMvc.perform(get("/api/utilisateur/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("utilisateur@gmail.com"))
                .andExpect(jsonPath("$.nom").value("Utilisateur Test"));
    }

    @Test
    public void testGetUtilisateurForbidden() throws Exception {
        // Création d'un utilisateur connecté
        String email = "utilisateur@gmail.com";
        String nom = "Utilisateur Test";
        String password = "password";
        String passwordEncode = "bb";
        ProfesseurDTO utilisateur = new ProfesseurDTO(email, password, nom);

        // Simulation des comportements
        doReturn(utilisateur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(utilisateur);

        // Effectuer la requête GET pour un autre utilisateur
        mockMvc.perform(get("/api/utilisateur/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetUtilisateurNotFound() throws Exception {
        // Création d'un utilisateur connecté
        String email = "utilisateur@gmail.com";
        String nom = "Utilisateur Test";
        String password = "password";
        String passwordEncode = "bb";
        ResponsableAnneeDTO utilisateur = new ResponsableAnneeDTO(email, password, nom);
        utilisateur.setId("999");

        // Simulation des comportements
        doReturn(utilisateur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation de l'exception UtilisateurNonTrouveException
        doThrow(new UtilisateurNonTrouveException("Utilisateur non trouvé"))
                .when(facadeGestionUtilisateurs).recupererUtilisateurById("999");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(utilisateur);

        // Effectuer la requête GET pour un ID inexistant
        mockMvc.perform(get("/api/utilisateur/999")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetUtilisateurInternalServerError() throws Exception {
        // Création d'un utilisateur connecté
        String email = "utilisateur@gmail.com";
        String nom = "Utilisateur Test";
        String password = "password";
        String passwordEncode = "bb";
        ResponsableAnneeDTO utilisateur = new ResponsableAnneeDTO(email, password, nom);
        utilisateur.setId("1");

        // Simulation des comportements
        doReturn(utilisateur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation d'une exception RuntimeException
        doThrow(new RuntimeException("Erreur interne"))
                .when(facadeGestionUtilisateurs).recupererUtilisateurById("1");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(utilisateur);

        // Effectuer la requête GET avec une erreur interne
        mockMvc.perform(get("/api/utilisateur/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction getEtudiants ******/

    // Test pour récupérer les étudiants avec succès
    @Test
    public void testGetEtudiantsSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "celestine";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        // Simuler un utilisateur avec un rôle ADMIN
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Création de quelques étudiants et leurs référents
        ProfesseurDTO adminYohan = new ProfesseurDTO("yohan@gmail.com", "yohan", "yohan");
        MaitreDeStageDTO MDSKarim = new MaitreDeStageDTO("karim@gmail.com", "karim", "karim", "SERLI");

        // Simuler une liste d'étudiants
        Collection<EtudiantDTO> etudiants = Arrays.asList(
                new EtudiantDTO("etudiant1@gmail.com", "Jean", "Dupont", MDSKarim, adminYohan),
                new EtudiantDTO("etudiant2@gmail.com", "Marie", "Durand", MDSKarim, adminYohan)
        );

        // Simuler la réponse de la façade pour renvoyer la liste des étudiants
        doReturn(etudiants).when(facadeGestionUtilisateurs).recupererEtudiants();

        // Effectuer la requête mockée
        mockMvc.perform(get("/api/etudiant")
                        .header("Authorization", myToken))  // Passer le token dans l'en-tête Authorization
                .andDo(print())  // Afficher la réponse pour le débogage
                .andExpect(status().isOk())  // Vérifier le statut 200 OK
                .andExpect(jsonPath("$").isArray())  // Vérifier que la réponse est une liste
                .andExpect(jsonPath("$.length()").value(2));  // Vérifier qu'il y a 2 étudiants
    }

    // Test pour récupérer les étudiants, mais la liste est vide
    @Test
    public void testGetEtudiantsListeVide() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "celestine";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);


        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception ListeVideException
        doThrow(new ListeVideException("Aucun étudiant trouvé")).when(facadeGestionUtilisateurs).recupererEtudiants();

        // Effectuer la requête mockée et vérifier le code de statut 204 (No Content)
        mockMvc.perform(get("/api/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNoContent()); // S'assurer que la réponse a un statut 204
    }

    // Test pour récupérer les étudiants, mais une erreur interne du serveur se produit
    @Test
    public void testGetEtudiantsInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "celestine";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);


        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception générique
        doThrow(new RuntimeException("Erreur interne du serveur")).when(facadeGestionUtilisateurs).recupererEtudiants();

        // Effectuer la requête mockée et vérifier le code de statut 500 (Internal Server Error)
        mockMvc.perform(get("/api/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError()); // S'assurer que la réponse a un statut 500
    }

    // Test pour récupérer les étudiants avec un utilisateur non-autorisé (sans rôle ADMIN)
    @Test
    public void testGetEtudiantsForbidden() throws Exception {
        // Simuler un utilisateur sans rôle ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "celestine";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide pour un utilisateur non ADMIN
        String myToken = "Bearer " + genereToken.apply(personne);

        // Effectuer la requête mockée et vérifier le code de statut 403 (Forbidden)
        mockMvc.perform(get("/api/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    /****** Tests pour la fonction getEtudiant ******/

    @Test
    public void testGetEtudiantSuccess() throws Exception {
        // Création de quelques étudiants et leurs référents
        ProfesseurDTO adminYohan = new ProfesseurDTO("yohan@gmail.com", "yohan", "yohan");
        MaitreDeStageDTO MDSKarim = new MaitreDeStageDTO("karim@gmail.com", "karim", "karim", "SERLI");

        String email = "manon@gmail.com";
        String nom = "etu";
        String password = "etu";
        String passwordEncode = "etudddd";
        EtudiantDTO personne = new EtudiantDTO(email, password, nom, MDSKarim, adminYohan);
        personne.setId("1");

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        EtudiantDTO etudiantDTO = Mockito.mock(EtudiantDTO.class);
        doReturn("1").when(etudiantDTO).getId();
        doReturn("etu").when(etudiantDTO).getNom();

        // Simuler la réponse de la façade pour renvoyer l'étudiant avec l'ID 1
        doReturn(etudiantDTO).when(facadeGestionUtilisateurs).recupererEtudiantById("1");

        // Effectuer la requête mockée
        mockMvc.perform(get("/api/etudiant/1")
                        .header("Authorization", myToken))  // Passer le token dans l'en-tête Authorization
                .andDo(print())  // Afficher la réponse pour le débogage
                .andExpect(status().isOk());
    }

    @Test
    public void testGetEtudiantForbidden() throws Exception {
        // Création de quelques étudiants et leurs référents
        ProfesseurDTO adminYohan = new ProfesseurDTO("yohan@gmail.com", "yohan", "yohan");
        MaitreDeStageDTO MDSKarim = new MaitreDeStageDTO("karim@gmail.com", "karim", "karim", "SERLI");

        String email = "manon@gmail.com";
        String nom = "etu";
        String password = "etu";
        String passwordEncode = "etuddd";
        EtudiantDTO personne = new EtudiantDTO(email, password, nom, MDSKarim, adminYohan);
        personne.setId("5");

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        EtudiantDTO etudiantDTO = Mockito.mock(EtudiantDTO.class);
        doReturn("1").when(etudiantDTO).getId();
        doReturn("etu").when(etudiantDTO).getNom();

        // Simuler la réponse de la façade pour renvoyer l'étudiant avec l'ID 1
        doReturn(etudiantDTO).when(facadeGestionUtilisateurs).recupererEtudiantById("1");

        // Effectuer la requête mockée
        mockMvc.perform(get("/api/etudiant/1")
                        .header("Authorization", myToken))  // Passer le token dans l'en-tête Authorization
                .andDo(print())  // Afficher la réponse pour le débogage
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetEtudiantNotFound() throws Exception {
        // Création d'un utilisateur connecté
        String email = "manon@gmail.com";
        String nom = "etu";
        String password = "etu";
        String passwordEncode = "encoded";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        // Simuler le comportement pour l'utilisateur connecté
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception lorsque l'étudiant avec l'ID donné n'est pas trouvé
        doThrow(new UtilisateurNonTrouveException("Étudiant non trouvé"))
                .when(facadeGestionUtilisateurs).recupererEtudiantById("999");

        // Effectuer la requête GET et vérifier le statut 404
        mockMvc.perform(get("/api/etudiant/999")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetEtudiantBadRequestInvalidId() throws Exception {
        // Création d'un utilisateur connecté
        String email = "manon@gmail.com";
        String nom = "etu";
        String password = "etu";
        String passwordEncode = "encoded";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        // Simuler le comportement pour l'utilisateur connecté
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception IllegalArgumentException pour un ID invalide
        doThrow(new IllegalArgumentException("ID invalide"))
                .when(facadeGestionUtilisateurs).recupererEtudiantById("invalid-id");

        // Effectuer la requête GET et vérifier le statut 400
        mockMvc.perform(get("/api/etudiant/invalid-id")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetEtudiantInternalServerError() throws Exception {
        // Création d'un utilisateur connecté
        String email = "manon@gmail.com";
        String nom = "etu";
        String password = "etu";
        String passwordEncode = "encoded";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);
        personne.setId("1");

        // Simuler le comportement pour l'utilisateur connecté
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception RuntimeException pour une erreur interne
        doThrow(new RuntimeException("Erreur interne"))
                .when(facadeGestionUtilisateurs).recupererEtudiantById("1");

        // Effectuer la requête GET et vérifier le statut 500
        mockMvc.perform(get("/api/etudiant/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction postEtudiant ******/

    // Test pour la création réussie d'un étudiant
    @Test
    public void testPostEtudiantSuccess() throws Exception {

        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "babar";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Données de l'étudiant à envoyer dans la requête
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler la réponse de la façade pour renvoyer l'étudiant créé
        doReturn(etudiant).when(facadeGestionUtilisateurs).ajouterEtudiant(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/etudiant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization",myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isOk())  // Vérifier le statut 200 OK
                .andExpect(jsonPath("$.email").value("etudiant@gmail.com"))  // Vérifier l'email dans la réponse
                .andExpect(jsonPath("$.nom").value("Dupont"));  // Vérifier le nom de l'étudiant dans la réponse
    }

    @Test
    public void testPostEtudiantForbidden() throws Exception {

        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "babarn";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Données de l'étudiant à envoyer dans la requête
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler la réponse de la façade pour renvoyer l'étudiant créé
        doReturn(etudiant).when(facadeGestionUtilisateurs).ajouterEtudiant(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/etudiant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization",myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isForbidden());
    }

    // Test lorsque l'email de l'étudiant existe déjà
    @Test
    public void testPostEtudiantEmailDejaExistant() throws Exception {
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode ="ghj";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Données de l'étudiant à envoyer dans la requête
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler une exception d'utilisateur déjà existant
        doThrow(new UtilisateurDejaExistantException("Un étudiant avec cet email existe déjà"))
                .when(facadeGestionUtilisateurs).ajouterEtudiant(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/etudiant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization",myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isConflict());  // Vérifier le message d'erreur
    }

    // Test lorsque les données de l'étudiant sont invalides
    @Test
    public void testPostEtudiantDonnéesInvalides() throws Exception {
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "babar";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Données de l'étudiant invalides (par exemple, email manquant)
        EtudiantDTO etudiant = new EtudiantDTO("", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler une exception d'argument illégal (données invalides)
        doThrow(new IllegalArgumentException("Données d'étudiant invalides"))
                .when(facadeGestionUtilisateurs).ajouterEtudiant(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/etudiant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization",myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isBadRequest());  // Vérifier le message d'erreur
    }

    // Test lorsque le serveur rencontre une erreur interne
    @Test
    public void testPostEtudiantErreurInterne() throws Exception {
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "babar";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Données de l'étudiant à envoyer dans la requête
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler une erreur interne du serveur
        doThrow(new RuntimeException("Erreur interne du serveur"))
                .when(facadeGestionUtilisateurs).ajouterEtudiant(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/etudiant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization",myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction putEtudiant ******/

    // Test pour la mise à jour réussie d'un étudiant par un administrateur
    @Test
    public void testPutEtudiantSuccess() throws Exception {
        // Données de l'étudiant à envoyer dans la requête
        String idEtu = "12345";
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        String passwordEncode ="g";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler la réponse de la façade pour renvoyer l'étudiant mis à jour
        doReturn(etudiant).when(facadeGestionUtilisateurs).modifierEtudiant(eq(idEtu), any(), any(), any(), any(), any());

        // Effectuer la requête PUT
        mockMvc.perform(put("/api/etudiant/{id}", idEtu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isOk())  // Vérifier le statut 200 OK
                .andExpect(jsonPath("$.email").value("etudiant@gmail.com"))  // Vérifier l'email dans la réponse
                .andExpect(jsonPath("$.nom").value("Dupont"));  // Vérifier le nom de l'étudiant dans la réponse
    }

    @Test
    public void testPutEtudiantForbidden() throws Exception {
        // Données de l'étudiant à envoyer dans la requête
        String idEtu = "12345";
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        String passwordEncode =",,";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, "Admin");

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler la réponse de la façade pour renvoyer l'étudiant mis à jour
        doReturn(etudiant).when(facadeGestionUtilisateurs).modifierEtudiant(eq(idEtu), any(), any(), any(), any(), any());

        // Effectuer la requête PUT
        mockMvc.perform(put("/api/etudiant/{id}", idEtu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isForbidden());
    }

    // Test lorsque l'étudiant avec l'ID spécifié n'est pas trouvé
    @Test
    public void testPutEtudiantEtudiantNonTrouve() throws Exception {
        String idEtu = "12345";
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception EtudiantNonTrouveException
        doThrow(new EtudiantNonTrouveException("Étudiant avec l'ID " + idEtu + " non trouvé"))
                .when(facadeGestionUtilisateurs).modifierEtudiant(eq(idEtu), any(), any(), any(), any(), any());

        // Effectuer la requête PUT
        mockMvc.perform(put("/api/etudiant/{id}", idEtu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isNotFound());
    }

    // Test lorsque les données de l'étudiant sont invalides
    @Test
    public void testPutEtudiantDonnéesInvalides() throws Exception {
        String idEtu = "12345";
        EtudiantDTO etudiant = new EtudiantDTO("", "Jean", "Dupont",  // Email vide
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception IllegalArgumentException pour des données invalides
        doThrow(new IllegalArgumentException("Données de l'étudiant invalides"))
                .when(facadeGestionUtilisateurs).modifierEtudiant(eq(idEtu), any(), any(), any(), any(), any());

        // Effectuer la requête PUT
        mockMvc.perform(put("/api/etudiant/{id}", idEtu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isBadRequest());
    }

    // Test lorsque le serveur rencontre une erreur interne
    @Test
    public void testPutEtudiantErreurInterne() throws Exception {
        String idEtu = "12345";
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@gmail.com", "Jean", "Dupont",
                new MaitreDeStageDTO("karim@gmail.com", "Karim", "Karim", "Entreprise"),
                new ProfesseurDTO("professeur@gmail.com", "Professeur", "Professeur"));

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une erreur interne du serveur
        doThrow(new RuntimeException("Erreur interne du serveur"))
                .when(facadeGestionUtilisateurs).modifierEtudiant(eq(idEtu), any(), any(), any(), any(), any());

        // Effectuer la requête PUT
        mockMvc.perform(put("/api/etudiant/{id}", idEtu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(etudiant)))
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction deleteEtudiant ******/

    @Test
    public void testDeleteEtudiantSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // ID de l'étudiant à supprimer
        String idToDelete = "12345";

        // Simuler la suppression réussie
        doNothing().when(facadeGestionUtilisateurs).supprimerEtudiant(idToDelete);

        // Effectuer la requête DELETE et vérifier le statut 200 OK
        mockMvc.perform(delete("/api/etudiant/{id}", idToDelete)
                        .header("Authorization", myToken))
                .andExpect(status().isNoContent());  // Vérifier le message de la réponse
    }

    @Test
    public void testDeleteEtudiantNotFound() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // ID de l'étudiant qui n'existe pas
        String idToDelete = "99999";

        // Simuler l'exception UtilisateurNonTrouveException
        doThrow(new UtilisateurNonTrouveException("Étudiant non trouvé")).when(facadeGestionUtilisateurs).supprimerEtudiant(idToDelete);

        // Effectuer la requête DELETE et vérifier le statut 404 (Not Found)
        mockMvc.perform(delete("/api/etudiant/{id}", idToDelete)
                        .header("Authorization", myToken))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteEtudiantInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // ID de l'étudiant à supprimer
        String idToDelete = "12345";

        // Simuler une exception RuntimeException
        doThrow(new RuntimeException("Erreur interne du serveur")).when(facadeGestionUtilisateurs).supprimerEtudiant(idToDelete);

        // Effectuer la requête DELETE et vérifier le statut 500 (Internal Server Error)
        mockMvc.perform(delete("/api/etudiant/{id}", idToDelete)
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void testDeleteEtudiantForbidden() throws Exception {
        // Simuler un utilisateur sans rôle ADMIN
        String email = "prof@univ-orleans.fr";
        String nom = "Professeur";
        String password = "profpassword";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide pour un utilisateur non ADMIN
        String myToken = "Bearer " + genereToken.apply(personne);

        // ID de l'étudiant à supprimer
        String idToDelete = "12345";

        // Effectuer la requête DELETE et vérifier le statut 403 (Forbidden)
        mockMvc.perform(delete("/api/etudiant/{id}", idToDelete)
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());  // Vérifier que le statut est 403 Forbidden
    }

    /****** Tests pour la fonction getProfesseurs ******/

    @Test
    public void testGetProfesseursSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer une liste simulée de professeurs
        ProfesseurDTO professeur1 = new ProfesseurDTO("prof1@univ-orleans.fr", "Prof1", "Nom1");
        ProfesseurDTO professeur2 = new ProfesseurDTO("prof2@univ-orleans.fr", "Prof2", "Nom2");
        List<ProfesseurDTO> professeurs = Arrays.asList(professeur1, professeur2);

        // Simuler la réponse de la façade pour renvoyer la liste des professeurs
        doReturn(professeurs).when(facadeGestionUtilisateurs).recupererProfesseurs();

        // Effectuer la requête GET
        mockMvc.perform(get("/api/professeur")
                        .header("Authorization", myToken))
                .andExpect(status().isOk())  // Vérifier que la réponse a un statut 200 OK
                .andExpect(jsonPath("$.length()").value(2))  // Vérifier le nombre de professeurs dans la réponse
                .andExpect(jsonPath("$[0].email").value("prof1@univ-orleans.fr"))  // Vérifier le premier professeur
                .andExpect(jsonPath("$[1].email").value("prof2@univ-orleans.fr"));  // Vérifier le second professeur
    }

    @Test
    public void testGetProfesseursForbidden() throws Exception {
        // Simuler un utilisateur NON ADMIN
        String email = "user@univ-orleans.fr";
        String nom = "User";
        String password = "userpassword";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Effectuer la requête GET et vérifier le statut 403 (Forbidden)
        mockMvc.perform(get("/api/professeur")
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());  // Vérifier que l'accès est interdit
    }

    @Test
    public void testGetProfesseursInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une erreur interne dans la récupération des professeurs
        doThrow(new RuntimeException("Erreur interne du serveur"))
                .when(facadeGestionUtilisateurs).recupererProfesseurs();

        // Effectuer la requête GET et vérifier le statut 500
        mockMvc.perform(get("/api/professeur")
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());  // Vérifier le statut 500
    }

    /****** Tests pour la fonction postProfesseur ******/

    @Test
    public void testPostProfesseurSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur à ajouter
        ProfesseurDTO professeurDTO = new ProfesseurDTO("prof3@univ-orleans.fr", "Prof3", "Nom3");

        // Simuler la réponse de la façade pour ajouter le professeur
        doReturn(professeurDTO).when(facadeGestionUtilisateurs).ajouterProfesseur(any(), any(), any());

        // Effectuer la requête POST pour ajouter un professeur
        mockMvc.perform(post("/api/professeur")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isOk());
    }

    @Test
    public void testPostProfesseurForbidden() throws Exception {
        // Simuler un utilisateur NON ADMIN
        String email = "user@univ-orleans.fr";
        String nom = "User";
        String password = "userpassword";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur à ajouter
        ProfesseurDTO professeurDTO = new ProfesseurDTO("prof4@univ-orleans.fr", "Prof4", "Nom4");

        // Effectuer la requête POST pour ajouter un professeur et vérifier le statut 403
        mockMvc.perform(post("/api/professeur")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isForbidden());  // Vérifier que l'accès est interdit
    }

    @Test
    public void testPostProfesseurConflict() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur à ajouter
        ProfesseurDTO professeurDTO = new ProfesseurDTO("prof1@univ-orleans.fr", "Prof1", "Nom1");

        // Simuler une exception UtilisateurDejaExistantException
        doThrow(new UtilisateurDejaExistantException("Un professeur avec cet email existe déjà."))
                .when(facadeGestionUtilisateurs).ajouterProfesseur(any(),any(), any());

        // Effectuer la requête POST pour ajouter un professeur et vérifier le statut 409
        mockMvc.perform(post("/api/professeur")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isConflict());  // Vérifier le statut 409
    }

    @Test
    public void testPostProfesseurInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        // Simuler le mot de passe encodé correspondant
        String passwordEncode = "bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Générer un token d'authentification valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur DTO à ajouter
        ProfesseurDTO professeurDTO = new ProfesseurDTO("prof6@univ-orleans.fr", "Prof6", "Nom6");

        // Simuler une erreur interne lors de l'ajout du professeur
        doThrow(new RuntimeException("Erreur interne du serveur"))
                .when(facadeGestionUtilisateurs)
                .ajouterProfesseur(any(), any(), any());

        // Effectuer la requête POST pour ajouter un professeur
        mockMvc.perform(post("/api/professeur")
                        .header("Authorization", myToken) // Ajouter l'en-tête Authorization
                        .contentType(MediaType.APPLICATION_JSON) // Spécifier le type de contenu
                        .content(objectMapper.writeValueAsString(professeurDTO))) // Convertir l'objet en JSON
                .andExpect(status().isInternalServerError());
    }


    @Test
    public void testPostProfesseurBadRequest() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur avec des données invalides (par exemple, email vide)
        ProfesseurDTO professeurDTO = new ProfesseurDTO("", "Prof5", "Nom5");

        // Simuler une exception IllegalArgumentException
        doThrow(new IllegalArgumentException("Données invalides fournies"))
                .when(facadeGestionUtilisateurs).ajouterProfesseur(any(),any(),any());

        // Effectuer la requête POST pour ajouter un professeur et vérifier le statut 400
        mockMvc.perform(post("/api/professeur")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isBadRequest());  // Vérifier le message d'erreur dans la réponse
    }

    /****** Tests pour la fonction putProfesseur ******/

    @Test
    public void testPutProfesseurSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur à modifier
        String idProfesseur = "123";
        ProfesseurDTO professeurDTO = new ProfesseurDTO("prof3@univ-orleans.fr", "Prof3", "Nom3");

        // Simuler la réponse de la façade pour modifier le professeur
        doReturn(professeurDTO).when(facadeGestionUtilisateurs).modifierProfesseur(
                any(),
                any(),
                any(),
                any()
        );

        // Effectuer la requête PUT pour modifier le professeur
        mockMvc.perform(put("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isOk())  // Vérifier le statut 200 OK
                .andExpect(jsonPath("$.email").value(professeurDTO.getEmail()))  // Vérifier l'email modifié
                .andExpect(jsonPath("$.nom").value(professeurDTO.getNom()));  // Vérifier le nom modifié
    }

    @Test
    public void testPutProfesseurForbidden() throws Exception {
        // Simuler un utilisateur NON ADMIN
        String email = "user@univ-orleans.fr";
        String nom = "User";
        String password = "userpassword";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur à modifier
        String idProfesseur = "123";
        ProfesseurDTO professeurDTO = new ProfesseurDTO("prof3@univ-orleans.fr", "Prof3", "Nom3");

        // Effectuer la requête PUT pour modifier un professeur avec un utilisateur non admin et vérifier le statut 403 (Forbidden)
        mockMvc.perform(put("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isForbidden());  // Vérifier que l'accès est interdit
    }

    @Test
    public void testPutProfesseurNotFound() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur à modifier
        String idProfesseur = "123";
        ProfesseurDTO professeurDTO = new ProfesseurDTO("prof3@univ-orleans.fr", "Prof3", "Nom3");

        // Simuler une exception ProfesseurNonTrouveException
        doThrow(new ProfesseurNonTrouveException("Professeur avec l'ID " + idProfesseur + " non trouvé"))
                .when(facadeGestionUtilisateurs).modifierProfesseur(any(),any(), any(), any());

        // Effectuer la requête PUT et vérifier le statut 404 (Not Found)
        mockMvc.perform(put("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isNotFound());  // Vérifier le statut 404 (Not Found)
    }

    @Test
    public void testPutProfesseurBadRequest() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur avec des données invalides (par exemple, email vide)
        String idProfesseur = "123";
        ProfesseurDTO professeurDTO = new ProfesseurDTO("", "Prof3", "Nom3");

        // Simuler une exception IllegalArgumentException
        doThrow(new IllegalArgumentException("Données invalides pour le professeur"))
                .when(facadeGestionUtilisateurs).modifierProfesseur(any(), any(), any(),any());

        // Effectuer la requête PUT et vérifier le statut 400 (Bad Request)
        mockMvc.perform(put("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isBadRequest());  // Vérifier le statut 400 (Bad Request)
    }

    @Test
    public void testPutProfesseurInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un professeur à modifier
        String idProfesseur = "123";
        ProfesseurDTO professeurDTO = new ProfesseurDTO("prof3@univ-orleans.fr", "Prof3", "Nom3");

        // Simuler une erreur interne dans la modification du professeur
        doThrow(new RuntimeException("Erreur interne du serveur"))
                .when(facadeGestionUtilisateurs).modifierProfesseur(any(),any(), any(), any());

        // Effectuer la requête PUT et vérifier le statut 500 (Internal Server Error)
        mockMvc.perform(put("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(professeurDTO)))
                .andExpect(status().isInternalServerError());  // Vérifier le statut 500 (Internal Server Error)
    }

    /****** Tests pour la fonction getProfesseur ******/

    @Test
    public void testGetProfesseurSuccess() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        ProfesseurDTO professeur = new ProfesseurDTO(email, password, nom);
        professeur.setId("1");

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, password);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Simulation de la récupération du professeur par ID
        doReturn(professeur).when(facadeGestionUtilisateurs).recupererProfesseurById("1");

        // Effectuer la requête GET
        mockMvc.perform(get("/api/professeur/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("prof@gmail.com"))
                .andExpect(jsonPath("$.nom").value("Professeur Test"));
    }

    @Test
    public void testGetProfesseurForbidden() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        String passwordEncode = "fff";
        ProfesseurDTO professeur = new ProfesseurDTO(email, password, nom);
        professeur.setId("2"); // ID différent de celui demandé

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête GET pour un autre professeur
        mockMvc.perform(get("/api/professeur/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetProfesseurNotFound() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        ResponsableAnneeDTO professeur = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, password);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Simulation de l'exception ProfesseurNonTrouveException
        doThrow(new ProfesseurNonTrouveException("Professeur non trouvé"))
                .when(facadeGestionUtilisateurs).recupererProfesseurById("999");

        // Effectuer la requête GET pour un ID inexistant
        mockMvc.perform(get("/api/professeur/999")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetProfesseurBadRequestInvalidId() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        ResponsableAnneeDTO professeur = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, password);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Simulation d'une exception IllegalArgumentException pour un ID invalide
        doThrow(new IllegalArgumentException("ID invalide"))
                .when(facadeGestionUtilisateurs).recupererProfesseurById("invalid-id");

        // Effectuer la requête GET avec un ID invalide
        mockMvc.perform(get("/api/professeur/invalid-id")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetProfesseurInternalServerError() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        ProfesseurDTO professeur = new ProfesseurDTO(email, password, nom);
        professeur.setId("1");

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, password);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Simulation d'une exception RuntimeException pour une erreur interne
        doThrow(new RuntimeException("Erreur interne"))
                .when(facadeGestionUtilisateurs).recupererProfesseurById("1");

        // Effectuer la requête GET avec une erreur interne
        mockMvc.perform(get("/api/professeur/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction deleteProfesseur ******/

    @Test
    public void testDeleteProfesseurSuccess() throws Exception {
        // ID du professeur à supprimer
        String idProfesseur = "123";

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler la suppression du professeur par la façade
        doNothing().when(facadeGestionUtilisateurs).supprimerProfesseurById(idProfesseur);

        // Effectuer la requête DELETE pour supprimer le professeur
        mockMvc.perform(delete("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken))
                .andExpect(status().isOk())  // Vérifier le statut 200 OK
                .andExpect(content().string("Professeur avec l'ID " + idProfesseur + " supprimé."));  // Vérifier le message de succès
    }

    // Test lorsque l'utilisateur n'a pas le rôle ADMIN
    @Test
    public void testDeleteProfesseurForbidden() throws Exception {
        // ID du professeur à supprimer
        String idProfesseur = "123";

        // Simuler un utilisateur PROFESSEUR
        String email = "professeur@univ-orleans.fr";
        String password = "profPassword";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, "Professeur");

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Effectuer la requête DELETE et vérifier qu'un utilisateur non-admin obtient un statut FORBIDDEN
        mockMvc.perform(delete("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());
    }

    // Test lorsque le professeur à supprimer n'est pas trouvé
    @Test
    public void testDeleteProfesseurNonTrouve() throws Exception {
        // ID du professeur à supprimer
        String idProfesseur = "123";

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception ProfesseurNonTrouveException
        doThrow(new ProfesseurNonTrouveException("Professeur avec l'ID " + idProfesseur + " non trouvé"))
                .when(facadeGestionUtilisateurs).supprimerProfesseurById(idProfesseur);

        // Effectuer la requête DELETE et vérifier le statut 404 (Not Found)
        mockMvc.perform(delete("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken))
                .andExpect(status().isNotFound());
    }

    // Test lorsque la suppression est interdite à cause des étudiants associés au professeur
    @Test
    public void testDeleteProfesseurOperationInterdite() throws Exception {
        // ID du professeur à supprimer
        String idProfesseur = "123";

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception OperationInterditeException
        doThrow(new OperationInterditeException("Il y a des étudiants associés à ce professeur"))
                .when(facadeGestionUtilisateurs).supprimerProfesseurById(idProfesseur);

        // Effectuer la requête DELETE et vérifier le statut 403 (Forbidden)
        mockMvc.perform(delete("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());
    }

    // Test lorsque l'ID du professeur est invalide
    @Test
    public void testDeleteProfesseurIdInvalide() throws Exception {
        // ID du professeur à supprimer (invalide)
        String idProfesseur = "abc";

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception IllegalArgumentException
        doThrow(new IllegalArgumentException("ID de professeur invalide"))
                .when(facadeGestionUtilisateurs).supprimerProfesseurById(idProfesseur);

        // Effectuer la requête DELETE et vérifier le statut 400 (Bad Request)
        mockMvc.perform(delete("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken))
                .andExpect(status().isBadRequest());
    }

    // Test lorsque le serveur rencontre une erreur interne
    @Test
    public void testDeleteProfesseurErreurInterne() throws Exception {
        // ID du professeur à supprimer
        String idProfesseur = "123";

        // Simuler un administrateur
        String email = "admin@univ-orleans.fr";
        String password = "adminPassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, "Admin");

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une erreur interne du serveur
        doThrow(new RuntimeException("Erreur interne du serveur"))
                .when(facadeGestionUtilisateurs).supprimerProfesseurById(idProfesseur);

        // Effectuer la requête DELETE et vérifier le statut 500 (Internal Server Error)
        mockMvc.perform(delete("/api/professeur/{id}", idProfesseur)
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction recupererEtudiantsProfesseur ******/

    @Test
    public void testRecupererEtudiantsProfesseurSuccess() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        String passwordEncode = "gggg";
        ProfesseurDTO professeur = new ProfesseurDTO(email, password, nom);
        professeur.setId("1");

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Liste simulée d'étudiants
        List<EtudiantDTO> etudiants = Arrays.asList(
                new EtudiantDTO("etudiant1@gmail.com", "Jean", "Dupont", null, professeur),
                new EtudiantDTO("etudiant2@gmail.com", "Marie", "Durand", null, professeur)
        );
        doReturn(etudiants).when(facadeGestionUtilisateurs).recupererEtudiantsProfesseur("1");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête GET
        mockMvc.perform(get("/api/professeur/1/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("etudiant1@gmail.com"))
                .andExpect(jsonPath("$[1].email").value("etudiant2@gmail.com"));
    }

    @Test
    public void testRecupererEtudiantsProfesseurForbidden() throws Exception {
        // Création d'un professeur connecté avec un ID différent
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        String passwordEncode = "gggg";
        ProfesseurDTO professeur = new ProfesseurDTO(email, password, nom);
        professeur.setId("2");

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête GET pour un autre professeur
        mockMvc.perform(get("/api/professeur/1/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    public void testRecupererEtudiantsProfesseurNotFound() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        String passwordEncode = "gggg";
        ResponsableAnneeDTO professeur = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation de l'exception ProfesseurNonTrouveException
        doThrow(new ProfesseurNonTrouveException("Professeur non trouvé"))
                .when(facadeGestionUtilisateurs).recupererEtudiantsProfesseur("999");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête GET pour un ID inexistant
        mockMvc.perform(get("/api/professeur/999/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void testRecupererEtudiantsProfesseurBadRequestInvalidId() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        String passwordEncode = "gggg";
        ResponsableAnneeDTO professeur = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation d'une exception IllegalArgumentException
        doThrow(new IllegalArgumentException("ID invalide"))
                .when(facadeGestionUtilisateurs).recupererEtudiantsProfesseur("invalid-id");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête GET avec un ID invalide
        mockMvc.perform(get("/api/professeur/invalid-id/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testRecupererEtudiantsProfesseurInternalServerError() throws Exception {
        // Création d'un professeur connecté
        String email = "prof@gmail.com";
        String nom = "Professeur Test";
        String password = "password";
        String passwordEncode = "gggg";
        ProfesseurDTO professeur = new ProfesseurDTO(email, password, nom);
        professeur.setId("1");

        // Simulation des comportements
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation d'une exception RuntimeException
        doThrow(new RuntimeException("Erreur interne"))
                .when(facadeGestionUtilisateurs).recupererEtudiantsProfesseur("1");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête GET avec une erreur interne
        mockMvc.perform(get("/api/professeur/1/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction getMaitresDeStage  ******/

    @Test
    public void testgetMaitresDeStageSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "celestine";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        // Simuler un utilisateur avec un rôle ADMIN
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une liste d'étudiants
        Collection<MaitreDeStageDTO> mds = Arrays.asList(
                new MaitreDeStageDTO("1@gmail.com", "Jean", "Dupont","vbn"),
                new MaitreDeStageDTO("2@gmail.com", "Marie", "Durand", "fgh")
        );

        // Simuler la réponse de la façade pour renvoyer la liste des étudiants
        doReturn(mds).when(facadeGestionUtilisateurs).recupererMaitresDeStage();

        // Effectuer la requête mockée
        mockMvc.perform(get("/api/maitre-de-stage")
                        .header("Authorization", myToken))  // Passer le token dans l'en-tête Authorization
                .andDo(print())  // Afficher la réponse pour le débogage
                .andExpect(status().isOk())  // Vérifier le statut 200 OK
                .andExpect(jsonPath("$").isArray())  // Vérifier que la réponse est une liste
                .andExpect(jsonPath("$.length()").value(2));  // Vérifier qu'il y a 2 étudiants
    }

    @Test
    public void testgetMaitresDeStageListeVide() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception ListeVideException
        doThrow(new ListeVideException("Aucun mds trouvé")).when(facadeGestionUtilisateurs).recupererMaitresDeStage();

        // Effectuer la requête mockée et vérifier le code de statut 204 (No Content)
        mockMvc.perform(get("/api/maitre-de-stage")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNoContent()); // S'assurer que la réponse a un statut 204
    }

    @Test
    public void testgetMaitresDeStageInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler une exception générique
        doThrow(new RuntimeException("Erreur interne du serveur")).when(facadeGestionUtilisateurs).recupererMaitresDeStage();

        // Effectuer la requête mockée et vérifier le code de statut 500 (Internal Server Error)
        mockMvc.perform(get("/api/maitre-de-stage")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError()); // S'assurer que la réponse a un statut 500
    }

    @Test
    public void testgetMaitresDeStageForbidden() throws Exception {
        // Simuler un utilisateur sans rôle ADMIN
        String email = "yohan.boichut@univ-orleans.fr";
        String nom = "yohan";
        String password = "babar";
        String passwordEncode = "celestine";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide pour un utilisateur non ADMIN
        String myToken = "Bearer " + genereToken.apply(personne);

        // Effectuer la requête mockée et vérifier le code de statut 403 (Forbidden)
        mockMvc.perform(get("/api/maitre-de-stage")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    /****** Tests pour la fonction postMaitresDeStage  ******/

    @Test
    public void testPostMaitreDeStageSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO pour l'ajout
        MaitreDeStageDTO mds = new MaitreDeStageDTO("newemail@domain.com", "John", "Doe", "Company XYZ");

        // Simuler la réponse de la façade pour ajouter un nouveau maître de stage
        doReturn(mds).when(facadeGestionUtilisateurs).ajouterMaitreDeStage(any(), any(),any(), any());

        // Effectuer la requête POST et vérifier le statut 200 OK
        mockMvc.perform(post("/api/maitre-de-stage")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isOk()) // Vérifier que le statut est 200 OK
                .andExpect(jsonPath("$.email").value(mds.getEmail()))  // Vérifier l'email du maître de stage
                .andExpect(jsonPath("$.nom").value(mds.getNom()))  // Vérifier le nom du maître de stage
                .andExpect(jsonPath("$.entreprise").value(mds.getEntreprise()));  // Vérifier l'entreprise du maître de stage
    }

    @Test
    public void testPostMaitreDeStageForbidden() throws Exception {
        // Simuler un utilisateur NON ADMIN (par exemple, Professeur)
        String email = "prof@univ-orleans.fr";
        String nom = "Professeur";
        String password = "profpassword";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide pour un non ADMIN
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO pour l'ajout
        MaitreDeStageDTO mds = new MaitreDeStageDTO("newemail@domain.com", "John", "Doe", "Company XYZ");

        // Effectuer la requête POST et vérifier le statut 403 (Forbidden) car l'utilisateur n'est pas ADMIN
        mockMvc.perform(post("/api/maitre-de-stage")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isForbidden());  // Vérifier que l'accès est interdit
    }

    @Test
    public void testPostMaitreDeStageConflict() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO pour l'ajout
        MaitreDeStageDTO mds = new MaitreDeStageDTO("existingemail@domain.com", "John", "Doe", "Company XYZ");

        // Simuler une exception UtilisateurDejaExistantException
        doThrow(new UtilisateurDejaExistantException("Utilisateur déjà existant"))
                .when(facadeGestionUtilisateurs).ajouterMaitreDeStage(any(), any(), any(), any());

        // Effectuer la requête POST et vérifier le statut 409 (Conflict) car l'utilisateur existe déjà
        mockMvc.perform(post("/api/maitre-de-stage")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isConflict());  // Vérifier que le statut est 409 Conflict
    }

    @Test
    public void testPostMaitreDeStageInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO pour l'ajout
        MaitreDeStageDTO mds = new MaitreDeStageDTO("newemail@domain.com", "John", "Doe", "Company XYZ");

        // Simuler une exception RuntimeException
        doThrow(new RuntimeException("Erreur interne du serveur"))
                .when(facadeGestionUtilisateurs).ajouterMaitreDeStage(any(), any(), any(), any());

        // Effectuer la requête POST et vérifier le statut 500 (Internal Server Error)
        mockMvc.perform(post("/api/maitre-de-stage")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction putMaitreDeStage  ******/

    @Test
    public void testPutMaitreDeStageSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO pour mettre à jour
        MaitreDeStageDTO mds = new MaitreDeStageDTO("newemail@domain.com", "John", "Doe", "Company XYZ");

        // Simuler la réponse de la façade pour la mise à jour du maître de stage
        doReturn(mds).when(facadeGestionUtilisateurs).modifierMaitreDeStageById(any(), any(), any(), any(), any());

        // Effectuer la requête PUT pour modifier un maître de stage et vérifier le statut 200 OK
        mockMvc.perform(put("/api/maitre-de-stage/{id}", "1")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isOk()) // Vérifier que le statut est 200 OK
                .andExpect(jsonPath("$.email").value(mds.getEmail()))  // Vérifier l'email modifié
                .andExpect(jsonPath("$.nom").value(mds.getNom()))  // Vérifier le nom modifié
                .andExpect(jsonPath("$.entreprise").value(mds.getEntreprise()));  // Vérifier l'entreprise modifiée
    }

    @Test
    public void testPutMaitreDeStageForbidden() throws Exception {
        // Simuler un utilisateur NON ADMIN (par exemple, Professeur)
        String email = "prof@univ-orleans.fr";
        String nom = "Professeur";
        String password = "profpassword";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide pour un non ADMIN
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO pour mettre à jour
        MaitreDeStageDTO mds = new MaitreDeStageDTO("newemail@domain.com", "John", "Doe", "Company XYZ");

        // Effectuer la requête PUT et vérifier le statut 403 (Forbidden) car l'utilisateur n'est pas ADMIN
        mockMvc.perform(put("/api/maitre-de-stage/{id}", "1")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isForbidden());  // Vérifier que l'accès est interdit
    }

    @Test
    public void testPutMaitreDeStageNotFound() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO pour mettre à jour
        MaitreDeStageDTO mds = new MaitreDeStageDTO("newemail@domain.com", "John", "Doe", "Company XYZ");

        // Simuler une exception UtilisateurNonTrouveException
        doThrow(new UtilisateurNonTrouveException("Maître de stage avec l'ID 1 non trouvé"))
                .when(facadeGestionUtilisateurs).modifierMaitreDeStageById(any(), any(), any(), any(), any());

        // Effectuer la requête PUT et vérifier le statut 404 (Not Found)
        mockMvc.perform(put("/api/maitre-de-stage/{id}", "1")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isNotFound());  // Vérifier que le statut est 404 Not Found
    }

    @Test
    public void testPutMaitreDeStageBadRequest() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO avec des données invalides (par exemple, email vide)
        MaitreDeStageDTO mds = new MaitreDeStageDTO("", "John", "Doe", "Company XYZ");

        // Simuler une exception IllegalArgumentException
        doThrow(new IllegalArgumentException("Données invalides pour le maître de stage"))
                    .when(facadeGestionUtilisateurs).modifierMaitreDeStageById(any(), any(), any(), any(), any());

        // Effectuer la requête PUT et vérifier le statut 400 (Bad Request)
        mockMvc.perform(put("/api/maitre-de-stage/{id}", "1")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isBadRequest());  // Vérifier que le statut est 400 Bad Request
    }

    @Test
    public void testPutMaitreDeStageInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // Créer un MaitreDeStageDTO pour mettre à jour
        MaitreDeStageDTO mds = new MaitreDeStageDTO("newemail@domain.com", "John", "Doe", "Company XYZ");

        // Simuler une exception RuntimeException
        doThrow(new RuntimeException("Erreur interne du serveur"))
                .when(facadeGestionUtilisateurs).modifierMaitreDeStageById(any(), any(), any(), any(), any());

        // Effectuer la requête PUT et vérifier le statut 500 (Internal Server Error)
        mockMvc.perform(put("/api/maitre-de-stage/{id}", "1")
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mds)))
                .andExpect(status().isInternalServerError());  // Vérifier que le statut est 500 Internal Server Error
    }

    /****** Tests pour la fonction deleteMaitresDeStage  ******/

    @Test
    public void testDeleteMaitreDeStageSuccess() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // ID du maître de stage à supprimer
        String idToDelete = "12345";

        // Simuler la suppression réussie
        doNothing().when(facadeGestionUtilisateurs).supprimerMaitreDeStageById(idToDelete);

        // Effectuer la requête DELETE et vérifier le statut 200 OK
        mockMvc.perform(delete("/api/maitre-de-stage/{id}", idToDelete)
                        .header("Authorization", myToken))
                .andExpect(status().isOk())  // Vérifier que le statut est 200 OK
                .andExpect(content().string("Professeur avec l'ID " + idToDelete + " supprimé."));  // Vérifier le message de la réponse
    }

    @Test
    public void testDeleteMaitreDeStageNotFound() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // ID du maître de stage qui n'existe pas
        String idToDelete = "99999";

        // Simuler l'exception MaitreDeStageNonTrouveException
        doThrow(new MaitreDeStageNonTrouveException("Maître de stage non trouvé")).when(facadeGestionUtilisateurs).supprimerMaitreDeStageById(idToDelete);

        // Effectuer la requête DELETE et vérifier le statut 404 (Not Found)
        mockMvc.perform(delete("/api/maitre-de-stage/{id}", idToDelete)
                        .header("Authorization", myToken))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteMaitreDeStageForbidden() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // ID du maître de stage dont la suppression est interdite (étudiants associés)
        String idToDelete = "12345";

        // Simuler l'exception OperationInterditeException (ex: étudiants associés)
        doThrow(new OperationInterditeException("Des étudiants sont encore associés à ce maître de stage")).when(facadeGestionUtilisateurs).supprimerMaitreDeStageById(idToDelete);

        // Effectuer la requête DELETE et vérifier le statut 403 (Forbidden)
        mockMvc.perform(delete("/api/maitre-de-stage/{id}", idToDelete)
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testDeleteMaitreDeStageInternalServerError() throws Exception {
        // Simuler un utilisateur ADMIN
        String email = "admin@univ-orleans.fr";
        String nom = "Admin";
        String password = "adminpassword";
        ResponsableAnneeDTO personne = new ResponsableAnneeDTO(email, password, nom);

        String passwordEncode ="bbb";
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token pour créer un token valide
        String myToken = "Bearer " + genereToken.apply(personne);

        // ID du maître de stage pour la suppression
        String idToDelete = "12345";

        // Simuler une exception RuntimeException
        doThrow(new RuntimeException("Erreur interne du serveur")).when(facadeGestionUtilisateurs).supprimerMaitreDeStageById(idToDelete);

        // Effectuer la requête DELETE et vérifier le statut 500 (Internal Server Error)
        mockMvc.perform(delete("/api/maitre-de-stage/{id}", idToDelete)
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());  // Vérifier le message d'erreur
    }

    /****** Tests pour la fonction getMaitreDeStage  ******/

    @Test
    public void testGetMaitreDeStageSuccess() throws Exception {
        // Création d'un maître de stage connecté
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode ="bbb";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO(email, password, nom, "Entreprise Test");
        maitreDeStage.setId("1");

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Simulation de la récupération du maître de stage par ID
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).recupererMaitreDeStageById("1");

        // Effectuer la requête GET
        mockMvc.perform(get("/api/maitre-de-stage/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("maitre@gmail.com"))
                .andExpect(jsonPath("$.nom").value("Maitre De Stage Test"))
                .andExpect(jsonPath("$.entreprise").value("Entreprise Test"));
    }

    @Test
    public void testGetMaitreDeStageForbidden() throws Exception {
        // Création d'un maître de stage connecté avec un ID différent
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode ="bbb";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO(email, password, nom, "Entreprise Test");
        maitreDeStage.setId("2"); // ID différent de celui demandé

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Effectuer la requête GET pour un autre maître de stage
        mockMvc.perform(get("/api/maitre-de-stage/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetMaitreDeStageNotFound() throws Exception {
        // Création d'un maître de stage connecté
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode = "ggg";
        ResponsableAnneeDTO maitreDeStage = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation de l'exception UtilisateurNonTrouveException
        doThrow(new UtilisateurNonTrouveException("Maître de stage non trouvé"))
                .when(facadeGestionUtilisateurs).recupererMaitreDeStageById("999");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Effectuer la requête GET pour un ID inexistant
        mockMvc.perform(get("/api/maitre-de-stage/999")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetMaitreDeStageInternalServerError() throws Exception {
        // Création d'un maître de stage connecté
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode ="bbb";
        ResponsableAnneeDTO maitreDeStage = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation d'une exception RuntimeException
        doThrow(new RuntimeException("Erreur interne"))
                .when(facadeGestionUtilisateurs).recupererMaitreDeStageById("1");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Effectuer la requête GET avec une erreur interne
        mockMvc.perform(get("/api/maitre-de-stage/1")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction getMaitreDeStageEtudiants  ******/

    @Test
    public void testGetMaitreDeStageEtudiantsSuccess() throws Exception {
        // Création d'un maître de stage connecté
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode = "gggg";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO(email, password, nom, "Entreprise Test");
        maitreDeStage.setId("1");

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Liste simulée d'étudiants
        List<EtudiantDTO> etudiants = Arrays.asList(
                new EtudiantDTO("etudiant1@gmail.com", "Jean", "Dupont", maitreDeStage, null),
                new EtudiantDTO("etudiant2@gmail.com", "Marie", "Durand", maitreDeStage, null)
        );
        doReturn(etudiants).when(facadeGestionUtilisateurs).recupererEtudiantsMaitreDeStage("1");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Effectuer la requête GET
        mockMvc.perform(get("/api/maitre-de-stage/1/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("etudiant1@gmail.com"))
                .andExpect(jsonPath("$[1].email").value("etudiant2@gmail.com"));
    }

    @Test
    public void testGetMaitreDeStageEtudiantsForbidden() throws Exception {
        // Création d'un maître de stage connecté avec un ID différent
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode = "gggg";
        MaitreDeStageDTO maitreDeStage = new MaitreDeStageDTO(email, password, nom, "Entreprise Test");
        maitreDeStage.setId("2"); // ID différent de celui demandé

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Effectuer la requête GET pour un autre maître de stage
        mockMvc.perform(get("/api/maitre-de-stage/1/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetMaitreDeStageEtudiantsNotFound() throws Exception {
        // Création d'un maître de stage connecté
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode = "gggg";
        ResponsableAnneeDTO maitreDeStage = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation de l'exception UtilisateurNonTrouveException
        doThrow(new UtilisateurNonTrouveException("Maître de stage non trouvé"))
                .when(facadeGestionUtilisateurs).recupererEtudiantsMaitreDeStage("999");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Effectuer la requête GET pour un ID inexistant
        mockMvc.perform(get("/api/maitre-de-stage/999/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetMaitreDeStageEtudiantsBadRequestInvalidId() throws Exception {
        // Création d'un maître de stage connecté
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode = "gggg";
        ResponsableAnneeDTO maitreDeStage = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation d'une exception IllegalArgumentException
        doThrow(new IllegalArgumentException("ID invalide"))
                .when(facadeGestionUtilisateurs).recupererEtudiantsMaitreDeStage("invalid-id");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Effectuer la requête GET avec un ID invalide
        mockMvc.perform(get("/api/maitre-de-stage/invalid-id/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetMaitreDeStageEtudiantsInternalServerError() throws Exception {
        // Création d'un maître de stage connecté
        String email = "maitre@gmail.com";
        String nom = "Maitre De Stage Test";
        String password = "password";
        String passwordEncode = "gggg";
        ResponsableAnneeDTO maitreDeStage = new ResponsableAnneeDTO(email, password, nom);

        // Simulation des comportements
        doReturn(maitreDeStage).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        // Simulation d'une exception RuntimeException
        doThrow(new RuntimeException("Erreur interne"))
                .when(facadeGestionUtilisateurs).recupererEtudiantsMaitreDeStage("1");

        // Utilisation du générateur de token
        String myToken = "Bearer " + genereToken.apply(maitreDeStage);

        // Effectuer la requête GET avec une erreur interne
        mockMvc.perform(get("/api/maitre-de-stage/1/etudiant")
                        .header("Authorization", myToken))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }



    /****** Tests pour la fonction creerReunion ******/

    @Test
    public void testCreerReunionSuccess() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babar";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);
        EtudiantDTO etu = mock(EtudiantDTO.class);

        // Données de la réunion
        ReunionDTO reunionDTO = new ReunionDTO("Réunion de test", "Sujet de réunion",
                personne, etu, "Salle 101");

        // Simuler la réponse de la façade pour renvoyer la réunion créée
        doReturn(reunionDTO).when(facadeGestionReunions).creerReunion(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/reunion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(reunionDTO)))
                .andExpect(status().isCreated());  // Vérifier le lieu
    }

    @Test
    public void testCreerReunionConflit_ReunionDejaExistante() throws Exception {
        // Préparation des données pour simuler le cas d'une réunion déjà existante
        String emailProf = "professeur@univ-orleans.fr";
        ProfesseurDTO professeur = new ProfesseurDTO(emailProf, "password123", "Professeur");
        MaitreDeStageDTO mds = Mockito.mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO("etudiant@univ-orleans.fr", "password456", "Etudiant", mds, professeur);


        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailProf);
        String myToken = "Bearer " + genereToken.apply(professeur);

        ReunionDTO reunionDTO = new ReunionDTO(
                "Réunion existante", // Commentaire
                "Sujet conflictuel", // Sujet
                professeur, // Professeur
                etudiant, // Étudiant
                "Salle 101" // Lieu
        );

        // Simuler l'exception levée par la façade
        doThrow(new ReunionDejaExistantException("Une réunion avec le même sujet pour cet étudiant existe déjà."))
                .when(facadeGestionReunions)
                .creerReunion(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/reunion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(reunionDTO)))
                .andExpect(status().isConflict());
    }


    @Test
    public void testCreerReunionForbidden() throws Exception {
        String email = "etudiant@univ-orleans.fr";
        String nom = "Etudiant";
        String password = "babar";
        String passwordEncode = "babar";

        // Simuler un utilisateur étudiant (non autorisé)
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        ProfesseurDTO prof = mock(ProfesseurDTO.class);

        EtudiantDTO personne = new EtudiantDTO(email, password, nom, mds, prof);
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        EtudiantDTO etu = mock(EtudiantDTO.class);
        // Données de la réunion
        ReunionDTO reunionDTO = new ReunionDTO("Réunion de test", "Sujet de réunion",
                prof, etu, "Salle 101");

        // Effectuer la requête POST
        mockMvc.perform(post("/api/reunion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(reunionDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testCreerReunionBadRequest() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babar";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);
        EtudiantDTO etu = mock(EtudiantDTO.class);

        // Données de la réunion avec un champ incorrect (par exemple un commentaire vide)
        ReunionDTO reunionDTO = new ReunionDTO("", "Sujet de réunion",
                personne, etu, "Salle 101");

        // Simuler une exception de type ProfesseurNonTrouveException
        doThrow(new IllegalArgumentException()).when(facadeGestionReunions).creerReunion(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/reunion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(reunionDTO)))
                .andExpect(status().isBadRequest());  // Vérifier que la réponse est 400 Bad Request
    }

    @Test
    public void testCreerReunionInternalServerError() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babar";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        EtudiantDTO etu = mock(EtudiantDTO.class);

        // Données de la réunion
        ReunionDTO reunionDTO = new ReunionDTO("Réunion de test", "Sujet de réunion",
                personne, etu , "Salle 101");

        // Simuler une exception interne
        doThrow(new RuntimeException("Erreur serveur")).when(facadeGestionReunions).creerReunion(any(), any(), any(), any(), any());

        // Effectuer la requête POST
        mockMvc.perform(post("/api/reunion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", myToken)
                        .content(objectMapper.writeValueAsString(reunionDTO)))
                .andExpect(status().isInternalServerError());  // Vérifier que la réponse est 500 Internal Server Error
    }

    /****** Tests pour la fonction getReunionsPlanifiees ******/

    @Test
    public void testGetReunionsPlanifieesUtilisateurSuccess() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babffar";
        ProfesseurDTO personne = new ProfesseurDTO(email,password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        EtudiantDTO etu = mock(EtudiantDTO.class);
        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        Collection<ReunionDTO> reunions = Arrays.asList(
                new ReunionDTO("Sujet 1", "Description 1", prof, etu, "Salle 1"),
                new ReunionDTO("Sujet 2", "Description 2", prof, etu, "Salle 2")
        );

        doReturn(reunions).when(facadeGestionReunions).recupereReunionsPlanifiees(idUtilisateur);

        mockMvc.perform(get("/api/{idutilisateur}/reunion/valide", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetReunionsPlanifieesUtilisateurListeVide() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babffar";
        ProfesseurDTO personne = new ProfesseurDTO(email,password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler un utilisateur non trouvé
        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        doThrow(new ListeVideException("La liste des réunions est vide.")).when(facadeGestionReunions).recupereReunionsPlanifiees(any());

        // Effectuer la requête GET
        mockMvc.perform(get("/api/{idutilisateur}/reunion/valide", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetReunionsPlanifieesForbidden() throws Exception {
        // Créer un utilisateur professeur et un étudiant
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babar";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, password, nom, mds, prof);
        etudiant.setId("3");
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);
        String myToken = "Bearer " + genereToken.apply(etudiant);

        // Effectuer la requête GET pour récupérer les réunions de l'utilisateur ID=5 (l'ID de l'étudiant)
        mockMvc.perform(get("/api/{idutilisateur}/reunion/valide", "5")  // Utiliser ID=5 pour l'étudiant
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());  // Vérifier le statut 403 Forbidden
    }

    @Test
    public void testGetReunionsPlanifieesServerError() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String passwordEncode = "baggbar";
        ProfesseurDTO personne = new ProfesseurDTO(email, "password", nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        doThrow(new RuntimeException("Erreur interne")).when(facadeGestionReunions).recupereReunionsPlanifiees(any());

        // Effectuer la requête GET
        mockMvc.perform(get("/api/{idUtilisateur}/reunion/valide", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());  // Vérifier le statut 500 Internal Server Error
    }

    /****** Tests pour la fonction getReunionsEnAttente ******/

    @Test
    public void testGetReunionsEnAttenteUtilisateurSuccess() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babffar";
        ProfesseurDTO personne = new ProfesseurDTO(email,password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        EtudiantDTO etu = mock(EtudiantDTO.class);
        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        Collection<ReunionDTO> reunions = Arrays.asList(
                new ReunionDTO("Sujet 1", "Description 1", prof, etu, "Salle 1"),
                new ReunionDTO("Sujet 2", "Description 2", prof, etu, "Salle 2")
        );

        doReturn(reunions).when(facadeGestionReunions).recupereReunionsEnAttente(idUtilisateur);

        mockMvc.perform(get("/api/{idutilisateur}/reunion/attente", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetReunionsAttenteUtilisateurListeVide() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babffar";
        ProfesseurDTO personne = new ProfesseurDTO(email,password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler un utilisateur non trouvé
        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        doThrow(new ListeVideException("La liste des réunions est vide.")).when(facadeGestionReunions).recupereReunionsEnAttente(any());

        // Effectuer la requête GET
        mockMvc.perform(get("/api/{idutilisateur}/reunion/attente", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetReunionsEnAttenteForbidden() throws Exception {
        // Créer un utilisateur professeur et un étudiant
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babar";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, password, nom, mds, prof);
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);
        String myToken = "Bearer " + genereToken.apply(etudiant);

        EtudiantDTO etu = mock(EtudiantDTO.class);
        doReturn("3").when(etu).getId();

        mockMvc.perform(get("/api/{idutilisateur}/reunion/attente", "5")  // Utiliser ID=5 pour l'étudiant
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());  // Vérifier le statut 403 Forbidden
    }

    @Test
    public void testGetReunionsEnAttenteServerError() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String passwordEncode = "baggbar";
        ProfesseurDTO personne = new ProfesseurDTO(email, "password", nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        doThrow(new RuntimeException("Erreur interne")).when(facadeGestionReunions).recupereReunionsEnAttente(any());

        // Effectuer la requête GET
        mockMvc.perform(get("/api/{idUtilisateur}/reunion/attente", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());  // Vérifier le statut 500 Internal Server Error
    }

    /****** Tests pour la fonction getReunionsHistorique ******/

    @Test
    public void testGetReunionsHistoriqueUtilisateurSuccess() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babffar";
        ProfesseurDTO personne = new ProfesseurDTO(email,password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        EtudiantDTO etu = mock(EtudiantDTO.class);
        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        Collection<ReunionDTO> reunions = Arrays.asList(
                new ReunionDTO("Sujet 1", "Description 1", prof, etu, "Salle 1"),
                new ReunionDTO("Sujet 2", "Description 2", prof, etu, "Salle 2")
        );

        doReturn(reunions).when(facadeGestionReunions).recupereHistoriqueReunions(any());

        mockMvc.perform(get("/api/{idutilisateur}/reunion/historique", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetReunionsHistoriqueUtilisateurListeVide() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babffar";
        ProfesseurDTO personne = new ProfesseurDTO(email,password, nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        // Simuler un utilisateur non trouvé
        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        doThrow(new ListeVideException("La liste des réunions est vide.")).when(facadeGestionReunions).recupereHistoriqueReunions(any());

        // Effectuer la requête GET
        mockMvc.perform(get("/api/{idutilisateur}/reunion/historique", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetReunionsHistoriqueForbidden() throws Exception {
        // Créer un utilisateur professeur et un étudiant
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babar";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, password, nom, mds, prof);
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);
        String myToken = "Bearer " + genereToken.apply(etudiant);

        EtudiantDTO etu = mock(EtudiantDTO.class);
        doReturn("3").when(etu).getId();

        mockMvc.perform(get("/api/{idutilisateur}/reunion/historique", "5")  // Utiliser ID=5 pour l'étudiant
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());  // Vérifier le statut 403 Forbidden
    }

    @Test
    public void testGetReunionsHistoriqueServerError() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String nom = "Yohan";
        String passwordEncode = "baggbar";
        ProfesseurDTO personne = new ProfesseurDTO(email, "password", nom);

        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(idUtilisateur).when(prof).getId();
        doThrow(new RuntimeException("Erreur interne")).when(facadeGestionReunions).recupereHistoriqueReunions(any());

        // Effectuer la requête GET
        mockMvc.perform(get("/api/{idUtilisateur}/reunion/historique", idUtilisateur)
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());  // Vérifier le statut 500 Internal Server Error
    }

    /****** Tests pour la fonction getReunionById ******/

    @Test
    public void testGetReunionByIdSuccess() throws Exception {
        // Préparation des données
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String idReunion = "456";

        ProfesseurDTO professeur = new ProfesseurDTO(email, "password", "Yohan");
        professeur.setId(idUtilisateur);

        EtudiantDTO etudiant = mock(EtudiantDTO.class);

        ReunionDTO reunion = new ReunionDTO("Description","Sujet",  professeur, etudiant, "Salle");
        reunion.setId(idReunion);

        // Mock des appels
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);

        String myToken = "Bearer " + genereToken.apply(professeur);

        // Requête et vérification
        mockMvc.perform(get("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Sujet"))
                .andExpect(jsonPath("$.commentaire").value("Description"))
                .andExpect(jsonPath("$.lieu").value("Salle"));
    }

    @Test
    public void testGetReunionByIdNotFound() throws Exception {
        // Préparation des données
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String idReunion = "456";
        ProfesseurDTO professeur = new ProfesseurDTO(email, "password", "Yohan");
        professeur.setId(idUtilisateur);

        // Mock des appels
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doThrow(new ReunionNonTrouveException("Réunion non trouvée")).when(facadeGestionReunions).getReunionById(idReunion);

        String myToken = "Bearer " + genereToken.apply(professeur);

        // Requête et vérification
        mockMvc.perform(get("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetReunionByIdForbidden() throws Exception {
        // Préparation des données
        String email = "etudiant@univ-orleans.fr";
        String idUtilisateurConnecte = "123"; // ID de l'utilisateur connecté
        String idReunion = "456"; // ID de la réunion

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiantConnecte = new EtudiantDTO(email, "password", "Jean", mds, prof);
        etudiantConnecte.setId(idUtilisateurConnecte);

        // Étudiant lié à la réunion (différent de l'utilisateur connecté)
        EtudiantDTO etudiantReunion = new EtudiantDTO();
        etudiantReunion.setId("45");

        // Réunion liée à un autre étudiant (pas à l'utilisateur connecté)
        ReunionDTO reunion = new ReunionDTO();
        reunion.setEtudiant(etudiantReunion);
        reunion.setMaitreDeStage(mds);
        reunion.setProfesseur(prof);

        // Mock des appels
        doReturn(etudiantConnecte).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(any());

        // Génération du token pour l'étudiant
        String myToken = "Bearer " + genereToken.apply(etudiantConnecte);

        // Effectuer la requête GET et vérifier que la réponse est FORBIDDEN (403)
        mockMvc.perform(get("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken)) // Passer le token
                .andExpect(status().isForbidden()); // Vérifier le code 403 Forbidden
    }

    @Test
    public void testGetReunionByIdServerError() throws Exception {
        // Préparation des données
        String email = "professeur@univ-orleans.fr";
        String idUtilisateur = "123";
        String idReunion = "456";

        ProfesseurDTO professeur = new ProfesseurDTO(email, "password", "Yohan");
        professeur.setId(idUtilisateur);

        // Mock des appels
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doThrow(new RuntimeException("Erreur interne")).when(facadeGestionReunions).getReunionById(idReunion);

        String myToken = "Bearer " + genereToken.apply(professeur);

        // Requête et vérification
        mockMvc.perform(get("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction modifierReunion ******/

    @Test
    public void testModifierReunionSuccess() throws Exception {
        String idReunion = "123";
        String emailProf = "professeur@univ-orleans.fr";
        String idProf = "456"; // ID du professeur
        String newSujet = "Sujet modifié";

        // Créer un utilisateur professeur
        ProfesseurDTO professeur = new ProfesseurDTO(emailProf, "password", "Professeur");
        professeur.setId(idProf);

        // Créer une réunion avec un sujet modifié
        ReunionDTO reunion = mock(ReunionDTO.class);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);
        doReturn(newSujet).when(reunion).getSujet();
        doReturn(professeur).when(reunion).getProfesseur();

        // Mock des appels
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailProf);
        doReturn(reunion).when(facadeGestionReunions).modifierReunion(any(), any());

        // Générer le token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête PUT et vérifier le statut OK
        mockMvc.perform(put("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunion)))
                .andExpect(status().isOk())  // Vérifier le statut 200 OK
                .andExpect(jsonPath("$.sujet").value(newSujet));  // Vérifier que le sujet a été modifié
    }

    @Test
    public void testModifierReunionForbidden() throws Exception {
        String idReunion = "123";
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String idEtudiant = "789"; // ID de l'étudiant
        String newSujet = "Sujet modifié";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, "password", "Etudiant", mds, prof);
        etudiant.setId(idEtudiant);

        // Créer une réunion avec un sujet modifié
        ReunionDTO reunion = new ReunionDTO();
        reunion.setSujet(newSujet);

        // Mock des appels
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);

        // Générer le token
        String myToken = "Bearer " + genereToken.apply(etudiant);

        // Effectuer la requête PUT pour modifier une réunion à laquelle l'étudiant n'a pas accès
        mockMvc.perform(put("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunion)))
                .andExpect(status().isForbidden());  // Vérifier le statut 403 Forbidden
    }

    @Test
    public void testModifierReunionForbiddenProfesseurWrongId() throws Exception {
        String idReunion = "123";
        String email = "etudiant@univ-orleans.fr";
        String id = "789"; // ID de l'étudiant
        String newSujet = "Sujet modifié";

        ProfesseurDTO prof = new ProfesseurDTO(email, "password", "Etudiant");
        prof.setId(id);

        // Créer une réunion avec un sujet modifié
        ProfesseurDTO prof2 = mock(ProfesseurDTO.class);
        ReunionDTO reunionDTO = mock(ReunionDTO.class);
        doReturn(reunionDTO).when(facadeGestionReunions).getReunionById(idReunion);
        doReturn(newSujet).when(reunionDTO).getSujet();
        doReturn(prof2).when(reunionDTO).getProfesseur();
        doReturn("3").when(prof2).getId();

        // Mock des appels
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);

        // Générer le token
        String myToken = "Bearer " + genereToken.apply(prof);

        // Effectuer la requête PUT pour modifier une réunion à laquelle l'étudiant n'a pas accès
        mockMvc.perform(put("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunionDTO)))
                .andExpect(status().isForbidden());  // Vérifier le statut 403 Forbidden
    }

    @Test
    public void testModifierReunionNotFound() throws Exception {
        String idReunion = "123";
        String emailProf = "professeur@univ-orleans.fr";
        // Créer un utilisateur professeur
        ProfesseurDTO professeur = new ProfesseurDTO(emailProf, "password", "Professeur");

        ReunionDTO reunion = Mockito.mock(ReunionDTO.class);
        // Mock des appels
        doThrow(new ReunionNonTrouveException("Réunion non trouvée")).when(facadeGestionReunions).getReunionById(any());

        // Générer le token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête PUT et vérifier le statut 404 Not Found
        mockMvc.perform(put("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunion)))
                .andExpect(status().isNotFound());  // Vérifier le statut 404 Not Found
    }

    @Test
    public void testModifierReunionBadRequest() throws Exception {
        String idReunion = "123";
        String emailProf = "professeur@univ-orleans.fr";
        String idProf = "456";

        // Créer un utilisateur professeur
        ProfesseurDTO professeur = new ProfesseurDTO(emailProf, "password", "Professeur");
        professeur.setId(idProf);

        // Créer une réunion avec un sujet invalide
        ReunionDTO reunion = Mockito.mock(ReunionDTO.class);
        doReturn(null).when(reunion).getSujet();
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);
        doReturn(professeur).when(reunion).getProfesseur();

        // Mock des appels
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailProf);
        doThrow(new IllegalArgumentException("Données invalides")).when(facadeGestionReunions).modifierReunion(eq(idReunion), any(ReunionDTO.class));

        // Générer le token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête PUT et vérifier le statut 400 Bad Request
        mockMvc.perform(put("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunion)))
                .andExpect(status().isBadRequest());  // Vérifier le statut 400 Bad Request
    }

    @Test
    public void testModifierReunionInternalServerError() throws Exception {
        String idReunion = "123";
        String emailProf = "professeur@univ-orleans.fr";
        String idProf = "456"; // ID du professeur
        String newSujet = "Sujet modifié";

        // Créer un utilisateur professeur
        ProfesseurDTO professeur = new ProfesseurDTO(emailProf, "password", "Professeur");
        professeur.setId(idProf);

        // Créer une réunion avec un sujet modifié
        ReunionDTO reunion = new ReunionDTO();
        reunion.setSujet(newSujet);
        reunion.setProfesseur(professeur);

        // Mock des appels
        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailProf);
        doThrow(new RuntimeException("Erreur interne")).when(facadeGestionReunions).modifierReunion(eq(idReunion), any(ReunionDTO.class));

        // Générer le token
        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête PUT et vérifier le statut 500 Internal Server Error
        mockMvc.perform(put("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunion)))
                .andExpect(status().isInternalServerError());  // Vérifier le statut 500 Internal Server Error
    }

    /****** Tests pour la fonction SupprimerReunion ******/

    @Test
    public void testSupprimerReunionSuccess() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String password = "password";
        String passwordEncode = "encodedPassword";
        String idReunion = "123";
        String idUtilisateur = "456";

        // Mock utilisateur professeur
        ProfesseurDTO professeur = new ProfesseurDTO(email, password, "Yohan");
        professeur.setId(idUtilisateur);

        EtudiantDTO etudiantDTO = mock(EtudiantDTO.class);
        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", professeur, etudiantDTO, "Salle 1");

        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);

        doReturn(true).when(passwordEncoder).matches(password, passwordEncode);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);

        String myToken = "Bearer " + genereToken.apply(professeur);

        // Effectuer la requête DELETE
        mockMvc.perform(delete("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken))
                .andExpect(status().isNoContent());

        // Vérifier que la méthode de suppression a bien été appelée
        verify(facadeGestionReunions, times(1)).supprimerReunion(idReunion);
    }

    @Test
    public void testModifierReunionForbiddenPourRoleNonAutorise() throws Exception {
        // Créer un utilisateur avec un rôle non autorisé (par ex., MaitreDeStage)
        String emailMds = "mds@univ-orleans.fr";
        String password = "mdspassword";
        MaitreDeStageDTO mds = new MaitreDeStageDTO(emailMds, password, "Maitre de Stage", "Entreprise");
        mds.setId("456");  // L'ID de l'utilisateur maître de stage

        doReturn(mds).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailMds);

        String myToken = "Bearer " + genereToken.apply(mds); // Génère un token pour l'utilisateur

        // Préparer une réunion DTO avec un professeur différent de l'utilisateur connecté
        EtudiantDTO etudiantDTO = mock(EtudiantDTO.class);
        ProfesseurDTO prof = new ProfesseurDTO("prof@univ-orleans.fr", "profpassword", "Professeur");
        prof.setId("123"); // ID du professeur
        ReunionDTO reunionDTO = new ReunionDTO("Sujet 1", "Description 1", prof, etudiantDTO, "Salle 1");

        // Effectuer la requête PUT avec un utilisateur ayant un rôle non autorisé
        mockMvc.perform(put("/api/reunion/{id}", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunionDTO))
                        .header("Authorization", myToken)) // Token de l'utilisateur Maitre de Stage
                .andExpect(status().isForbidden()); // Vérifier le statut 403 Forbidden
    }

    @Test
    public void testSupprimerReunionForbidden() throws Exception {
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String idReunion = "123";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babar";

        // Simulation de l'utilisateur authentifié (étudiant)
        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, password, nom, mds, prof);
        etudiant.setId("456");  // L'étudiant n'est pas le professeur responsable de la réunion
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);
        String myToken = "Bearer " + genereToken.apply(etudiant);

        ReunionDTO reunionProf = mock(ReunionDTO.class);
        doReturn(reunionProf).when(facadeGestionReunions).getReunionById(idReunion);
        doReturn(prof).when(reunionProf).getProfesseur();
        doReturn("123").when(prof).getId();  // Professeur responsable de la réunion

        // Effectuer la requête DELETE pour supprimer la réunion
        mockMvc.perform(delete("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken))
                .andExpect(status().isForbidden());  // Vérifier le statut 403 Forbidden
    }

    @Test
    public void testSupprimerReunionServerError() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idReunion = "123";
        String nom = "Yohan";
        String password = "babar";
        String passwordEncode = "babffar";
        ProfesseurDTO personne = new ProfesseurDTO(email, password, nom);

        // Simulation de l'utilisateur authentifié (professeur)
        doReturn(personne).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(true).when(passwordEncoder).matches("password", passwordEncode);

        String myToken = "Bearer " + genereToken.apply(personne);

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        ReunionDTO reunion = mock(ReunionDTO.class);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);
        doReturn(prof).when(reunion).getProfesseur();

        // Mock de la suppression de la réunion
        doNothing().when(facadeGestionReunions).supprimerReunion(idReunion);

        // Effectuer la requête DELETE pour supprimer la réunion
        mockMvc.perform(delete("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken))
                .andExpect(status().isInternalServerError());
    }


    @Test
    public void testSupprimerReunionForbiddenProfesseurWrongId() throws Exception {
        String idReunion = "123";
        String email = "etudiant@univ-orleans.fr";
        String id = "789";

        ProfesseurDTO prof = new ProfesseurDTO(email, "password", "Etudiant");
        prof.setId(id);

        // Créer une réunion avec un sujet modifié
        ProfesseurDTO prof2 = mock(ProfesseurDTO.class);

        EtudiantDTO etudiantDTO = mock(EtudiantDTO.class);
        ReunionDTO reunion = new ReunionDTO("Sujet 1", "Description 1", prof, etudiantDTO, "Salle 1");
        reunion.setProfesseur(prof2);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);
        doReturn("3").when(prof2).getId();

        // Mock des appels
        doReturn(prof).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);

        // Générer le token
        String myToken = "Bearer " + genereToken.apply(prof);

        // Effectuer la requête PUT pour modifier une réunion à laquelle l'étudiant n'a pas accès
        mockMvc.perform(delete("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reunion)))
                .andExpect(status().isForbidden());  // Vérifier le statut 403 Forbidden
    }

    @Test
    public void testSupprimerReunionNotFound() throws Exception {
        String email = "professeur@univ-orleans.fr";
        String idReunion = "123";

        // Mock utilisateur professeur
        ProfesseurDTO professeur = new ProfesseurDTO(email, "password", "Yohan");
        professeur.setId("456");

        doReturn(professeur).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);

        String myToken = "Bearer " + genereToken.apply(professeur);

        doThrow(new ReunionNonTrouveException("Réunion introuvable avec cet ID.")).when(facadeGestionReunions).getReunionById(any());

        // Effectuer la requête DELETE
        mockMvc.perform(delete("/api/reunion/{id}", idReunion)
                        .header("Authorization", myToken))
                .andExpect(status().isNotFound());
    }

    /****** Tests pour la fonction ajouterCreneauReunion ******/

    @Test
    public void testAjouterCreneauReunionSuccess() throws Exception {
        // Données de test
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String idEtudiant = "123";
        String idReunion = "1";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);

        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, "password", "Yohan", mds, prof);
        etudiant.setId(idEtudiant);
        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", prof, etudiant, "Salle 1");
        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        CreneauDTO cr3 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 5, 0));

        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);
        creneaux.add(cr3);

        // Mock des comportements
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doReturn(reunion).when(facadeGestionReunions).ajouterCreneauReunion(any(), any());

        String myToken = "Bearer " + genereToken.apply(etudiant);

        // Appel de l'API
        mockMvc.perform(post("/api/reunion/{id}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etudiant.id").value(idEtudiant));
    }

    @Test
    public void testAjouterCreneauReunionForbidden() throws Exception {
        // Données de test
        String email = "etudiant@univ-orleans.fr";
        String idReunion = "1";
        MaitreDeStageDTO mds = new MaitreDeStageDTO(email, "password", "Yohan","serli" );

        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        CreneauDTO cr3 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 5, 0));

        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);
        creneaux.add(cr3);

        // Mock des comportements
        doReturn(mds).when(facadeGestionUtilisateurs).getUtilisateurByEmail(email);

        String myToken = "Bearer " + genereToken.apply(mds);

        // Appel de l'API
        mockMvc.perform(post("/api/reunion/{id}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isForbidden());
    }


    @Test
    public void testAjouterCreneauReunionEtudiantForbidden() throws Exception {
        // Données de test
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String idEtudiant = "123";
        String idReunion = "1";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);

        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, "password", "Yohan", mds, prof);
        etudiant.setId(idEtudiant);


        EtudiantDTO etudiantDTO = mock(EtudiantDTO.class);
        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", prof, etudiantDTO, "Salle 1");
        reunion.setId(idReunion);
        reunion.setEtudiant(etudiantDTO);
        doReturn("555").when(etudiantDTO).getId();

        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        CreneauDTO cr3 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 5, 0));

        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);
        creneaux.add(cr3);

        // Mock des comportements
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doReturn(reunion).when(facadeGestionReunions).ajouterCreneauReunion(any(), any());

        String myToken = "Bearer " + genereToken.apply(etudiant);

        // Appel de l'API
        mockMvc.perform(post("/api/reunion/nouv/creneau", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testAjouterCreneauReunionNotFound() throws Exception {
        // Données de test
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String idReunion = "1";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, "password", "Yohan", mds, prof);
        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        CreneauDTO cr3 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 5, 0));

        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);
        creneaux.add(cr3);
        // Mock des comportements
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doThrow(new ReunionNonTrouveException("Réunion non trouvée")).when(facadeGestionReunions).ajouterCreneauReunion(any(), any());

        String myToken = "Bearer " + genereToken.apply(etudiant);

        // Appel de l'API
        mockMvc.perform(post("/api/reunion/{id}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testAjouterCreneauReunionConflict() throws Exception {
        // Données de test
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String idReunion = "1";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, "password", "Yohan", mds, prof);
        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        CreneauDTO cr3 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 5, 0));

        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);
        creneaux.add(cr3);
        // Mock des comportements
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doThrow(new CreneauDejaExistantException("Créneau déjà existant")).when(facadeGestionReunions).ajouterCreneauReunion(any(), any());

        String myToken = "Bearer " + genereToken.apply(etudiant);

        // Appel de l'API
        mockMvc.perform(post("/api/reunion/{id}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isConflict());
    }

    @Test
    public void testAjouterCreneauReunionServerError() throws Exception {
        // Données de test
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String idReunion = "1";

        ProfesseurDTO prof = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, "password", "Yohan", mds, prof);
        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        CreneauDTO cr3 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 5, 0));

        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);
        creneaux.add(cr3);
        // Mock des comportements
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doThrow(new RuntimeException("Erreur interne")).when(facadeGestionReunions).ajouterCreneauReunion(any(), any());

        String myToken = "Bearer " + genereToken.apply(etudiant);

        // Appel de l'API
        mockMvc.perform(post("/api/reunion/{id}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isInternalServerError());
    }

    /****** Tests pour la fonction validationCreneau ******/

    @Test
    public void testValidationCreneauSuccess() throws Exception {
        // Données de test
        String emailProf = "professeur@univ-orleans.fr";
        String idReunion = "1";
        String idUtilisateur = "123";

        ProfesseurDTO professeur = mock(ProfesseurDTO.class);
        EtudiantDTO etu = mock(EtudiantDTO.class);
        MaitreDeStageDTO mds = new MaitreDeStageDTO("cc", "password", "mds", "s");
        ProfesseurDTO utilisateurProf = new ProfesseurDTO(emailProf, "password", "Professeur");
        utilisateurProf.setId(idUtilisateur);
        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", professeur, etu, "Salle 1");
        reunion.setId(idReunion);
        reunion.setProfesseur(utilisateurProf);
        reunion.setMaitreDeStage(mds);

        // Mock des comportements
        doReturn(utilisateurProf).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailProf);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);

        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);

        doReturn(reunion).when(facadeGestionReunions).ajouterCreneauReunion(idReunion,creneaux);
        doReturn(reunion).when(facadeGestionReunions).validerCreneau(any(),any(),any());

        String myToken = "Bearer " + genereToken.apply(utilisateurProf);

        // Appel de l'API
        mockMvc.perform(put("/api/reunion/{idreu}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .param("role", "PROFESSEUR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isOk());
    }


    @Test
    public void testValidationCreneauNotFound() throws Exception {
        // Données de test
        String emailProf = "professeur@univ-orleans.fr";
        String idReunion = "1";
        String idUtilisateur = "123";

        ProfesseurDTO professeur = mock(ProfesseurDTO.class);
        EtudiantDTO etu = mock(EtudiantDTO.class);
        MaitreDeStageDTO mds = new MaitreDeStageDTO("cc", "password", "mds", "s");
        ProfesseurDTO utilisateurProf = new ProfesseurDTO(emailProf, "password", "Professeur");
        utilisateurProf.setId(idUtilisateur);
        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", professeur, etu, "Salle 1");
        reunion.setId(idReunion);
        reunion.setProfesseur(utilisateurProf);
        reunion.setMaitreDeStage(mds);

        // Mock des comportements
        doReturn(utilisateurProf).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailProf);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);
        doThrow(new ReunionNonTrouveException("Réunion introuvable avec cet ID.")).when(facadeGestionReunions).getReunionById(any());

        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);

        String myToken = "Bearer " + genereToken.apply(utilisateurProf);

        // Appel de l'API
        mockMvc.perform(put("/api/reunion/{idreu}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .param("role", "PROFESSEUR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isNotFound());
    }


    @Test
    public void testValidationCreneauForbiddenProfesseur() throws Exception {
        // Données de test
        String emailProf = "professeur@univ-orleans.fr";
        String idReunion = "1";
        String idUtilisateur = "123";

        ProfesseurDTO professeur = mock(ProfesseurDTO.class);
        EtudiantDTO etu = mock(EtudiantDTO.class);
        MaitreDeStageDTO mds = new MaitreDeStageDTO("cc", "password", "mds", "s");
        ProfesseurDTO utilisateurProf = new ProfesseurDTO(emailProf, "password", "Professeur");
        utilisateurProf.setId(idUtilisateur);

        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", professeur, etu, "Salle 1");
        reunion.setId(idReunion);
        reunion.setProfesseur(professeur);
        doReturn("444").when(professeur).getId();
        reunion.setMaitreDeStage(mds);

        // Mock des comportements
        doReturn(utilisateurProf).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailProf);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);

        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);

        String myToken = "Bearer " + genereToken.apply(utilisateurProf);

        // Appel de l'API avec un utilisateur qui n'a pas les droits
        mockMvc.perform(put("/api/reunion/{idreu}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .param("role", "ETUDIANT") // Simule le rôle non autorisé
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testValidationCreneauForbidden() throws Exception {
        // Données de test
        String emailEtudiant = "etudiant@univ-orleans.fr"; // L'utilisateur qui n'a pas les droits
        String idReunion = "1";
        String idUtilisateur = "456";

        // Création d'un utilisateur étudiant

        ProfesseurDTO professeur = mock(ProfesseurDTO.class);
        EtudiantDTO etu = mock(EtudiantDTO.class);
        MaitreDeStageDTO mds = new MaitreDeStageDTO("cc", "password", "mds", "s");
        EtudiantDTO utilisateurEtudiant = new EtudiantDTO(emailEtudiant, "password", "Etudiant", mds, professeur);
        utilisateurEtudiant.setId(idUtilisateur);

        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", professeur, etu, "Salle 1");
        reunion.setId(idReunion);
        reunion.setProfesseur(mock(ProfesseurDTO.class));
        reunion.setMaitreDeStage(mds);

        // Mock des comportements
        doReturn(utilisateurEtudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);

        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        CreneauDTO cr2 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 19, 0));
        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);
        creneaux.add(cr2);

        // Génération d'un token pour l'étudiant (utilisateur non autorisé)
        String myToken = "Bearer " + genereToken.apply(utilisateurEtudiant);

        // Appel de l'API avec un utilisateur qui n'a pas les droits
        mockMvc.perform(put("/api/reunion/{idreu}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .param("role", "ETUDIANT") // Simule le rôle non autorisé
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testValidationCreneauForbiddenNotAdminProfessorOrMaitreDeStage() throws Exception {
        // Données de test
        String emailEtudiant = "etudiant@univ-orleans.fr";
        String idReunion = "1";
        String idUtilisateur = "123";

        ProfesseurDTO professeur = mock(ProfesseurDTO.class);
        MaitreDeStageDTO mds = mock(MaitreDeStageDTO.class);
        EtudiantDTO etudiant = new EtudiantDTO(emailEtudiant, "password", "Yohan", mds, professeur);
        etudiant.setId(idUtilisateur);
        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", null, etudiant, "Salle 1");
        reunion.setId(idReunion);

        // Mock des comportements
        doReturn(etudiant).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailEtudiant);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);

        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);

        String myToken = "Bearer " + genereToken.apply(etudiant);

        // Appel de l'API
        mockMvc.perform(put("/api/reunion/{idreu}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .param("role", "ETUDIANT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testValidationCreneauInternalServerError() throws Exception {
        // Données de test
        String emailProf = "professeur@univ-orleans.fr";
        String idReunion = "1";

        ProfesseurDTO professeur = mock(ProfesseurDTO.class);
        EtudiantDTO etu = mock(EtudiantDTO.class);
        ProfesseurDTO utilisateurProf = new ProfesseurDTO(emailProf, "password", "Professeur");
        ReunionDTO reunion = new ReunionDTO("Sujet", "Description", professeur, etu, "Salle 1");
        reunion.setId(idReunion);
        reunion.setProfesseur(utilisateurProf);

        // Mock des comportements
        doReturn(utilisateurProf).when(facadeGestionUtilisateurs).getUtilisateurByEmail(emailProf);
        doReturn(reunion).when(facadeGestionReunions).getReunionById(idReunion);

        CreneauDTO cr1 = new CreneauDTO(LocalDateTime.of(2025, 12, 20, 9, 0));
        List<CreneauDTO> creneaux = new ArrayList<>();
        creneaux.add(cr1);

        // Simule une exception interne serveur
        doThrow(new RuntimeException("Erreur interne")).when(facadeGestionReunions).validerCreneau(any(), any(), any());

        String myToken = "Bearer " + genereToken.apply(utilisateurProf);

        // Appel de l'API
        mockMvc.perform(put("/api/reunion/{idreu}/creneau", idReunion)
                        .header("Authorization", myToken)
                        .param("role", "PROFESSEUR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creneaux)))
                .andExpect(status().isInternalServerError());
    }

}
