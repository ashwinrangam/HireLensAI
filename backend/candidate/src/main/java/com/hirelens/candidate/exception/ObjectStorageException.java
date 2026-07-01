package com.hirelens.candidate.exception;

import com.hirelens.common.exception.BusinessException;

public class ObjectStorageException extends BusinessException {

    public ObjectStorageException(String message) {
        super(message);
    }

    public ObjectStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
