package de.htwberlin.fitness_tracker.exercise;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import de.htwberlin.fitness_tracker.TestSupport;
import de.htwberlin.fitness_tracker.user.AppUser;
import de.htwberlin.fitness_tracker.user.AppUserRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Die Datenbank selbst verhindert doppelte Uebungsnamen pro Nutzer, auch bei anderer Gross-/Kleinschreibung.
 * Das greift, wenn zwei Anfragen gleichzeitig an der Pruefung im ExerciseService vorbeikommen.
 */
@SpringBootTest
class ExerciseSchemaTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private ExerciseRepository exercises;

    private AppUser alice;

    @BeforeEach
    void nutzerAnlegen() {
        TestSupport.clearUserData(jdbc);
        alice = users.saveAndFlush(new AppUser("alice", Instant.now()));
    }

    @Test
    void gleicherNameInAndererSchreibweiseWirdVonDerDatenbankAbgelehnt() {
        exercises.saveAndFlush(new Exercise("Hammer Curls", ExerciseCategory.ARMS, alice));

        assertThatThrownBy(() -> exercises.saveAndFlush(new Exercise("hammer curls", ExerciseCategory.ARMS, alice)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
