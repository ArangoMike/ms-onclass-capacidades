package com.onclass.capability.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detalle de un error")
public record ErrorResponse(
        @Schema(description = "Código estable del error", example = "CAPABILITY_ALREADY_EXISTS") String code,
        @Schema(description = "Mensaje para el usuario", example = "Ya existe una capacidad con el nombre 'Backend'")
        String message) {
}