package com.hirelens.ai.exception;

public class EnrichmentProcessingException extends RuntimeException {

    public EnrichmentProcessingException(String message) {
        super(message);
    }

    public EnrichmentProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
