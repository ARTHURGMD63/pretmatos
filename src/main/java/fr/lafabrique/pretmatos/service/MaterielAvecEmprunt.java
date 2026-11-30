package fr.lafabrique.pretmatos.service;

import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.Materiel;

/** Un materiel emprunté son emprunt en cours */
public record MaterielAvecEmprunt(Materiel materiel, Emprunt empruntEnCours) {

    public boolean disponible() {
        return empruntEnCours == null;
    }
}