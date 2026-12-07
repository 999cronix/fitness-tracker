package de.htwberlin.fitness_tracker.exercise;

/**
 * Eine Uebung, wie sie das Frontend bekommt.
 *
 * @param custom true bei einer eigenen Uebung (loeschbar), false bei einer Standarduebung
 */
public record ExerciseResponse(Long id, String name, ExerciseCategory category, boolean custom) {

    static ExerciseResponse from(Exercise exercise) {
        return new ExerciseResponse(
                exercise.getId(), exercise.getName(), exercise.getCategory(), !exercise.isStandard());
    }
}
