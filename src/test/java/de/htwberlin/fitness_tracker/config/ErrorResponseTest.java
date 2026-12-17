package de.htwberlin.fitness_tracker.config;

import static de.htwberlin.fitness_tracker.TestSupport.ALICE;
import static de.htwberlin.fitness_tracker.TestSupport.loggedInAs;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.htwberlin.fitness_tracker.plan.PlanService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Jede Fehlerantwort hat dieselbe Form (status, message) und verraet nichts Internes. */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ErrorResponseTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlanService planService;

    // Ersetzt die Token-Pruefung bei Okta: Jedes Token aus dem Header ist hier ungueltig.
    @MockitoBean
    private JwtDecoder jwtDecoder;

    private ResultActions expectError(MockHttpServletRequestBuilder request, int code) throws Exception {
        return mockMvc.perform(request.with(loggedInAs(ALICE)))
                .andExpect(status().is(code))
                .andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    void fehlerDesFrameworksHabenDieselbeForm() throws Exception {
        expectError(get("/gibt-es-nicht"), 404);
        expectError(patch("/workouts"), 405);
        expectError(get("/plans/abc"), 400);
        expectError(post("/plans").contentType(MediaType.APPLICATION_JSON).content("{kaputt"), 400);
        expectError(post("/plans").contentType(MediaType.TEXT_PLAIN).content("x"), 415);
    }

    @Test
    void zuGrosseAnfragenBekommenAuchDasFehlerJson() throws Exception {
        expectError(post("/plans").contentType(MediaType.APPLICATION_JSON).content("x".repeat(10_001)), 413);
        expectError(post("/plans").header("Transfer-Encoding", "chunked"), 411);
    }

    @Test
    void unerwarteteFehlerVerratenNichtsUndStehenImLog(CapturedOutput output) throws Exception {
        when(planService.list(any())).thenThrow(new IllegalStateException("interne Einzelheit"));

        expectError(get("/plans"), 500)
                .andExpect(content().string(Matchers.not(Matchers.containsString("interne Einzelheit"))));

        org.junit.jupiter.api.Assertions.assertTrue(output.getAll().contains("Unerwarteter Fehler"));
    }

    @Test
    void tokensLandenNichtImLog(CapturedOutput output) throws Exception {
        when(jwtDecoder.decode(any())).thenThrow(new BadJwtException("ungueltig"));

        mockMvc.perform(get("/workouts").header("Authorization", "Bearer streng.geheimes.token"))
                .andExpect(status().isUnauthorized());

        assertFalse(output.getAll().contains("streng.geheimes.token"));
    }
}
