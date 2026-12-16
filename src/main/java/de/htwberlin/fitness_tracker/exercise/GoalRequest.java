package de.htwberlin.fitness_tracker.exercise;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Neuer Wiederholungsbereich: 1 bis 30, unten kleiner als oben. */
public record GoalRequest(
        @NotNull @Min(1) @Max(30) Integer repsMin,
        @NotNull @Min(1) @Max(30) Integer repsMax) {

    @AssertTrue(message = "Die untere Grenze muss kleiner als die obere sein.")
    public boolean isRangeValid() {
        return repsMin == null || repsMax == null || repsMin < repsMax;
    }
}
