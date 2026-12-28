package com.onclass.capability.model.capability.exception;

import com.onclass.capability.model.capability.Capability;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CapabilityError {

    CAPABILITY_NAME_REQUIRED("El nombre de la capacidad es obligatorio"),
    CAPABILITY_NAME_TOO_LONG("El nombre de la capacidad no puede superar los %d caracteres"
            .formatted(Capability.NAME_MAX_LENGTH)),
    CAPABILITY_DESCRIPTION_REQUIRED("La descripción de la capacidad es obligatoria"),
    CAPABILITY_DESCRIPTION_TOO_LONG("La descripción de la capacidad no puede superar los %d caracteres"
            .formatted(Capability.DESCRIPTION_MAX_LENGTH)),
    CAPABILITY_TECHNOLOGIES_BELOW_MINIMUM("La capacidad debe tener mínimo %d tecnologías"
            .formatted(Capability.MIN_TECHNOLOGIES)),
    CAPABILITY_TECHNOLOGIES_ABOVE_MAXIMUM("La capacidad puede tener máximo %d tecnologías"
            .formatted(Capability.MAX_TECHNOLOGIES)),
    CAPABILITY_TECHNOLOGY_ID_REQUIRED("Los ids de las tecnologías no pueden ser nulos"),
    CAPABILITY_TECHNOLOGIES_REPEATED("La capacidad no puede tener tecnologías repetidas");

    private final String message;
}
