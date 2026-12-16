package de.htwberlin.fitness_tracker.exercise;

import de.htwberlin.fitness_tracker.user.AppUser;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseGoalRepository extends JpaRepository<ExerciseGoal, Long> {

    List<ExerciseGoal> findByUser(AppUser user);

    Optional<ExerciseGoal> findByUserAndExercise(AppUser user, Exercise exercise);
}
