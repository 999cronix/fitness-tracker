package de.htwberlin.fitness_tracker.user;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.BOB;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.htwberlin.fitness_tracker.TestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** GET und PUT /me/settings: das Wochenziel. */
@SpringBootTest
@AutoConfigureMockMvc
class SettingsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void leereDatenbank() {
        TestSupport.clearUserData(jdbc);
    }

    private ResultActions save(String user, String body) throws Exception {
        return mockMvc.perform(put("/me/settings").with(loggedInAs(user))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions read(String user) throws Exception {
        return mockMvc.perform(get("/me/settings").with(loggedInAs(user)));
    }

    @Test
    void standardSindDreiTrainings() throws Exception {
        read(ALICE).andExpect(status().isOk()).andExpect(jsonPath("$.weeklyGoal").value(3));
    }

    @Test
    void speichertDasZielJeNutzer() throws Exception {
        save(ALICE, "{\"weeklyGoal\":5}").andExpect(status().isOk()).andExpect(jsonPath("$.weeklyGoal").value(5));

        read(ALICE).andExpect(jsonPath("$.weeklyGoal").value(5));
        read(BOB).andExpect(jsonPath("$.weeklyGoal").value(3));
        mockMvc.perform(get("/stats/summary").with(loggedInAs(ALICE)))
                .andExpect(jsonPath("$.weeklyGoal").value(5));
    }

    @Test
    void nurEinsBisSieben() throws Exception {
        for (String body : new String[] {"{\"weeklyGoal\":0}", "{\"weeklyGoal\":8}", "{}"}) {
            save(ALICE, body).andExpect(status().isBadRequest());
        }
        read(ALICE).andExpect(jsonPath("$.weeklyGoal").value(3));
    }
}
