package de.htwberlin.fitness_tracker.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Prueft die Grenze fuer die Body-Groesse. */
class RequestSizeLimitFilterTest {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new FilterTestController())
            .addFilters(new RequestSizeLimitFilter())
            .build();

    @Test
    void zuGrosserBodyWirdMit413AbgelehntUndNichtVerarbeitet() throws Exception {
        String gross = "x".repeat((int) RequestSizeLimitFilter.MAX_BODY_BYTES + 1);
        mockMvc.perform(post("/ping").contentType(MediaType.APPLICATION_JSON).content(gross))
                .andExpect(status().is(413));
    }

    @Test
    void anfrageOhneBekannteLaengeWirdMit411Abgelehnt() throws Exception {
        mockMvc.perform(post("/ping").contentType(MediaType.APPLICATION_JSON)
                        .header("Transfer-Encoding", "chunked").content("{}"))
                .andExpect(status().is(411));
    }

    @Test
    void normalerBodyKommtDurch() throws Exception {
        mockMvc.perform(post("/ping").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
    }
}
