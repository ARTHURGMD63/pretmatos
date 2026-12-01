package fr.lafabrique.pretmatos.api;

import static fr.lafabrique.pretmatos.TestUtils.avecId;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.ConflitException;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.Materiel;
import fr.lafabrique.pretmatos.domaine.RegleMetierException;
import fr.lafabrique.pretmatos.service.PretService;

@WebMvcTest(EmpruntApiController.class)
@ActiveProfiles("test")
class EmpruntApiControllerTest {

    private static final String CORPS = """
            {"materielId":2,"emprunteur":"Karim Benali",
             "dateEmprunt":"2026-11-16","dateRetourPrevue":"2026-11-20"}""";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PretService service;

    private Emprunt unEmprunt(Long id) {
        Materiel micro = avecId(new Materiel("Micro main Shure SM58", "MIC-002", Categorie.AUDIO), 2L);
        return avecId(new Emprunt(micro, "Karim Benali",
                LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 20)), id);
    }

    @Test
    void emprunterRenvoie201AvecLocationEtLEmpruntDansLeCorps() throws Exception {
        when(service.emprunter(eq(2L), eq("Karim Benali"), any(), any())).thenReturn(unEmprunt(4L));

        mvc.perform(post("/api/emprunts").contentType(MediaType.APPLICATION_JSON).content(CORPS))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.endsWith("/api/emprunts/4")))
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.materiel").value("Micro main Shure SM58"))
                .andExpect(jsonPath("$.dateRetour").isEmpty());
    }

    @Test
    void materielDejaEmpruntEstUn409() throws Exception {
        when(service.emprunter(any(), any(), any(), any()))
                .thenThrow(new ConflitException("Ce matériel est déjà emprunté."));

        mvc.perform(post("/api/emprunts").contentType(MediaType.APPLICATION_JSON).content(CORPS))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.detail").value("Ce matériel est déjà emprunté."));
    }

    @Test
    void reglesDeDatesRefuseesDonnent422() throws Exception {
        when(service.emprunter(any(), any(), any(), any()))
                .thenThrow(new RegleMetierException("Un emprunt dure 14 jours au plus."));

        mvc.perform(post("/api/emprunts").contentType(MediaType.APPLICATION_JSON).content(CORPS))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    @Test
    void champsManquantsDonnent400AvecLeDetailParChamp() throws Exception {
        mvc.perform(post("/api/emprunts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"materielId\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.erreurs.emprunteur").exists())
                .andExpect(jsonPath("$.erreurs.dateEmprunt").exists())
                .andExpect(jsonPath("$.erreurs.dateRetourPrevue").exists());
    }

    @Test
    void secondRetourDonne422() throws Exception {
        when(service.rendre(4L)).thenThrow(new RegleMetierException("Cet emprunt a déjà été rendu."));

        mvc.perform(post("/api/emprunts/4/retour"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void retardsRenvoieJoursDeRetard() throws Exception {
        Emprunt e = unEmprunt(6L);
        when(service.aujourdhui()).thenReturn(LocalDate.of(2026, 11, 23));
        when(service.retards()).thenReturn(List.of(e));

        mvc.perform(get("/api/emprunts/retards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(6))
                .andExpect(jsonPath("$[0].joursDeRetard").value(3));
    }

    @Test
    void historiqueRenvoieLaPageDansLaForme_content_page() throws Exception {
        when(service.historique("Karim Benali", 0, 10)).thenReturn(
                new PageImpl<>(List.of(unEmprunt(4L)), PageRequest.of(0, 10), 1));

        mvc.perform(get("/api/emprunts").param("emprunteur", "Karim Benali"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(4))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));
    }

    @Test
    void historiqueSansEmprunteurDonne400EnProblemDetails() throws Exception {
        mvc.perform(get("/api/emprunts"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }
}
