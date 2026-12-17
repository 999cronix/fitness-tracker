package de.htwberlin.fitness_tracker.plan;

import de.htwberlin.fitness_tracker.user.AppUser;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingPlanRepository extends JpaRepository<TrainingPlan, Long> {

    List<TrainingPlan> findByUserOrderByNameAscIdAsc(AppUser user);

    /** Findet einen Plan nur, wenn er dem Nutzer gehoert. */
    Optional<TrainingPlan> findByIdAndUser(Long id, AppUser user);

    long countByUser(AppUser user);
}
