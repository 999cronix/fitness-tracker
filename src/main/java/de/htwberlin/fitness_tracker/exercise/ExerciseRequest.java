package de.htwberlin.fitness_tracker.exercise;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Daten fuer eine neue eigene Uebung. */
public record ExerciseRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull ExerciseCategory category) {
}
