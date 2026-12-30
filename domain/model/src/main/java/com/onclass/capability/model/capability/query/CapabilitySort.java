package com.onclass.capability.model.capability.query;

import com.onclass.capability.model.capability.exception.CapabilityQueryError;
import com.onclass.capability.model.capability.exception.InvalidCapabilityQueryException;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@RequiredArgsConstructor
public enum CapabilitySort {

    NAME("name"),
    TECHNOLOGY_COUNT("technologyCount");

    private final String value;

    public static CapabilitySort from(String value) {
        return Arrays.stream(values())
                .filter(sort -> sort.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new InvalidCapabilityQueryException(CapabilityQueryError.CAPABILITY_SORT_INVALID));
    }
}
