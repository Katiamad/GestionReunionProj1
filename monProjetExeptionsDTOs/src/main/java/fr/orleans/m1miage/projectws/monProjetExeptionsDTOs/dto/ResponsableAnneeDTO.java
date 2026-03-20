package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto;

public class ResponsableAnneeDTO extends ProfesseurDTO{

    public ResponsableAnneeDTO() {
        super();
        this.setRole(RoleDTO.ADMIN);
    }

    public ResponsableAnneeDTO(String email, String motDePasse, String nom) {
        super(email, motDePasse, nom);
        this.setRole(RoleDTO.ADMIN);
    }
}