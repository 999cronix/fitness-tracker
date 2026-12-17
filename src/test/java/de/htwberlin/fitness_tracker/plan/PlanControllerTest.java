package de.htwberlin.fitness_tracker.plan;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.htwberlin.fitness_tracker.TestSupport;
import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Trainingsplaene (Spezifikation A10 und D6) mit echter Datenbank (H2). */
@SpringBootTest
@AutoConfigureMockMvc
class PlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long bench;
    private long squat;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
        bench = standard("Bankdrücken");
        squat = standard("Kniebeugen");
    }

    private long standard(String name) {
        return jdbc.queryForObject("SELECT id FROM exercise WHERE owner_id IS NULL AND name = ?", Long.class, name);
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String user, String body) throws Exception {
        return mockMvc.perform(request.with(loggedInAs(user)).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String plan(String name, long... exerciseAndSets) {
        String items = IntStream.range(0, exerciseAndSets.length / 2)
                .mapToObj(i -> "{\"exerciseId\":%d,\"sets\":%d}"
                        .formatted(exerciseAndSets[2 * i], exerciseAndSets[2 * i + 1]))
                .collect(Collectors.joining(","));
        return "{\"name\":\"%s\",\"items\":[%s]}".formatted(name, items);
    }

    private long id(ResultActions result) throws Exception {
        String json = result.andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private long create(String user, String body) throws Exception {
        return id(send(post("/plans"), user, body).andExpect(status().isCreated()));
    }

    private ResultActions read(String user, String path) throws Exception {
        return mockMvc.perform(get(path).with(loggedInAs(user)));
    }

    @Test
    void anlegenAnzeigenAendernLoeschen() throws Exception {
        long plan = create(ALICE, plan("Oberkörper A", bench, 3, squat, 2));

        read(ALICE, "/plans")
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].items[0].exerciseName").value("Bankdrücken"))
                .andExpect(jsonPath("$[0].items[0].position").value(1))
                .andExpect(jsonPath("$[0].items[1].sets").value(2));

        send(put("/plans/" + plan), ALICE, plan("Beine", squat, 5))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Beine"))
                .andExpect(jsonPath("$.items", hasSize(1)));

        mockMvc.perform(delete("/plans/" + plan).with(loggedInAs(ALICE))).andExpect(status().isNoContent());
        read(ALICE, "/plans/" + plan).andExpect(status().isNotFound());
    }

    @Test
    void fremdePlaeneSindUnsichtbar() throws Exception {
        long plan = create(ALICE, plan("A", bench, 3));

        read(BOB, "/plans").andExpect(jsonPath("$", hasSize(0)));
        read(BOB, "/plans/" + plan).andExpect(status().isNotFound());
        read(BOB, "/plans/" + plan + "/start").andExpect(status().isNotFound());
        send(put("/plans/" + plan), BOB, plan("B", bench, 1)).andExpect(status().isNotFound());
        mockMvc.perform(delete("/plans/" + plan).with(loggedInAs(BOB))).andExpect(status().isNotFound());
        mockMvc.perform(get("/plans")).andExpect(status().isUnauthorized());
    }

    @Test
    void grenzen() throws Exception {
        long[] tooMany = new long[62];
        for (int i = 0; i < 31; i++) {
            tooMany[2 * i] = bench;
            tooMany[2 * i + 1] = 1;
        }
        for (String body : new String[] {plan("", bench, 3), plan("x".repeat(101), bench, 3), plan("A"),
                plan("A", bench, 0), plan("A", bench, 21), plan("A", 999_999, 3), plan("A", tooMany)}) {
            send(post("/plans"), ALICE, body).andExpect(status().isBadRequest());
        }
        for (int i = 0; i < 50; i++) {
            create(ALICE, plan("Plan " + i, bench, 1));
        }
        send(post("/plans"), ALICE, plan("zu viel", bench, 1)).andExpect(status().isTooManyRequests());
    }

    @Test
    void ausEinemTrainingOhneAufwaermsaetze() throws Exception {
        String workout = """
                {"date":"%s","sets":[
                  {"exerciseId":%d,"weightKg":20,"reps":10,"warmup":true},
                  {"exerciseId":%d,"weightKg":60,"reps":8},
                  {"exerciseId":%d,"weightKg":100,"reps":5},
                  {"exerciseId":%d,"weightKg":60,"reps":8}]}"""
                .formatted(LocalDate.now().minusDays(1), bench, bench, squat, bench);
        long workoutId = id(send(post("/workouts"), ALICE, workout));

        send(post("/plans/from-workout/" + workoutId), BOB, "{\"name\":\"A\"}").andExpect(status().isNotFound());
        send(post("/plans/from-workout/" + workoutId), ALICE, "{\"name\":\"Push\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].sets").value(2))
                .andExpect(jsonPath("$.items[1].sets").value(1));
    }

    @Test
    void startLiefertSatzzeilenMitEmpfehlung() throws Exception {
        String workout = "{\"date\":\"%s\",\"sets\":[{\"exerciseId\":%d,\"weightKg\":60,\"reps\":9}]}"
                .formatted(LocalDate.now().minusDays(1), bench);
        send(post("/workouts"), ALICE, workout).andExpect(status().isCreated());
        long plan = create(ALICE, plan("A", bench, 2, squat, 1));

        read(ALICE, "/plans/" + plan + "/start")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sets", hasSize(3)))
                .andExpect(jsonPath("$.sets[1].weightKg").value(60.0))
                .andExpect(jsonPath("$.sets[1].reps").value(10))
                .andExpect(jsonPath("$.sets[1].recommended").value(true))
                .andExpect(jsonPath("$.sets[2].exerciseName").value("Kniebeugen"))
                .andExpect(jsonPath("$.sets[2].weightKg").value(nullValue()))
                .andExpect(jsonPath("$.sets[2].recommended").value(false));
    }

    @Test
    void uebungInEinemPlanLaesstSichNichtLoeschen() throws Exception {
        long own = id(send(post("/exercises"), ALICE, "{\"name\":\"Sled Push\",\"category\":\"LEGS\"}"));
        long plan = create(ALICE, plan("A", own, 3));

        mockMvc.perform(delete("/exercises/" + own).with(loggedInAs(ALICE))).andExpect(status().isConflict());

        mockMvc.perform(delete("/plans/" + plan).with(loggedInAs(ALICE)));
        mockMvc.perform(delete("/exercises/" + own).with(loggedInAs(ALICE))).andExpect(status().isNoContent());
    }
}
