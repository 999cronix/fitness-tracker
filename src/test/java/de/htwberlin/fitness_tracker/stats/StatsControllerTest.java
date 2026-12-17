package de.htwberlin.fitness_tracker.stats;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.htwberlin.fitness_tracker.TestSupport;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** GET /stats/... mit echter Datenbank (H2). */
@SpringBootTest
@AutoConfigureMockMvc
class StatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long bench;
    private long squat;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
        bench = standard("Bankdrücken");
        squat = standard("Kniebeugen");
    }

    private long standard(String name) {
        return jdbc.queryForObject("SELECT id FROM exercise WHERE owner_id IS NULL AND name = ?", Long.class, name);
    }

    private void trainToday(String user, long exerciseId, double weight, int reps) throws Exception {
        String body = """
                {"date":"%s","sets":[{"exerciseId":%d,"weightKg":%s,"reps":%d}]}"""
                .formatted(LocalDate.now(ZoneId.of("Europe/Berlin")), exerciseId, weight, reps);
        mockMvc.perform(post("/workouts").with(loggedInAs(user))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private ResultActions stats(String user, String path) throws Exception {
        return mockMvc.perform(get("/stats/" + path).with(loggedInAs(user)));
    }

    @Test
    void volumenUndHaeufigkeitStandardZwoelfWochen() throws Exception {
        trainToday(ALICE, bench, 60, 10);
        trainToday(ALICE, squat, 100, 5);
        trainToday(BOB, bench, 200, 10);

        stats(ALICE, "volume")
                .andExpect(jsonPath("$.weeks", hasSize(12)))
                .andExpect(jsonPath("$.weeks[11].volumeKg").value(1100.0))
                .andExpect(jsonPath("$.weeks[11].weekStart").isNotEmpty());
        stats(ALICE, "volume?weeks=4&exerciseId=" + bench)
                .andExpect(jsonPath("$.weeks", hasSize(4)))
                .andExpect(jsonPath("$.weeks[3].volumeKg").value(600.0));
        stats(ALICE, "frequency?weeks=4").andExpect(jsonPath("$.weeks[3].workouts").value(2));
    }

    @Test
    void einMaximumJeUebung() throws Exception {
        trainToday(ALICE, bench, 70, 6);

        stats(ALICE, "e1rm?exerciseId=" + bench)
                .andExpect(jsonPath("$.points", hasSize(1)))
                .andExpect(jsonPath("$.points[0].e1rmKg").value(84.0));
    }

    @Test
    void zusammenfassung() throws Exception {
        trainToday(ALICE, bench, 60, 10);

        stats(ALICE, "summary")
                .andExpect(jsonPath("$.workoutsThisWeek").value(1))
                .andExpect(jsonPath("$.weeklyGoal").value(3))
                .andExpect(jsonPath("$.volumeThisWeekKg").value(600.0))
                .andExpect(jsonPath("$.setsThisWeek").value(1))
                .andExpect(jsonPath("$.bestE1rmKg").value(nullValue()));
        stats(ALICE, "summary?exerciseId=" + bench).andExpect(jsonPath("$.bestE1rmKg").value(80.0));
        stats(BOB, "summary").andExpect(jsonPath("$.workoutsThisWeek").value(0));
    }

    @Test
    void falscheAngaben() throws Exception {
        stats(ALICE, "volume?weeks=5").andExpect(status().isBadRequest());
        stats(ALICE, "volume?weeks=abc").andExpect(status().isBadRequest());
        stats(ALICE, "e1rm").andExpect(status().isBadRequest());
        stats(ALICE, "e1rm?exerciseId=999999").andExpect(status().isNotFound());
        mockMvc.perform(get("/stats/volume")).andExpect(status().isUnauthorized());
    }
}
