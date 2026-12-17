package de.htwberlin.fitness_tracker.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Jeder Statuscode bekommt eine verstaendliche deutsche Meldung. */
class ApiErrorTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "400|Die Anfrage ist ungültig.", "401|Nicht angemeldet.", "403|Nicht erlaubt.",
        "404|Nicht gefunden.", "405|Diese Methode ist hier nicht möglich.",
        "409|Konflikt mit vorhandenen Daten.", "411|Die Anfrage ist zu groß.", "413|Die Anfrage ist zu groß.",
        "415|Dieses Format wird nicht unterstützt.", "429|Das Limit ist erreicht.",
        "418|Die Anfrage ist ungültig.", "500|Unerwarteter Fehler. Bitte später erneut versuchen.",
        "503|Unerwarteter Fehler. Bitte später erneut versuchen."
    })
    void meldungZumStatus(int status, String message) {
        assertEquals(message, ApiError.defaultMessage(status));
    }
}
