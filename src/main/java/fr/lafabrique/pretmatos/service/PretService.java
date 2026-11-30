package fr.lafabrique.pretmatos.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.lafabrique.pretmatos.config.PretMatosProperties;
import fr.lafabrique.pretmatos.depot.EmpruntRepository;
import fr.lafabrique.pretmatos.depot.MaterielRepository;
import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.ConflitException;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.IntrouvableException;
import fr.lafabrique.pretmatos.domaine.Materiel;
import fr.lafabrique.pretmatos.domaine.RegleMetierException;

@Service
@Transactional(readOnly = true)
public class PretService {

    private final MaterielRepository materiels;
    private final EmpruntRepository emprunts;
    private final Clock clock;
    private final PretMatosProperties proprietes;

    public PretService(MaterielRepository materiels, EmpruntRepository emprunts,
                       Clock clock, PretMatosProperties proprietes) {
        this.materiels = materiels;
        this.emprunts = emprunts;
        this.clock = clock;
        this.proprietes = proprietes;
    }

    /** « Aujourd'hui » vient toujours de l'horloge injectée. */
    public LocalDate aujourdhui() {
        return LocalDate.now(clock);
    }

    // ------------------------------------------------------------------ lecture

    public List<MaterielAvecEmprunt> lister(Boolean disponible) {
        Map<Long, Emprunt> enCours = emprunts.findEnCours().stream()
                .collect(Collectors.toMap(e -> e.getMateriel().getId(), Function.identity()));
        return materiels.findByActifTrueOrderByNumeroInventaire().stream()
                .map(m -> new MaterielAvecEmprunt(m, enCours.get(m.getId())))
                .filter(v -> disponible == null || v.disponible() == disponible)
                .toList();
    }

    /** introuvable si le matériel n'existe pas ou est réformé. */
    public MaterielAvecEmprunt trouver(Long id) {
        Materiel materiel = materiels.findByIdAndActifTrue(id)
                .orElseThrow(() -> new IntrouvableException("Matériel " + id + " introuvable."));
        Emprunt enCours = emprunts.findByMaterielIdAndDateRetourIsNull(id).orElse(null);
        return new MaterielAvecEmprunt(materiel, enCours);
    }

    // ------------------------------------------------------------------ écritures

    /**le numéro d'inventaire est unique. */
    @Transactional
    public Materiel ajouterMateriel(String nom, String numeroInventaire, Categorie categorie) {
        if (materiels.existsByNumeroInventaire(numeroInventaire)) {
            throw new ConflitException("Le numéro d'inventaire " + numeroInventaire + " existe déjà.");
        }
        try {
            return materiels.saveAndFlush(new Materiel(nom, numeroInventaire, categorie));
        } catch (DataIntegrityViolationException e) {
            throw new ConflitException("Le numéro d'inventaire " + numeroInventaire + " existe déjà.");
        }
    }

    @Transactional
    public Emprunt emprunter(Long materielId, String emprunteur,
                             LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        // le matériel existe et est actif
        Materiel materiel = materiels.findByIdAndActifTrue(materielId)
                .orElseThrow(() -> new IntrouvableException("Matériel " + materielId + " introuvable."));

        // la date de retour prévue n'est pas avant la date d'emprunt
        if (dateRetourPrevue.isBefore(dateEmprunt)) {
            throw new RegleMetierException(
                    "La date de retour prévue ne peut pas précéder la date d'emprunt.");
        }

        // durée maximale
        long duree = ChronoUnit.DAYS.between(dateEmprunt, dateRetourPrevue);
        int max = proprietes.emprunts().dureeMaxJours();
        if (duree > max) {
            throw new RegleMetierException(
                    "Un emprunt dure " + max + " jours au plus (demandé : " + duree + ").");
        }

        //un seul emprunt en cours par matériel
        if (emprunts.existsByMaterielIdAndDateRetourIsNull(materielId)) {
            throw new ConflitException("Ce matériel est déjà emprunté.");
        }

        return emprunts.save(new Emprunt(materiel, emprunteur, dateEmprunt, dateRetourPrevue));
    }

    /** Retour à la date du jour */
    @Transactional
    public Emprunt rendre(Long empruntId) {
        Emprunt emprunt = emprunts.findAvecMaterielParId(empruntId)
                .orElseThrow(() -> new IntrouvableException("Emprunt " + empruntId + " introuvable."));
        emprunt.rendre(aujourdhui());   // l'UPDATE part à la fin de la transaction
        return emprunt;
    }

    // ------------------------------------------------------------------ extensions

    /** emprunts en cours dont la date prévue est strictement avant aujourd'hui */
    public List<Emprunt> retards() {
        return emprunts.findEnRetard(aujourdhui());
    }

    /**historique paginé d'un emprunteur */
    public Page<Emprunt> historique(String emprunteur, int page, int size) {
        return emprunts.findHistorique(emprunteur, PageRequest.of(page, size));
    }
}