package de.htwberlin.fitness_tracker.workout;

import de.htwberlin.fitness_tracker.user.AppUser;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    List<Workout> findByUser(AppUser user, Pageable pageable);

    /** Findet eine Einheit nur, wenn sie dem Nutzer gehoert. */
    Optional<Workout> findByIdAndUser(Long id, AppUser user);

    long countByUser(AppUser user);
}
