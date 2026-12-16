package de.htwberlin.fitness_tracker.recommendation;

import de.htwberlin.fitness_tracker.exercise.ExerciseCategory;
import de.htwberlin.fitness_tracker.recommendation.Recommendation.Action;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

/**
 * Berechnet das naechste Gewicht (doppelte Progression). Reine Rechnung ohne Datenbank.
 *
 * Als verfehlt gilt eine Einheit, wenn ein Arbeitssatz unter der unteren Grenze liegt. "Zweimal in Folge"
 * zaehlt nur beim selben Gewicht.
 */
public class RecommendationCalculator {

    private static final double MAX_WEIGHT_KG = 1000;

    /** Ein Satz aus der Vergangenheit. */
    public record PastSet(double weightKg, int reps, boolean warmup) {
    }

    /** Die Saetze einer Uebung aus einem Training. */
    public record Session(LocalDate date, List<PastSet> sets) {
    }

    /** Was von einem Tag fuer die Entscheidung zaehlt: das Arbeitsgewicht und die Wiederholungen damit. */
    private record Day(LocalDate date, double weight, List<Integer> reps) {

        boolean reached(int max) {
            return reps.stream().allMatch(r -> r >= max);
        }

        boolean missed(int min) {
            return reps.stream().anyMatch(r -> r < min);
        }
    }

    private final RecommendationSettings settings;

    public RecommendationCalculator(RecommendationSettings settings) {
        this.settings = settings;
    }

    /**
     * @param sessions fruehere Einheiten dieser Uebung in beliebiger Reihenfolge
     * @param category bestimmt die Groesse der Steigerung
     * @param repsMin  untere Grenze des Wiederholungsbereichs
     * @param repsMax  obere Grenze
     * @param today    Stichtag fuer die Pause
     */
    public Recommendation recommend(List<Session> sessions, ExerciseCategory category,
            int repsMin, int repsMax, LocalDate today) {
        List<Day> days = relevantDays(sessions);
        if (days.isEmpty()) {
            return new Recommendation(Action.NO_DATA, null, null, repsMin, repsMax,
                    "Noch keine Arbeitssätze gespeichert. Nach dem ersten Training gibt es eine Empfehlung.", null);
        }
        Day last = days.get(0);
        Day previous = days.size() > 1 && sameWeight(days.get(1).weight(), last.weight()) ? days.get(1) : null;
        long pause = ChronoUnit.DAYS.between(last.date(), today);
        Result result = afterBreak(last, pause, repsMin);
        if (result == null) {
            result = decide(last, previous, category, pause, repsMin, repsMax);
        }
        return new Recommendation(result.action(), result.weight(), result.reps(),
                repsMin, repsMax, result.reason(), last.date());
    }

    private record Result(Action action, double weight, int reps, String reason) {
    }

    private Result afterBreak(Day last, long pause, int repsMin) {
        RecommendationSettings.BreakStep step = null;
        for (RecommendationSettings.BreakStep candidate : settings.breakSteps()) {
            if (pause >= candidate.fromDays()) {
                step = candidate;
            }
        }
        if (step == null) {
            return null;
        }
        double weight = round(last.weight() * (1 - step.decrease()));
        String reason = pause + " Tage Pause. Daher minus " + percent(step.decrease()) + ".";
        if (step == settings.breakSteps().get(settings.breakSteps().size() - 1)) {
            reason += " Beginne mit einem leichten Satz.";
        }
        return new Result(Action.AFTER_BREAK, weight, repsMin, reason);
    }

