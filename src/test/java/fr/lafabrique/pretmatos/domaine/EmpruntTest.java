package fr.lafabrique.pretmatos.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class EmpruntTest {

    private static final LocalDate AUJ = LocalDate.of(2026, 11, 20);
    private final Materiel mat = new Materiel("Trépied", "TRE-001", Categorie.VIDEO);

    @Test
    void enCoursEtPrevuAvantAujourdhuiEstEnRetard() {
        Emprunt e = new Emprunt(mat, "Nina", LocalDate.of(2026, 11, 12), LocalDate.of(2026, 11, 17));

        assertThat(e.estEnRetard(AUJ)).isTrue();
        assertThat(e.joursDeRetard(AUJ)).isEqualTo(3);
    }

    @Test
    void prevuAujourdhuiNEstPasEnRetard() {
        Emprunt e = new Emprunt(mat, "Nina", LocalDate.of(2026, 11, 15), AUJ);

        assertThat(e.estEnRetard(AUJ)).isFalse();
        assertThat(e.joursDeRetard(AUJ)).isZero();
    }

    @Test
    void renduMemeTardNEstPlusEnRetard() {
        Emprunt e = new Emprunt(mat, "Nina", LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 15));
        e.rendre(LocalDate.of(2026, 11, 19));

        assertThat(e.estEnRetard(AUJ)).isFalse();
    }
}
