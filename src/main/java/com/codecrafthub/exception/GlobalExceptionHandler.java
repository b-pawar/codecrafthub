package com.codecrafthub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GlobalExceptionHandler.java
 *
 * A centralized place to handle ALL exceptions thrown by any controller.
 *
 * @RestControllerAdvice — Spring intercepts exceptions from any
 * @RestController and routes them here before sending the response.
 *
 * Each @ExceptionHandler method catches a specific exception type and
 * returns a clean JSON error response with a meaningful HTTP status code.
 *
 * Without this class, Spring would return its default "Whitelabel Error Page"
 * or a stack trace — not useful for API consumers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---------------------------------------------------------------
    // Helper — builds a consistent error response body
    // ---------------------------------------------------------------

    /**
     * Builds a standard error response map.
     * All error responses share this same shape:
     * {
     *   "timestamp": "...",
     *   "status": 404,
     *   "error": "Not Found",
     *   "message": "Course not found with ID: 5"
     * }
     */
    private Map<String, Object> buildError(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status",    status.value());
        body.put("error",     status.getReasonPhrase());
        body.put("message",   message);
        return body;
    }

    // ---------------------------------------------------------------
    // Handler 1 — Course not found (HTTP 404)
    // ---------------------------------------------------------------

    @ExceptionHandler(CourseNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCourseNotFound(CourseNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildError(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    // ---------------------------------------------------------------
    // Handler 2 — Validation errors: missing fields, bad status (HTTP 400)
    // ---------------------------------------------------------------

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildError(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // ---------------------------------------------------------------
    // Handler 3 — Malformed JSON in request body (HTTP 400)
    // ---------------------------------------------------------------

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleMalformedJson(HttpMessageNotReadableException ex) {
        String message = "Malformed JSON request. Check your field names and value formats. " +
                         "Dates must be in YYYY-MM-DD format.";
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildError(HttpStatus.BAD_REQUEST, message));
    }

    // ---------------------------------------------------------------
    // Handler 4 — File I/O or any unexpected server error (HTTP 500)
    // ---------------------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        String message = "An internal server error occurred: " + ex.getMessage();
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildError(HttpStatus.INTERNAL_SERVER_ERROR, message));
    }
}
