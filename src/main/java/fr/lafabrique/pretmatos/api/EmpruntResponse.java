package fr.lafabrique.pretmatos.api;

import java.time.LocalDate;

import fr.lafabrique.pretmatos.domaine.Emprunt;

public record EmpruntResponse(Long id, Long materielId, String materiel, String emprunteur,
                              LocalDate dateEmprunt, LocalDate dateRetourPrevue, LocalDate dateRetour) {

    public static EmpruntResponse de(Emprunt e) {
        return new EmpruntResponse(
                e.getId(), e.getMateriel().getId(), e.getMateriel().getNom(), e.getEmprunteur(),
                e.getDateEmprunt(), e.getDateRetourPrevue(), e.getDateRetour());
    }
}