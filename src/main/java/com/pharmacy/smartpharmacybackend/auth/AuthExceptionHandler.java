
package com.pharmacy.smartpharmacybackend.auth;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = AuthController.class)
public class AuthExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleAuthException(
            IllegalArgumentException exception) {

        String message = exception.getMessage();

        if (message == null || message.isBlank()) {
            message = "Invalid request.";
        }

        HttpStatus status;

        if ("Invalid email or password.".equals(message)) {
            status = HttpStatus.UNAUTHORIZED;
        } else {
            status = HttpStatus.BAD_REQUEST;
        }

        Map<String, String> response = Map.of(
                "message", message
        );

        return ResponseEntity.status(status).body(response);
    }
}

