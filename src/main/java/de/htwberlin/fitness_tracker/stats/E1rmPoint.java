package de.htwberlin.fitness_tracker.stats;

import java.time.LocalDate;

/** Bestes geschaetztes Maximum eines Tages und der Satz, aus dem es stammt. */
public record E1rmPoint(LocalDate date, double e1rmKg, double weightKg, int reps) {
}
