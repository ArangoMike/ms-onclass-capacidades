package com.onclass.capability.model.capability;

import com.onclass.capability.model.technology.Technology;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record CapabilityDetail(Long id, String name, String description, List<Technology> technologies) {

    public CapabilityDetail {
        technologies = List.copyOf(technologies);
    }

    public static CapabilityDetail from(Capability capability, Map<Long, Technology> technologiesById) {
        List<Technology> technologies = capability.technologyIds().stream()
                .map(technologiesById::get)
                .filter(Objects::nonNull)
                .toList();
        return new CapabilityDetail(capability.id(), capability.name(), capability.description(), technologies);
    }
}
