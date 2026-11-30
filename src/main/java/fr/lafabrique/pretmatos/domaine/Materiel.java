package fr.lafabrique.pretmatos.domaine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Materiel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, unique = true, length = 20)
    private String numeroInventaire;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categorie categorie;

    private boolean actif = true;

    /** Constructeur exigé par JPA. */
    protected Materiel() {
    }

    public Materiel(String nom, String numeroInventaire, Categorie categorie) {
        this.nom = nom;
        this.numeroInventaire = numeroInventaire;
        this.categorie = categorie;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getNumeroInventaire() {
        return numeroInventaire;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}