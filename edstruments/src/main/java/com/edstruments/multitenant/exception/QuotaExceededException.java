package com.edstruments.multitenant.exception;

/**
 * Exception thrown when quota is exceeded
 */
public class QuotaExceededException extends RuntimeException {
    
    public QuotaExceededException(String message) {
        super(message);
    }
    
    public QuotaExceededException(String message, Throwable cause) {
        super(message, cause);
    }
}
