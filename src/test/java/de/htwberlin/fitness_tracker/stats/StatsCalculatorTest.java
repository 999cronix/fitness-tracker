package de.htwberlin.fitness_tracker.stats;

import static org.assertj.core.api.Assertions.assertThat;

import de.htwberlin.fitness_tracker.stats.StatsCalculator.Entry;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Rechenregeln aus Spezifikation A7 mit festen Daten. Der 16.12.2026 ist ein Mittwoch. */
class StatsCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 16);
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 14);

    private static Entry set(long workout, String date, double weight, int reps) {
        return new Entry(workout, LocalDate.parse(date), weight, reps, false);
    }

    private static Entry warmup(long workout, String date, double weight, int reps) {
        return new Entry(workout, LocalDate.parse(date), weight, reps, true);
    }

    @Test
    void volumenProWocheOhneAufwaermsaetzeMitLeerenWochen() {
        var sets = List.of(
                set(1, "2026-11-30", 60, 10),
                warmup(2, "2026-12-14", 40, 10),
                set(2, "2026-12-14", 62.5, 8),
                set(3, "2026-12-16", 100, 5));

        assertThat(StatsCalculator.volume(sets, 4, TODAY)).containsExactly(
                new WeekVolume(MONDAY.minusWeeks(3), 0),
                new WeekVolume(MONDAY.minusWeeks(2), 600),
                new WeekVolume(MONDAY.minusWeeks(1), 0),
                new WeekVolume(MONDAY, 1000));
    }

    @Test
    void sonntagGehoertZurWocheDavor() {
        var sets = List.of(set(1, "2026-12-13", 50, 2));

        assertThat(StatsCalculator.volume(sets, 2, TODAY)).containsExactly(
                new WeekVolume(MONDAY.minusWeeks(1), 100),
                new WeekVolume(MONDAY, 0));
    }

    @Test
    void trainingsProWocheZaehlenEinheitenNichtSaetze() {
        var sets = List.of(
                set(1, "2026-12-14", 60, 8),
                set(1, "2026-12-14", 60, 8),
                warmup(2, "2026-12-14", 20, 10),
                set(3, "2026-12-09", 60, 8));

        assertThat(StatsCalculator.frequency(sets, 2, TODAY)).containsExactly(
                new WeekWorkouts(MONDAY.minusWeeks(1), 1),
                new WeekWorkouts(MONDAY, 2));
    }

    @Test
    void allesBeginntBeimErstenTraining() {
        var sets = List.of(set(1, "2026-12-01", 60, 10));

        assertThat(StatsCalculator.volume(sets, 0, TODAY)).extracting(WeekVolume::weekStart)
                .containsExactly(MONDAY.minusWeeks(2), MONDAY.minusWeeks(1), MONDAY);
        assertThat(StatsCalculator.volume(List.of(), 0, TODAY)).isEmpty();
    }

    @Test
    void allesReichtHoechstensZehnJahreZurueck() {
        var sets = List.of(set(1, "1900-01-01", 60, 10));

        assertThat(StatsCalculator.volume(sets, 0, TODAY)).hasSize(520);
    }

    @Test
    void geschaetztesMaximumNachEpleyBesterWertJeTag() {
        var sets = List.of(
                set(1, "2026-12-14", 70, 6),
                set(1, "2026-12-14", 60, 8),
                set(1, "2026-12-14", 40, 20),
                warmup(1, "2026-12-14", 200, 1),
                set(2, "2026-12-09", 80, 3));

        assertThat(StatsCalculator.e1rm(sets, 4, TODAY)).containsExactly(
                new E1rmPoint(LocalDate.parse("2026-12-09"), 88, 80, 3),
                new E1rmPoint(MONDAY, 84, 70, 6));
    }

    @Test
    void zusammenfassungDerLaufendenWoche() {
        var sets = List.of(
                set(1, "2026-12-14", 60, 10),
                warmup(1, "2026-12-14", 20, 10),
                set(2, "2026-12-15", 100, 5),
                set(3, "2026-12-07", 50, 10),
                set(4, "2026-11-16", 30, 10),
                // fuenf Wochen her, zaehlt nicht zum Schnitt
                set(5, "2026-11-09", 900, 10));

        Summary summary = StatsCalculator.summary(sets, 4, null, TODAY);

        assertThat(summary).isEqualTo(new Summary(2, 4, 1100, 200, 2, 116.7));
    }
}
