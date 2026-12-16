package de.htwberlin.fitness_tracker.workout;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Ein Satz in einer Anfrage. Die Reihenfolge ergibt sich aus der Position in der Liste.
 * Double und Integer statt double und int: So ist ein fehlender Wert null und wird von @NotNull abgelehnt.
 * warmup darf fehlen; dann ist es ein Arbeitssatz.
 */
public record WorkoutSetRequest(
        @NotNull Long exerciseId,
        @NotNull @DecimalMin("0.0") @DecimalMax("1000.0") Double weightKg,
        @NotNull @Min(1) @Max(1000) Integer reps,
        Boolean warmup) {
}
