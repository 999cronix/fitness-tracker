package de.htwberlin.fitness_tracker.workout;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.htwberlin.fitness_tracker.TestSupport;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Voller Kontext mit H2 und Flyway, damit Validierung, JSON, Besitz-Pruefung und Datenbank zusammen geprueft werden.
 * Bewusst ohne @Transactional: So faellt auf, wenn beim Bauen der Antwort Daten ausserhalb der Transaktion nachgeladen werden.
 */
@SpringBootTest
@AutoConfigureMockMvc
class WorkoutControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long bench;
    private long squat;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
        bench = standardExercise("Bankdrücken");
        squat = standardExercise("Kniebeugen");
    }

    private long standardExercise(String name) {
        return jdbc.queryForObject(
                "SELECT id FROM exercise WHERE owner_id IS NULL AND name = ?", Long.class, name);
    }

    private ResultActions postWorkout(String user, String json) throws Exception {
        return mockMvc.perform(post("/workouts").with(loggedInAs(user))
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions putWorkout(String user, long id, String json) throws Exception {
        return mockMvc.perform(put("/workouts/" + id).with(loggedInAs(user))
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String set(long exerciseId, String weightKg, String reps) {
        return """
                {"exerciseId":%d,"weightKg":%s,"reps":%s}""".formatted(exerciseId, weightKg, reps);
    }

    private static String workout(String date, String... sets) {
        return """
                {"date":%s,"sets":[%s]}""".formatted(date, String.join(",", sets));
    }

    /** Legt eine Einheit an und gibt ihre id zurueck. */
    private long createWorkout(String user, String date) throws Exception {
        String json = postWorkout(user, workout("\"" + date + "\"", set(bench, "60", "8")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    // ---------- Anlegen ----------

    @Test
    void postMitMehrerenSaetzenGibt201UndNummeriertDieSaetze() throws Exception {
        postWorkout(ALICE, """
                {"date":"2026-10-05","note":"  Push-Tag  ","sets":[%s,%s,%s]}
                """.formatted(set(bench, "60.5", "8"), set(bench, "62.5", "6"), set(squat, "100", "5")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.date").value("2026-10-05"))
                .andExpect(jsonPath("$.note").value("Push-Tag"))
                .andExpect(jsonPath("$.sets.length()").value(3))
                .andExpect(jsonPath("$.sets[0].setNumber").value(1))
                .andExpect(jsonPath("$.sets[0].exerciseName").value("Bankdrücken"))
                .andExpect(jsonPath("$.sets[0].weightKg").value(60.5))
                .andExpect(jsonPath("$.sets[1].setNumber").value(2))
                .andExpect(jsonPath("$.sets[2].exerciseId").value(squat))
                .andExpect(jsonPath("$.sets[2].reps").value(5))
                .andExpect(jsonPath("$.user").doesNotExist());

        assertThat(count("workout")).isEqualTo(1);
        assertThat(count("workout_set")).isEqualTo(3);
    }

    @Test
    void ersteAnfrageLegtDenNutzerEinmalAn() throws Exception {
        createWorkout(ALICE, "2026-10-05");
        createWorkout(ALICE, "2026-10-06");
        assertThat(count("app_user")).isEqualTo(1);
    }

    @Test
    void leereNotizWirdAlsNullGespeichert() throws Exception {
        postWorkout(ALICE, """
                {"date":"2026-10-05","note":"   ","sets":[%s]}""".formatted(set(bench, "60", "8")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note").doesNotExist());
    }

    @Test
    void grenzwerteSindErlaubt() throws Exception {
        postWorkout(ALICE, workout("\"2026-10-05\"", set(bench, "0.0", "1"))).andExpect(status().isCreated());
        postWorkout(ALICE, workout("\"2026-10-05\"", set(bench, "1000.0", "1000"))).andExpect(status().isCreated());
    }

    @Test
    void ungueltigeSaetzeGeben400UndSpeichernNichts() throws Exception {
        String[] ungueltig = {
            set(bench, "-1", "8"),        // negatives Gewicht
            set(bench, "1000.1", "8"),    // Gewicht zu hoch
            set(bench, "60", "0"),        // keine Wiederholung
            set(bench, "60", "1001"),     // zu viele Wiederholungen
            set(bench, "60", "\"abc\""),  // falscher Typ
            "{\"weightKg\":60,\"reps\":8}",             // Uebung fehlt
            "{\"exerciseId\":" + bench + ",\"reps\":8}", // Gewicht fehlt
            "{\"exerciseId\":" + bench + ",\"weightKg\":60}", // Wiederholungen fehlen
            "null",
        };
        for (String s : ungueltig) {
            postWorkout(ALICE, workout("\"2026-10-05\"", s)).andExpect(status().isBadRequest());
        }
        assertThat(count("workout")).isZero();
    }

    @Test
    void ohneSaetzeOderMitZuVielenSaetzenGibt400() throws Exception {
        postWorkout(ALICE, "{\"date\":\"2026-10-05\",\"sets\":[]}").andExpect(status().isBadRequest());
        postWorkout(ALICE, "{\"date\":\"2026-10-05\"}").andExpect(status().isBadRequest());

        String[] zuViele = new String[WorkoutRequest.MAX_SETS + 1];
        java.util.Arrays.fill(zuViele, set(bench, "60", "8"));
        postWorkout(ALICE, workout("\"2026-10-05\"", zuViele)).andExpect(status().isBadRequest());
        assertThat(count("workout")).isZero();
    }

    @Test
    void notizLaengerAls500ZeichenGibt400() throws Exception {
        postWorkout(ALICE, """
                {"date":"2026-10-05","note":"%s","sets":[%s]}""".formatted("a".repeat(501), set(bench, "60", "8")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void datumFehltOderFalschesFormatGibt400() throws Exception {
        postWorkout(ALICE, "{\"sets\":[" + set(bench, "60", "8") + "]}").andExpect(status().isBadRequest());
        postWorkout(ALICE, workout("\"05.10.2026\"", set(bench, "60", "8"))).andExpect(status().isBadRequest());
    }

    @Test
    void datumHeuteUndMorgenSindErlaubtInDreiTagenNicht() throws Exception {
        // Ein Tag Toleranz wegen Zeitzonen (siehe META-INF/validation.xml)
        postWorkout(ALICE, workout("\"" + LocalDate.now() + "\"", set(bench, "60", "8")))
                .andExpect(status().isCreated());
        postWorkout(ALICE, workout("\"" + LocalDate.now().plusDays(1) + "\"", set(bench, "60", "8")))
                .andExpect(status().isCreated());
        postWorkout(ALICE, workout("\"" + LocalDate.now().plusDays(3) + "\"", set(bench, "60", "8")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unbekannteUebungGibt400() throws Exception {
        postWorkout(ALICE, workout("\"2026-10-05\"", set(999_999, "60", "8"))).andExpect(status().isBadRequest());
        assertThat(count("workout")).isZero();
    }

    @Test
    void eigeneUebungEinesAnderenNutzersKannNichtVerwendetWerden() throws Exception {
        String json = mockMvc.perform(post("/exercises").with(loggedInAs(BOB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bobs Spezialübung\",\"category\":\"OTHER\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long bobsUebung = ((Number) JsonPath.read(json, "$.id")).longValue();

        postWorkout(ALICE, workout("\"2026-10-05\"", set(bobsUebung, "60", "8"))).andExpect(status().isBadRequest());
    }

    @Test
    void kaputtesJsonGibt400OhneStacktrace() throws Exception {
        postWorkout(ALICE, "{kaputt")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.message").value("Die Anfrage ist ungültig."));
    }

    @Test
    void mitgeschickteIdWirdIgnoriert() throws Exception {
        postWorkout(ALICE, """
                {"id":999999,"date":"2026-10-05","sets":[%s]}""".formatted(set(bench, "60", "8")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(not(999999)));
    }

    // ---------- Aufwaermsaetze ----------

    @Test
    void aufwaermsatzWirdGespeichertUndOhneAngabeIstEsKeiner() throws Exception {
        String warmup = "{\"exerciseId\":%d,\"weightKg\":40,\"reps\":10,\"warmup\":true}".formatted(bench);
        String ohneWert = "{\"exerciseId\":%d,\"weightKg\":60,\"reps\":8,\"warmup\":null}".formatted(bench);

        postWorkout(ALICE, workout("\"2026-10-05\"", warmup, set(bench, "60", "8"), ohneWert))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sets[0].warmup").value(true))
                .andExpect(jsonPath("$.sets[1].warmup").value(false))
                .andExpect(jsonPath("$.sets[2].warmup").value(false));

        mockMvc.perform(get("/workouts").with(loggedInAs(ALICE)))
                .andExpect(jsonPath("$[0].sets[0].warmup").value(true))
                .andExpect(jsonPath("$[0].sets[1].warmup").value(false));
    }

    @Test
    void putKannAusEinemSatzEinenAufwaermsatzMachen() throws Exception {
        long id = createWorkout(ALICE, "2026-10-05");
        String warmup = "{\"exerciseId\":%d,\"weightKg\":40,\"reps\":10,\"warmup\":true}".formatted(bench);

        putWorkout(ALICE, id, workout("\"2026-10-05\"", warmup))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sets[0].warmup").value(true));
    }

    // ---------- Anzeigen ----------

    @Test
    void getOhneEinheitenLiefertLeereListe() throws Exception {
        mockMvc.perform(get("/workouts").with(loggedInAs(ALICE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getSortiertNachDatumAbsteigendDannIdAbsteigend() throws Exception {
        long alt = createWorkout(ALICE, "2026-10-01");
        long mittelErst = createWorkout(ALICE, "2026-10-05");
        long mittelZweit = createWorkout(ALICE, "2026-10-05");
        long neu = createWorkout(ALICE, "2026-10-09");

        mockMvc.perform(get("/workouts").with(loggedInAs(ALICE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].id").value(neu))
                .andExpect(jsonPath("$[1].id").value(mittelZweit))
                .andExpect(jsonPath("$[2].id").value(mittelErst))
                .andExpect(jsonPath("$[3].id").value(alt))
                .andExpect(jsonPath("$[0].sets[0].exerciseName").value("Bankdrücken"));
    }

    @Test
    void getZeigtNurDieEigenenEinheiten() throws Exception {
        long vonAlice = createWorkout(ALICE, "2026-10-05");
        createWorkout(BOB, "2026-10-06");

        mockMvc.perform(get("/workouts").with(loggedInAs(ALICE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(vonAlice));
    }

    // ---------- Bearbeiten ----------

    @Test
    void putAendertDatumNotizUndErsetztDieSaetze() throws Exception {
        long id = createWorkout(ALICE, "2026-10-05");

        putWorkout(ALICE, id, """
                {"date":"2026-10-06","note":"Beine","sets":[%s,%s]}""".formatted(set(squat, "100", "5"), set(squat, "105", "3")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.date").value("2026-10-06"))
                .andExpect(jsonPath("$.note").value("Beine"))
                .andExpect(jsonPath("$.sets.length()").value(2))
                .andExpect(jsonPath("$.sets[0].exerciseName").value("Kniebeugen"))
                .andExpect(jsonPath("$.sets[0].id").isNumber())
                .andExpect(jsonPath("$.sets[1].setNumber").value(2));

        // Der alte Satz ist weg, nicht nur aus der Antwort
        assertThat(count("workout_set")).isEqualTo(2);
    }

    @Test
    void putMitUngueltigenDatenGibt400UndAendertNichts() throws Exception {
        long id = createWorkout(ALICE, "2026-10-05");
        putWorkout(ALICE, id, "{\"date\":\"2026-10-06\",\"sets\":[]}").andExpect(status().isBadRequest());
        assertThat(count("workout_set")).isEqualTo(1);
    }

    @Test
    void putAufFremdeOderUnbekannteEinheitGibt404() throws Exception {
        long vonBob = createWorkout(BOB, "2026-10-05");
        putWorkout(ALICE, vonBob, workout("\"2026-10-06\"", set(squat, "1", "1"))).andExpect(status().isNotFound());
        putWorkout(ALICE, 999_999, workout("\"2026-10-06\"", set(squat, "1", "1"))).andExpect(status().isNotFound());

        // Bobs Einheit ist unveraendert
        String datum = jdbc.queryForObject("SELECT workout_date FROM workout WHERE id = ?", String.class, vonBob);
        assertThat(datum).isEqualTo("2026-10-05");
    }

    // ---------- Loeschen ----------

    @Test
    void deleteEntferntEinheitMitSaetzenUndGibt204() throws Exception {
        long id = createWorkout(ALICE, "2026-10-05");

        mockMvc.perform(delete("/workouts/" + id).with(loggedInAs(ALICE))).andExpect(status().isNoContent());

        assertThat(count("workout")).isZero();
        assertThat(count("workout_set")).isZero();
    }

    @Test
    void deleteAufFremdeOderUnbekannteEinheitGibt404UndLoeschtNichts() throws Exception {
        long vonBob = createWorkout(BOB, "2026-10-05");

        mockMvc.perform(delete("/workouts/" + vonBob).with(loggedInAs(ALICE))).andExpect(status().isNotFound());
        mockMvc.perform(delete("/workouts/999999").with(loggedInAs(ALICE))).andExpect(status().isNotFound());

        assertThat(count("workout")).isEqualTo(1);
    }
}
