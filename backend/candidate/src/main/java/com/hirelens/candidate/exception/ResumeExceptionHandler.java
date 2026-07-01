package com.hirelens.candidate.exception;

import com.hirelens.common.model.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ResumeExceptionHandler {

    @ExceptionHandler(ResumeQueuePublishException.class)
    public ResponseEntity<ApiResponse<Void>> handleQueuePublishFailure(
            ResumeQueuePublishException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(ObjectStorageException.class)
    public ResponseEntity<ApiResponse<Void>> handleObjectStorageFailure(ObjectStorageException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(ApiResponse.error(ex.getMessage()));
    }
}
