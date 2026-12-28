package com.onclass.capability.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Datos para registrar una capacidad")
public record RegisterCapabilityRequest(
        @Schema(description = "Nombre único, sin distinguir mayúsculas", example = "Backend", maxLength = 50,
                requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Schema(description = "Descripción de la capacidad", example = "Desarrollo de servicios y APIs",
                maxLength = 90, requiredMode = Schema.RequiredMode.REQUIRED)
        String description,
        @Schema(description = "Entre 3 y 20 ids de tecnologías existentes, sin repetir", example = "[1, 2, 3]",
                requiredMode = Schema.RequiredMode.REQUIRED)
        List<Long> technologyIds) {
}
