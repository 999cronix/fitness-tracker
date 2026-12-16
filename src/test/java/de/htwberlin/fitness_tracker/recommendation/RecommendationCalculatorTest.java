package de.htwberlin.fitness_tracker.recommendation;

import static de.htwberlin.fitness_tracker.recommendation.Recommendation.Action.AFTER_BREAK;
import static de.htwberlin.fitness_tracker.recommendation.Recommendation.Action.DECREASE;
import static de.htwberlin.fitness_tracker.recommendation.Recommendation.Action.HOLD;
import static de.htwberlin.fitness_tracker.recommendation.Recommendation.Action.INCREASE_REPS;
import static de.htwberlin.fitness_tracker.recommendation.Recommendation.Action.INCREASE_WEIGHT;
import static de.htwberlin.fitness_tracker.recommendation.Recommendation.Action.NO_DATA;
import static org.assertj.core.api.Assertions.assertThat;

import de.htwberlin.fitness_tracker.exercise.ExerciseCategory;
import de.htwberlin.fitness_tracker.recommendation.RecommendationCalculator.PastSet;
import de.htwberlin.fitness_tracker.recommendation.RecommendationCalculator.Session;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** Die Rechenregeln aus dem Projektplan, Abschnitt 13. Ohne Datenbank und ohne Spring. */
class RecommendationCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 16);

    private final RecommendationCalculator calculator = new RecommendationCalculator(RecommendationSettings.DEFAULT);

    private static PastSet set(double weight, int reps) {
        return new PastSet(weight, reps, false);
    }

    private static PastSet warmup(double weight, int reps) {
        return new PastSet(weight, reps, true);
    }

    /** Eine Einheit vor so vielen Tagen. */
    private static Session daysAgo(int days, PastSet... sets) {
        return new Session(TODAY.minusDays(days), List.of(sets));
    }

    private Recommendation recommend(ExerciseCategory category, Session... sessions) {
        return calculator.recommend(new ArrayList<>(List.of(sessions)), category, 8, 12, TODAY);
    }

    private Recommendation chest(Session... sessions) {
        return recommend(ExerciseCategory.CHEST, sessions);
    }

    // ---------- Daten ----------

    @Test
    void ohneVerlaufGibtEsKeineZahl() {
        Recommendation result = chest();
        assertThat(result.action()).isEqualTo(NO_DATA);
        assertThat(result.weightKg()).isNull();
        assertThat(result.targetReps()).isNull();
        assertThat(result.basedOnDate()).isNull();
        assertThat(result.reason()).isNotBlank();
    }

    @Test
    void nurAufwaermsaetzeZaehlenWieKeinVerlauf() {
        assertThat(chest(daysAgo(2, warmup(40, 10))).action()).isEqualTo(NO_DATA);
    }

    // ---------- Wiederholungen und Gewicht ----------

    @Test
    void zwischenDenGrenzenEineWiederholungMehr() {
        Recommendation result = chest(daysAgo(3, set(60, 10), set(60, 9)));
        assertThat(result.action()).isEqualTo(INCREASE_REPS);
        assertThat(result.weightKg()).isEqualTo(60);
        assertThat(result.targetReps()).isEqualTo(10);
        assertThat(result.basedOnDate()).isEqualTo(TODAY.minusDays(3));
    }

    @Test
    void genauAnDerUnterenGrenzeIstNichtVerfehlt() {
        assertThat(chest(daysAgo(3, set(60, 8))).action()).isEqualTo(INCREASE_REPS);
    }

    @Test
    void obereGrenzeNurEinmalErreichtGewichtBestaetigen() {
        Recommendation result = chest(daysAgo(3, set(60, 12), set(60, 12)));
        assertThat(result.action()).isEqualTo(HOLD);
        assertThat(result.targetReps()).isEqualTo(12);
    }

    @Test
    void zweimalInFolgeAnDerObergrenzeErhoehtDasGewicht() {
        Recommendation result = chest(daysAgo(10, set(60, 12)), daysAgo(3, set(60, 12), set(60, 13)));
        assertThat(result.action()).isEqualTo(INCREASE_WEIGHT);
        assertThat(result.weightKg()).isEqualTo(61.25);
        assertThat(result.targetReps()).isEqualTo(8);
        assertThat(result.reason()).contains("2,5 %");
    }

    @Test
    void einSatzUnterDerObergrenzeVerhindertDieSteigerung() {
        Recommendation result = chest(daysAgo(10, set(60, 12)), daysAgo(3, set(60, 12), set(60, 11)));
        assertThat(result.action()).isEqualTo(INCREASE_REPS);
        assertThat(result.targetReps()).isEqualTo(12);
    }

    @Test
    void erfolgBeiAnderemGewichtZaehltNichtAlsZweiterErfolg() {
        assertThat(chest(daysAgo(10, set(57.5, 12)), daysAgo(3, set(60, 12))).action()).isEqualTo(HOLD);
    }

    @ParameterizedTest
    @CsvSource({"14, INCREASE_WEIGHT", "15, HOLD"})
    void zwischenDenBeidenEinheitenDuerfenHoechstens14TageLiegen(int apart, Recommendation.Action expected) {
        assertThat(chest(daysAgo(apart + 1, set(60, 12)), daysAgo(1, set(60, 12))).action()).isEqualTo(expected);
    }

    @ParameterizedTest
    @EnumSource(names = {"CHEST", "SHOULDERS", "ARMS", "CORE", "OTHER"})
    void oberkoerperSteigertUmZweieinhalbProzent(ExerciseCategory category) {
        Recommendation result = recommend(category, daysAgo(8, set(100, 12)), daysAgo(1, set(100, 12)));
        assertThat(result.weightKg()).isEqualTo(102.5);
    }

    @ParameterizedTest
    @EnumSource(names = {"LEGS", "BACK", "FULL_BODY"})
    void beineRueckenUndGanzkoerperSteigernUmFuenfProzent(ExerciseCategory category) {
        Recommendation result = recommend(category, daysAgo(8, set(100, 12)), daysAgo(1, set(100, 12)));
        assertThat(result.weightKg()).isEqualTo(105);
    }

    @Test
    void kleineGewichteSteigenMindestensUmEinenRundungsschritt() {
        assertThat(chest(daysAgo(8, set(10, 12)), daysAgo(1, set(10, 12))).weightKg()).isEqualTo(11.25);
    }

    // ---------- Verfehlt ----------

    @Test
    void ersteVerfehlteEinheitGewichtWiederholen() {
        Recommendation result = chest(daysAgo(8, set(60, 10)), daysAgo(1, set(60, 9), set(60, 7)));
        assertThat(result.action()).isEqualTo(HOLD);
        assertThat(result.weightKg()).isEqualTo(60);
        assertThat(result.targetReps()).isEqualTo(8);
    }

    @Test
    void zweimalInFolgeVerfehltSenktUmFuenfProzent() {
        Recommendation result = chest(daysAgo(8, set(100, 6)), daysAgo(1, set(100, 7)));
        assertThat(result.action()).isEqualTo(DECREASE);
        assertThat(result.weightKg()).isEqualTo(95);
    }

    @Test
    void senkenGehtMindestensEinenRundungsschrittNachUnten() {
        assertThat(chest(daysAgo(8, set(10, 5)), daysAgo(1, set(10, 5))).weightKg()).isEqualTo(8.75);
    }

    // ---------- Welche Saetze zaehlen ----------

    @Test
    void markierteAufwaermsaetzeZaehlenNicht() {
        Recommendation result = chest(daysAgo(3, warmup(60, 3), set(60, 10)));
        assertThat(result.targetReps()).isEqualTo(11);
    }

    @Test
    void unmarkierteLeichteSaetzeUnter65ProzentZaehlenNicht() {
        // Der 60er-Satz hat mehr als 12 Wiederholungen und zaehlt nicht fuers geschaetzte Maximum.
        // 39 kg sind genau 65 % davon und bleiben dabei, 38 kg fallen heraus.
        assertThat(chest(daysAgo(3, set(39, 12), set(60, 13))).weightKg()).isEqualTo(39);
        assertThat(chest(daysAgo(3, set(38, 12), set(60, 13))).weightKg()).isEqualTo(60);
    }

    @Test
    void dropSaetzeAmEndeZaehlenNicht() {
        Recommendation result = chest(daysAgo(3, set(80, 10), set(80, 9), set(55, 8)));
        assertThat(result.weightKg()).isEqualTo(80);
        assertThat(result.targetReps()).isEqualTo(10);
    }

    @Test
    void beiPyramideZaehltDerSatzMitDemHoechstenGeschaetzten1Rm() {
        // 60x12 ergibt 84, 70x10 ergibt 93,3, 80x3 ergibt 88
        assertThat(chest(daysAgo(3, set(60, 12), set(70, 10), set(80, 3))).weightKg()).isEqualTo(70);
    }

    @Test
    void ohneSatzBis12WiederholungenZaehltDasSchwersteGewicht() {
        Recommendation result = calculator.recommend(
                List.of(daysAgo(3, set(30, 20), set(25, 25))), ExerciseCategory.ARMS, 15, 30, TODAY);
        assertThat(result.weightKg()).isEqualTo(30);
        assertThat(result.targetReps()).isEqualTo(21);
    }

    @Test
    void zweiTrainingsAmSelbenTagSindEineEinheit() {
        Recommendation result = chest(daysAgo(3, set(60, 12)), daysAgo(3, set(60, 12)));
        assertThat(result.action()).isEqualTo(HOLD);
    }

    @Test
    void reihenfolgeDerEingabeIstEgal() {
        Recommendation result = chest(daysAgo(1, set(60, 9)), daysAgo(30, set(40, 9)));
        assertThat(result.weightKg()).isEqualTo(60);
    }

    // ---------- Koerpergewicht ----------

    @Test
    void ohneZusatzgewichtBleibtDasGewichtBeiNull() {
        Recommendation up = chest(daysAgo(8, set(0, 12)), daysAgo(1, set(0, 12)));
        Recommendation down = chest(daysAgo(8, set(0, 3)), daysAgo(1, set(0, 3)));
        assertThat(up.action()).isEqualTo(HOLD);
        assertThat(up.weightKg()).isZero();
        assertThat(down.action()).isEqualTo(HOLD);
        assertThat(down.weightKg()).isZero();
    }

    // ---------- Pausen ----------

    @ParameterizedTest
    @CsvSource({"9, INCREASE_WEIGHT", "10, HOLD", "14, HOLD"})
    void abZehnTagenPauseWirdDieSteigerungEinmalAusgesetzt(int pause, Recommendation.Action expected) {
        Recommendation result = chest(daysAgo(pause + 7, set(60, 12)), daysAgo(pause, set(60, 12)));
        assertThat(result.action()).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"15, 95", "28, 95", "29, 90", "56, 90", "57, 85", "84, 85", "85, 80", "400, 80"})
    void langePausenSenkenDasGewichtStufenweise(int pause, double expected) {
        Recommendation result = chest(daysAgo(pause, set(100, 10)));
        assertThat(result.action()).isEqualTo(AFTER_BREAK);
        assertThat(result.weightKg()).isEqualTo(expected);
        assertThat(result.targetReps()).isEqualTo(8);
    }

    @Test
    void nachSehrLangerPauseKommtEinHinweisAufEinenLeichtenEinstieg() {
        assertThat(chest(daysAgo(100, set(100, 10))).reason()).contains("leichten");
    }

    // ---------- Einstellungen ----------

    @Test
    void eigenerWiederholungsbereichAendertDasErgebnis() {
        List<Session> sessions = List.of(daysAgo(8, set(100, 6)), daysAgo(1, set(100, 6)));
        Recommendation strength = calculator.recommend(sessions, ExerciseCategory.CHEST, 1, 6, TODAY);
        assertThat(strength.action()).isEqualTo(INCREASE_WEIGHT);
        assertThat(strength.repsMin()).isEqualTo(1);
        assertThat(strength.repsMax()).isEqualTo(6);
    }

    @Test
    void geaenderteKonfigurationWirkt() {
        RecommendationSettings d = RecommendationSettings.DEFAULT;
        RecommendationSettings bigSteps = new RecommendationSettings(0.10, d.lowerBodyIncrease(), 2.5,
                d.decrease(), d.warmupShare(), d.maxEpleyReps(), d.maxDaysBetweenSessions(), d.skipIncreaseFromDays(),
                d.breakSteps());
        Recommendation result = new RecommendationCalculator(bigSteps).recommend(
                List.of(daysAgo(8, set(100, 12)), daysAgo(1, set(100, 12))), ExerciseCategory.CHEST, 8, 12, TODAY);
        assertThat(result.weightKg()).isEqualTo(110);
    }
}
