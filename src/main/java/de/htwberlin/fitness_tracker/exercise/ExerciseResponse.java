package de.htwberlin.fitness_tracker.exercise;

/**
 * Eine Uebung, wie sie das Frontend bekommt.
 *
 * @param custom     true bei einer eigenen Uebung (loeschbar), false bei einer Standarduebung
 * @param repsMin    untere Grenze des Wiederholungsbereichs dieses Nutzers
 * @param repsMax    obere Grenze
 * @param goalCustom true, wenn der Nutzer den Bereich selbst gewaehlt hat
 */
public record ExerciseResponse(Long id, String name, ExerciseCategory category, boolean custom,
        int repsMin, int repsMax, boolean goalCustom) {

    static ExerciseResponse from(Exercise exercise, GoalResponse goal) {
        return new ExerciseResponse(exercise.getId(), exercise.getName(), exercise.getCategory(),
                !exercise.isStandard(), goal.repsMin(), goal.repsMax(), goal.custom());
    }
}
