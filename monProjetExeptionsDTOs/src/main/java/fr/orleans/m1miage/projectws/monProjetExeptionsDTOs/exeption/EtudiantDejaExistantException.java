package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.exeption;

public class EtudiantDejaExistantException extends RuntimeException {
    public EtudiantDejaExistantException(String message) {
        super(message);
    }
}
