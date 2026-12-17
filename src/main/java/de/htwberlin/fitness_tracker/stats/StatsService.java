package de.htwberlin.fitness_tracker.stats;

import de.htwberlin.fitness_tracker.exercise.ExerciseService;
import de.htwberlin.fitness_tracker.stats.StatsCalculator.Entry;
import de.htwberlin.fitness_tracker.user.AppUser;
import de.htwberlin.fitness_tracker.workout.WorkoutRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Holt die Saetze des Nutzers und laesst sie auswerten. */
@Service
@Transactional(readOnly = true)
public class StatsService {

    /** Die Trainingstage sind Daten ohne Uhrzeit; "heute" meint den Tag in Deutschland. */
    private static final ZoneId ZONE = ZoneId.of("Europe/Berlin");

    private static final Set<Integer> RANGES = Set.of(0, 4, 12, 26);

    private final WorkoutRepository workouts;
    private final ExerciseService exercises;
    private final Clock clock;

    public StatsService(WorkoutRepository workouts, ExerciseService exercises, Clock clock) {
        this.workouts = workouts;
        this.exercises = exercises;
        this.clock = clock;
    }

    public List<WeekVolume> volume(AppUser user, Long exerciseId, int weeks) {
        check(weeks);
        return StatsCalculator.volume(sets(user, exerciseId), weeks, today());
    }

    public List<WeekWorkouts> frequency(AppUser user, Long exerciseId, int weeks) {
        check(weeks);
        return StatsCalculator.frequency(sets(user, exerciseId), weeks, today());
    }

    public List<E1rmPoint> e1rm(AppUser user, Long exerciseId, int weeks) {
        check(weeks);
        return StatsCalculator.e1rm(sets(user, exerciseId), weeks, today());
    }

    public Summary summary(AppUser user, Long exerciseId) {
        List<Entry> all = sets(user, null);
        List<Entry> chosen = exerciseId == null ? null : sets(user, exerciseId);
        return StatsCalculator.summary(all, user.getWeeklyGoal(), chosen, today());
    }

    private LocalDate today() {
        return LocalDate.ofInstant(clock.instant(), ZONE);
    }

    private static void check(int weeks) {
        if (!RANGES.contains(weeks)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    /** @throws ResponseStatusException 404 bei einer unbekannten oder fremden Uebung */
    private List<Entry> sets(AppUser user, Long exerciseId) {
        if (exerciseId == null) {
            return workouts.findStatsEntries(user);
        }
        if (!exercises.findUsable(user, List.of(exerciseId)).containsKey(exerciseId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return workouts.findStatsEntries(user, exerciseId);
    }
}
