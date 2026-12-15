package de.htwberlin.fitness_tracker.workout;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.htwberlin.fitness_tracker.TestSupport;
import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** Prueft die Grenzen, die Server und Datenbank schuetzen: Antwortgroesse und Anzahl pro Nutzer. */
@SpringBootTest
@AutoConfigureMockMvc
class WorkoutLimitTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long bench;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
        bench = jdbc.queryForObject("SELECT id FROM exercise WHERE name = 'Bankdrücken'", Long.class);
    }

    /** Legt den Nutzer und viele Einheiten direkt per SQL an; ueber die API waere das zu langsam. */
    private void fuelleEinheiten(String subject, int anzahl) {
        jdbc.update("INSERT INTO app_user (auth_subject, created_at) VALUES (?, ?)",
                subject, java.sql.Timestamp.from(Instant.now()));
        long userId = jdbc.queryForObject("SELECT id FROM app_user WHERE auth_subject = ?", Long.class, subject);
        jdbc.batchUpdate("INSERT INTO workout (user_id, workout_date) VALUES (?, ?)",
                Collections.nCopies(anzahl, new Object[] {userId, Date.valueOf(LocalDate.of(2026, 1, 1))}));
    }

    private String gueltigeEinheit() {
        return "{\"date\":\"2026-10-05\",\"sets\":[{\"exerciseId\":" + bench + ",\"weightKg\":60,\"reps\":8}]}";
    }

    @Test
    void getLiefertHoechstensDieNeuestenFuenfhundertEinheiten() throws Exception {
        fuelleEinheiten(ALICE, WorkoutService.MAX_WORKOUTS_PER_RESPONSE + 50);
        mockMvc.perform(get("/workouts").with(loggedInAs(ALICE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(WorkoutService.MAX_WORKOUTS_PER_RESPONSE)));
    }

    @Test
    void postIstAbDemLimitMit429AbgelehntAberNurFuerDiesenNutzer() throws Exception {
        fuelleEinheiten(ALICE, (int) WorkoutService.MAX_WORKOUTS_PER_USER);

        mockMvc.perform(post("/workouts").with(loggedInAs(ALICE))
                        .contentType(MediaType.APPLICATION_JSON).content(gueltigeEinheit()))
                .andExpect(status().isTooManyRequests());
        mockMvc.perform(post("/workouts").with(loggedInAs(BOB))
                        .contentType(MediaType.APPLICATION_JSON).content(gueltigeEinheit()))
                .andExpect(status().isCreated());
    }

    @Test
    void postIstAbDerGesamtgrenzeFuerAlleMit429Abgelehnt() throws Exception {
        // Zwei Nutzer fuellen zusammen die ganze Datenbank; ein dritter darf dann nichts mehr anlegen
        int proNutzer = (int) (WorkoutService.MAX_WORKOUTS_TOTAL / 2);
        fuelleEinheiten(ALICE, proNutzer);
        fuelleEinheiten(BOB, proNutzer);

        mockMvc.perform(post("/workouts").with(loggedInAs("carol"))
                        .contentType(MediaType.APPLICATION_JSON).content(gueltigeEinheit()))
                .andExpect(status().isTooManyRequests());
    }
}
