package de.htwberlin.fitness_tracker.exercise;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.htwberlin.fitness_tracker.TestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** GET, PUT und DELETE /exercises/{id}/goal: der eigene Wiederholungsbereich je Uebung. */
@SpringBootTest
@AutoConfigureMockMvc
class ExerciseGoalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long bench;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
        bench = jdbc.queryForObject(
                "SELECT id FROM exercise WHERE owner_id IS NULL AND name = 'Bankdrücken'", Long.class);
    }

    private ResultActions read(String user, long id) throws Exception {
        return mockMvc.perform(get("/exercises/" + id + "/goal").with(loggedInAs(user)));
    }

    private ResultActions save(String user, long id, String body) throws Exception {
        return mockMvc.perform(put("/exercises/" + id + "/goal").with(loggedInAs(user))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void ohneEigenenBereichGiltAchtBisZwoelf() throws Exception {
        read(ALICE, bench)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repsMin").value(8))
                .andExpect(jsonPath("$.repsMax").value(12))
                .andExpect(jsonPath("$.custom").value(false));
    }

    @Test
    void speichernUndErneutAendern() throws Exception {
        save(ALICE, bench, "{\"repsMin\":1,\"repsMax\":6}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repsMax").value(6))
                .andExpect(jsonPath("$.custom").value(true));
        save(ALICE, bench, "{\"repsMin\":6,\"repsMax\":30}").andExpect(status().isOk());

        read(ALICE, bench)
                .andExpect(jsonPath("$.repsMin").value(6))
                .andExpect(jsonPath("$.repsMax").value(30));
    }

    @Test
    void zuruecksetzenStelltDenStandardWiederHer() throws Exception {
        save(ALICE, bench, "{\"repsMin\":1,\"repsMax\":6}");

        mockMvc.perform(delete("/exercises/" + bench + "/goal").with(loggedInAs(ALICE)))
                .andExpect(status().isNoContent());

        read(ALICE, bench).andExpect(jsonPath("$.custom").value(false));
    }

    @Test
    void ungueltigeBereicheGeben400() throws Exception {
        String[] ungueltig = {
            "{\"repsMin\":0,\"repsMax\":10}",
            "{\"repsMin\":10,\"repsMax\":10}",
            "{\"repsMin\":12,\"repsMax\":8}",
            "{\"repsMin\":8,\"repsMax\":31}",
            "{\"repsMin\":8}",
            "{}",
        };
        for (String body : ungueltig) {
            save(ALICE, bench, body).andExpect(status().isBadRequest());
        }
        read(ALICE, bench).andExpect(jsonPath("$.custom").value(false));
    }

    @Test
    void jederNutzerHatSeinenEigenenBereich() throws Exception {
        save(ALICE, bench, "{\"repsMin\":1,\"repsMax\":6}");

        read(BOB, bench).andExpect(jsonPath("$.custom").value(false));
    }

    @Test
    void fremdeUndUnbekannteUebungenGeben404() throws Exception {
        String json = mockMvc.perform(post("/exercises").with(loggedInAs(BOB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sled Push\",\"category\":\"LEGS\"}"))
                .andReturn().getResponse().getContentAsString();
        long bobs = ((Number) JsonPath.read(json, "$.id")).longValue();

        read(ALICE, bobs).andExpect(status().isNotFound());
        save(ALICE, bobs, "{\"repsMin\":1,\"repsMax\":6}").andExpect(status().isNotFound());
        mockMvc.perform(delete("/exercises/999999/goal").with(loggedInAs(ALICE))).andExpect(status().isNotFound());
    }

    @Test
    void dieUebungslisteEnthaeltDenBereich() throws Exception {
        save(ALICE, bench, "{\"repsMin\":1,\"repsMax\":6}");
        String path = "$[?(@.name=='Bankdrücken')]";

        mockMvc.perform(get("/exercises").with(loggedInAs(ALICE)))
                .andExpect(jsonPath(path + ".repsMin").value(1))
                .andExpect(jsonPath(path + ".repsMax").value(6))
                .andExpect(jsonPath(path + ".goalCustom").value(true));
        mockMvc.perform(get("/exercises").with(loggedInAs(BOB)))
                .andExpect(jsonPath(path + ".repsMin").value(8))
                .andExpect(jsonPath(path + ".goalCustom").value(false));
    }
}
