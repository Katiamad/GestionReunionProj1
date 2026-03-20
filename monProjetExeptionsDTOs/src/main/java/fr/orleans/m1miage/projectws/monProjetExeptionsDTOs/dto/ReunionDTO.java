package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReunionDTO {
    private String id;
    private List<CreneauDTO> creneaux;
    private EtudiantDTO etudiant;
    private ProfesseurDTO professeur;
    private MaitreDeStageDTO maitreDeStage;
    private String sujet;
    private String commentaire;
    private String lieu;
    private EtatReunion etat;
    private List<CreneauDTO> choixProf; // Vrai si le professeur ou le maitre de stage à fait son choix
    private List<CreneauDTO> choixMds;

    public ReunionDTO() {
        this.id = UUID.randomUUID().toString();
        this.choixMds = new ArrayList<>();
        this.choixProf = new ArrayList<>();
    }

    public ReunionDTO(String commentaire, String sujet, ProfesseurDTO professeur, EtudiantDTO etudiant, String lieu) {
        this();
        this.maitreDeStage = etudiant.getMaitreDeStage();
        this.commentaire = commentaire;
        this.sujet = sujet;
        this.professeur = professeur;
        this.etudiant = etudiant;
        this.lieu = lieu;
        this.creneaux = new ArrayList<>();
        this.etat = EtatReunion.ATTENTE_CRENEAUX;
        this.choixMds = new ArrayList<>();
        this.choixProf = new ArrayList<>();
    }
    public List<CreneauDTO> getChoixMds() {
        return choixMds;
    }

    public void setChoixMds(List<CreneauDTO> choixMds) {
        this.choixMds = choixMds;
    }

    public List<CreneauDTO> getChoixProf() {
        return choixProf;
    }

    public void setChoixProf(List<CreneauDTO> choixProf) {
        this.choixProf = choixProf;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<CreneauDTO> getCreneaux() {
        return creneaux;
    }

    public void setCreneaux(List<CreneauDTO> creneaux) {
        this.creneaux = creneaux;
    }

    public EtudiantDTO getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(EtudiantDTO etudiant) {
        this.etudiant = etudiant;
    }

    public ProfesseurDTO getProfesseur() {
        return professeur;
    }

    public void setProfesseur(ProfesseurDTO professeur) {
        this.professeur = professeur;
    }

    public MaitreDeStageDTO getMaitreDeStage() {
        return maitreDeStage;
    }

    public void setMaitreDeStage(MaitreDeStageDTO maitreDeStage) {
        this.maitreDeStage = maitreDeStage;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public EtatReunion getEtat() {
        return etat;
    }

    public void setEtat(EtatReunion etat) {
        this.etat = etat;
    }
}