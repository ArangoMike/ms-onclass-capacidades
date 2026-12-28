package com.onclass.capability.model.capability.exception;

import com.onclass.capability.model.exception.BusinessException;

public class InvalidCapabilityException extends BusinessException {

    public InvalidCapabilityException(CapabilityError error) {
        super(error.name(), error.getMessage());
    }
}
