package de.htwberlin.fitness_tracker.workout;

import java.time.LocalDate;

/** Ein frueherer Satz einer Uebung mit dem Datum des Trainings, fuer Auswertungen. */
public record ExerciseHistoryRow(LocalDate date, double weightKg, int reps, boolean warmup) {
}
