package com.hirelens.candidate.exception;

import com.hirelens.common.exception.BusinessException;

public class ResumeQueuePublishException extends BusinessException {

    public ResumeQueuePublishException(String message) {
        super(message);
    }

    public ResumeQueuePublishException(String message, Throwable cause) {
        super(message, cause);
    }
}
