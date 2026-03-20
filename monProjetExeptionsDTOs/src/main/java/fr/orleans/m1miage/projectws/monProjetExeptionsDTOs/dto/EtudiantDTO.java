package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto;

public class EtudiantDTO extends UtilisateurDTO {
    private MaitreDeStageDTO maitreDeStage;
    private ProfesseurDTO tuteur;

    public EtudiantDTO() {
    }

    public EtudiantDTO(String email, String motDePasse, String nom, RoleDTO role, MaitreDeStageDTO maitreDeStage) {
        super(email, motDePasse, nom, role);
        this.maitreDeStage = maitreDeStage;
    }

    public EtudiantDTO(String email, String motDePasse, String nom, MaitreDeStageDTO maitreDeStage, ProfesseurDTO tuteur) {
        super(email, motDePasse, nom, RoleDTO.ETUDIANT);
        this.maitreDeStage = maitreDeStage;
        this.tuteur = tuteur;
    }

    public MaitreDeStageDTO getMaitreDeStage() {
        return maitreDeStage;
    }

    public void setMaitreDeStage(MaitreDeStageDTO maitreDeStage) {
        this.maitreDeStage = maitreDeStage;
    }

    public ProfesseurDTO getProfesseur() {
        return this.tuteur;
    }

    public void setProfesseur(ProfesseurDTO tuteur) {
        this.tuteur = tuteur;
    }
}
