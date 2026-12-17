package de.htwberlin.fitness_tracker.stats;

import java.time.LocalDate;

/** Volumen einer Woche; weekStart ist der Montag. */
public record WeekVolume(LocalDate weekStart, double volumeKg) {
}
