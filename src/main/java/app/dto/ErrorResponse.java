package app.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors
) {
    // Usado pelo buildResponse(status, message, timestamp)
    public ErrorResponse(int status, String message, LocalDateTime timestamp) {
        this(timestamp, status, null, message, null);
    }

    // Usado no handler de validação (timestamp, status, "texto do erro", fieldErrors)
    public ErrorResponse(LocalDateTime timestamp, int status, String error, Map<String, String> fieldErrors) {
        this(timestamp, status, error, null, fieldErrors);
    }
}
