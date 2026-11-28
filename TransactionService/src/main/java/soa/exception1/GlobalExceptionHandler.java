package soa.exception1;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidArgument(
            IllegalArgumentException e) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(
            RuntimeException e) {

        Throwable cause = e.getCause();

        if (cause instanceof HttpClientErrorException ex) {

            int status = ex.getStatusCode().value();

            if (status == 409) {
                return buildResponse(
                        HttpStatus.CONFLICT,
                        "Insufficient balance");
            }

            if (status == 404) {
                return buildResponse(
                        HttpStatus.NOT_FOUND,
                        "Sender or receiver wallet not found");
            }

            if (status == 400) {
                return buildResponse(
                        HttpStatus.BAD_REQUEST,
                        "Invalid transfer request");
            }

            if (status == 401) {
                return buildResponse(
                        HttpStatus.UNAUTHORIZED,
                        "Authentication required");
            }

            if (status == 403) {
                return buildResponse(
                        HttpStatus.FORBIDDEN,
                        "Access denied");
            }
        }

        if ("Transfer outcome requires verification"
                .equals(e.getMessage())) {

            return buildResponse(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Transfer pending verification. Do not retry.");
        }

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred");
    }

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status, String message) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", status.getReasonPhrase());
        response.put("message", message);

        return ResponseEntity.status(status).body(response);
    }
}