package fr.orleans.m1miage.projectws.projetServlet.modele;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Proxy {


    private ObjectMapper mapper = new ObjectMapper();

    private HttpClient client = HttpClient.newHttpClient();

    private HttpResponse<String> response;
    private String token;

    String apiuri = "http://localhost:8081/api/";

    public Proxy() {
        this.mapper.registerModule(new JavaTimeModule());
    }

    public Collection<EtudiantDTO> getEtudiants() throws IOException, InterruptedException {

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/etudiant"))
                .header("Authorization",this.token)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        return mapper.readValue(resp.body(), new TypeReference<Collection< EtudiantDTO>>() {
        });
    }

    public Map<String,Object> connexion(String email, String mdp) throws IOException, InterruptedException {

        UtilisateurDTO user = new UtilisateurDTO(email, mdp);
        String reqbody = mapper.writeValueAsString(user);
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(apiuri + "connexion"))
                .setHeader("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(reqbody))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        // Vérification si le corps de la réponse est vide
        if (resp.body().isEmpty()) {
            // Traitez le cas où il n'y a pas de contenu dans la réponse
            System.err.println("Le corps de la réponse est vide");
            return new HashMap<>();
        }

        if (resp.statusCode() == 401) {
            System.out.println("je suis lkahhhhhhhhhhhh");
            return new HashMap<>();
        } else {

            try {
                Map<String, Object> result = new HashMap<>();
                // Désérialiser le corps de la réponse en un objet UtilisateurDTO
                UtilisateurDTO userresp = mapper.readValue(resp.body(), UtilisateurDTO.class);
                String auth = resp.headers().firstValue("Authorization").orElse(null);
                this.token=auth;

                result.put("user",userresp);
                result.put("token",auth);

                return result;
            } catch (Exception e) {
                // Gestion des erreurs de désérialisation
                System.err.println("Erreur lors de la désérialisation de la réponse : " + e.getMessage());
                return null;
            }
        }
    }

    public Collection<ProfesseurDTO> getProfs() throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/professeur"))
                .header("Authorization",this.token)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        return mapper.readValue(resp.body(), new TypeReference<Collection< ProfesseurDTO>>() {
        });
    }


    public Collection<MaitreDeStageDTO> getMds() throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/maitre-de-stage"))
                .header("Authorization",this.token)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        return mapper.readValue(resp.body(), new TypeReference<Collection< MaitreDeStageDTO>>() {
        });
    }

    public EtudiantDTO getEtudiantById(String id) throws InterruptedException, IOException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/etudiant/" + id))
                .header("Authorization",this.token)
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        return mapper.readValue(resp.body(), EtudiantDTO.class);
    }

    public ProfesseurDTO getProfesseurById(String id) throws InterruptedException, IOException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/professeur/" + id))
                .header("Authorization",this.token)
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        return mapper.readValue(resp.body(), ProfesseurDTO.class);
    }

    public MaitreDeStageDTO getMDSById(String id) throws InterruptedException, IOException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/maitre-de-stage/" + id))
                .header("Authorization",this.token)
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        return mapper.readValue(resp.body(), MaitreDeStageDTO.class);
    }

    public RoleDTO getRoleUtilisateurById(String id) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/role/" + id))
                .header("Authorization",this.token)
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        if (resp.statusCode() == 200) {
            return mapper.readValue(resp.body(), RoleDTO.class);
        } else {
            throw new IOException("Erreur lors de la récupération du rôle, statut: " + resp.statusCode());
        }
    }

    // Récupérer les étudiants d'un professeur
    public List<EtudiantDTO> getEtusprof(String id) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/professeur/" + id + "/etudiant"))
                .header("Authorization",this.token)
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());

        return  mapper.readValue(resp.body(), new TypeReference<List<EtudiantDTO>>() {
        });

    }

    public List<EtudiantDTO> getEtusMds(String id) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/maitre-de-stage/" + id + "/etudiant"))
                .header("Authorization",token)
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());
        return mapper.readValue(resp.body(), new TypeReference<List<EtudiantDTO>>() {
        });

    }

    public UtilisateurDTO getUserById(String id) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/utilisateur/" + id))
                .GET()
                .header("Authorization",this.token)
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());
        return mapper.readValue(resp.body(), EtudiantDTO.class);

    }

    public UtilisateurDTO modifUtilisateurById(String id, RoleDTO role, UtilisateurDTO newuser) throws IOException, InterruptedException {

        String uri = "http://localhost:8081/api/";
        String type = null;

        if (role.equals(RoleDTO.ETUDIANT)) {
            type = "etudiant";
        } else if (role.equals(RoleDTO.PROFESSEUR)) {
            type = "professeur";
        } else {
            type = "maitre-de-stage";
        }

        String body = mapper.writeValueAsString(newuser);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/api/" + type + "/" + id))
                .header("Content-Type", "application/json")
                .header("Authorization",this.token)
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + resp.headers());
        System.out.println("Body: " + resp.body());
        return mapper.readValue(resp.body(), newuser.getClass());

    }

    public EtudiantDTO modifierEtudiant(String id, String nom, String email, String maitreDeStageId, String professeurId, String mdp) throws IOException, InterruptedException {

        EtudiantDTO newetu = new EtudiantDTO();
        newetu.setMaitreDeStage(getMDSById(maitreDeStageId));
        newetu.setProfesseur(getProfesseurById(professeurId));
        newetu.setNom(nom);
        newetu.setEmail(email);
        newetu.setMotDePasse(mdp);

        EtudiantDTO user = (EtudiantDTO) modifUtilisateurById(id, RoleDTO.ETUDIANT, newetu);
        return user;
    }

    public MaitreDeStageDTO modifierMds(String id, String nom, String email, String mdp, String entreprise) throws IOException, InterruptedException {
        MaitreDeStageDTO mds = new MaitreDeStageDTO();
        mds.setNom(nom);
        mds.setEmail(email);
        mds.setEntreprise(entreprise);
        mds.setMotDePasse(mdp);

        MaitreDeStageDTO user = (MaitreDeStageDTO) modifUtilisateurById(id, RoleDTO.MAITRE_DE_STAGE, mds);
        return user;
    }

    public ProfesseurDTO modifierProf(String id, String nom, String email, String mdp) throws IOException, InterruptedException {
        ProfesseurDTO prof = new ProfesseurDTO();
        prof.setNom(nom);
        prof.setEmail(email);

        prof.setMotDePasse(mdp);

        ProfesseurDTO user = (ProfesseurDTO) modifUtilisateurById(id, RoleDTO.PROFESSEUR, prof);
        return user;
    }

    public EtudiantDTO ajouterNouveauEtudiant(EtudiantDTO etudiant) throws IOException, InterruptedException {
        String reqbody = this.mapper.writeValueAsString(etudiant);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(this.apiuri + "etudiant"))
                .setHeader("Content-Type", "application/json")
                .header("Authorization",this.token)
                .POST(HttpRequest.BodyPublishers.ofString(reqbody)).build();
        HttpResponse<String> resp = this.client.send(req, HttpResponse.BodyHandlers.ofString());
        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + String.valueOf(resp.headers()));
        System.out.println("Body: " + (String)resp.body());
        if (resp.statusCode() == 409) {
            return null;
        } else {
            return mapper.readValue(resp.body(), EtudiantDTO.class);
        }

    }

    public ProfesseurDTO ajouterNouveauProfesseur(ProfesseurDTO professeur) throws IOException, InterruptedException {
        String reqbody = this.mapper.writeValueAsString(professeur);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(this.apiuri + "professeur"))
                .setHeader("Content-Type", "application/json")
                .header("Authorization",this.token)
                .POST(HttpRequest.BodyPublishers.ofString(reqbody))
                .build();
        HttpResponse<String> resp = this.client.send(req, HttpResponse.BodyHandlers.ofString());
        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + String.valueOf(resp.headers()));
        System.out.println("Body: " + (String) resp.body());
        if (resp.statusCode() == 409) {
            return null;
        } else {
            return mapper.readValue(resp.body(), ProfesseurDTO.class);
        }
    }

    public MaitreDeStageDTO ajouterNouveauMaitreDeStage(MaitreDeStageDTO maitreDeStage) throws IOException, InterruptedException {
        String reqbody = this.mapper.writeValueAsString(maitreDeStage);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(this.apiuri + "maitre-de-stage"))
                .setHeader("Content-Type", "application/json")
                .header("Authorization",this.token)
                .POST(HttpRequest.BodyPublishers.ofString(reqbody)).build();
        HttpResponse<String> resp = this.client.send(req, HttpResponse.BodyHandlers.ofString());
        System.out.println("Status: " + resp.statusCode());
        System.out.println("Headers: " + (resp.headers()));
        System.out.println("Body: " + resp.body());
        if (resp.statusCode() == 409) {
            return null;
        } else {
            return mapper.readValue(resp.body(), MaitreDeStageDTO.class);
        }
    }

    /****** Reunions ******/

    public ReunionDTO ajouterReunion(ReunionDTO reunion) throws Exception {
        String uri = apiuri + "reunion";
        String requestBody = mapper.writeValueAsString(reunion);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Authorization",this.token)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 201) {
            return mapper.readValue(response.body(), ReunionDTO.class);
        } else if (response.statusCode() == 404) {
            throw new Exception("reunion non trouvé");
        } else if (response.statusCode() == 400) {
            throw new Exception("Données invalides pour la création de la réunion");
        } else {
            throw new Exception("Erreur lors de la création de la réunion");
        }
    }

    public Collection<ReunionDTO> getReunionsPlanifiees(String idUtilisateur) throws IOException, InterruptedException {

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(apiuri + idUtilisateur + "/reunion/valide"))
                .header("Authorization",this.token)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() == 200) {
            return mapper.readValue(resp.body(), new TypeReference<Collection<ReunionDTO>>() {});
        } else if (resp.statusCode() == 204) {
            System.out.println("Aucune réunion planifiée trouvée pour l'utilisateur avec ID: " + idUtilisateur);
            return null;
        } else {
            throw new IOException("Erreur lors de la récupération des réunions planifiées, code HTTP : " + resp.statusCode());
        }
    }

    public Collection<ReunionDTO> getReunionsEnAttente(String idUtilisateur) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(apiuri + idUtilisateur + "/reunion/attente"))
                .header("Authorization",this.token)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() == 200) {
            return mapper.readValue(resp.body(), new TypeReference<Collection<ReunionDTO>>() {});
        } else if (resp.statusCode() == 204) {
            System.out.println("Aucune réunion en attente trouvée pour l'utilisateur avec ID: " + idUtilisateur);
            return null;
        } else {
            throw new IOException("Erreur lors de la récupération des réunions en attente, code HTTP : " + resp.statusCode());
        }
    }

    public Collection<ReunionDTO> getHistoriqueReunions(String idUtilisateur) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(apiuri + idUtilisateur + "/reunion/historique"))
                .header("Authorization",this.token)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() == 200) {
            return mapper.readValue(resp.body(), new TypeReference<Collection<ReunionDTO>>() {});
        } else if (resp.statusCode() == 204) {
            System.out.println("Aucune réunion passée trouvée pour l'utilisateur avec ID: " + idUtilisateur);
            return null;
        } else {
            throw new IOException("Erreur lors de la récupération des réunions en attente, code HTTP : " + resp.statusCode());
        }
    }

    public ReunionDTO getReunionById(String id) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(apiuri + "reunion/"+id ))
                .header("Authorization",this.token)
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() == 200) {
            return mapper.readValue(resp.body(),ReunionDTO.class);
        } else if (resp.statusCode() == 204) {
            System.out.println("Aucune réunion trouvée pour cet id: "+id);
            return null;
        } else {
            throw new IOException("Erreur lors de la récupération de la réunion code HTTP : " + resp.statusCode());
        }
    }
    public ReunionDTO ajouterCreneauReunion(String id, LocalDateTime creneau1, LocalDateTime creneau2, LocalDateTime creneau3) throws IOException, InterruptedException {
        List<CreneauDTO> creneaux = new ArrayList<>();

        creneaux.add(new CreneauDTO(creneau1));
        creneaux.add(new CreneauDTO(creneau2));
        creneaux.add(new CreneauDTO(creneau3));

        String requestBody = mapper.writeValueAsString(creneaux);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiuri+"reunion/"+id+"/creneau"))
                .header("Content-Type", "application/json")
                .header("Authorization",this.token)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(resp.body(),ReunionDTO.class);

    }

    public List<String> getCreneauxReunion(String idreu) throws IOException, InterruptedException {
        ReunionDTO reunion = getReunionById(idreu);
        List<String> times = new ArrayList<>();

        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (CreneauDTO creneau : reunion.getCreneaux()) {
            times.add(creneau.getDebut().format(displayFormatter));
        }
        return times;
    }

    public ReunionDTO modifierReunion(String id, String sujet, String commentaire, String lieu) throws Exception {
        String uri = apiuri + "reunion/" + id;

        ReunionDTO newreu = new ReunionDTO();
        newreu.setSujet(sujet);
        newreu.setCommentaire(commentaire);
        newreu.setLieu(lieu);

        String requestBody = mapper.writeValueAsString(newreu);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Authorization",this.token)
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return mapper.readValue(response.body(), ReunionDTO.class);
        } else if (response.statusCode() == 404) {
            throw new Exception("Réunion non trouvée");
        } else if (response.statusCode() == 400) {
            throw new Exception("Données invalides pour la modification de la réunion");
        } else {
            throw new Exception("Erreur lors de la modification de la réunion");
        }
    }

    public ReunionDTO enregistrerChoix(ReunionDTO reunion, UtilisateurDTO user, List<String> choix) throws IOException, InterruptedException {
        List<CreneauDTO> creneaux = reunion.getCreneaux();
        List<CreneauDTO> creneauxchoisis = new ArrayList<>();

          System.out.println(choix);

        for( int i=0;i<choix.size();i++){
            int index = Integer.parseInt(choix.get(i));

            if(index<3){
            creneauxchoisis.add(creneaux.get(index));}
        }
        String requestBody = mapper.writeValueAsString(creneauxchoisis);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiuri + "reunion/" + reunion.getId() + "/creneau?role="+user.getRole()))
                .header("Content-Type", "application/json")
                .header("Authorization",this.token)
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString());

        return null;


    }
}