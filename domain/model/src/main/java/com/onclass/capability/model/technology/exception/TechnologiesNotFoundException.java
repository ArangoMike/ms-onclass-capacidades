package com.onclass.capability.model.technology.exception;

import com.onclass.capability.model.exception.BusinessException;

import java.util.List;
import java.util.stream.Collectors;

public class TechnologiesNotFoundException extends BusinessException {

    public TechnologiesNotFoundException(List<Long> ids) {
        super("TECHNOLOGIES_NOT_FOUND", "No existen las tecnologías con id: %s"
                .formatted(ids.stream().map(String::valueOf).collect(Collectors.joining(", "))));
    }
}
