package de.htwberlin.fitness_tracker.recommendation;

import de.htwberlin.fitness_tracker.exercise.Exercise;
import de.htwberlin.fitness_tracker.exercise.ExerciseGoalRepository;
import de.htwberlin.fitness_tracker.exercise.ExerciseService;
import de.htwberlin.fitness_tracker.recommendation.RecommendationCalculator.PastSet;
import de.htwberlin.fitness_tracker.recommendation.RecommendationCalculator.Session;
import de.htwberlin.fitness_tracker.user.AppUser;
import de.htwberlin.fitness_tracker.workout.ExerciseHistoryRow;
import de.htwberlin.fitness_tracker.workout.WorkoutRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Holt Verlauf und Wiederholungsbereich des Nutzers und laesst die Empfehlung berechnen. */
@Service
public class RecommendationService {

    static final int DEFAULT_REPS_MIN = 8;
    static final int DEFAULT_REPS_MAX = 12;

    /** So viele fruehere Saetze reichen fuer die Entscheidung sicher aus. */
    private static final int MAX_HISTORY_SETS = 500;

    private final ExerciseService exerciseService;
    private final ExerciseGoalRepository goals;
    private final WorkoutRepository workouts;
    private final RecommendationCalculator calculator;
    private final Clock clock;

    public RecommendationService(ExerciseService exerciseService, ExerciseGoalRepository goals,
            WorkoutRepository workouts, RecommendationCalculator calculator, Clock clock) {
        this.exerciseService = exerciseService;
        this.goals = goals;
        this.workouts = workouts;
        this.calculator = calculator;
        this.clock = clock;
    }

    /** @throws ResponseStatusException 404, wenn es die Uebung nicht gibt oder sie einem anderen gehoert */
    @Transactional(readOnly = true)
    public Recommendation recommend(AppUser user, Long exerciseId) {
        Exercise exercise = exerciseService.findUsable(user, List.of(exerciseId)).get(exerciseId);
        if (exercise == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        var goal = goals.findByUserAndExercise(user, exercise);

        Map<LocalDate, List<PastSet>> byDate = workouts
                .findExerciseHistory(user, exerciseId, PageRequest.of(0, MAX_HISTORY_SETS)).stream()
                .collect(Collectors.groupingBy(ExerciseHistoryRow::date, Collectors.mapping(
                        row -> new PastSet(row.weightKg(), row.reps(), row.warmup()), Collectors.toList())));
        List<Session> sessions = byDate.entrySet().stream()
                .map(entry -> new Session(entry.getKey(), entry.getValue()))
                .toList();

        return calculator.recommend(sessions, exercise.getCategory(),
                goal.map(g -> g.getRepsMin()).orElse(DEFAULT_REPS_MIN),
                goal.map(g -> g.getRepsMax()).orElse(DEFAULT_REPS_MAX),
                LocalDate.now(clock));
    }
}
