package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.ReunionDTO;

public class ReunionNonTrouveException extends RuntimeException{
    public ReunionNonTrouveException(String message) {
        super(message);
    }
}
