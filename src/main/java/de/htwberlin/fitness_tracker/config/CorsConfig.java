package de.htwberlin.fitness_tracker.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * CORS-Regeln: Nur das eigene Frontend darf die API aus dem Browser aufrufen.
 * Spring Security liest diese Regeln (siehe SecurityConfig), damit Preflight-Anfragen (OPTIONS)
 * schon vor der Token-Pruefung beantwortet werden.
 */
@Configuration
public class CorsConfig {

    /** Wie lange der Browser eine erlaubte Preflight-Antwort zwischenspeichern darf (Sekunden). */
    private static final long PREFLIGHT_CACHE_SECONDS = 3600;

    /**
     * @param allowedOrigins kommagetrennte Liste erlaubter Urspruenge, z. B. "http://localhost:5173,https://meine-app.onrender.com"
     * @return die CORS-Regeln fuer alle Pfade
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        // Leerzeichen und Schraegstrich am Ende entfernen, sonst passt die Adresse nie zum Origin-Header des Browsers
        config.setAllowedOrigins(Arrays.stream(allowedOrigins)
                .map(String::strip)
                .map(origin -> origin.endsWith("/") ? origin.substring(0, origin.length() - 1) : origin)
                .filter(origin -> !origin.isEmpty())
                .toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Authorization traegt das Okta-Token, Content-Type den JSON-Body
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(PREFLIGHT_CACHE_SECONDS);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
