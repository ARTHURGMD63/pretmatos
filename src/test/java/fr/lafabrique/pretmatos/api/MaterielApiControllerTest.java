package fr.lafabrique.pretmatos.api;

import static fr.lafabrique.pretmatos.TestUtils.avecId;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.IntrouvableException;
import fr.lafabrique.pretmatos.domaine.Materiel;
import fr.lafabrique.pretmatos.service.MaterielAvecEmprunt;
import fr.lafabrique.pretmatos.service.PretService;

@WebMvcTest(MaterielApiController.class)
@ActiveProfiles("test")
class MaterielApiControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PretService service;

    @Test
    void listeRenvoieLaDisponibiliteEtLIdDeLEmpruntEnCours() throws Exception {
        Materiel camera = avecId(new Materiel("Caméra Sony ZV-E10", "CAM-001", Categorie.VIDEO), 3L);
        Materiel hub = avecId(new Materiel("Hub USB-C Anker", "INF-001", Categorie.INFORMATIQUE), 7L);
        Emprunt enCours = avecId(new Emprunt(camera, "Karim",
                LocalDate.of(2026, 11, 17), LocalDate.of(2026, 11, 24)), 1L);
        when(service.lister(null)).thenReturn(List.of(
                new MaterielAvecEmprunt(camera, enCours),
                new MaterielAvecEmprunt(hub, null)));

        mvc.perform(get("/api/materiels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroInventaire").value("CAM-001"))
                .andExpect(jsonPath("$[0].disponible").value(false))
                .andExpect(jsonPath("$[0].empruntEnCoursId").value(1))
                .andExpect(jsonPath("$[1].disponible").value(true))
                .andExpect(jsonPath("$[1].empruntEnCoursId").isEmpty());
    }

    @Test
    void materielInconnuOuReformeDonne404EnProblemDetails() throws Exception {
        when(service.trouver(8L)).thenThrow(new IntrouvableException("Matériel 8 introuvable."));

        mvc.perform(get("/api/materiels/8"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Matériel 8 introuvable."));
    }
}
