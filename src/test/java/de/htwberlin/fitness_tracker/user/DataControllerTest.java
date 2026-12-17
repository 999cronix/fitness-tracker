package de.htwberlin.fitness_tracker.user;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.htwberlin.fitness_tracker.TestSupport;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** "Meine Daten loeschen" (Spezifikation A11) mit zwei Nutzern und echter Datenbank (H2). */
@SpringBootTest
@AutoConfigureMockMvc
class DataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
    }

    private long send(MockHttpServletRequestBuilder request, String user, String body) throws Exception {
        String json = mockMvc.perform(request.with(loggedInAs(user))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();
        Object id = JsonPath.parse(json).read("$['id']", Object.class);
        return ((Number) id).longValue();
    }

    /** Legt von jeder Art Daten etwas an: eigene Uebung, Bereich, Training, Plan. */
    private void fuelle(String user) throws Exception {
        long exercise = send(post("/exercises"), user, "{\"name\":\"Sled Push\",\"category\":\"LEGS\"}");
        mockMvc.perform(put("/exercises/" + exercise + "/goal").with(loggedInAs(user))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"repsMin\":5,\"repsMax\":8}"))
                .andExpect(status().isOk());
        send(post("/workouts"), user, "{\"date\":\"%s\",\"sets\":[{\"exerciseId\":%d,\"weightKg\":10,\"reps\":5}]}"
                .formatted(LocalDate.now().minusDays(1), exercise));
        send(post("/plans"), user, "{\"name\":\"A\",\"items\":[{\"exerciseId\":%d,\"sets\":3}]}".formatted(exercise));
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    @Test
    void loeschtNurDieEigenenDatenUndBehaeltKontoUndStandarduebungen() throws Exception {
        int standard = count("exercise");
        fuelle(ALICE);
        fuelle(BOB);

        mockMvc.perform(delete("/me/data").with(loggedInAs(ALICE))).andExpect(status().isNoContent());

        for (String table : new String[] {"workout", "workout_set", "training_plan", "plan_item", "exercise_goal"}) {
            assertEquals(1, count(table), table);
        }
        assertEquals(standard + 1, count("exercise"));
        assertEquals(2, count("app_user"));
    }

    @Test
    void ohneAnmeldungPassiertNichts() throws Exception {
        fuelle(ALICE);

        mockMvc.perform(delete("/me/data")).andExpect(status().isUnauthorized());

        assertEquals(1, count("workout"));
    }
}
