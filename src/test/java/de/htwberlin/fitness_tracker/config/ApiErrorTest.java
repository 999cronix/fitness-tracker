package de.htwberlin.fitness_tracker.config;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.htwberlin.fitness_tracker.TestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** Prueft das Aufwecken (/health) und das einheitliche Fehlerformat (Spezifikation D1). */
@SpringBootTest
@AutoConfigureMockMvc
class ApiErrorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
    }

    @Test
    void healthIstOhneAnmeldungErreichbar() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void ungueltigeFelderStehenEinzelnInFieldErrorsAufDeutsch() throws Exception {
        mockMvc.perform(post("/workouts").with(loggedInAs(ALICE))
                        .header("Accept-Language", "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"2026-10-05\",\"sets\":[{\"exerciseId\":1,\"weightKg\":60,\"reps\":0}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Eingaben sind ungültig."))
                .andExpect(jsonPath("$.fieldErrors['sets[0].reps']").value("muss größer-gleich 1 sein"));
    }

    @Test
    void eigeneBegruendungWirdDurchgereicht() throws Exception {
        long bench = jdbc.queryForObject(
                "SELECT id FROM exercise WHERE owner_id IS NULL AND name = 'Bankdrücken'", Long.class);

        mockMvc.perform(delete("/exercises/" + bench).with(loggedInAs(ALICE)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Standardübungen können nicht gelöscht werden."))
                .andExpect(jsonPath("$.fieldErrors").doesNotExist());
    }

    @Test
    void nichtGefundenHatEineDeutscheMeldung() throws Exception {
        mockMvc.perform(delete("/workouts/999999").with(loggedInAs(ALICE)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Nicht gefunden."))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void ohneAnmeldungKommtJsonUndDerHeaderBleibt() throws Exception {
        mockMvc.perform(get("/workouts"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Nicht angemeldet."));
    }

    @Test
    void unerwarteteFehlerVerratenNichtsTechnisches() {
        ResponseEntity<ApiError> response = new ApiExceptionHandler()
                .unexpected(new IllegalStateException("Passwort der Datenbank"));

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().message()).isEqualTo("Unerwarteter Fehler. Bitte später erneut versuchen.");
    }
}
