package de.htwberlin.fitness_tracker.workout;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 * Daten zum Anlegen oder Bearbeiten einer Trainingseinheit.
 * PastOrPresent erlaubt einen Tag Toleranz wegen Zeitzonen (siehe META-INF/validation.xml).
 */
public record WorkoutRequest(
        @NotNull @PastOrPresent LocalDate date,
        @Size(max = 500) String note,
        @NotEmpty @Size(max = WorkoutRequest.MAX_SETS) List<@NotNull @Valid WorkoutSetRequest> sets) {

    /** So viele Saetze darf eine Einheit hoechstens haben. */
    public static final int MAX_SETS = 50;
}
