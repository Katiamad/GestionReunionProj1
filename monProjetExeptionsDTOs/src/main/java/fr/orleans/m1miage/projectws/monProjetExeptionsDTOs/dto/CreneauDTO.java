package fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto;

import java.time.LocalDateTime;

public class CreneauDTO {
    private LocalDateTime debut;

    private boolean estConfirme;

    private boolean estValide;

    public CreneauDTO() {
    }

    public boolean isEstValide() {
        return estValide;
    }

    public void setEstValide(boolean estValide) {
        this.estValide = estValide;
    }

    public CreneauDTO(LocalDateTime debut) {
        this.debut = debut;
        this.estConfirme = false;
    }

    public LocalDateTime getDebut() {
        return debut;
    }

    public void setDebut(LocalDateTime debut) {
        this.debut = debut;
    }

    public boolean isEstConfirme() {
        return estConfirme;
    }

    public void setEstConfirme(boolean estConfirme) {
        this.estConfirme = estConfirme;
    }
}