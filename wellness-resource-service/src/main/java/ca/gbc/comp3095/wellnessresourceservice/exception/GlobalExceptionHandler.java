package ca.gbc.comp3095.wellnessresourceservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles ResourceNotFoundException when a requested resource does not exist.
     *
     * @param ex the exception instance thrown when a resource is not found
     * @return a ResponseEntity with HTTP 404 (Not Found) and the exception message
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    /**
     * Handles any uncaught RuntimeException in the application.
     *
     * This acts as a fallback handler for generic runtime errors to prevent
     * leaking stack traces to the client and ensure consistent error responses.
     *
     * @param ex the runtime exception instance
     * @return a ResponseEntity with HTTP 400 (Bad Request) and the exception message
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntime(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
