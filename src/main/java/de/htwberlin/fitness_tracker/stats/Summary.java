package de.htwberlin.fitness_tracker.stats;

/** Kennzahlen der laufenden Woche. bestE1rmKg: ohne Uebung der beste Wert der Woche, mit Uebung ihr bester Wert. */
public record Summary(int workoutsThisWeek, int weeklyGoal, double volumeThisWeekKg,
        double volumeAvg4WeeksKg, int setsThisWeek, Double bestE1rmKg) {
}
