package de.htwberlin.fitness_tracker.recommendation;

import java.time.LocalDate;

/**
 * Das Ergebnis der Formel (Spezifikation D3). Ohne Daten sind weightKg, targetReps und basedOnDate null.
 */
public record Recommendation(
        Action action,
        Double weightKg,
        Integer targetReps,
        int repsMin,
        int repsMax,
        String reason,
        LocalDate basedOnDate) {

    public enum Action {
        INCREASE_WEIGHT,
        INCREASE_REPS,
        HOLD,
        DECREASE,
        NO_DATA,
        AFTER_BREAK
    }
}
