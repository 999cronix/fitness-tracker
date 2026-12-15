package de.htwberlin.fitness_tracker.config;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Prueft die CORS-Regeln: nur das Frontend, nur die genutzten Methoden und Header. */
@SpringBootTest
@AutoConfigureMockMvc
// Transactional: Nutzer, die beim Aufruf angelegt werden, werden nach jedem Test zurueckgerollt
@Transactional
class CorsConfigTest {

    // Standardwert aus application.properties (app.cors.allowed-origins)
    private static final String FRONTEND = "http://localhost:5173";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void preflightVomFrontendMitTokenHeaderIstOhneTokenErlaubt() throws Exception {
        // Der Browser schickt beim Preflight kein Token mit, deshalb darf hier keine 401 kommen
        mockMvc.perform(options("/workouts")
                        .header("Origin", FRONTEND)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
    }

    @Test
    void preflightFuerPutUndDeleteIstErlaubt() throws Exception {
        for (String method : new String[] {"PUT", "DELETE"}) {
            mockMvc.perform(options("/workouts/1")
                            .header("Origin", FRONTEND)
                            .header("Access-Control-Request-Method", method))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void preflightVonFremderOriginWirdAbgelehnt() throws Exception {
        mockMvc.perform(options("/workouts")
                        .header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isForbidden());
    }

    @Test
    void preflightMitAnderemHeaderWirdAbgelehnt() throws Exception {
        mockMvc.perform(options("/workouts")
                        .header("Origin", FRONTEND)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "x-custom"))
                .andExpect(status().isForbidden());
    }

    @Test
    void anfrageVomFrontendBekommtDenAllowOriginHeader() throws Exception {
        mockMvc.perform(get("/workouts").header("Origin", FRONTEND).with(loggedInAs(ALICE)))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
    }

    @Test
    void anfrageVonFremderOriginWirdAbgelehnt() throws Exception {
        mockMvc.perform(get("/workouts").header("Origin", "http://evil.example").with(loggedInAs(ALICE)))
                .andExpect(status().isForbidden());
    }
}
