package fr.lafabrique.pretmatos.api;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Materiel;
import fr.lafabrique.pretmatos.service.MaterielAvecEmprunt;

public record MaterielResponse(Long id, String nom, String numeroInventaire, Categorie categorie,
                               boolean actif, boolean disponible, Long empruntEnCoursId) {

    public static MaterielResponse de(MaterielAvecEmprunt vue) {
        Materiel m = vue.materiel();
        return new MaterielResponse(
                m.getId(), m.getNom(), m.getNumeroInventaire(), m.getCategorie(),
                m.isActif(), vue.disponible(),
                vue.empruntEnCours() == null ? null : vue.empruntEnCours().getId());
    }
}