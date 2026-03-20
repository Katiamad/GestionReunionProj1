package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption;

public class UtilisateurDejaExistantException extends RuntimeException {
    public UtilisateurDejaExistantException(String message) {
        super(message);
    }
}
