package fr.lafabrique.pretmatos.api;

import java.time.LocalDate;

import fr.lafabrique.pretmatos.domaine.Emprunt;

public record RetardResponse(Long id, Long materielId, String materiel, String emprunteur,
                             LocalDate dateEmprunt, LocalDate dateRetourPrevue, long joursDeRetard) {

    public static RetardResponse de(Emprunt e, LocalDate aujourdhui) {
        return new RetardResponse(
                e.getId(), e.getMateriel().getId(), e.getMateriel().getNom(), e.getEmprunteur(),
                e.getDateEmprunt(), e.getDateRetourPrevue(), e.joursDeRetard(aujourdhui));
    }
}