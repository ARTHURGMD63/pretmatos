package fr.lafabrique.pretmatos.depot;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.Materiel;

@DataJpaTest
@ActiveProfiles("test")
class EmpruntRepositoryTest {

    private static final LocalDate AUJ = LocalDate.of(2026, 11, 20);

    @Autowired
    MaterielRepository materiels;
    @Autowired
    EmpruntRepository emprunts;

    private Materiel materiel(String numero) {
        return materiels.saveAndFlush(new Materiel("Mat " + numero, numero, Categorie.AUDIO));
    }

    @Test
    void findEnRetardNeRetourneQueLesEnCoursStrictementPassesLePlusEnRetardDAbord() {
        Materiel a = materiel("A-1");
        Materiel b = materiel("B-1");
        Materiel c = materiel("C-1");
        Materiel d = materiel("D-1");
        emprunts.save(new Emprunt(a, "X", AUJ.minusDays(8), AUJ.minusDays(3)));
        emprunts.save(new Emprunt(b, "Y", AUJ.minusDays(9), AUJ.minusDays(6)));
        emprunts.save(new Emprunt(c, "Z", AUJ.minusDays(5), AUJ));
        Emprunt rendu = new Emprunt(d, "W", AUJ.minusDays(9), AUJ.minusDays(4));
        rendu.rendre(AUJ.minusDays(1));
        emprunts.saveAndFlush(rendu);

        List<Emprunt> retards = emprunts.findEnRetard(AUJ);

        assertThat(retards).extracting(e -> e.getMateriel().getNumeroInventaire())
                .containsExactly("B-1", "A-1");
    }

    @Test
    void unMaterielAvecEmpruntEnCoursEstDetecte() {
        Materiel a = materiel("A-1");
        emprunts.saveAndFlush(new Emprunt(a, "X", AUJ, AUJ.plusDays(3)));

        assertThat(emprunts.existsByMaterielIdAndDateRetourIsNull(a.getId())).isTrue();
    }

    @Test
    void unMaterielRenduNEstPlusEmprunte() {
        Materiel a = materiel("A-1");
        Emprunt e = new Emprunt(a, "X", AUJ.minusDays(3), AUJ);
        e.rendre(AUJ);
        emprunts.saveAndFlush(e);

        assertThat(emprunts.existsByMaterielIdAndDateRetourIsNull(a.getId())).isFalse();
    }

    @Test
    void historiqueEstPagineEnBaseEtTriDuPlusRecentAuPlusAncien() {
        Materiel a = materiel("A-1");
        emprunts.save(new Emprunt(a, "Nina Roche", AUJ.minusDays(30), AUJ.minusDays(25)));
        emprunts.save(new Emprunt(a, "Nina Roche", AUJ.minusDays(20), AUJ.minusDays(15)));
        emprunts.save(new Emprunt(a, "Nina Roche", AUJ.minusDays(10), AUJ.minusDays(5)));
        emprunts.saveAndFlush(new Emprunt(a, "Paul Girard", AUJ.minusDays(2), AUJ));

        Page<Emprunt> p0 = emprunts.findHistorique("Nina Roche", PageRequest.of(0, 2));
        Page<Emprunt> p1 = emprunts.findHistorique("Nina Roche", PageRequest.of(1, 2));

        assertThat(p0.getTotalElements()).isEqualTo(3);
        assertThat(p0.getTotalPages()).isEqualTo(2);
        assertThat(p0.getContent()).extracting(Emprunt::getDateEmprunt)
                .containsExactly(AUJ.minusDays(10), AUJ.minusDays(20));
        assertThat(p1.getContent()).extracting(Emprunt::getDateEmprunt)
                .containsExactly(AUJ.minusDays(30));
    }

    @Test
    void historiqueDUnNomInconnuEstUnePageVide() {
        Page<Emprunt> page = emprunts.findHistorique("Personne", PageRequest.of(0, 10));

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }
}
