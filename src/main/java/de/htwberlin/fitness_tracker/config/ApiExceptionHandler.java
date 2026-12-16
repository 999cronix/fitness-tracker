package de.htwberlin.fitness_tracker.config;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Macht aus allen Fehlern der Controller dasselbe JSON (ApiError), ohne technische Details. */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** Ungueltige Felder einzeln auffuehren. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.status(status).headers(headers)
                .body(new ApiError(status.value(), "Eingaben sind ungültig.", fields));
    }

    /** Alle uebrigen Fehler, die Spring selbst kennt, auch ResponseStatusException aus den Services. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = ex instanceof ResponseStatusException responseStatus && responseStatus.getReason() != null
                ? responseStatus.getReason()
                : ApiError.defaultMessage(status.value());
        return ResponseEntity.status(status).headers(headers)
                .body(new ApiError(status.value(), message, null));
    }

    /** Alles Unerwartete: ins Log schreiben, dem Nutzer nur eine allgemeine Meldung geben. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception ex) {
        log.error("Unerwarteter Fehler", ex);
        int status = HttpStatus.INTERNAL_SERVER_ERROR.value();
        return ResponseEntity.status(status).body(new ApiError(status, ApiError.defaultMessage(status), null));
    }
}
