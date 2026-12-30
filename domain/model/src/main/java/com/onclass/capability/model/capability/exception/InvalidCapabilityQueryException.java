package com.onclass.capability.model.capability.exception;

import com.onclass.capability.model.exception.BusinessException;

public class InvalidCapabilityQueryException extends BusinessException {

    public InvalidCapabilityQueryException(CapabilityQueryError error) {
        super(error.name(), error.getMessage());
    }
}
