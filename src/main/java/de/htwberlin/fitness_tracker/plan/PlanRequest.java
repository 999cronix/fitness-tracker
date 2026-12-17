package de.htwberlin.fitness_tracker.plan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Ein Plan zum Anlegen oder Aendern. Die Reihenfolge der Positionen ergibt "position". */
public record PlanRequest(
        @NotBlank @Size(max = 100) String name,
        @NotEmpty @Size(max = 30) List<@NotNull @Valid Item> items) {

    public record Item(@NotNull Long exerciseId, @NotNull @Min(1) @Max(20) Integer sets) {
    }
}
