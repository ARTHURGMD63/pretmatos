package fr.lafabrique.pretmatos.domaine;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Materiel materiel;

    @Column(nullable = false, length = 80)
    private String emprunteur;

    @Column(nullable = false)
    private LocalDate dateEmprunt;

    @Column(nullable = false)
    private LocalDate dateRetourPrevue;

    /** Vide tant que le matériel n'est pas rendu. */
    private LocalDate dateRetour;

    /** Constructeur exigé par JPA. */
    protected Emprunt() {
    }

    public Emprunt(Materiel materiel, String emprunteur,
                   LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this.materiel = materiel;
        this.emprunteur = emprunteur;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public boolean estEnCours() {
        return dateRetour == null;
    }

    /** R5 : un emprunt déjà rendu ne se rend pas une seconde fois. */
    public void rendre(LocalDate aujourdhui) {
        if (!estEnCours()) {
            throw new RegleMetierException("Cet emprunt a déjà été rendu le " + dateRetour + ".");
        }
        this.dateRetour = aujourdhui;
    }

    /** Extension 2 : en cours ET prévu strictement avant aujourd'hui. */
    public boolean estEnRetard(LocalDate aujourdhui) {
        return estEnCours() && dateRetourPrevue.isBefore(aujourdhui);
    }

    /** Nombre de jours entre la date prévue et aujourd'hui (0 si pas en retard). */
    public long joursDeRetard(LocalDate aujourdhui) {
        return estEnRetard(aujourdhui)
                ? ChronoUnit.DAYS.between(dateRetourPrevue, aujourdhui)
                : 0;
    }

    public Long getId() {
        return id;
    }

    public Materiel getMateriel() {
        return materiel;
    }

    public String getEmprunteur() {
        return emprunteur;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public LocalDate getDateRetour() {
        return dateRetour;
    }
}