package de.htwberlin.fitness_tracker.recommendation;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.htwberlin.fitness_tracker.TestSupport;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** GET /exercises/{id}/recommendation mit echter Datenbank (H2). */
@SpringBootTest
@AutoConfigureMockMvc
class RecommendationControllerTest {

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

    private static String daysAgo(int days) {
        return LocalDate.now(ZoneOffset.UTC).minusDays(days).toString();
    }

    private void train(String user, int daysAgo, long exerciseId, double weight, int reps, boolean warmup)
            throws Exception {
        String body = """
                {"date":"%s","sets":[{"exerciseId":%d,"weightKg":%s,"reps":%d,"warmup":%s}]}"""
                .formatted(daysAgo(daysAgo), exerciseId, weight, reps, warmup);
        mockMvc.perform(post("/workouts").with(loggedInAs(user))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private ResultActions recommendation(String user, long exerciseId) throws Exception {
        return mockMvc.perform(get("/exercises/" + exerciseId + "/recommendation").with(loggedInAs(user)));
    }

    @Test
    void ohneVerlaufKommtEinHinweisOhneZahl() throws Exception {
        recommendation(ALICE, bench)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.action").value("NO_DATA"))
                .andExpect(jsonPath("$.weightKg").value(nullValue()))
                .andExpect(jsonPath("$.basedOnDate").value(nullValue()))
                .andExpect(jsonPath("$.repsMin").value(8))
                .andExpect(jsonPath("$.repsMax").value(12))
                .andExpect(jsonPath("$.reason").isNotEmpty());
    }

    @Test
    void zweimalAnDerObergrenzeEmpfiehltMehrGewicht() throws Exception {
        train(ALICE, 8, bench, 60, 12, false);
        train(ALICE, 1, bench, 60, 12, false);

        recommendation(ALICE, bench)
                .andExpect(jsonPath("$.action").value("INCREASE_WEIGHT"))
                .andExpect(jsonPath("$.weightKg").value(61.25))
                .andExpect(jsonPath("$.targetReps").value(8))
                .andExpect(jsonPath("$.basedOnDate").value(daysAgo(1)));
    }

    @Test
    void aufwaermsaetzeZaehlenNicht() throws Exception {
        train(ALICE, 2, bench, 60, 9, false);
        train(ALICE, 1, bench, 100, 1, true);

        recommendation(ALICE, bench)
                .andExpect(jsonPath("$.weightKg").value(60.0))
                .andExpect(jsonPath("$.basedOnDate").value(daysAgo(2)));
    }

    @Test
    void dieTrainingsAndererNutzerZaehlenNicht() throws Exception {
        train(BOB, 1, bench, 120, 10, false);

        recommendation(ALICE, bench).andExpect(jsonPath("$.action").value("NO_DATA"));
    }

    @Test
    void derEigeneBereichWirdVerwendet() throws Exception {
        train(ALICE, 1, bench, 100, 5, false);
        jdbc.update("INSERT INTO exercise_goal (user_id, exercise_id, reps_min, reps_max)"
                + " SELECT id, ?, 1, 6 FROM app_user", bench);

        recommendation(ALICE, bench)
                .andExpect(jsonPath("$.action").value("INCREASE_REPS"))
                .andExpect(jsonPath("$.repsMin").value(1))
                .andExpect(jsonPath("$.repsMax").value(6))
                .andExpect(jsonPath("$.targetReps").value(6));
    }

    @Test
    void fremdeUndUnbekannteUebungenGeben404() throws Exception {
        String json = mockMvc.perform(post("/exercises").with(loggedInAs(BOB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sled Push\",\"category\":\"LEGS\"}"))
                .andReturn().getResponse().getContentAsString();
        long bobs = ((Number) JsonPath.read(json, "$.id")).longValue();

        recommendation(ALICE, bobs).andExpect(status().isNotFound());
        recommendation(ALICE, 999_999).andExpect(status().isNotFound());
    }

    @Test
    void ohneAnmeldungGibt401() throws Exception {
        mockMvc.perform(get("/exercises/" + bench + "/recommendation")).andExpect(status().isUnauthorized());
    }
}
