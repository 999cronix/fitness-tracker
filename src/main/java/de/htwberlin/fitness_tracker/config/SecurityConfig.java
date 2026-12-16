package de.htwberlin.fitness_tracker.config;

import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Zugriffsschutz: Jede Anfrage braucht ein gueltiges Token von Okta im Header "Authorization: Bearer ...".
 * Ohne oder mit ungueltigem Token antwortet das Backend mit 401.
 *
 * Hinweis: Die Kursfolien nutzen WebSecurityConfigurerAdapter. Den gibt es seit Spring Security 6 nicht mehr,
 * stattdessen wird die Konfiguration als SecurityFilterChain-Bean beschrieben.
 */
@Configuration
public class SecurityConfig {

    /**
     * @param http der Baukasten von Spring Security
     * @return die Filterkette, die jede Anfrage durchlaeuft
     * @throws Exception wenn die Konfiguration ungueltig ist
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF-Schutz ist fuer Cookies gedacht. Wir nutzen keine Cookies, sondern ein Token im Header.
                .csrf(AbstractHttpConfigurer::disable)
                // CORS-Regeln aus CorsConfig; Preflight-Anfragen werden ohne Token beantwortet
                .cors(Customizer.withDefaults())
                // Keine Sitzung auf dem Server: Jede Anfrage bringt ihr Token selbst mit
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Fehlerseite von Spring, damit z. B. eine 400 nicht als 401 beim Nutzer ankommt
                        .requestMatchers("/error").permitAll()
                        // Zum Aufwecken des Servers, ohne Daten
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()
                        .anyRequest().authenticated())
                // Token pruefen: Signatur, Aussteller (AUTH_ISSUER_URI), Zielgruppe (AUTH_AUDIENCE), Ablaufzeit
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(jsonEntryPoint()));
        return http.build();
    }

    /** Antwortet bei 401 wie Spring (Status und Header WWW-Authenticate), aber mit unserem Fehler-JSON. */
    private static AuthenticationEntryPoint jsonEntryPoint() {
        BearerTokenAuthenticationEntryPoint standard = new BearerTokenAuthenticationEntryPoint();
        return (request, response, exception) -> {
            standard.commence(request, response, exception);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"status\":401,\"message\":\"" + ApiError.defaultMessage(401) + "\"}");
        };
    }
}
