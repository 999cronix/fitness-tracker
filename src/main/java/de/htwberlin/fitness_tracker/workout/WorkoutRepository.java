package de.htwberlin.fitness_tracker.workout;

import de.htwberlin.fitness_tracker.user.AppUser;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    List<Workout> findByUser(AppUser user, Pageable pageable);

    /** Findet eine Einheit nur, wenn sie dem Nutzer gehoert. */
    Optional<Workout> findByIdAndUser(Long id, AppUser user);

    long countByUser(AppUser user);

    /** Die Saetze eines Nutzers zu einer Uebung, die neuesten zuerst. */
    @Query("select new de.htwberlin.fitness_tracker.workout.ExerciseHistoryRow(w.date, s.weightKg, s.reps, s.warmup)"
            + " from Workout w join w.sets s where w.user = :user and s.exercise.id = :exerciseId"
            + " order by w.date desc, w.id desc, s.setNumber")
    List<ExerciseHistoryRow> findExerciseHistory(AppUser user, Long exerciseId, Pageable pageable);
}
