package fr.lafabrique.pretmatos.web;

import fr.lafabrique.pretmatos.domaine.Categorie;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MaterielForm {

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 80, message = "80 caracteres au plus.")
    private String nom;

    @NotBlank(message = "Le numéro d'inventaire est obligatoire.")
    @Size(max = 20, message = "20 caracteres au plus.")
    private String numeroInventaire;

    @NotNull(message = "Choisissez une catégorie.")
    private Categorie categorie;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getNumeroInventaire() {
        return numeroInventaire;
    }

    public void setNumeroInventaire(String numeroInventaire) {
        this.numeroInventaire = numeroInventaire;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }
}