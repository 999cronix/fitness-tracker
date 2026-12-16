package de.htwberlin.fitness_tracker.exercise;

import de.htwberlin.fitness_tracker.user.AppUser;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Liest, speichert und loescht den eigenen Wiederholungsbereich. Fremde Uebungen ergeben 404. */
@Service
public class ExerciseGoalService {

    private final ExerciseService exerciseService;
    private final ExerciseGoalRepository goals;

    public ExerciseGoalService(ExerciseService exerciseService, ExerciseGoalRepository goals) {
        this.exerciseService = exerciseService;
        this.goals = goals;
    }

    @Transactional(readOnly = true)
    public GoalResponse get(AppUser user, Long exerciseId) {
        return goals.findByUserAndExercise(user, find(user, exerciseId))
                .map(GoalResponse::from)
                .orElse(GoalResponse.DEFAULT);
    }

    @Transactional
    public GoalResponse save(AppUser user, Long exerciseId, GoalRequest request) {
        Exercise exercise = find(user, exerciseId);
        ExerciseGoal goal = goals.findByUserAndExercise(user, exercise)
                .orElseGet(() -> new ExerciseGoal(user, exercise, request.repsMin(), request.repsMax()));
        goal.changeRange(request.repsMin(), request.repsMax());
        return GoalResponse.from(goals.save(goal));
    }

    @Transactional
    public void reset(AppUser user, Long exerciseId) {
        goals.findByUserAndExercise(user, find(user, exerciseId)).ifPresent(goals::delete);
    }

    private Exercise find(AppUser user, Long id) {
        Exercise exercise = exerciseService.findUsable(user, List.of(id)).get(id);
        if (exercise == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return exercise;
    }
}
