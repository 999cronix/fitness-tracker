package de.htwberlin.fitness_tracker.user;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Loescht alle Daten des angemeldeten Nutzers. Konto und Standarduebungen bleiben. */
@RestController
@RequestMapping("/me/data")
public class DataController {

    private final CurrentUserService currentUserService;
    private final JdbcTemplate jdbc;

    public DataController(CurrentUserService currentUserService, JdbcTemplate jdbc) {
        this.currentUserService = currentUserService;
        this.jdbc = jdbc;
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@AuthenticationPrincipal Jwt jwt) {
        Long id = currentUserService.resolve(jwt).getId();
        // Die Reihenfolge folgt den Fremdschluesseln: erst alles, was auf eigene Uebungen zeigt.
        jdbc.update("DELETE FROM plan_item WHERE plan_id IN (SELECT id FROM training_plan WHERE user_id = ?)", id);
        jdbc.update("DELETE FROM training_plan WHERE user_id = ?", id);
        jdbc.update("DELETE FROM workout_set WHERE workout_id IN (SELECT id FROM workout WHERE user_id = ?)", id);
        jdbc.update("DELETE FROM workout WHERE user_id = ?", id);
        jdbc.update("DELETE FROM exercise_goal WHERE user_id = ?", id);
        jdbc.update("DELETE FROM exercise WHERE owner_id = ?", id);
    }
}
