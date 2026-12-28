package com.onclass.capability.api.dto;

import com.onclass.capability.model.capability.Capability;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Capacidad registrada")
public record CapabilityResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Backend") String name,
        @Schema(example = "Desarrollo de servicios y APIs") String description,
        @Schema(example = "[1, 2, 3]") List<Long> technologyIds) {

    public static CapabilityResponse from(Capability capability) {
        return new CapabilityResponse(capability.id(), capability.name(), capability.description(),
                capability.technologyIds());
    }
}
