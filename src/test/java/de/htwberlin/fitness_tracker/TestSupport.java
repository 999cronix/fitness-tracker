package de.htwberlin.fitness_tracker;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;

/** Hilfen fuer Tests: angemeldete Nutzer ohne echtes Okta und eine leere Datenbank vor jedem Test. */
public final class TestSupport {

    public static final String ALICE = "alice@example.test";
    public static final String BOB = "bob@example.test";

    private TestSupport() {
    }

    /** Ein gueltiges Token fuer diesen Nutzer. Okta wird dabei nie angesprochen. */
    public static JwtRequestPostProcessor loggedInAs(String subject) {
        return jwt().jwt(token -> token.subject(subject));
    }

    /** Loescht alle Nutzerdaten. Die Standarduebungen aus der Migration V2 bleiben erhalten. */
    public static void clearUserData(JdbcTemplate jdbc) {
        jdbc.update("DELETE FROM workout_set");
        jdbc.update("DELETE FROM workout");
        jdbc.update("DELETE FROM exercise WHERE owner_id IS NOT NULL");
        jdbc.update("DELETE FROM app_user");
    }
}
