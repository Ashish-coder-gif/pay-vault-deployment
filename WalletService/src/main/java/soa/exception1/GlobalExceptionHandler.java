package soa.exception1;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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

        String message = e.getMessage();

        if ("Wallet not found".equals(message)) {
            return buildResponse(
                    HttpStatus.NOT_FOUND, message);
        }

        if ("Insufficient balance".equals(message)) {
            return buildResponse(
                    HttpStatus.CONFLICT, message);
        }

        if ("Invalid user ID".equals(message)
                || "Amount must be greater than zero".equals(message)
                || "Sender and receiver cannot be the same".equals(message)
                || "Amount cannot have more than two decimal places".equals(message)
                || "Amount is too large".equals(message)) {

            return buildResponse(
                    HttpStatus.BAD_REQUEST, message);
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