package de.htwberlin.fitness_tracker.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Ohne gueltiges Token gibt es keine Daten: jede Route antwortet mit 401. */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    // Ersetzt die echte Token-Pruefung, die sonst Okta im Internet abfragen wuerde
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void ohneTokenAntwortetJedeRouteMit401() throws Exception {
        mockMvc.perform(get("/workouts")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/workouts").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/workouts/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/workouts/1")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/exercises")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/exercises").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/exercises/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void ungueltigesTokenWirdMit401Abgelehnt() throws Exception {
        // So reagiert die Pruefung auf ein gefaelschtes, abgelaufenes oder fremdes Token
        when(jwtDecoder.decode(anyString())).thenThrow(new BadJwtException("ungueltig"));
        mockMvc.perform(get("/workouts").header("Authorization", "Bearer kein-echtes-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void auchDie401AntwortEnthaeltDieSicherheitsHeader() throws Exception {
        // Die eigenen Filter laufen vor Spring Security, sonst fehlen die Header bei abgelehnten Anfragen
        mockMvc.perform(get("/workouts"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "no-referrer"));
    }
}
