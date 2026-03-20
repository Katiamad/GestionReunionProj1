package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto;

import java.util.ArrayList;

public class MaitreDeStageDTO extends UtilisateurDTO {
    private String entreprise;
    private ArrayList<String> etudiantsSuivis;

    public MaitreDeStageDTO() {
        this.etudiantsSuivis=new ArrayList<>();
    }

    public MaitreDeStageDTO(String email, String motDePasse, String nom, RoleDTO role) {
        super(email, motDePasse, nom, role);
        this.etudiantsSuivis=new ArrayList<>();}

    public MaitreDeStageDTO(String email, String motDePasse, String nom, String entreprise) {
        super(email, motDePasse, nom, RoleDTO.MAITRE_DE_STAGE);
        this.entreprise = entreprise;
        this.etudiantsSuivis = new ArrayList<>(); // Initialisation de la liste des étudiants

    }

    public String getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(String entreprise) {
        this.entreprise = entreprise;
    }

    public ArrayList<String> getEtudiants() {
        return etudiantsSuivis;
    }

    public void setEtudiants(ArrayList<String> etudiantsSuivis) {
        this.etudiantsSuivis = etudiantsSuivis;
    }
}
