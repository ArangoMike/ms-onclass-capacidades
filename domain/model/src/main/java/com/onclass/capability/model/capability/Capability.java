package com.onclass.capability.model.capability;

import com.onclass.capability.model.capability.exception.CapabilityError;
import com.onclass.capability.model.capability.exception.InvalidCapabilityException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public record Capability(Long id, String name, String description, List<Long> technologyIds) {

    public static final int NAME_MAX_LENGTH = 50;
    public static final int DESCRIPTION_MAX_LENGTH = 90;
    public static final int MIN_TECHNOLOGIES = 3;
    public static final int MAX_TECHNOLOGIES = 20;

    public Capability {
        technologyIds = List.copyOf(technologyIds);
    }

    public static Capability create(String name, String description, List<Long> technologyIds) {
        String normalizedName = normalizeName(name);
        String normalizedDescription = normalizeDescription(description);
        validateTechnologies(technologyIds);
        return new Capability(null, normalizedName, normalizedDescription, technologyIds);
    }

    private static String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidCapabilityException(CapabilityError.CAPABILITY_NAME_REQUIRED);
        }
        String normalized = name.strip();
        if (normalized.length() > NAME_MAX_LENGTH) {
            throw new InvalidCapabilityException(CapabilityError.CAPABILITY_NAME_TOO_LONG);
        }
        return normalized;
    }

    private static String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new InvalidCapabilityException(CapabilityError.CAPABILITY_DESCRIPTION_REQUIRED);
        }
        String normalized = description.strip();
        if (normalized.length() > DESCRIPTION_MAX_LENGTH) {
            throw new InvalidCapabilityException(CapabilityError.CAPABILITY_DESCRIPTION_TOO_LONG);
        }
        return normalized;
    }

    private static void validateTechnologies(List<Long> technologyIds) {
        if (technologyIds == null || technologyIds.size() < MIN_TECHNOLOGIES) {
            throw new InvalidCapabilityException(CapabilityError.CAPABILITY_TECHNOLOGIES_BELOW_MINIMUM);
        }
        if (technologyIds.size() > MAX_TECHNOLOGIES) {
            throw new InvalidCapabilityException(CapabilityError.CAPABILITY_TECHNOLOGIES_ABOVE_MAXIMUM);
        }
        if (technologyIds.stream().anyMatch(Objects::isNull)) {
            throw new InvalidCapabilityException(CapabilityError.CAPABILITY_TECHNOLOGY_ID_REQUIRED);
        }
        if (new HashSet<>(technologyIds).size() < technologyIds.size()) {
            throw new InvalidCapabilityException(CapabilityError.CAPABILITY_TECHNOLOGIES_REPEATED);
        }
    }
}
