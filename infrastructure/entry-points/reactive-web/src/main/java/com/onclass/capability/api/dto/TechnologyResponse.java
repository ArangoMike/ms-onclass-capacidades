package com.onclass.capability.api.dto;

import com.onclass.capability.model.technology.Technology;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tecnología de una capacidad")
public record TechnologyResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Java") String name) {

    public static TechnologyResponse from(Technology technology) {
        return new TechnologyResponse(technology.id(), technology.name());
    }
}
