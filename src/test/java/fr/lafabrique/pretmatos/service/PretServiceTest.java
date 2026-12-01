package fr.lafabrique.pretmatos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.lafabrique.pretmatos.config.PretMatosProperties;
import fr.lafabrique.pretmatos.depot.EmpruntRepository;
import fr.lafabrique.pretmatos.depot.MaterielRepository;
import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.ConflitException;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.IntrouvableException;
import fr.lafabrique.pretmatos.domaine.Materiel;
import fr.lafabrique.pretmatos.domaine.RegleMetierException;

@ExtendWith(MockitoExtension.class)
class PretServiceTest {

    // Date fixe : 20/11/2026
    private static final Clock HORLOGE =
            Clock.fixed(Instant.parse("2026-11-20T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 11, 20);

    @Mock
    MaterielRepository materiels;
    @Mock
    EmpruntRepository emprunts;

    PretService service;
    Materiel camera;

    @BeforeEach
    void init() {
        PretMatosProperties proprietes = new PretMatosProperties(new PretMatosProperties.Emprunts(14));
        service = new PretService(materiels, emprunts, HORLOGE, proprietes);
        camera = new Materiel("Camera", "CAM-001", Categorie.VIDEO);
    }

    @Test
    void r1_materielInconnuOuReformeEstIntrouvable() {
        when(materiels.findByIdAndActifTrue(8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.emprunter(8L, "Berat", AUJOURDHUI, AUJOURDHUI.plusDays(2)))
                .isInstanceOf(IntrouvableException.class);
        verify(emprunts, never()).save(any());
    }

    @Test
    void r2_retourAvantEmpruntEstRefuse() {
        when(materiels.findByIdAndActifTrue(1L)).thenReturn(Optional.of(camera));

        assertThatThrownBy(() -> service.emprunter(1L, "Berat", AUJOURDHUI, AUJOURDHUI.minusDays(1)))
                .isInstanceOf(RegleMetierException.class);
        verify(emprunts, never()).save(any());
    }

    @Test
    void r2_retourLeMemeJourEstAccepte() {
        when(materiels.findByIdAndActifTrue(1L)).thenReturn(Optional.of(camera));
        when(emprunts.save(any(Emprunt.class))).thenAnswer(inv -> inv.getArgument(0));

        Emprunt e = service.emprunter(1L, "Berat", AUJOURDHUI, AUJOURDHUI);

        assertThat(e.getDateRetourPrevue()).isEqualTo(AUJOURDHUI);
    }

    @Test
    void r3_quatorzeJoursSontAcceptes() {
        when(materiels.findByIdAndActifTrue(1L)).thenReturn(Optional.of(camera));
        when(emprunts.save(any(Emprunt.class))).thenAnswer(inv -> inv.getArgument(0));

        Emprunt e = service.emprunter(1L, "Berat",
                LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 30));   // 14 jours

        assertThat(e.getEmprunteur()).isEqualTo("Berat");
        verify(emprunts).save(any(Emprunt.class));
    }

    @Test
    void r3_quinzeJoursSontRefuses() {
        when(materiels.findByIdAndActifTrue(1L)).thenReturn(Optional.of(camera));

        assertThatThrownBy(() -> service.emprunter(1L, "Berat",
                LocalDate.of(2026, 11, 16), LocalDate.of(2026, 12, 1)))    // 15 jours
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("14");
        verify(emprunts, never()).save(any());
    }

    @Test
    void r3_laDureeMaximaleEstConfigurable() {
        PretMatosProperties cinqJours = new PretMatosProperties(new PretMatosProperties.Emprunts(5));
        PretService serviceCourt = new PretService(materiels, emprunts, HORLOGE, cinqJours);
        when(materiels.findByIdAndActifTrue(1L)).thenReturn(Optional.of(camera));

        assertThatThrownBy(() -> serviceCourt.emprunter(1L, "Berat", AUJOURDHUI, AUJOURDHUI.plusDays(6)))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void r4_materielDejaEmpruntEstUnConflit() {
        when(materiels.findByIdAndActifTrue(1L)).thenReturn(Optional.of(camera));
        when(emprunts.existsByMaterielIdAndDateRetourIsNull(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.emprunter(1L, "Berat", AUJOURDHUI, AUJOURDHUI.plusDays(2)))
                .isInstanceOf(ConflitException.class);
        verify(emprunts, never()).save(any());
    }

    @Test
    void retour_enregistreLaDateDuJourDeLHorloge() {
        Emprunt e = new Emprunt(camera, "Berat", LocalDate.of(2026, 11, 18), LocalDate.of(2026, 11, 25));
        when(emprunts.findAvecMaterielParId(5L)).thenReturn(Optional.of(e));

        service.rendre(5L);

        assertThat(e.getDateRetour()).isEqualTo(AUJOURDHUI);
    }

    @Test
    void r5_unEmpruntDejaRenduNeSeRendPasDeuxFois() {
        Emprunt e = new Emprunt(camera, "Berat", LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 15));
        e.rendre(LocalDate.of(2026, 11, 14));
        when(emprunts.findAvecMaterielParId(5L)).thenReturn(Optional.of(e));

        assertThatThrownBy(() -> service.rendre(5L)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void retourDUnEmpruntInconnuEstIntrouvable() {
        when(emprunts.findAvecMaterielParId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.rendre(99L)).isInstanceOf(IntrouvableException.class);
    }

    @Test
    void r6_numeroDInventaireDejaAttribueEstUnConflit() {
        when(materiels.existsByNumeroInventaire("CAM-001")).thenReturn(true);

        assertThatThrownBy(() -> service.ajouterMateriel("Autre camera", "CAM-001", Categorie.VIDEO))
                .isInstanceOf(ConflitException.class);
        verify(materiels, never()).saveAndFlush(any());
    }

    @Test
    void lister_calculeLaDisponibiliteEtFiltre() throws Exception {
        Materiel micro = new Materiel("Micro", "MIC-001", Categorie.AUDIO);
        setId(camera, 3L);
        setId(micro, 1L);
        Emprunt enCours = new Emprunt(camera, "Berat", AUJOURDHUI, AUJOURDHUI.plusDays(3));
        when(materiels.findByActifTrueOrderByNumeroInventaire()).thenReturn(List.of(camera, micro));
        when(emprunts.findEnCours()).thenReturn(List.of(enCours));

        assertThat(service.lister(null)).hasSize(2);
        assertThat(service.lister(true)).extracting(v -> v.materiel().getNumeroInventaire())
                .containsExactly("MIC-001");
        assertThat(service.lister(false)).extracting(v -> v.materiel().getNumeroInventaire())
                .containsExactly("CAM-001");
    }

    // Pose l'id par réflexion (pas de base en test)
    private static void setId(Materiel m, Long id) throws Exception {
        var champ = Materiel.class.getDeclaredField("id");
        champ.setAccessible(true);
        champ.set(m, id);
    }
}