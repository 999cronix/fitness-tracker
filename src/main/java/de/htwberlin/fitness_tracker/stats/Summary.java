package de.htwberlin.fitness_tracker.stats;

/** Kennzahlen der laufenden Woche. bestE1rmKg ist nur mit gewaehlter Uebung gefuellt. */
public record Summary(int workoutsThisWeek, int weeklyGoal, double volumeThisWeekKg,
        double volumeAvg4WeeksKg, int setsThisWeek, Double bestE1rmKg) {
}