    private Result decide(Day last, Day previous, ExerciseCategory category, long pause, int repsMin, int repsMax) {
        double weight = last.weight();
        int lowest = Collections.min(last.reps());

        if (last.reached(repsMax)) {
            if (weight == 0) {
                return new Result(Action.HOLD, 0, repsMax,
                        "Alle Sätze an der Obergrenze. Nimm Zusatzgewicht oder erhöhe deinen Bereich.");
            }
            if (previous == null || !previous.reached(repsMax)) {
                return new Result(Action.HOLD, weight, repsMax,
                        "Alle Sätze bei " + repsMax + " Wiederholungen. Bestätige das noch einmal.");
            }
            if (ChronoUnit.DAYS.between(previous.date(), last.date()) > settings.maxDaysBetweenSessions()) {
                return new Result(Action.HOLD, weight, repsMax,
                        "Zwischen den letzten zwei Einheiten lag zu viel Zeit. Bestätige das Gewicht.");
            }
            if (pause >= settings.skipIncreaseFromDays()) {
                return new Result(Action.HOLD, weight, repsMax,
                        pause + " Tage Pause. Die Steigerung setzt einmal aus.");
            }
            double share = increaseFor(category);
            double next = Math.max(round(weight * (1 + share)), weight + settings.roundingKg());
            return new Result(Action.INCREASE_WEIGHT, Math.min(next, MAX_WEIGHT_KG), repsMin,
                    "In den letzten zwei Einheiten alle Sätze bei " + repsMax + " Wiederholungen. Daher plus "
                            + percent(share) + ".");
        }

        if (last.missed(repsMin)) {
            if (weight > 0 && previous != null && previous.missed(repsMin)) {
                double next = Math.min(round(weight * (1 - settings.decrease())), weight - settings.roundingKg());
                return new Result(Action.DECREASE, Math.max(next, 0), repsMin,
                        "Zweimal in Folge unter " + repsMin + " Wiederholungen. Daher minus "
                                + percent(settings.decrease()) + ".");
            }
            return new Result(Action.HOLD, weight, repsMin,
                    "Ein Satz lag unter " + repsMin + " Wiederholungen. Versuche das Gewicht noch einmal.");
        }

        int target = Math.min(lowest + 1, repsMax);
        return new Result(Action.INCREASE_REPS, weight, target,
                "Gleiches Gewicht, versuche " + target + " Wiederholungen pro Satz.");
    }

    /** Ein Eintrag je Tag mit Arbeitssaetzen, der neueste zuerst. */
    private List<Day> relevantDays(List<Session> sessions) {
        TreeMap<LocalDate, List<PastSet>> byDate = new TreeMap<>(Comparator.reverseOrder());
        for (Session session : sessions) {
            byDate.computeIfAbsent(session.date(), date -> new ArrayList<>()).addAll(session.sets());
        }
        List<Day> days = new ArrayList<>();
        byDate.forEach((date, sets) -> {
            List<PastSet> unmarked = sets.stream().filter(set -> !set.warmup()).toList();
            if (unmarked.isEmpty()) {
                return;
            }
            double heaviest = unmarked.stream().mapToDouble(PastSet::weightKg).max().orElseThrow();
            List<PastSet> working = unmarked.stream()
                    .filter(set -> set.weightKg() >= heaviest * settings.warmupShare() - 1e-9)
                    .toList();
            double weight = working.stream()
                    .filter(set -> set.reps() <= settings.maxEpleyReps())
                    .max(Comparator.comparingDouble(RecommendationCalculator::estimatedMax))
                    .map(PastSet::weightKg)
                    .orElse(heaviest);
            days.add(new Day(date, weight, working.stream()
                    .filter(set -> sameWeight(set.weightKg(), weight))
                    .map(PastSet::reps)
                    .toList()));
        });
        return days;
    }

    /** Geschaetztes Maximum fuer eine Wiederholung nach Epley. */
    private static double estimatedMax(PastSet set) {
        return set.weightKg() * (1 + set.reps() / 30.0);
    }

    private static boolean sameWeight(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    private double increaseFor(ExerciseCategory category) {
        return switch (category) {
            case LEGS, BACK, FULL_BODY -> settings.lowerBodyIncrease();
            case CHEST, SHOULDERS, ARMS, CORE, OTHER -> settings.upperBodyIncrease();
        };
    }

    private double round(double weight) {
        return Math.round(weight / settings.roundingKg()) * settings.roundingKg();
    }

    private static String percent(double share) {
        DecimalFormat format = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.GERMANY));
        return format.format(share * 100) + " %";
    }
}
