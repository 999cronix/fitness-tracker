package de.htwberlin.fitness_tracker.plan;

import java.util.List;

/**
 * Entwurf fuer ein Training aus einem Plan. Er wird nicht gespeichert. Ohne Empfehlung sind
 * weightKg und reps null und recommended ist false.
 */
public record PlanStart(String note, List<Set> sets) {

    public record Set(Long exerciseId, String exerciseName, Double weightKg, Integer reps,
            boolean warmup, boolean recommended) {
    }
}
