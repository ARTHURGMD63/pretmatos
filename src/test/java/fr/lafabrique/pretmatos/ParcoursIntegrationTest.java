package fr.lafabrique.pretmatos;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import fr.lafabrique.pretmatos.depot.EmpruntRepository;
import fr.lafabrique.pretmatos.depot.MaterielRepository;
import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Materiel;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ParcoursIntegrationTest {

    private static final Instant MAINTENANT = Instant.parse("2026-11-20T10:00:00Z");

    @TestConfiguration
    static class HorlogeFixe {
        @Bean
        @Primary
        Clock horlogeDeTest() {
            return Clock.fixed(MAINTENANT, ZoneOffset.UTC);
        }
    }

    @Autowired
    MockMvc mvc;
    @Autowired
    MaterielRepository materiels;
    @Autowired
    EmpruntRepository emprunts;

    @BeforeEach
    void viderLaBase() {
        emprunts.deleteAll();
        materiels.deleteAll();
    }

    @Test
    void parcoursDeLAccueilParLAPI() throws Exception {
        Long matId = materiels.save(new Materiel("Micro test", "MIC-T1", Categorie.AUDIO)).getId();
        String corps = """
                {"materielId":%d,"emprunteur":"Karim Benali",
                 "dateEmprunt":"2026-11-20","dateRetourPrevue":"2026-11-24"}""".formatted(matId);

        String rep = mvc.perform(post("/api/emprunts").contentType(APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        Number empId = JsonPath.read(rep, "$.id");

        mvc.perform(get("/api/materiels/" + matId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(false))
                .andExpect(jsonPath("$.empruntEnCoursId").value(empId.intValue()));

        mvc.perform(post("/api/emprunts").contentType(APPLICATION_JSON).content(corps))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/emprunts/" + empId + "/retour"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dateRetour").value("2026-11-20"));

        mvc.perform(post("/api/emprunts/" + empId + "/retour"))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/api/emprunts").contentType(APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated());
    }
}
