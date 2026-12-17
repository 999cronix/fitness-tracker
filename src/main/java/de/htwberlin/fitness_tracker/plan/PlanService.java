package de.htwberlin.fitness_tracker.plan;

import de.htwberlin.fitness_tracker.exercise.Exercise;
import de.htwberlin.fitness_tracker.exercise.ExerciseService;
import de.htwberlin.fitness_tracker.recommendation.Recommendation;
import de.htwberlin.fitness_tracker.recommendation.RecommendationService;
import de.htwberlin.fitness_tracker.user.AppUser;
import de.htwberlin.fitness_tracker.workout.Workout;
import de.htwberlin.fitness_tracker.workout.WorkoutRepository;
import de.htwberlin.fitness_tracker.workout.WorkoutSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Regeln fuer Trainingsplaene. Fremde Plaene verhalten sich wie nicht vorhandene. */
@Service
public class PlanService {

    static final int MAX_PLANS_PER_USER = 50;
    static final int MAX_ITEMS = 30;
    static final int MAX_SETS = 20;

    private final TrainingPlanRepository repository;
    private final ExerciseService exerciseService;
    private final WorkoutRepository workouts;
    private final RecommendationService recommendations;

    public PlanService(TrainingPlanRepository repository, ExerciseService exerciseService,
            WorkoutRepository workouts, RecommendationService recommendations) {
        this.repository = repository;
        this.exerciseService = exerciseService;
        this.workouts = workouts;
        this.recommendations = recommendations;
    }

    @Transactional(readOnly = true)
    public List<PlanResponse> list(AppUser user) {
        return repository.findByUserOrderByNameAscIdAsc(user).stream().map(PlanResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PlanResponse get(AppUser user, Long id) {
        return PlanResponse.from(find(user, id));
    }

    /** @throws ResponseStatusException 400 bei unbekannter Uebung, 429 wenn das Limit erreicht ist */
    @Transactional
    public PlanResponse create(AppUser user, PlanRequest request) {
        checkLimit(user);
        TrainingPlan plan = new TrainingPlan(user, request.name().strip());
        plan.replaceItems(buildItems(user, request.items()));
        return PlanResponse.from(repository.save(plan));
    }

    @Transactional
    public PlanResponse update(AppUser user, Long id, PlanRequest request) {
        TrainingPlan plan = find(user, id);
        plan.rename(request.name().strip());
        plan.replaceItems(buildItems(user, request.items()));
        return PlanResponse.from(repository.saveAndFlush(plan));
    }

    @Transactional
    public void delete(AppUser user, Long id) {
        repository.delete(find(user, id));
    }

    /**
     * Uebernimmt Uebungen und Anzahl der Arbeitssaetze eines Trainings, ohne Gewichte.
     *
     * @throws ResponseStatusException 404 bei fremdem Training; 400, wenn es keine Arbeitssaetze oder
     *         mehr als 30 Uebungen hat
     */
    @Transactional
    public PlanResponse createFromWorkout(AppUser user, Long workoutId, String name) {
        checkLimit(user);
        Workout workout = workouts.findByIdAndUser(workoutId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Map<Exercise, Integer> counts = new LinkedHashMap<>();
        for (WorkoutSet set : workout.getSets()) {
            if (!set.isWarmup()) {
                counts.merge(set.getExercise(), 1, Integer::sum);
            }
        }
        if (counts.isEmpty() || counts.size() > MAX_ITEMS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        List<PlanItem> items = new ArrayList<>();
        counts.forEach((exercise, count) ->
                items.add(new PlanItem(exercise, items.size() + 1, Math.min(count, MAX_SETS))));
        TrainingPlan plan = new TrainingPlan(user, name.strip());
        plan.replaceItems(items);
        return PlanResponse.from(repository.save(plan));
    }

    /** Satzzeilen in Planreihenfolge, mit empfohlenem Gewicht, wenn es eines gibt. */
    @Transactional(readOnly = true)
    public PlanStart start(AppUser user, Long id) {
        List<PlanStart.Set> sets = new ArrayList<>();
        for (PlanItem item : find(user, id).getItems()) {
            Exercise exercise = item.getExercise();
            Recommendation next = recommendations.recommend(user, exercise.getId());
            for (int i = 0; i < item.getSetCount(); i++) {
                sets.add(new PlanStart.Set(exercise.getId(), exercise.getName(), next.weightKg(),
                        next.targetReps(), false, next.weightKg() != null));
            }
        }
        return new PlanStart("", sets);
    }

    private TrainingPlan find(AppUser user, Long id) {
        return repository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void checkLimit(AppUser user) {
        if (repository.countByUser(user) >= MAX_PLANS_PER_USER) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    private List<PlanItem> buildItems(AppUser user, List<PlanRequest.Item> requested) {
        Map<Long, Exercise> usable = exerciseService.findUsable(user,
                requested.stream().map(PlanRequest.Item::exerciseId).toList());
        List<PlanItem> items = new ArrayList<>();
        for (PlanRequest.Item item : requested) {
            Exercise exercise = usable.get(item.exerciseId());
            if (exercise == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unbekannte Übung.");
            }
            items.add(new PlanItem(exercise, items.size() + 1, item.sets()));
        }
        return items;
    }
}
