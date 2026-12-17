package de.htwberlin.fitness_tracker.stats;

import java.time.LocalDate;

/** Anzahl der Trainings einer Woche; weekStart ist der Montag. */
public record WeekWorkouts(LocalDate weekStart, int workouts) {
}
