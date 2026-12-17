package de.htwberlin.fitness_tracker.exercise;

import de.htwberlin.fitness_tracker.user.AppUser;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    /** Standarduebungen und die eigenen Uebungen des Nutzers, alphabetisch. */
    @Query("select e from Exercise e where e.owner is null or e.owner = :user order by lower(e.name)")
    List<Exercise> findVisibleFor(AppUser user);

    /** Gibt es schon eine Uebung mit diesem Namen, die der Nutzer sieht? (Gross-/Kleinschreibung egal) */
    @Query("select count(e) > 0 from Exercise e"
            + " where (e.owner is null or e.owner = :user) and lower(e.name) = lower(:name)")
    boolean existsVisibleByName(AppUser user, String name);

    long countByOwner(AppUser owner);

    /** Kommt die Uebung noch in einem Satz vor? Dann darf sie nicht geloescht werden. */
    @Query("select count(s) > 0 from WorkoutSet s where s.exercise.id = :exerciseId")
    boolean isUsedInWorkouts(Long exerciseId);

    @Query("select count(i) > 0 from PlanItem i where i.exercise.id = :exerciseId")
    boolean isUsedInPlans(Long exerciseId);
}
