package com.onclass.capability.model.capability.exception;

import com.onclass.capability.model.capability.query.CapabilityQuery;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CapabilityQueryError {

    CAPABILITY_PAGE_NEGATIVE("La página no puede ser negativa"),
    CAPABILITY_PAGE_SIZE_OUT_OF_RANGE("El tamaño de la página debe estar entre %d y %d"
            .formatted(CapabilityQuery.MIN_SIZE, CapabilityQuery.MAX_SIZE)),
    CAPABILITY_SORT_INVALID("Solo se puede ordenar por name o technologyCount"),
    CAPABILITY_SORT_DIRECTION_INVALID("La dirección del orden debe ser asc o desc");

    private final String message;
}
