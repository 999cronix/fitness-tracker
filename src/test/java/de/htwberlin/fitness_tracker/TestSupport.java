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

    /** Client-ID der Okta-App in den Tests, passend zu AUTH_CLIENT_ID in build.gradle. */
    public static final String TEST_CLIENT_ID = "0oaTESTCLIENT";

    /**
     * Ein gueltiges Token fuer diesen Nutzer, aufgebaut wie eines von Okta: feste Nutzer-ID im Claim "uid",
     * Client-ID im Claim "cid". Okta wird dabei nie angesprochen.
     */
    public static JwtRequestPostProcessor loggedInAs(String userId) {
        return jwt().jwt(token -> token.subject(userId + "@mail.example.test")
                .claim("uid", userId).claim("cid", TEST_CLIENT_ID));
    }

    /** Loescht alle Nutzerdaten. Die Standarduebungen aus der Migration V2 bleiben erhalten. */
    public static void clearUserData(JdbcTemplate jdbc) {
        jdbc.update("DELETE FROM workout_set");
        jdbc.update("DELETE FROM plan_item");
        jdbc.update("DELETE FROM training_plan");
        jdbc.update("DELETE FROM workout");
        jdbc.update("DELETE FROM exercise WHERE owner_id IS NOT NULL");
        jdbc.update("DELETE FROM app_user");
    }
}
