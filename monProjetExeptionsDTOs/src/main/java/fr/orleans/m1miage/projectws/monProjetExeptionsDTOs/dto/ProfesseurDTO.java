package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto;

import java.util.ArrayList;
import java.util.List;

public class ProfesseurDTO extends UtilisateurDTO {
    private List<String> etudiants;
    private boolean admin;

    public ProfesseurDTO() {
       this.etudiants = new ArrayList<>();
    }

    public ProfesseurDTO(String email, String motDePasse, String nom, RoleDTO role) {
        super(email, motDePasse, nom, role);
        this.admin=false;
    }

    public ProfesseurDTO(String email, String motDePasse, String nom) {
        super(email, motDePasse, nom, RoleDTO.PROFESSEUR);
        this.etudiants = new ArrayList<>();
    }

    public List<String> getEtudiantsSuivis() {
        return etudiants;
    }

    public void setEtudiantsSuivis(ArrayList<String> etudiants) {
        this.etudiants = etudiants;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public List<String> getEtudiants() {
        return etudiants;
    }

    public void setEtudiants(List<String> etudiants) {
        this.etudiants = etudiants;
    }
}

