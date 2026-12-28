package com.onclass.capability.consumer.dto;

import com.onclass.capability.model.technology.Technology;

public record TechnologySummaryResponse(Long id, String name) {

    public Technology toModel() {
        return new Technology(id, name);
    }
}
