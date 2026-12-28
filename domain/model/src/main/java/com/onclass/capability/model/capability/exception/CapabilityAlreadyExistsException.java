package com.onclass.capability.model.capability.exception;

import com.onclass.capability.model.exception.BusinessException;

public class CapabilityAlreadyExistsException extends BusinessException {

    public CapabilityAlreadyExistsException(String name) {
        super("CAPABILITY_ALREADY_EXISTS", "Ya existe una capacidad con el nombre '%s'".formatted(name));
    }
}
