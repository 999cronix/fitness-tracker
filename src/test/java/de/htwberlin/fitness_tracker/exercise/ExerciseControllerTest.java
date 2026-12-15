package de.htwberlin.fitness_tracker.exercise;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

/** Uebungskatalog: Standarduebungen fuer alle, eigene Uebungen nur fuer ihren Besitzer. */
@SpringBootTest
@AutoConfigureMockMvc
class ExerciseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
    }

    private ResultActions postExercise(String user, String name, String category) throws Exception {
        return mockMvc.perform(post("/exercises").with(loggedInAs(user))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":%s,\"category\":%s}".formatted(name, category)));
    }

    private long createExercise(String user, String name) throws Exception {
        String json = postExercise(user, "\"" + name + "\"", "\"OTHER\"")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private long standardExercise(String name) {
        return jdbc.queryForObject("SELECT id FROM exercise WHERE owner_id IS NULL AND name = ?", Long.class, name);
    }

    @Test
    void getLiefertStandarduebungenAlphabetisch() throws Exception {
        mockMvc.perform(get("/exercises").with(loggedInAs(ALICE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(16))
                .andExpect(jsonPath("$[0].name").value("Ausfallschritte"))
                .andExpect(jsonPath("$[0].category").value("LEGS"))
                .andExpect(jsonPath("$[0].custom").value(false));
    }

    @Test
    void eigeneUebungIstNurFuerDenBesitzerSichtbar() throws Exception {
        postExercise(ALICE, "\"  Hip Thrust  \"", "\"LEGS\"")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Hip Thrust"))
                .andExpect(jsonPath("$.category").value("LEGS"))
                .andExpect(jsonPath("$.custom").value(true));

        mockMvc.perform(get("/exercises").with(loggedInAs(ALICE)))
                .andExpect(jsonPath("$.length()").value(17))
                .andExpect(jsonPath("$[*].name", hasItem("Hip Thrust")));
        mockMvc.perform(get("/exercises").with(loggedInAs(BOB)))
                .andExpect(jsonPath("$.length()").value(16))
                .andExpect(jsonPath("$[*].name", not(hasItem("Hip Thrust"))));
    }

    @Test
    void ungueltigeEingabenGeben400() throws Exception {
        postExercise(ALICE, "\"\"", "\"LEGS\"").andExpect(status().isBadRequest());
        postExercise(ALICE, "\"   \"", "\"LEGS\"").andExpect(status().isBadRequest());
        postExercise(ALICE, "\"" + "a".repeat(101) + "\"", "\"LEGS\"").andExpect(status().isBadRequest());
        postExercise(ALICE, "\"Hip Thrust\"", "\"GIBTS_NICHT\"").andExpect(status().isBadRequest());
        postExercise(ALICE, "\"Hip Thrust\"", "null").andExpect(status().isBadRequest());
    }

    @Test
    void doppelterNameGibt409AuchBeiStandarduebungUndAndererSchreibweise() throws Exception {
        createExercise(ALICE, "Hip Thrust");
        postExercise(ALICE, "\"hip thrust\"", "\"LEGS\"").andExpect(status().isConflict());
        postExercise(ALICE, "\"BANKDRÜCKEN\"", "\"CHEST\"").andExpect(status().isConflict());
        // Ein anderer Nutzer darf denselben Namen fuer sich verwenden
        postExercise(BOB, "\"Hip Thrust\"", "\"LEGS\"").andExpect(status().isCreated());
    }

    @Test
    void eigeneUnbenutzteUebungKannGeloeschtWerden() throws Exception {
        long id = createExercise(ALICE, "Hip Thrust");
        mockMvc.perform(delete("/exercises/" + id).with(loggedInAs(ALICE))).andExpect(status().isNoContent());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM exercise WHERE id = ?", Integer.class, id)).isZero();
    }

    @Test
    void uebungInBenutzungGibt409() throws Exception {
        long id = createExercise(ALICE, "Hip Thrust");
        mockMvc.perform(post("/workouts").with(loggedInAs(ALICE)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"2026-10-05\",\"sets\":[{\"exerciseId\":%d,\"weightKg\":80,\"reps\":10}]}"
                                .formatted(id)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/exercises/" + id).with(loggedInAs(ALICE))).andExpect(status().isConflict());
    }

    @Test
    void standarduebungLoeschenGibt403() throws Exception {
        mockMvc.perform(delete("/exercises/" + standardExercise("Kniebeugen")).with(loggedInAs(ALICE)))
                .andExpect(status().isForbidden());
    }

    @Test
    void fremdeOderUnbekannteUebungLoeschenGibt404() throws Exception {
        long vonBob = createExercise(BOB, "Bobs Übung");
        mockMvc.perform(delete("/exercises/" + vonBob).with(loggedInAs(ALICE))).andExpect(status().isNotFound());
        mockMvc.perform(delete("/exercises/999999").with(loggedInAs(ALICE))).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM exercise WHERE id = ?", Integer.class, vonBob)).isOne();
    }

    @Test
    void abDemLimitGibtEs429() throws Exception {
        for (int i = 0; i < ExerciseService.MAX_CUSTOM_EXERCISES_PER_USER; i++) {
            createExercise(ALICE, "Übung " + i);
        }
        postExercise(ALICE, "\"Noch eine\"", "\"OTHER\"").andExpect(status().isTooManyRequests());
    }
}
