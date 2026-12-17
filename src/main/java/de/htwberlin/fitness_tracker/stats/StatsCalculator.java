package de.htwberlin.fitness_tracker.stats;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Die Auswertungen als reine Rechnung (Spezifikation A7). Wochen laufen von Montag bis Sonntag,
 * Aufwaermsaetze zaehlen weder ins Volumen noch ins Maximum.
 */
public final class StatsCalculator {

    /** Bis zu dieser Wiederholungszahl ist die Schaetzung nach Epley brauchbar. */
    private static final int MAX_EPLEY_REPS = 12;

    /** Laengster Zeitraum fuer "alles": zehn Jahre. */
    private static final int MAX_WEEKS = 520;

    /** Ein Satz mit Trainingstag. */
    public record Entry(long workoutId, LocalDate date, double weightKg, int reps, boolean warmup) {
    }

    private StatsCalculator() {
    }

    static LocalDate weekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** @param weeks Anzahl der Wochen bis heute, 0 fuer alles seit dem ersten Training */
    public static List<WeekVolume> volume(List<Entry> sets, int weeks, LocalDate today) {
        return mondays(sets, weeks, today).stream()
                .map(monday -> new WeekVolume(monday, volumeOf(inWeek(sets, monday))))
                .toList();
    }

    public static List<WeekWorkouts> frequency(List<Entry> sets, int weeks, LocalDate today) {
        return mondays(sets, weeks, today).stream()
                .map(monday -> new WeekWorkouts(monday, workoutsIn(inWeek(sets, monday))))
                .toList();
    }

    /** Je Tag der beste Wert, aelteste zuerst. */
    public static List<E1rmPoint> e1rm(List<Entry> sets, int weeks, LocalDate today) {
        List<LocalDate> mondays = mondays(sets, weeks, today);
        TreeMap<LocalDate, E1rmPoint> best = new TreeMap<>();
        for (Entry set : sets) {
            if (mondays.isEmpty() || set.date().isBefore(mondays.get(0))
                    || set.warmup() || set.reps() > MAX_EPLEY_REPS) {
                continue;
            }
            E1rmPoint point = new E1rmPoint(set.date(), round(estimate(set), 10), set.weightKg(), set.reps());
            best.merge(set.date(), point, (a, b) -> b.e1rmKg() > a.e1rmKg() ? b : a);
        }
        return List.copyOf(best.values());
    }

    /**
     * @param sets         alle Saetze des Nutzers
     * @param weeklyGoal   Wochenziel des Nutzers
     * @param exerciseSets Saetze der gewaehlten Uebung fuer das Maximum, sonst null
     */
    public static Summary summary(List<Entry> sets, int weeklyGoal, List<Entry> exerciseSets, LocalDate today) {
        LocalDate monday = weekStart(today);
        List<Entry> thisWeek = inWeek(sets, monday);
        // Schnitt der vier vollen Wochen davor, leere Wochen zaehlen mit
        double before = 0;
        for (int i = 1; i <= 4; i++) {
            before += volumeOf(inWeek(sets, monday.minusWeeks(i)));
        }
        // Ohne gewaehlte Uebung zaehlt der beste Wert dieser Woche, sonst der beste Wert der Uebung ueberhaupt
        Double best = (exerciseSets == null ? thisWeek : exerciseSets).stream()
                .filter(set -> !set.warmup() && set.reps() <= MAX_EPLEY_REPS)
                .map(set -> round(estimate(set), 10))
                .max(Double::compare)
                .orElse(null);
        return new Summary(workoutsIn(thisWeek), weeklyGoal, volumeOf(thisWeek), round(before / 4, 100),
                (int) thisWeek.stream().filter(set -> !set.warmup()).count(), best);
    }

    /** Die Montage des Zeitraums, aufsteigend. */
    private static List<LocalDate> mondays(List<Entry> sets, int weeks, LocalDate today) {
        LocalDate current = weekStart(today);
        int count = weeks;
        if (weeks == 0) {
            LocalDate first = sets.stream().map(Entry::date).filter(Objects::nonNull)
                    .min(LocalDate::compareTo).orElse(null);
            if (first == null) {
                return List.of();
            }
            long span = ChronoUnit.WEEKS.between(weekStart(first), current) + 1;
            count = (int) Math.max(1, Math.min(span, MAX_WEEKS));
        }
        List<LocalDate> mondays = new ArrayList<>();
        for (int i = count - 1; i >= 0; i--) {
            mondays.add(current.minusWeeks(i));
        }
        return mondays;
    }

    private static List<Entry> inWeek(List<Entry> sets, LocalDate monday) {
        LocalDate next = monday.plusWeeks(1);
        return sets.stream().filter(s -> !s.date().isBefore(monday) && s.date().isBefore(next)).toList();
    }

    private static double volumeOf(List<Entry> sets) {
        return round(sets.stream().filter(s -> !s.warmup()).mapToDouble(s -> s.weightKg() * s.reps()).sum(), 100);
    }

    private static int workoutsIn(List<Entry> sets) {
        return sets.stream().map(Entry::workoutId).collect(Collectors.toSet()).size();
    }

    private static double estimate(Entry set) {
        return set.weightKg() * (1 + set.reps() / 30.0);
    }

    private static double round(double value, int factor) {
        return Math.round(value * factor) / (double) factor;
    }
}
