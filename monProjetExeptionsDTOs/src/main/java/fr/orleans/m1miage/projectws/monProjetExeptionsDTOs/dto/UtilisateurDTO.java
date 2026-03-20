package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UtilisateurDTO {
    private String id; // Identifiant unique sous forme d'UUID
    private String motDePasse;
    private String nom;
    private String email;
    private RoleDTO role;

    public UtilisateurDTO() {
        this.id = UUID.randomUUID().toString(); // Génération d'un ID unique par défaut
    }

    public UtilisateurDTO(String email, String motDePasse) {
        this();
        this.email = email;
        this.motDePasse = motDePasse;
    }

    public UtilisateurDTO(String email, String motDePasse, String nom) {
        this(email, motDePasse);
        this.nom = nom;
    }

    public UtilisateurDTO(String email, String motDePasse, String nom, RoleDTO role) {
        this(email, motDePasse, nom);
        this.role = role;
    }

    public String getId() {return id;}

    public void setId(String id) {this.id = id;}

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public RoleDTO getRole() {
        return role;
    }

    public void setRole(RoleDTO role) {
        this.role = role;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public boolean verifierPassword(String motDePasse2) {
        return this.motDePasse.equals(motDePasse2);
    }
}
