package com.onclass.capability.api.dto;

import com.onclass.capability.model.capability.CapabilityDetail;
import com.onclass.capability.model.page.Page;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Página de capacidades")
public record CapabilityPageResponse(
        List<CapabilityDetailResponse> content,
        @Schema(description = "Número de la página, desde 0", example = "0") int page,
        @Schema(description = "Tamaño solicitado", example = "10") int size,
        @Schema(description = "Total de capacidades registradas", example = "25") long totalElements,
        @Schema(description = "Total de páginas", example = "3") long totalPages) {

    public static CapabilityPageResponse from(Page<CapabilityDetail> page) {
        return new CapabilityPageResponse(page.content().stream().map(CapabilityDetailResponse::from).toList(),
                page.page(), page.size(), page.totalElements(), page.totalPages());
    }
}
