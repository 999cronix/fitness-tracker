package de.htwberlin.fitness_tracker.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lehnt Anfragen mit zu grossem Body ab (Status 413), bevor der Server sie liest.
 * Ein Trainingseintrag ist nur wenige hundert Zeichen gross. Ohne Grenze koennte jemand
 * riesige Anfragen schicken und den kleinen Server (512 MB RAM) auslasten.
 */
// Laeuft vor Spring Security, damit auch abgelehnte Anfragen (401) erfasst werden
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
@Component
public class RequestSizeLimitFilter extends OncePerRequestFilter {

    /** Groesste erlaubte Body-Groesse in Bytes. */
    static final long MAX_BODY_BYTES = 10_000;

    /**
     * Prueft den Header Content-Length und lehnt Anfragen ohne bekannte Laenge ab. Ist der Body groesser als erlaubt, geht die Anfrage
     * nicht weiter, sonst wird sie normal bearbeitet.
     *
     * @param request  die eingehende Anfrage
     * @param response die Antwort, die an den Browser geht
     * @param chain    die restliche Filterkette und am Ende der Controller
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        if (request.getContentLengthLong() > MAX_BODY_BYTES) {
            reject(response, 413); // 413 = Content Too Large
            return;
        }
        // Ohne Content-Length (Transfer-Encoding: chunked) liesse sich die Grenze umgehen. Browser schicken
        // bei fetch mit Text-Body immer eine Laenge mit, deshalb werden solche Anfragen abgelehnt.
        if (request.getHeader("Transfer-Encoding") != null) {
            reject(response, 411); // 411 = Length Required
            return;
        }
        chain.doFilter(request, response);
    }

    /** Antwortet mit demselben Fehler-JSON wie die Controller. */
    private static void reject(HttpServletResponse response, int status) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(
                "{\"status\":" + status + ",\"message\":\"" + ApiError.defaultMessage(status) + "\"}");
    }
}
