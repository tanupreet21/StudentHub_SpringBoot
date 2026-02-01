package ca.gbc.comp3095.eventservice.exception;

public class ExternalServiceException extends RuntimeException{
    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
    public ExternalServiceException(String message) {
        super(message);
    }
}
