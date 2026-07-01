package com.hirelens.search.exception;

public class EmbeddingProcessingException extends RuntimeException {

    public EmbeddingProcessingException(String message) {
        super(message);
    }

    public EmbeddingProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
