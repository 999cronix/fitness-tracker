package de.htwberlin.fitness_tracker.recommendation;

import java.util.List;

/**
 * Alle Werte der Formel an einer Stelle (Projektplan, Abschnitt 13). Die Richtung ist durch Studien belegt,
 * die genauen Schwellen und Prozente sind Praxis-Heuristiken.
 *
 * @param upperBodyIncrease      Steigerung fuer Oberkoerper und Isolation, z. B. 0.025
 * @param lowerBodyIncrease      Steigerung fuer Beine, Ruecken und Ganzkoerper
 * @param roundingKg             Gewichte werden auf dieses Vielfache gerundet
 * @param decrease               Abschlag nach zwei verfehlten Einheiten
 * @param warmupShare            unmarkierte Saetze unter diesem Anteil des schwersten Satzes zaehlen nicht
 * @param maxEpleyReps           bis zu dieser Wiederholungszahl wird das 1RM geschaetzt
 * @param maxDaysBetweenSessions so weit duerfen zwei Einheiten fuer eine Steigerung auseinanderliegen
 * @param skipIncreaseFromDays   ab dieser Pause wird die Steigerung einmal ausgesetzt
 * @param breakSteps             Abschlaege nach langen Pausen, aufsteigend nach Tagen
 */
public record RecommendationSettings(
        double upperBodyIncrease,
        double lowerBodyIncrease,
        double roundingKg,
        double decrease,
        double warmupShare,
        int maxEpleyReps,
        int maxDaysBetweenSessions,
        int skipIncreaseFromDays,
        List<BreakStep> breakSteps) {

    /** Ab so vielen Tagen Pause wird das Gewicht um diesen Anteil gesenkt. */
    public record BreakStep(int fromDays, double decrease) {
    }

    public static final RecommendationSettings DEFAULT = new RecommendationSettings(
            0.025, 0.05, 1.25, 0.05, 0.65, 12, 14, 10,
            List.of(new BreakStep(15, 0.05), new BreakStep(29, 0.10),
                    new BreakStep(57, 0.15), new BreakStep(85, 0.20)));
}
