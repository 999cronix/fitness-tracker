package de.htwberlin.fitness_tracker.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

/** So sieht jede Fehlerantwort aus. fieldErrors fehlt, wenn es keine Feldfehler gibt. */
public record ApiError(
        int status,
        String message,
        @JsonInclude(JsonInclude.Include.NON_NULL) Map<String, String> fieldErrors) {

    /** @return die allgemeine deutsche Meldung zu einem Statuscode */
    static String defaultMessage(int status) {
        return switch (status) {
            case 400 -> "Die Anfrage ist ungültig.";
            case 401 -> "Nicht angemeldet.";
            case 403 -> "Nicht erlaubt.";
            case 404 -> "Nicht gefunden.";
            case 405 -> "Diese Methode ist hier nicht möglich.";
            case 409 -> "Konflikt mit vorhandenen Daten.";
            case 411, 413 -> "Die Anfrage ist zu groß.";
            case 415 -> "Dieses Format wird nicht unterstützt.";
            case 429 -> "Das Limit ist erreicht.";
            default -> status >= 500
                    ? "Unerwarteter Fehler. Bitte später erneut versuchen."
                    : "Die Anfrage ist ungültig.";
        };
    }
}
