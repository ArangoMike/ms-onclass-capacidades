package com.onclass.capability.api.dto;

import com.onclass.capability.model.capability.CapabilityDetail;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Capacidad con los nombres de sus tecnologías")
public record CapabilityDetailResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Backend") String name,
        @Schema(example = "Desarrollo de servicios y APIs") String description,
        List<TechnologyResponse> technologies) {

    public static CapabilityDetailResponse from(CapabilityDetail capability) {
        return new CapabilityDetailResponse(capability.id(), capability.name(), capability.description(),
                capability.technologies().stream().map(TechnologyResponse::from).toList());
    }
}
