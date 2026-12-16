package de.htwberlin.fitness_tracker.exercise;

import static org.assertj.core.api.Assertions.assertThat;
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

/** Prueft die Migration V4: Wiederholungsbereich je Uebung, Wochenziel und die neuen Standarduebungen. */
@SpringBootTest
class MigrationV4SchemaTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private ExerciseRepository exercises;

    @Autowired
    private ExerciseGoalRepository goals;

    private AppUser alice;
    private Exercise bench;

    @BeforeEach
    void nutzerAnlegen() {
        TestSupport.clearUserData(jdbc);
        alice = users.saveAndFlush(new AppUser("alice", Instant.now()));
        bench = exercises.findById(jdbc.queryForObject(
                "SELECT id FROM exercise WHERE owner_id IS NULL AND name = 'Bankdrücken'", Long.class)).orElseThrow();
    }

    @Test
    void bereichWirdJeNutzerUndUebungGespeichert() {
        goals.saveAndFlush(new ExerciseGoal(alice, bench, 1, 30));

        ExerciseGoal goal = goals.findByUserAndExercise(alice, bench).orElseThrow();
        assertThat(goal.getRepsMin()).isEqualTo(1);
        assertThat(goal.getRepsMax()).isEqualTo(30);
    }

    @Test
    void zweiterBereichFuerDieselbeUebungWirdAbgelehnt() {
        goals.saveAndFlush(new ExerciseGoal(alice, bench, 8, 12));

        assertThatThrownBy(() -> goals.saveAndFlush(new ExerciseGoal(alice, bench, 6, 10)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void ungueltigeBereicheLehntDieDatenbankAb() {
        int[][] ungueltig = {{0, 10}, {10, 10}, {12, 8}, {8, 31}};
        for (int[] range : ungueltig) {
            assertThatThrownBy(() -> goals.saveAndFlush(new ExerciseGoal(alice, bench, range[0], range[1])))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Test
    void mitDerEigenenUebungVerschwindetAuchIhrBereich() {
        Exercise own = exercises.saveAndFlush(new Exercise("Sled Push", ExerciseCategory.LEGS, alice));
        goals.saveAndFlush(new ExerciseGoal(alice, own, 8, 12));

        jdbc.update("DELETE FROM exercise WHERE id = ?", own.getId());

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM exercise_goal", Integer.class)).isZero();
    }

    @Test
    void wochenzielIstStandardmaessigDrei() {
        assertThat(users.findById(alice.getId()).orElseThrow().getWeeklyGoal()).isEqualTo(3);
    }

    @Test
    void wochenzielAusserhalbVonEinsBisSiebenWirdAbgelehnt() {
        for (int value : new int[] {0, 8}) {
            assertThatThrownBy(() -> jdbc.update("UPDATE app_user SET weekly_goal = ?", value))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Test
    void jedeKategorieAusserSonstigeHatMindestensDreiStandarduebungen() {
        for (ExerciseCategory category : ExerciseCategory.values()) {
            if (category == ExerciseCategory.OTHER) {
                continue;
            }
            assertThat(jdbc.queryForObject(
                    "SELECT COUNT(*) FROM exercise WHERE owner_id IS NULL AND category = ?",
                    Integer.class, category.name()))
                    .as(category.name()).isGreaterThanOrEqualTo(3);
        }
    }

    @Test
    void nameKeyIstBeiAllenStandarduebungenDerNameInKleinbuchstaben() {
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM exercise WHERE owner_id IS NULL AND name_key <> LOWER(name)", Integer.class))
                .isZero();
    }
}
