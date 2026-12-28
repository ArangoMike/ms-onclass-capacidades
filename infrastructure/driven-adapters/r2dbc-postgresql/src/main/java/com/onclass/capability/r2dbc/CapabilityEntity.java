package com.onclass.capability.r2dbc;

import com.onclass.capability.model.capability.Capability;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.List;

@Table("capabilities")
public record CapabilityEntity(@Id Long id, String name, String description) {

    public static CapabilityEntity from(Capability capability) {
        return new CapabilityEntity(capability.id(), capability.name(), capability.description());
    }

    public Capability toModel(List<Long> technologyIds) {
        return new Capability(id, name, description, technologyIds);
    }
}
