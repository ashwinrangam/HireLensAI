package com.hirelens.integration.ats.exception;

import com.hirelens.common.exception.BusinessException;

public class AtsIntegrationException extends BusinessException {

    public AtsIntegrationException(String message) {
        super(message);
    }

    public AtsIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
