package de.htwberlin.fitness_tracker;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** Zugriffsschutz aller Routen an einer Stelle: ohne Anmeldung 401, fremde Daten 404. */
@SpringBootTest
@AutoConfigureMockMvc
class AccessTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
    }

    @ParameterizedTest
    @CsvSource({
        "GET,/exercises", "POST,/exercises", "DELETE,/exercises/1",
        "PUT,/exercises/1/goal", "DELETE,/exercises/1/goal", "GET,/exercises/1/recommendation",
        "GET,/workouts", "POST,/workouts", "PUT,/workouts/1", "DELETE,/workouts/1",
        "GET,/plans", "POST,/plans", "GET,/plans/1", "PUT,/plans/1", "DELETE,/plans/1",
        "POST,/plans/from-workout/1", "GET,/plans/1/start",
        "GET,/stats/volume", "GET,/stats/frequency", "GET,/stats/e1rm?exerciseId=1", "GET,/stats/summary",
        "GET,/me/settings", "PUT,/me/settings", "DELETE,/me/data"
    })
    void ohneAnmeldungGibtEsNichts(String method, String path) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(method), path)).andExpect(status().isUnauthorized());
    }

    private long create(String path, String body) throws Exception {
        String json = mockMvc.perform(post(path).with(loggedInAs(ALICE))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void fremdeDatenSindFuerJedeRouteUnsichtbar() throws Exception {
        long exercise = create("/exercises", "{\"name\":\"Sled Push\",\"category\":\"LEGS\"}");
        String sets = "\"sets\":[{\"exerciseId\":%d,\"weightKg\":10,\"reps\":5}]".formatted(exercise);
        String workoutBody = "{\"date\":\"%s\",%s}".formatted(LocalDate.now().minusDays(1), sets);
        long workout = create("/workouts", workoutBody);
        String planBody = "{\"name\":\"A\",\"items\":[{\"exerciseId\":%d,\"sets\":3}]}".formatted(exercise);
        long plan = create("/plans", planBody);

        String goal = "{\"repsMin\":5,\"repsMax\":8}";
        String standardWorkout = workoutBody.replace("\"exerciseId\":" + exercise,
                "\"exerciseId\":" + jdbc.queryForObject(
                        "SELECT MIN(id) FROM exercise WHERE owner_id IS NULL", Long.class));
        Object[][] requests = {
            {"DELETE", "/exercises/" + exercise, ""},
            {"PUT", "/exercises/" + exercise + "/goal", goal},
            {"DELETE", "/exercises/" + exercise + "/goal", ""},
            {"GET", "/exercises/" + exercise + "/recommendation", ""},
            {"PUT", "/workouts/" + workout, standardWorkout},
            {"DELETE", "/workouts/" + workout, ""},
            {"GET", "/plans/" + plan, ""},
            {"DELETE", "/plans/" + plan, ""},
            {"GET", "/plans/" + plan + "/start", ""},
            {"POST", "/plans/from-workout/" + workout, "{\"name\":\"B\"}"},
            {"GET", "/stats/e1rm?exerciseId=" + exercise, ""},
            {"GET", "/stats/volume?exerciseId=" + exercise, ""},
            {"GET", "/stats/summary?exerciseId=" + exercise, ""},
        };
        for (Object[] r : requests) {
            mockMvc.perform(request(HttpMethod.valueOf((String) r[0]), (String) r[1]).with(loggedInAs(BOB))
                            .contentType(MediaType.APPLICATION_JSON).content((String) r[2]))
                    .andExpect(status().isNotFound());
        }
    }
}
